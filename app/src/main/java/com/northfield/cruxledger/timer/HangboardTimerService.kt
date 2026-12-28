package com.northfield.cruxledger.timer

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.northfield.cruxledger.MainActivity
import com.northfield.cruxledger.R
import com.northfield.cruxledger.domain.model.HangPhase
import com.northfield.cruxledger.domain.model.HangProtocol
import com.northfield.cruxledger.domain.model.HangTimerState
import com.northfield.cruxledger.domain.model.HangboardPresets
import com.northfield.cruxledger.domain.model.HangboardStateMachine
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

object TimerEngineRegistry {
    private val mutableState = MutableStateFlow(
        HangTimerState(protocol = HangboardPresets.defaultProtocols.first()),
    )
    val state: StateFlow<HangTimerState> = mutableState.asStateFlow()

    @Volatile
    var audioEnabled: Boolean = true

    fun selectProtocol(protocol: HangProtocol) {
        mutableState.value = HangboardStateMachine.reset(protocol)
    }

    fun updateState(transform: (HangTimerState) -> HangTimerState) {
        mutableState.value = transform(mutableState.value)
    }
}

class HangboardTimerService : Service() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var tickerJob: Job? = null
    private var wakeLock: PowerManager.WakeLock? = null
    private val tonePlayer = ToneCuePlayer()

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        ensureChannel(this)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START_OR_RESUME -> {
                val next = HangboardStateMachine.startOrResume(TimerEngineRegistry.state.value)
                TimerEngineRegistry.updateState { next }
                promoteToForeground(next)
                startTicker()
            }
            ACTION_PAUSE -> {
                val next = HangboardStateMachine.pause(TimerEngineRegistry.state.value)
                TimerEngineRegistry.updateState { next }
                tickerJob?.cancel()
                releaseWakeLock()
                updateNotification(next)
            }
            ACTION_SKIP -> {
                val prevPhase = TimerEngineRegistry.state.value.phase
                val next = HangboardStateMachine.skipPhase(TimerEngineRegistry.state.value)
                TimerEngineRegistry.updateState { next }
                playPhaseTransitionCue(prevPhase, next)
                if (next.phase == HangPhase.COMPLETED) {
                    stopSelfDetachingNotification(next)
                } else {
                    updateNotification(next)
                }
            }
            ACTION_SYNC_NOTIFICATION -> {
                val current = TimerEngineRegistry.state.value
                if (current.phase == HangPhase.COMPLETED) {
                    stopSelfDetachingNotification(current)
                } else {
                    updateNotification(current)
                }
            }
            ACTION_STOP -> {
                TimerEngineRegistry.updateState {
                    HangboardStateMachine.reset(it.protocol)
                }
                stopSelfSafely()
            }
        }
        return START_NOT_STICKY
    }

    private fun startTicker() {
        tickerJob?.cancel()
        acquireWakeLock()
        tickerJob = serviceScope.launch {
            var keepRunning = true
            while (keepRunning) {
                delay(1000L)
                val current = TimerEngineRegistry.state.value
                if (!current.isRunning) {
                    keepRunning = false
                } else {
                    val next = HangboardStateMachine.tickSecond(current)
                    TimerEngineRegistry.updateState { next }
                    playTickAudio(current, next)
                    updateNotification(next)
                    if (next.phase == HangPhase.COMPLETED) {
                        stopSelfDetachingNotification(next)
                        keepRunning = false
                    }
                }
            }
        }
    }

    private fun playTickAudio(prev: HangTimerState, next: HangTimerState) {
        if (!TimerEngineRegistry.audioEnabled) return
        if (prev.phase != next.phase) {
            playPhaseTransitionCue(prev.phase, next)
        } else if (next.secondsRemaining in 1..3 &&
            (next.phase == HangPhase.PREP || next.phase == HangPhase.REST)
        ) {
            tonePlayer.playCountdownBeep()
        }
    }

    private fun playPhaseTransitionCue(prevPhase: HangPhase, next: HangTimerState) {
        if (!TimerEngineRegistry.audioEnabled || prevPhase == next.phase) return
        when (next.phase) {
            HangPhase.HANG -> tonePlayer.playHangStart()
            HangPhase.REST, HangPhase.SET_REST -> tonePlayer.playRestChime()
            HangPhase.COMPLETED -> tonePlayer.playSessionComplete()
            else -> Unit
        }
    }

    private fun promoteToForeground(state: HangTimerState) {
        val notification = buildNotification(state)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE,
            )
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
    }

    private fun updateNotification(state: HangTimerState) {
        val manager = getSystemService(NotificationManager::class.java)
        manager?.notify(NOTIFICATION_ID, buildNotification(state))
    }

    private fun buildNotification(state: HangTimerState): Notification {
        val openIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java).apply {
                action = MainActivity.ACTION_START_TIMER
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
            },
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )

        val phaseText = when (state.phase) {
            HangPhase.IDLE -> getString(R.string.timer_phase_idle)
            HangPhase.PREP -> getString(R.string.timer_phase_prep)
            HangPhase.HANG -> getString(R.string.timer_phase_hang)
            HangPhase.REST -> getString(R.string.timer_phase_rest)
            HangPhase.SET_REST -> getString(R.string.timer_phase_set_rest)
            HangPhase.COMPLETED -> getString(R.string.timer_phase_completed)
        }

        val toggleAction = if (state.isRunning) {
            NotificationCompat.Action(
                android.R.drawable.ic_media_pause,
                getString(R.string.timer_btn_pause),
                servicePendingIntent(ACTION_PAUSE, 1, foreground = false),
            )
        } else {
            NotificationCompat.Action(
                android.R.drawable.ic_media_play,
                getString(R.string.timer_btn_resume),
                servicePendingIntent(ACTION_START_OR_RESUME, 2, foreground = true),
            )
        }

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle("${state.protocol.name} · $phaseText (${state.secondsRemaining}s)")
            .setContentText(
                getString(
                    R.string.timer_rep_counter,
                    state.currentRep,
                    state.protocol.repsPerSet,
                    state.currentSet,
                    state.protocol.sets,
                ),
            )
            .setContentIntent(openIntent)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setOngoing(state.isRunning)
            .setOnlyAlertOnce(true)
            .addAction(toggleAction)
            .addAction(
                android.R.drawable.ic_media_next,
                getString(R.string.timer_btn_skip),
                servicePendingIntent(ACTION_SKIP, 3),
            )
            .addAction(
                android.R.drawable.ic_menu_close_clear_cancel,
                getString(R.string.timer_notif_stop),
                servicePendingIntent(ACTION_STOP, 4),
            )
            .build()
    }

    private fun servicePendingIntent(
        action: String,
        reqCode: Int,
        foreground: Boolean = false,
    ): PendingIntent {
        val intent = Intent(this, HangboardTimerService::class.java).apply {
            this.action = action
        }
        return if (foreground) {
            PendingIntent.getForegroundService(
                this,
                reqCode,
                intent,
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
            )
        } else {
            PendingIntent.getService(
                this,
                reqCode,
                intent,
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
            )
        }
    }

    private fun acquireWakeLock() {
        if (wakeLock?.isHeld == true) return
        val pm = getSystemService(PowerManager::class.java)
        wakeLock = pm?.newWakeLock(
            PowerManager.PARTIAL_WAKE_LOCK,
            "CruxLedger::HangboardTimerWakeLock",
        )?.apply {
            acquire(30 * 60 * 1000L)
        }
    }

    private fun releaseWakeLock() {
        runCatching {
            if (wakeLock?.isHeld == true) {
                wakeLock?.release()
            }
        }
    }

    private fun stopSelfDetachingNotification(state: HangTimerState) {
        tickerJob?.cancel()
        releaseWakeLock()
        updateNotification(state)
        stopForeground(STOP_FOREGROUND_DETACH)
        stopSelf()
    }

    private fun stopSelfSafely() {
        tickerJob?.cancel()
        releaseWakeLock()
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    override fun onDestroy() {
        tickerJob?.cancel()
        releaseWakeLock()
        tonePlayer.release()
        serviceScope.cancel()
        super.onDestroy()
    }

    companion object {
        const val CHANNEL_ID = "cruxledger_hangboard_timer"
        const val NOTIFICATION_ID = 5301
        const val ACTION_START_OR_RESUME = "com.northfield.cruxledger.timer.START_OR_RESUME"
        const val ACTION_PAUSE = "com.northfield.cruxledger.timer.PAUSE"
        const val ACTION_SKIP = "com.northfield.cruxledger.timer.SKIP"
        const val ACTION_SYNC_NOTIFICATION = "com.northfield.cruxledger.timer.SYNC_NOTIFICATION"
        const val ACTION_STOP = "com.northfield.cruxledger.timer.STOP"

        fun ensureChannel(context: Context) {
            val manager = context.getSystemService(NotificationManager::class.java) ?: return
            if (manager.getNotificationChannel(CHANNEL_ID) == null) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    context.getString(R.string.timer_notif_channel),
                    NotificationManager.IMPORTANCE_LOW,
                ).apply {
                    description = context.getString(R.string.timer_notif_channel_desc)
                    lockscreenVisibility = Notification.VISIBILITY_PUBLIC
                }
                manager.createNotificationChannel(channel)
            }
        }

        fun sendAction(context: Context, action: String) {
            runCatching {
                val intent = Intent(context, HangboardTimerService::class.java).apply {
                    this.action = action
                }
                if (action == ACTION_START_OR_RESUME) {
                    ContextCompat.startForegroundService(context, intent)
                } else {
                    context.startService(intent)
                }
            }
        }
    }
}
