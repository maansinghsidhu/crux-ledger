package com.northfield.cruxledger.ui

import android.app.Activity
import android.app.Application
import android.net.Uri
import androidx.glance.appwidget.updateAll
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.northfield.cruxledger.AppContainer
import com.northfield.cruxledger.CruxLedgerApp
import com.northfield.cruxledger.data.local.CruxLedgerDatabase
import com.northfield.cruxledger.data.local.ExportCodec
import com.northfield.cruxledger.data.local.UserSettings
import com.northfield.cruxledger.data.local.toDomain
import com.northfield.cruxledger.data.local.toEntity
import com.northfield.cruxledger.domain.model.AppTier
import com.northfield.cruxledger.domain.model.BetaAnalysisResult
import com.northfield.cruxledger.domain.model.BetaMarker
import com.northfield.cruxledger.domain.model.BetaMarkupSheet
import com.northfield.cruxledger.domain.model.BillingOffer
import com.northfield.cruxledger.domain.model.BillingProduct
import com.northfield.cruxledger.domain.model.ClimbDiscipline
import com.northfield.cruxledger.domain.model.ClimbTick
import com.northfield.cruxledger.domain.model.CloudSyncState
import com.northfield.cruxledger.domain.model.GradeScale
import com.northfield.cruxledger.domain.model.HangProtocol
import com.northfield.cruxledger.domain.model.HangTimerState
import com.northfield.cruxledger.domain.model.HangboardPresets
import com.northfield.cruxledger.domain.model.HangboardStateMachine
import com.northfield.cruxledger.domain.model.HoldGripType
import com.northfield.cruxledger.domain.model.HoldRole
import com.northfield.cruxledger.domain.model.PurchaseResultState
import com.northfield.cruxledger.domain.model.PyramidCalculator
import com.northfield.cruxledger.domain.model.PyramidReport
import com.northfield.cruxledger.domain.model.SeasonComparison
import com.northfield.cruxledger.domain.model.SendStyle
import com.northfield.cruxledger.timer.HangboardTimerService
import com.northfield.cruxledger.timer.TimerEngineRegistry
import com.northfield.cruxledger.widget.CruxPyramidWidget
import java.io.File
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class StudioTab {
    PYRAMID,
    HANGBOARD,
    BETA_CANVAS,
}

data class BetaCanvasDraft(
    val sheetId: Long = 0L,
    val title: String = "Granite Overhang #1",
    val photoUri: String = "",
    val activeRole: HoldRole = HoldRole.HAND,
    val activeGrip: HoldGripType = HoldGripType.CRIMP,
    val markers: List<BetaMarker> = emptyList(),
    val isAnalyzing: Boolean = false,
    val aiResult: BetaAnalysisResult? = null,
)

// Root multi-tab ViewModel coordinates 3 training tabs, timer, billing, and cloud sync.
@Suppress("TooManyFunctions")
class CruxLedgerViewModel @JvmOverloads constructor(
    application: Application,
    private val container: AppContainer = (application as? CruxLedgerApp)?.container
        ?: AppContainer(application),
) : AndroidViewModel(application) {

    private val database = container.database
    private val settingsStore = container.settingsStore
    private val billingManager = container.billingManager
    private val entitlementRepository = container.entitlementRepository
    private val cloudSyncManager = container.cloudSyncManager
    private val aiCoach = container.aiSequenceCoach

    val settings: StateFlow<UserSettings> = settingsStore.settingsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = UserSettings(),
    )

    val activeTier: StateFlow<AppTier> = entitlementRepository.activeTier
    val billingOffers: StateFlow<List<BillingOffer>> = billingManager.offers
    val purchaseState: StateFlow<PurchaseResultState> = billingManager.purchaseState
    val billingReady: StateFlow<Boolean> = billingManager.billingReady
    val cloudSyncState: StateFlow<CloudSyncState> = cloudSyncManager.state
    val timerState: StateFlow<HangTimerState> = TimerEngineRegistry.state

    val ticks: StateFlow<List<ClimbTick>> = database.climbTickDao().observeAll()
        .combine(settings) { entities, _ -> entities.map { it.toDomain() } }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val protocols: StateFlow<List<HangProtocol>> = database.hangProtocolDao().observeAll()
        .combine(settings) { entities, _ ->
            if (entities.isEmpty()) HangboardPresets.defaultProtocols else entities.map { it.toDomain() }
        }
        .stateIn(viewModelScope, SharingStarted.Eagerly, HangboardPresets.defaultProtocols)

    val savedMarkups: StateFlow<List<BetaMarkupSheet>> = database.betaMarkupDao().observeAll()
        .combine(settings) { entities, _ -> entities.map { it.toDomain() } }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    private val mutableDiscipline = MutableStateFlow(ClimbDiscipline.BOULDER)
    val selectedDiscipline: StateFlow<ClimbDiscipline> = mutableDiscipline.asStateFlow()

    private val mutableSelectedRankFilter = MutableStateFlow<Int?>(null)
    val selectedRankFilter: StateFlow<Int?> = mutableSelectedRankFilter.asStateFlow()

    private val mutableBetaDraft = MutableStateFlow(BetaCanvasDraft())
    val betaDraft: StateFlow<BetaCanvasDraft> = mutableBetaDraft.asStateFlow()

    private val mutableFeedbackMessage = MutableStateFlow<String?>(null)
    val feedbackMessage: StateFlow<String?> = mutableFeedbackMessage.asStateFlow()

    private val mutableLastExportedFile = MutableStateFlow<File?>(null)
    val lastExportedFile: StateFlow<File?> = mutableLastExportedFile.asStateFlow()

    val pyramidReport: StateFlow<PyramidReport> = combine(
        ticks,
        selectedDiscipline,
        settings,
    ) { allTicks, discipline, userSettings ->
        PyramidCalculator.buildReport(allTicks, discipline, userSettings.preferredScale)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = PyramidCalculator.buildReport(emptyList(), ClimbDiscipline.BOULDER, GradeScale.V_SCALE),
    )

    val seasonComparison: StateFlow<SeasonComparison> = combine(
        ticks,
        selectedDiscipline,
    ) { allTicks, discipline ->
        PyramidCalculator.compareSeasons(allTicks, discipline, System.currentTimeMillis())
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Eagerly,
        initialValue = SeasonComparison(0, 0, null, null, 0),
    )

    init {
        viewModelScope.launch(Dispatchers.IO) {
            CruxLedgerDatabase.ensurePresetsSeeded(database)
        }
        viewModelScope.launch {
            settings.collect { s ->
                TimerEngineRegistry.audioEnabled = s.audioCuesEnabled
            }
        }
    }

    fun selectDiscipline(discipline: ClimbDiscipline) {
        mutableDiscipline.value = discipline
        mutableSelectedRankFilter.value = null
    }

    fun toggleRankFilter(rank: Int?) {
        mutableSelectedRankFilter.value = if (mutableSelectedRankFilter.value == rank) null else rank
    }

    fun setGradeScale(scale: GradeScale) {
        viewModelScope.launch {
            settingsStore.setPreferredScale(scale)
            refreshWidgetSafely()
        }
    }

    fun setDynamicColor(enabled: Boolean) {
        viewModelScope.launch { settingsStore.setDynamicColorEnabled(enabled) }
    }

    fun setAudioCues(enabled: Boolean) {
        viewModelScope.launch { settingsStore.setAudioCuesEnabled(enabled) }
    }

    fun setKeepScreenOn(enabled: Boolean) {
        viewModelScope.launch { settingsStore.setKeepScreenOn(enabled) }
    }

    fun setBodyWeightKg(weightKg: Float) {
        viewModelScope.launch { settingsStore.setBodyWeightKg(weightKg) }
    }

    fun setProPreviewEnabled(enabled: Boolean) {
        viewModelScope.launch { entitlementRepository.setProPreviewEnabled(enabled) }
    }

    fun logSend(
        routeName: String,
        cragOrGym: String,
        discipline: ClimbDiscipline,
        canonicalRank: Int,
        sendStyle: SendStyle,
        attempts: Int,
        notes: String,
    ) {
        val cleanRoute = routeName.trim()
        if (cleanRoute.isEmpty()) return
        val cleanCrag = cragOrGym.trim().ifEmpty { "Local Crag" }
        viewModelScope.launch(Dispatchers.IO) {
            database.climbTickDao().upsert(
                ClimbTick(
                    routeName = cleanRoute,
                    cragOrGym = cleanCrag,
                    discipline = discipline,
                    canonicalRank = canonicalRank,
                    sendStyle = sendStyle,
                    attempts = attempts.coerceAtLeast(1),
                    notes = notes.trim(),
                    loggedAtEpochMs = System.currentTimeMillis(),
                ).toEntity(),
            )
            refreshWidgetSafely()
        }
    }

    fun deleteTick(id: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            database.climbTickDao().deleteById(id)
            refreshWidgetSafely()
        }
    }

    fun selectProtocol(protocol: HangProtocol) {
        TimerEngineRegistry.selectProtocol(protocol)
    }

    fun saveCustomProtocol(
        name: String,
        hangSeconds: Int,
        restSeconds: Int,
        repsPerSet: Int,
        sets: Int,
        setRestSeconds: Int,
        edgeDepthMm: Int,
    ) {
        val cleanName = name.trim().ifEmpty { "Custom Repeater" }
        viewModelScope.launch(Dispatchers.IO) {
            val protocol = HangProtocol(
                name = cleanName,
                hangSeconds = hangSeconds.coerceIn(2, 120),
                restSeconds = restSeconds.coerceIn(0, 180),
                repsPerSet = repsPerSet.coerceIn(1, 20),
                sets = sets.coerceIn(1, 12),
                setRestSeconds = setRestSeconds.coerceIn(10, 600),
                prepSeconds = 5,
                edgeDepthMm = edgeDepthMm.coerceIn(6, 45),
                isPreset = false,
            )
            val id = database.hangProtocolDao().upsert(protocol.toEntity())
            TimerEngineRegistry.selectProtocol(protocol.copy(id = id))
        }
    }

    fun startOrResumeTimer() {
        TimerEngineRegistry.updateState { HangboardStateMachine.startOrResume(it) }
        HangboardTimerService.sendAction(getApplication(), HangboardTimerService.ACTION_START_OR_RESUME)
    }

    fun pauseTimer() {
        TimerEngineRegistry.updateState { HangboardStateMachine.pause(it) }
        HangboardTimerService.sendAction(getApplication(), HangboardTimerService.ACTION_PAUSE)
    }

    fun skipTimerPhase() {
        TimerEngineRegistry.updateState { HangboardStateMachine.skipPhase(it) }
        HangboardTimerService.sendAction(getApplication(), HangboardTimerService.ACTION_SYNC_NOTIFICATION)
    }

    fun resetTimer() {
        TimerEngineRegistry.updateState { HangboardStateMachine.reset(it.protocol) }
        HangboardTimerService.sendAction(getApplication(), HangboardTimerService.ACTION_STOP)
    }

    fun updateBetaTitle(title: String) {
        mutableBetaDraft.value = mutableBetaDraft.value.copy(title = title)
    }

    fun setBetaPhotoUri(uriString: String) {
        mutableBetaDraft.value = mutableBetaDraft.value.copy(photoUri = uriString, aiResult = null)
    }

    fun selectMarkerRole(role: HoldRole) {
        mutableBetaDraft.value = mutableBetaDraft.value.copy(activeRole = role)
    }

    fun selectMarkerGrip(grip: HoldGripType) {
        mutableBetaDraft.value = mutableBetaDraft.value.copy(activeGrip = grip)
    }

    fun addBetaMarker(normalizedX: Float, normalizedY: Float) {
        val current = mutableBetaDraft.value
        val nextOrder = current.markers.size + 1
        val newMarker = BetaMarker(
            id = UUID.randomUUID().toString(),
            normalizedX = normalizedX.coerceIn(0.03f, 0.97f),
            normalizedY = normalizedY.coerceIn(0.03f, 0.97f),
            sequenceOrder = nextOrder,
            role = current.activeRole,
            gripType = current.activeGrip,
        )
        mutableBetaDraft.value = current.copy(markers = current.markers + newMarker)
    }

    fun undoBetaMarker() {
        val current = mutableBetaDraft.value
        if (current.markers.isEmpty()) return
        mutableBetaDraft.value = current.copy(markers = current.markers.dropLast(1))
    }

    fun clearBetaMarkers() {
        mutableBetaDraft.value = mutableBetaDraft.value.copy(markers = emptyList(), aiResult = null)
    }

    fun saveBetaMarkup() {
        val draft = mutableBetaDraft.value
        val title = draft.title.trim().ifEmpty { "Unnamed Beta Sheet" }
        viewModelScope.launch(Dispatchers.IO) {
            val id = database.betaMarkupDao().upsert(
                BetaMarkupSheet(
                    id = draft.sheetId,
                    title = title,
                    photoUri = draft.photoUri,
                    markers = draft.markers,
                    aiAnalysisSummary = draft.aiResult?.hangboardFocus.orEmpty(),
                    updatedAtEpochMs = System.currentTimeMillis(),
                ).toEntity(),
            )
            mutableBetaDraft.value = draft.copy(sheetId = id, title = title)
        }
    }

    fun loadSavedMarkup(sheet: BetaMarkupSheet) {
        mutableBetaDraft.value = BetaCanvasDraft(
            sheetId = sheet.id,
            title = sheet.title,
            photoUri = sheet.photoUri,
            markers = sheet.markers,
        )
    }

    fun analyzeCurrentBeta() {
        val draft = mutableBetaDraft.value
        val apex = pyramidReport.value.apexRank
        mutableBetaDraft.value = draft.copy(isAnalyzing = true)
        viewModelScope.launch {
            val result = aiCoach.analyzeRouteBeta(
                problemTitle = draft.title,
                photoUriString = draft.photoUri,
                markers = draft.markers,
                apexRank = apex,
            )
            mutableBetaDraft.value = mutableBetaDraft.value.copy(
                isAnalyzing = false,
                aiResult = result,
            )
        }
    }

    fun exportCsv() {
        viewModelScope.launch(Dispatchers.IO) {
            val content = ExportCodec.exportTicksCsv(ticks.value, settings.value.preferredScale)
            val file = ExportCodec.writeExportFile(getApplication(), "cruxledger-sends.csv", content)
            mutableLastExportedFile.value = file
            mutableFeedbackMessage.value = file.name
        }
    }

    fun exportJsonBackup() {
        viewModelScope.launch(Dispatchers.IO) {
            val content = ExportCodec.encodeBackupJson(
                ticks = ticks.value,
                protocols = protocols.value,
                markups = savedMarkups.value,
            )
            val file = ExportCodec.writeExportFile(getApplication(), "cruxledger-backup.json", content)
            mutableLastExportedFile.value = file
            mutableFeedbackMessage.value = file.name
        }
    }

    fun importJsonBackup(uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            val bytes = runCatching {
                getApplication<Application>().contentResolver.openInputStream(uri)?.use { stream ->
                    val buffer = stream.readBytes()
                    buffer
                }
            }.getOrNull() ?: return@launch

            ExportCodec.decodeBackupJson(bytes).onSuccess { payload ->
                if (payload.ticks.isNotEmpty()) {
                    database.climbTickDao().upsertAll(payload.ticks.map { it.copy(id = 0L).toEntity() })
                }
                if (payload.protocols.isNotEmpty()) {
                    database.hangProtocolDao().upsertAll(
                        payload.protocols.filter { !it.isPreset }.map { it.copy(id = 0L).toEntity() },
                    )
                }
                if (payload.markups.isNotEmpty()) {
                    database.betaMarkupDao().upsertAll(payload.markups.map { it.copy(id = 0L).toEntity() })
                }
                val total = payload.ticks.size + payload.markups.size
                mutableFeedbackMessage.value = "Imported $total records"
                refreshWidgetSafely()
            }.onFailure { err ->
                mutableFeedbackMessage.value = err.localizedMessage ?: "Invalid backup"
            }
        }
    }

    fun exportSeasonalPdf() {
        viewModelScope.launch(Dispatchers.IO) {
            val file = ExportCodec.writeSeasonalDossierPdf(
                context = getApplication(),
                ticks = ticks.value,
                protocols = protocols.value,
                markups = savedMarkups.value,
                scale = settings.value.preferredScale,
            )
            mutableLastExportedFile.value = file
            mutableFeedbackMessage.value = file.name
        }
    }

    fun launchBillingPurchase(activity: Activity, product: BillingProduct) {
        billingManager.launchPurchase(activity, product)
    }

    fun restorePurchases() {
        billingManager.refreshPurchases()
    }

    fun clearPurchaseMessage() {
        billingManager.clearPurchaseMessage()
    }

    fun refreshEntitlementsOnResume() {
        billingManager.refreshPurchases()
        cloudSyncManager.refreshConfiguration()
    }

    fun signInWithGoogle(activity: Activity) {
        viewModelScope.launch {
            cloudSyncManager.signInWithGoogle(activity)
        }
    }

    fun signOutCloud() {
        cloudSyncManager.signOut()
    }

    fun syncCloudNow() {
        viewModelScope.launch {
            cloudSyncManager.syncNow()
        }
    }

    fun clearFeedbackMessage() {
        mutableFeedbackMessage.value = null
    }

    private suspend fun refreshWidgetSafely() {
        withContext(Dispatchers.IO) {
            runCatching { CruxPyramidWidget().updateAll(getApplication()) }
        }
    }
}
