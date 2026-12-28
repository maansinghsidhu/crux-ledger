package com.northfield.cruxledger.data.remote

import android.app.Activity
import android.content.Context
import com.android.billingclient.api.AcknowledgePurchaseParams
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams
import com.northfield.cruxledger.domain.model.BillingOffer
import com.northfield.cruxledger.domain.model.BillingProduct
import com.northfield.cruxledger.domain.model.PurchaseResultState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class BillingManager(context: Context) : PurchasesUpdatedListener {

    private val mutableOffers = MutableStateFlow(defaultOffers())
    val offers: StateFlow<List<BillingOffer>> = mutableOffers.asStateFlow()

    private val mutableHasActivePurchase = MutableStateFlow(false)
    val hasActivePurchase: StateFlow<Boolean> = mutableHasActivePurchase.asStateFlow()

    private val mutablePurchaseState = MutableStateFlow<PurchaseResultState>(PurchaseResultState.Idle)
    val purchaseState: StateFlow<PurchaseResultState> = mutablePurchaseState.asStateFlow()

    private val mutableBillingReady = MutableStateFlow(false)
    val billingReady: StateFlow<Boolean> = mutableBillingReady.asStateFlow()

    private val cachedDetails = mutableMapOf<String, ProductDetails>()

    private val billingClient: BillingClient = BillingClient.newBuilder(context.applicationContext)
        .setListener(this)
        .enablePendingPurchases(
            PendingPurchasesParams.newBuilder()
                .enableOneTimeProducts()
                .build(),
        )
        .build()

    fun connectAndRefresh() {
        if (billingClient.isReady) {
            queryProductsAndPurchases()
            return
        }
        runCatching {
            billingClient.startConnection(
                object : BillingClientStateListener {
                    override fun onBillingSetupFinished(result: BillingResult) {
                        if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                            mutableBillingReady.value = true
                            queryProductsAndPurchases()
                        } else {
                            mutableBillingReady.value = false
                        }
                    }

                    override fun onBillingServiceDisconnected() {
                        mutableBillingReady.value = false
                    }
                },
            )
        }
    }

    fun refreshPurchases() {
        if (billingClient.isReady) {
            queryActivePurchases()
        } else {
            connectAndRefresh()
        }
    }

    fun launchPurchase(activity: Activity, product: BillingProduct): Boolean {
        val details = cachedDetails[product.productId]
        if (!billingClient.isReady || details == null) {
            mutablePurchaseState.value = PurchaseResultState.Error(
                "Google Play Billing is unavailable offline or on this test device.",
            )
            return false
        }
        val paramsBuilder = BillingFlowParams.ProductDetailsParams.newBuilder()
            .setProductDetails(details)
        if (product.isSubscription) {
            val offerToken = details.subscriptionOfferDetails?.firstOrNull()?.offerToken
            if (offerToken.isNullOrBlank()) {
                mutablePurchaseState.value = PurchaseResultState.Error("Subscription offer unavailable.")
                return false
            }
            paramsBuilder.setOfferToken(offerToken)
        }
        val flowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(listOf(paramsBuilder.build()))
            .build()
        val result = billingClient.launchBillingFlow(activity, flowParams)
        if (result.responseCode != BillingClient.BillingResponseCode.OK) {
            mutablePurchaseState.value = PurchaseResultState.Error(result.debugMessage)
            return false
        }
        return true
    }

    fun clearPurchaseMessage() {
        mutablePurchaseState.value = PurchaseResultState.Idle
    }

    override fun onPurchasesUpdated(result: BillingResult, purchases: MutableList<Purchase>?) {
        when (result.responseCode) {
            BillingClient.BillingResponseCode.OK -> processPurchases(purchases.orEmpty(), fromFlow = true)
            BillingClient.BillingResponseCode.USER_CANCELED -> {
                mutablePurchaseState.value = PurchaseResultState.Idle
            }
            else -> {
                mutablePurchaseState.value = PurchaseResultState.Error(result.debugMessage)
            }
        }
    }

    private fun queryProductsAndPurchases() {
        queryProductDetails()
        queryActivePurchases()
    }

    private fun queryProductDetails() {
        val subs = listOf(BillingProduct.MONTHLY, BillingProduct.YEARLY).map { prod ->
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(prod.productId)
                .setProductType(BillingClient.ProductType.SUBS)
                .build()
        }
        val inApp = listOf(
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(BillingProduct.LIFETIME.productId)
                .setProductType(BillingClient.ProductType.INAPP)
                .build(),
        )
        queryProductGroup(subs)
        queryProductGroup(inApp)
    }

    private fun queryProductGroup(products: List<QueryProductDetailsParams.Product>) {
        val params = QueryProductDetailsParams.newBuilder()
            .setProductList(products)
            .build()
        billingClient.queryProductDetailsAsync(params) { billingResult, queryResult ->
            if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                queryResult.productDetailsList.forEach { details ->
                    cachedDetails[details.productId] = details
                }
                updateOffersFromCache()
            }
        }
    }

    private fun queryActivePurchases() {
        val subsParams = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.SUBS)
            .build()
        val inAppParams = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.INAPP)
            .build()

        val activeList = mutableListOf<Purchase>()
        billingClient.queryPurchasesAsync(subsParams) { subResult, subPurchases ->
            if (subResult.responseCode == BillingClient.BillingResponseCode.OK) {
                activeList += subPurchases
            }
            billingClient.queryPurchasesAsync(inAppParams) { inAppResult, inAppPurchases ->
                if (inAppResult.responseCode == BillingClient.BillingResponseCode.OK) {
                    activeList += inAppPurchases
                }
                processPurchases(activeList, fromFlow = false)
            }
        }
    }

    private fun processPurchases(purchases: List<Purchase>, fromFlow: Boolean) {
        val validIds = BillingProduct.entries.map { it.productId }.toSet()
        var foundPurchased = false
        var foundPending = false
        purchases.forEach { purchase ->
            if (purchase.products.any { it in validIds }) {
                when (purchase.purchaseState) {
                    Purchase.PurchaseState.PURCHASED -> {
                        foundPurchased = true
                        acknowledgeIfNeeded(purchase)
                    }
                    Purchase.PurchaseState.PENDING -> {
                        foundPending = true
                    }
                }
            }
        }
        mutableHasActivePurchase.value = foundPurchased
        if (fromFlow) {
            mutablePurchaseState.value = when {
                foundPurchased -> PurchaseResultState.Purchased
                foundPending -> PurchaseResultState.Pending
                else -> PurchaseResultState.Idle
            }
        }
    }

    private fun acknowledgeIfNeeded(purchase: Purchase) {
        if (!purchase.isAcknowledged) {
            val params = AcknowledgePurchaseParams.newBuilder()
                .setPurchaseToken(purchase.purchaseToken)
                .build()
            billingClient.acknowledgePurchase(params) { ackResult ->
                if (ackResult.responseCode != BillingClient.BillingResponseCode.OK) {
                    mutablePurchaseState.value = PurchaseResultState.Error(
                        ackResult.debugMessage.ifBlank { "Purchase acknowledgement failed; retrying." },
                    )
                }
            }
        }
    }

    private fun updateOffersFromCache() {
        val updated = BillingProduct.entries.map { prod ->
            val details = cachedDetails[prod.productId]
            val price = when {
                details == null -> fallbackPrice(prod)
                prod.isSubscription -> details.subscriptionOfferDetails
                    ?.firstOrNull()
                    ?.pricingPhases
                    ?.pricingPhaseList
                    ?.firstOrNull()
                    ?.formattedPrice
                    ?: fallbackPrice(prod)
                else -> details.oneTimePurchaseOfferDetails?.formattedPrice ?: fallbackPrice(prod)
            }
            BillingOffer(
                product = prod,
                formattedPrice = price,
                isBestValue = prod == BillingProduct.YEARLY,
            )
        }
        mutableOffers.value = updated
    }

    private fun fallbackPrice(product: BillingProduct): String = when (product) {
        BillingProduct.MONTHLY -> "$4.99 / mo"
        BillingProduct.YEARLY -> "$34.99 / yr"
        BillingProduct.LIFETIME -> "$59.99"
    }

    private fun defaultOffers(): List<BillingOffer> = BillingProduct.entries.map { prod ->
        BillingOffer(
            product = prod,
            formattedPrice = fallbackPrice(prod),
            isBestValue = prod == BillingProduct.YEARLY,
        )
    }
}
