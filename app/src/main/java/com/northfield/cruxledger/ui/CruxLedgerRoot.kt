package com.northfield.cruxledger.ui

import android.app.Activity
import android.view.WindowManager
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Gesture
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.northfield.cruxledger.R
import com.northfield.cruxledger.domain.model.AppTier
import com.northfield.cruxledger.domain.model.PurchaseResultState
import com.northfield.cruxledger.ui.screens.BetaCanvasScreen
import com.northfield.cruxledger.ui.screens.HangboardScreen
import com.northfield.cruxledger.ui.screens.LogSendSheet
import com.northfield.cruxledger.ui.screens.ProUpgradeSheet
import com.northfield.cruxledger.ui.screens.PyramidScreen
import com.northfield.cruxledger.ui.screens.StudioSettingsSheet
import com.northfield.cruxledger.ui.theme.CruxLedgerTheme

@Composable
fun CruxLedgerRoot(
    viewModel: CruxLedgerViewModel,
    requestedTab: StudioTab = StudioTab.PYRAMID,
    requestedOpenLogSheet: Boolean = false,
    onShortcutConsumed: () -> Unit = {},
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val activeTier by viewModel.activeTier.collectAsStateWithLifecycle()
    val ticks by viewModel.ticks.collectAsStateWithLifecycle()
    val pyramidReport by viewModel.pyramidReport.collectAsStateWithLifecycle()
    val seasonComparison by viewModel.seasonComparison.collectAsStateWithLifecycle()
    val discipline by viewModel.selectedDiscipline.collectAsStateWithLifecycle()
    val selectedRankFilter by viewModel.selectedRankFilter.collectAsStateWithLifecycle()
    val timerState by viewModel.timerState.collectAsStateWithLifecycle()
    val protocols by viewModel.protocols.collectAsStateWithLifecycle()
    val betaDraft by viewModel.betaDraft.collectAsStateWithLifecycle()
    val savedMarkups by viewModel.savedMarkups.collectAsStateWithLifecycle()
    val billingOffers by viewModel.billingOffers.collectAsStateWithLifecycle()
    val purchaseState by viewModel.purchaseState.collectAsStateWithLifecycle()
    val billingReady by viewModel.billingReady.collectAsStateWithLifecycle()
    val cloudSyncState by viewModel.cloudSyncState.collectAsStateWithLifecycle()
    val feedbackMessage by viewModel.feedbackMessage.collectAsStateWithLifecycle()

    var currentTab by rememberSaveable(requestedTab) { mutableStateOf(requestedTab) }
    var showLogSendSheet by rememberSaveable { mutableStateOf(false) }
    var showSettingsSheet by rememberSaveable { mutableStateOf(false) }
    var showPaywallSheet by rememberSaveable { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val activity = context as? Activity

    LaunchedEffect(requestedOpenLogSheet) {
        if (requestedOpenLogSheet) {
            showLogSendSheet = true
            onShortcutConsumed()
        }
    }

    LaunchedEffect(feedbackMessage) {
        val msg = feedbackMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.clearFeedbackMessage()
    }

    DisposableEffect(currentTab, timerState.isRunning, settings.keepScreenOn, activity) {
        val shouldKeepAwake = currentTab == StudioTab.HANGBOARD &&
            timerState.isRunning &&
            settings.keepScreenOn
        if (shouldKeepAwake) {
            activity?.window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        } else {
            activity?.window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
        onDispose {
            activity?.window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    CruxLedgerTheme(dynamicColor = settings.dynamicColorEnabled) {
        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .semantics { testTagsAsResourceId = true },
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                EditorialHeader(
                    activeTier = activeTier,
                    onOpenPaywall = { showPaywallSheet = true },
                    onOpenSettings = { showSettingsSheet = true },
                )
            },
            bottomBar = {
                StudioBottomNav(
                    currentTab = currentTab,
                    onSelectTab = { currentTab = it },
                )
            },
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                when (currentTab) {
                    StudioTab.PYRAMID -> PyramidScreen(
                        ticks = ticks,
                        report = pyramidReport,
                        seasonComparison = seasonComparison,
                        discipline = discipline,
                        scale = settings.preferredScale,
                        selectedRankFilter = selectedRankFilter,
                        activeTier = activeTier,
                        onSelectDiscipline = viewModel::selectDiscipline,
                        onSelectScale = viewModel::setGradeScale,
                        onToggleRankFilter = viewModel::toggleRankFilter,
                        onOpenLogSheet = { showLogSendSheet = true },
                        onDeleteTick = viewModel::deleteTick,
                        onOpenPaywall = { showPaywallSheet = true },
                    )

                    StudioTab.HANGBOARD -> HangboardScreen(
                        timerState = timerState,
                        protocols = protocols,
                        bodyWeightKg = settings.bodyWeightKg,
                        activeTier = activeTier,
                        onStartOrResume = viewModel::startOrResumeTimer,
                        onPause = viewModel::pauseTimer,
                        onSkip = viewModel::skipTimerPhase,
                        onReset = viewModel::resetTimer,
                        onSelectProtocol = viewModel::selectProtocol,
                        onSaveCustomProtocol = viewModel::saveCustomProtocol,
                        onOpenPaywall = { showPaywallSheet = true },
                    )

                    StudioTab.BETA_CANVAS -> BetaCanvasScreen(
                        draft = betaDraft,
                        savedMarkups = savedMarkups,
                        activeTier = activeTier,
                        onTitleChange = viewModel::updateBetaTitle,
                        onPhotoSelected = viewModel::setBetaPhotoUri,
                        onSelectRole = viewModel::selectMarkerRole,
                        onAddMarker = viewModel::addBetaMarker,
                        onUndoMarker = viewModel::undoBetaMarker,
                        onClearMarkers = viewModel::clearBetaMarkers,
                        onSaveMarkup = viewModel::saveBetaMarkup,
                        onLoadMarkup = viewModel::loadSavedMarkup,
                        onAnalyzeBeta = viewModel::analyzeCurrentBeta,
                        onOpenPaywall = { showPaywallSheet = true },
                    )
                }
            }
        }

        if (showLogSendSheet) {
            LogSendSheet(
                discipline = discipline,
                scale = settings.preferredScale,
                onDismiss = { showLogSendSheet = false },
                onSaveSend = viewModel::logSend,
            )
        }

        if (showSettingsSheet) {
            StudioSettingsSheet(
                settings = settings,
                activeTier = activeTier,
                cloudSyncState = cloudSyncState,
                onToggleDynamicColor = viewModel::setDynamicColor,
                onToggleAudioCues = viewModel::setAudioCues,
                onToggleKeepScreenOn = viewModel::setKeepScreenOn,
                onBodyWeightChange = viewModel::setBodyWeightKg,
                onToggleProPreview = viewModel::setProPreviewEnabled,
                onExportCsv = viewModel::exportCsv,
                onExportJson = viewModel::exportJsonBackup,
                onImportJson = viewModel::importJsonBackup,
                onExportPdf = viewModel::exportSeasonalPdf,
                onGoogleSignIn = {
                    if (activity != null) viewModel.signInWithGoogle(activity)
                },
                onSyncNow = viewModel::syncCloudNow,
                onSignOut = viewModel::signOutCloud,
                onOpenPaywall = {
                    showSettingsSheet = false
                    showPaywallSheet = true
                },
                onDismiss = { showSettingsSheet = false },
            )
        }

        if (showPaywallSheet) {
            ProUpgradeSheet(
                activeTier = activeTier,
                offers = billingOffers,
                billingReady = billingReady,
                purchaseState = purchaseState,
                onSelectPurchase = { product ->
                    if (activity != null) {
                        viewModel.launchBillingPurchase(activity, product)
                    }
                },
                onRestorePurchases = viewModel::restorePurchases,
                onDismiss = {
                    viewModel.clearPurchaseMessage()
                    showPaywallSheet = false
                },
            )
        }
    }
}

@Composable
private fun EditorialHeader(
    activeTier: AppTier,
    onOpenPaywall: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    Surface(color = MaterialTheme.colorScheme.surface) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp),
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = if (activeTier == AppTier.PRO) {
                            MaterialTheme.colorScheme.secondaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant
                        },
                    ) {
                        Text(
                            text = if (activeTier == AppTier.PRO) {
                                stringResource(R.string.tier_badge_pro)
                            } else {
                                stringResource(R.string.tier_badge_free)
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                                .testTag("badge_tier"),
                        )
                    }
                    Spacer(Modifier.width(4.dp))
                    TextButton(
                        onClick = onOpenPaywall,
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("btn_header_pro"),
                    ) {
                        Text(stringResource(R.string.action_upgrade_pro))
                    }
                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier.testTag("btn_open_settings"),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Settings,
                            contentDescription = stringResource(R.string.action_studio_settings),
                        )
                    }
                }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
        }
    }
}

@Composable
private fun StudioBottomNav(
    currentTab: StudioTab,
    onSelectTab: (StudioTab) -> Unit,
) {
    NavigationBar(
        modifier = Modifier.navigationBarsPadding(),
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
    ) {
        NavigationBarItem(
            selected = currentTab == StudioTab.PYRAMID,
            onClick = { onSelectTab(StudioTab.PYRAMID) },
            icon = { Icon(Icons.Outlined.BarChart, contentDescription = null) },
            label = { Text(stringResource(R.string.nav_pyramid)) },
            modifier = Modifier.testTag("nav_pyramid"),
        )
        NavigationBarItem(
            selected = currentTab == StudioTab.HANGBOARD,
            onClick = { onSelectTab(StudioTab.HANGBOARD) },
            icon = { Icon(Icons.Outlined.Timer, contentDescription = null) },
            label = { Text(stringResource(R.string.nav_timer)) },
            modifier = Modifier.testTag("nav_timer"),
        )
        NavigationBarItem(
            selected = currentTab == StudioTab.BETA_CANVAS,
            onClick = { onSelectTab(StudioTab.BETA_CANVAS) },
            icon = { Icon(Icons.Outlined.Gesture, contentDescription = null) },
            label = { Text(stringResource(R.string.nav_beta)) },
            modifier = Modifier.testTag("nav_beta"),
        )
    }
}
