package com.northfield.cruxledger

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.northfield.cruxledger.ui.CruxLedgerRoot
import com.northfield.cruxledger.ui.CruxLedgerViewModel
import com.northfield.cruxledger.ui.StudioTab

class MainActivity : ComponentActivity() {

    private val viewModel: CruxLedgerViewModel by viewModels()
    private var launchTab by mutableStateOf(StudioTab.PYRAMID)
    private var openLogSheetOnLaunch by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        if (savedInstanceState == null) {
            handleShortcutIntent(intent)
        }

        setContent {
            CruxLedgerRoot(
                viewModel = viewModel,
                requestedTab = launchTab,
                requestedOpenLogSheet = openLogSheetOnLaunch,
                onShortcutConsumed = { openLogSheetOnLaunch = false },
            )
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleShortcutIntent(intent)
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshEntitlementsOnResume()
    }

    private fun handleShortcutIntent(intent: Intent?) {
        when (intent?.action) {
            ACTION_START_TIMER -> {
                launchTab = StudioTab.HANGBOARD
            }
            ACTION_LOG_SEND -> {
                launchTab = StudioTab.PYRAMID
                openLogSheetOnLaunch = true
            }
        }
    }

    companion object {
        const val ACTION_START_TIMER = "com.northfield.cruxledger.ACTION_START_TIMER"
        const val ACTION_LOG_SEND = "com.northfield.cruxledger.ACTION_LOG_SEND"
    }
}
