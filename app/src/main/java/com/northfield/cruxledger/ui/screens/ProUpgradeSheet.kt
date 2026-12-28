package com.northfield.cruxledger.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.unit.dp
import com.northfield.cruxledger.R
import com.northfield.cruxledger.domain.model.AppTier
import com.northfield.cruxledger.domain.model.BillingOffer
import com.northfield.cruxledger.domain.model.BillingProduct
import com.northfield.cruxledger.domain.model.PurchaseResultState
import com.northfield.cruxledger.ui.theme.TabularSmallStyle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProUpgradeSheet(
    activeTier: AppTier,
    offers: List<BillingOffer>,
    billingReady: Boolean,
    purchaseState: PurchaseResultState,
    onSelectPurchase: (BillingProduct) -> Unit,
    onRestorePurchases: () -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedProduct by remember { mutableStateOf(BillingProduct.YEARLY) }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 10.dp)
                .semantics { testTagsAsResourceId = true }
                .testTag("pro_upgrade_sheet"),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = stringResource(R.string.paywall_title),
                style = MaterialTheme.typography.headlineMedium,
            )
            Text(
                text = stringResource(R.string.paywall_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            val features = listOf(
                R.string.paywall_feature_ai,
                R.string.paywall_feature_sync,
                R.string.paywall_feature_pdf,
                R.string.paywall_feature_matrix,
            )
            features.forEach { resId ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.CheckCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(text = stringResource(resId), style = MaterialTheme.typography.bodyMedium)
                }
            }

            if (activeTier == AppTier.PRO) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = stringResource(R.string.paywall_active_status),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(14.dp),
                    )
                }
            } else {
                offers.forEach { offer ->
                    val isSelected = selectedProduct == offer.product
                    val planTitle = when (offer.product) {
                        BillingProduct.MONTHLY -> stringResource(R.string.paywall_plan_monthly)
                        BillingProduct.YEARLY -> stringResource(R.string.paywall_plan_yearly)
                        BillingProduct.LIFETIME -> stringResource(R.string.paywall_plan_lifetime)
                    }
                    Card(
                        onClick = { selectedProduct = offer.product },
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) {
                                MaterialTheme.colorScheme.surfaceVariant
                            } else {
                                MaterialTheme.colorScheme.surfaceContainer
                            },
                        ),
                        border = BorderStroke(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = if (isSelected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                            },
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("plan_card_${offer.product.productId}"),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = planTitle,
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(end = 8.dp),
                            )
                            Text(
                                text = offer.formattedPrice,
                                style = TabularSmallStyle,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                }

                if (!billingReady || purchaseState is PurchaseResultState.Error) {
                    val statusMsg = if (purchaseState is PurchaseResultState.Error) {
                        purchaseState.message
                    } else {
                        stringResource(R.string.paywall_billing_unavailable)
                    }
                    Text(
                        text = statusMsg,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                Button(
                    onClick = { onSelectPurchase(selectedProduct) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 50.dp)
                        .testTag("btn_subscribe_pro"),
                ) {
                    Text(stringResource(R.string.paywall_subscribe_cta))
                }
                OutlinedButton(
                    onClick = onRestorePurchases,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("btn_restore_purchases"),
                ) {
                    Text(stringResource(R.string.paywall_restore_cta))
                }
            }

            TextButton(
                onClick = onDismiss,
                modifier = Modifier
                    .align(Alignment.End)
                    .heightIn(min = 48.dp),
            ) {
                Text(stringResource(R.string.action_close))
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}
