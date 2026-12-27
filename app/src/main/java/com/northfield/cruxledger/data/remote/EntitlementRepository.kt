package com.northfield.cruxledger.data.remote

import com.northfield.cruxledger.data.local.SettingsStore
import com.northfield.cruxledger.domain.model.AppTier
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

class EntitlementRepository(
    private val billingManager: BillingManager,
    private val settingsStore: SettingsStore,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    val activeTier: StateFlow<AppTier> = combine(
        billingManager.hasActivePurchase,
        settingsStore.settingsFlow,
    ) { hasBillingPurchase, settings ->
        if (hasBillingPurchase || settings.proPreviewOverride) {
            AppTier.PRO
        } else {
            AppTier.FREE
        }
    }.stateIn(
        scope = scope,
        started = SharingStarted.Eagerly,
        initialValue = AppTier.FREE,
    )

    suspend fun setProPreviewEnabled(enabled: Boolean) {
        settingsStore.setProPreviewOverride(enabled)
    }
}
