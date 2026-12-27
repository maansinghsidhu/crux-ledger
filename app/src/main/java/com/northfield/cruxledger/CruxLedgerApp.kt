package com.northfield.cruxledger

import android.app.Application
import com.northfield.cruxledger.data.local.CruxLedgerDatabase
import com.northfield.cruxledger.data.local.SettingsStore
import com.northfield.cruxledger.data.remote.AiSequenceCoach
import com.northfield.cruxledger.data.remote.BillingManager
import com.northfield.cruxledger.data.remote.CloudSyncManager
import com.northfield.cruxledger.data.remote.EntitlementRepository
import com.northfield.cruxledger.timer.HangboardTimerService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class AppContainer(application: Application) {
    val database: CruxLedgerDatabase = CruxLedgerDatabase.getInstance(application)
    val settingsStore: SettingsStore = SettingsStore(application)
    val billingManager: BillingManager = BillingManager(application)
    val entitlementRepository: EntitlementRepository = EntitlementRepository(
        billingManager = billingManager,
        settingsStore = settingsStore,
    )
    val cloudSyncManager: CloudSyncManager = CloudSyncManager(
        context = application,
        database = database,
        settingsStore = settingsStore,
    )
    val aiSequenceCoach: AiSequenceCoach = AiSequenceCoach(application)
}

class CruxLedgerApp : Application() {
    lateinit var container: AppContainer
        private set

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        HangboardTimerService.ensureChannel(this)
        appScope.launch {
            CruxLedgerDatabase.ensurePresetsSeeded(container.database)
        }
        container.billingManager.connectAndRefresh()
        container.cloudSyncManager.refreshConfiguration()
    }
}
