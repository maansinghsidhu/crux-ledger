package com.northfield.cruxledger

import android.Manifest
import androidx.activity.compose.setContent
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.unit.Density
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.northfield.cruxledger.data.local.SettingsStore
import com.northfield.cruxledger.domain.model.HangboardPresets
import com.northfield.cruxledger.timer.TimerEngineRegistry
import com.northfield.cruxledger.ui.CruxLedgerRoot
import com.northfield.cruxledger.ui.CruxLedgerViewModel
import kotlinx.coroutines.runBlocking
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(qualifiers = "w412dp-h915dp-xxhdpi")
class CruxLedgerUiTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Before
    fun resetState() = runBlocking {
        val app = ApplicationProvider.getApplicationContext<android.app.Application>()
        Shadows.shadowOf(app).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
        SettingsStore(app).setProPreviewOverride(false)
        TimerEngineRegistry.selectProtocol(HangboardPresets.defaultProtocols.first())
    }

    @Test
    fun pyramidEmptyStateAndLogSendFlowWorkEndToEnd() {
        composeRule.onNodeWithTag("pyramid_screen").assertIsDisplayed()
        composeRule.waitUntil(timeoutMillis = 5000L) {
            runCatching {
                composeRule.onNodeWithTag("badge_tier").assertTextContains("FREE")
                true
            }.getOrDefault(false)
        }

        composeRule.onNodeWithTag("pyramid_screen").performScrollToNode(hasTestTag("btn_open_log_send"))
        composeRule.onNodeWithTag("btn_open_log_send").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("log_send_sheet").assertIsDisplayed()

        // Inline validation blocks empty route
        composeRule.onNodeWithTag("btn_save_send").performScrollTo()
        composeRule.onNodeWithTag("btn_save_send").performSemanticsAction(SemanticsActions.OnClick)
        composeRule.onNodeWithTag("log_send_sheet").assertIsDisplayed()

        composeRule.onNodeWithTag("input_route_name").performScrollTo()
        composeRule.onNodeWithTag("input_route_name").performTextInput("Midnight Lightning")
        composeRule.onNodeWithTag("input_crag_name").performScrollTo()
        composeRule.onNodeWithTag("input_crag_name").performTextInput("Camp 4")
        composeRule.onNodeWithTag("btn_save_send").performScrollTo()
        composeRule.onNodeWithTag("btn_save_send").performSemanticsAction(SemanticsActions.OnClick)
        composeRule.waitForIdle()

        composeRule.waitUntil(timeoutMillis = 5000L) {
            runCatching {
                composeRule.onNodeWithTag("log_send_sheet").assertDoesNotExist()
                composeRule.onNodeWithText("Midnight Lightning").assertIsDisplayed()
                true
            }.getOrDefault(false)
        }
        composeRule.onNodeWithTag("pyramid_screen").performScrollToNode(hasTestTag("kpi_total_sends"))
        composeRule.waitUntil(timeoutMillis = 5000L) {
            runCatching {
                composeRule.onNodeWithTag("kpi_total_sends").assertTextContains("1")
                true
            }.getOrDefault(false)
        }
    }

    @Test
    fun hangboardTimerStartSkipAndResetWorkDeterministically() {
        composeRule.onNodeWithTag("nav_timer").performClick()
        composeRule.onNodeWithTag("hangboard_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("timer_phase_label").assertTextContains("READY")

        composeRule.onNodeWithTag("hangboard_screen").performScrollToNode(hasTestTag("btn_timer_start"))
        composeRule.onNodeWithTag("btn_timer_start").performClick()
        composeRule.onNodeWithTag("timer_phase_label").assertTextContains("PREP")

        composeRule.onNodeWithTag("btn_timer_skip").performClick()
        composeRule.onNodeWithTag("timer_phase_label").assertTextContains("HANG")

        composeRule.onNodeWithTag("btn_timer_reset").performClick()
        composeRule.onNodeWithTag("timer_phase_label").assertTextContains("READY")
    }

    @Test
    fun proPreviewUnlocksAiSequenceCoachOnBetaCanvas() {
        composeRule.onNodeWithTag("btn_open_settings").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("studio_settings_sheet").assertIsDisplayed()
        composeRule.onNodeWithTag("switch_pro_preview").performScrollTo()
        composeRule.onNodeWithTag("switch_pro_preview").performSemanticsAction(SemanticsActions.OnClick)
        composeRule.waitUntil(timeoutMillis = 5000L) {
            runCatching {
                composeRule.onNodeWithTag("switch_pro_preview").assertIsOn()
                true
            }.getOrDefault(false)
        }
        composeRule.onNodeWithTag("btn_close_settings").performScrollTo()
        composeRule.onNodeWithTag("btn_close_settings").performSemanticsAction(SemanticsActions.OnClick)
        composeRule.waitForIdle()

        composeRule.waitUntil(timeoutMillis = 10_000L) {
            runCatching {
                composeRule.onNodeWithTag("badge_tier").assertTextContains("PRO")
                true
            }.getOrDefault(false)
        }
        composeRule.onNodeWithTag("nav_beta").performClick()
        composeRule.onNodeWithTag("beta_canvas_screen").assertIsDisplayed()

        composeRule.onNodeWithTag("beta_canvas_screen").performScrollToNode(hasTestTag("btn_analyze_beta"))
        composeRule.onNodeWithTag("btn_analyze_beta").performClick()
        composeRule.waitUntil(timeoutMillis = 5000L) {
            runCatching {
                composeRule.onNodeWithTag("ai_analysis_result").assertIsDisplayed()
                true
            }.getOrDefault(false)
        }
    }

    @Test
    fun supports150PercentFontScaleWithoutCrash() {
        composeRule.activityRule.scenario.onActivity { activity ->
            val vm = CruxLedgerViewModel(activity.application)
            composeRule.runOnUiThread {
                activity.setContent {
                    CompositionLocalProvider(
                        LocalDensity provides Density(
                            density = LocalDensity.current.density,
                            fontScale = 1.5f,
                        ),
                    ) {
                        CruxLedgerRoot(viewModel = vm)
                    }
                }
            }
        }
        composeRule.onNodeWithTag("pyramid_screen").assertIsDisplayed()
    }
}
