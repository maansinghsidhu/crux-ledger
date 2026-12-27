package com.northfield.cruxledger.domain.model

enum class AppTier {
    FREE,
    PRO,
}

enum class BillingProduct(val productId: String, val isSubscription: Boolean) {
    MONTHLY("cruxledger_pro_monthly", isSubscription = true),
    YEARLY("cruxledger_pro_yearly", isSubscription = true),
    LIFETIME("cruxledger_pro_lifetime", isSubscription = false),
}

data class BillingOffer(
    val product: BillingProduct,
    val formattedPrice: String,
    val isBestValue: Boolean = false,
)

sealed interface PurchaseResultState {
    data object Idle : PurchaseResultState
    data object Pending : PurchaseResultState
    data class Error(val message: String) : PurchaseResultState
    data object Purchased : PurchaseResultState
}

data class CloudSyncState(
    val isFirebaseConfigured: Boolean = false,
    val signedInEmail: String? = null,
    val signedInUid: String? = null,
    val isSyncing: Boolean = false,
    val lastSyncEpochMs: Long? = null,
    val statusMessage: String? = null,
)
