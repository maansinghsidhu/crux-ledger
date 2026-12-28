package com.northfield.cruxledger.domain.model

import kotlin.math.roundToInt
import kotlinx.serialization.Serializable

@Serializable
enum class HangPhase {
    IDLE,
    PREP,
    HANG,
    REST,
    SET_REST,
    COMPLETED,
}

@Serializable
data class HangProtocol(
    val id: Long = 0L,
    val name: String,
    val hangSeconds: Int,
    val restSeconds: Int,
    val repsPerSet: Int,
    val sets: Int,
    val setRestSeconds: Int,
    val prepSeconds: Int = 5,
    val edgeDepthMm: Int = 20,
    val addedWeightKg: Float = 0f,
    val isPreset: Boolean = false,
)

data class HangTimerState(
    val protocol: HangProtocol,
    val phase: HangPhase = HangPhase.IDLE,
    val secondsRemaining: Int = protocol.prepSeconds,
    val currentRep: Int = 1,
    val currentSet: Int = 1,
    val isRunning: Boolean = false,
)

data class EdgeProgressionRow(
    val edgeDepthMm: Int,
    val targetTotalLoadKg: Float,
    val addedLoadKg: Float,
    val percentBodyWeight: Int,
)

object HangboardPresets {
    val defaultProtocols: List<HangProtocol> = listOf(
        HangProtocol(
            id = 1L,
            name = "7-3s Repeaters",
            hangSeconds = 7,
            restSeconds = 3,
            repsPerSet = 6,
            sets = 4,
            setRestSeconds = 120,
            prepSeconds = 5,
            edgeDepthMm = 20,
            addedWeightKg = 0f,
            isPreset = true,
        ),
        HangProtocol(
            id = 2L,
            name = "10-5s Power Repeaters",
            hangSeconds = 10,
            restSeconds = 5,
            repsPerSet = 5,
            sets = 4,
            setRestSeconds = 150,
            prepSeconds = 5,
            edgeDepthMm = 18,
            addedWeightKg = 5f,
            isPreset = true,
        ),
        HangProtocol(
            id = 3L,
            name = "Max Hang (10s / 3m)",
            hangSeconds = 10,
            restSeconds = 0,
            repsPerSet = 1,
            sets = 5,
            setRestSeconds = 180,
            prepSeconds = 5,
            edgeDepthMm = 20,
            addedWeightKg = 15f,
            isPreset = true,
        ),
    )

    fun buildEdgeProgressionMatrix(bodyWeightKg: Float, currentAddedKg: Float): List<EdgeProgressionRow> {
        val safeBw = bodyWeightKg.coerceIn(35f, 160f)
        val baseTotal = safeBw + currentAddedKg
        return listOf(20, 15, 10).map { edgeMm ->
            val factor = when (edgeMm) {
                20 -> 1.00f
                15 -> 0.90f
                else -> 0.78f
            }
            val targetTotal = ((baseTotal * factor) * 2f).roundToInt() / 2f
            val added = targetTotal - safeBw
            val pctBw = ((targetTotal / safeBw) * 100f).roundToInt()
            EdgeProgressionRow(
                edgeDepthMm = edgeMm,
                targetTotalLoadKg = targetTotal,
                addedLoadKg = added,
                percentBodyWeight = pctBw,
            )
        }
    }
}

object HangboardStateMachine {
    fun startOrResume(state: HangTimerState): HangTimerState {
        if (state.phase == HangPhase.IDLE || state.phase == HangPhase.COMPLETED) {
            val startPhase = if (state.protocol.prepSeconds > 0) HangPhase.PREP else HangPhase.HANG
            val startSeconds = if (startPhase == HangPhase.PREP) {
                state.protocol.prepSeconds
            } else {
                state.protocol.hangSeconds
            }
            return state.copy(
                phase = startPhase,
                secondsRemaining = startSeconds.coerceAtLeast(1),
                currentRep = 1,
                currentSet = 1,
                isRunning = true,
            )
        }
        return state.copy(isRunning = true)
    }

    fun pause(state: HangTimerState): HangTimerState = state.copy(isRunning = false)

    fun reset(protocol: HangProtocol): HangTimerState = HangTimerState(
        protocol = protocol,
        phase = HangPhase.IDLE,
        secondsRemaining = protocol.prepSeconds,
        currentRep = 1,
        currentSet = 1,
        isRunning = false,
    )

    fun tickSecond(state: HangTimerState): HangTimerState {
        if (!state.isRunning || state.phase == HangPhase.IDLE || state.phase == HangPhase.COMPLETED) {
            return state
        }
        if (state.secondsRemaining > 1) {
            return state.copy(secondsRemaining = state.secondsRemaining - 1)
        }
        return advancePhase(state)
    }

    fun skipPhase(state: HangTimerState): HangTimerState {
        if (state.phase == HangPhase.IDLE || state.phase == HangPhase.COMPLETED) {
            return state
        }
        return advancePhase(state)
    }

    private fun advancePhase(state: HangTimerState): HangTimerState {
        val p = state.protocol
        return when (state.phase) {
            HangPhase.PREP -> state.copy(
                phase = HangPhase.HANG,
                secondsRemaining = p.hangSeconds.coerceAtLeast(1),
            )
            HangPhase.HANG -> {
                val hasMoreRepsInSet = state.currentRep < p.repsPerSet
                if (hasMoreRepsInSet) {
                    if (p.restSeconds > 0) {
                        state.copy(
                            phase = HangPhase.REST,
                            secondsRemaining = p.restSeconds,
                        )
                    } else {
                        state.copy(
                            phase = HangPhase.HANG,
                            currentRep = state.currentRep + 1,
                            secondsRemaining = p.hangSeconds.coerceAtLeast(1),
                        )
                    }
                } else if (state.currentSet < p.sets) {
                    if (p.setRestSeconds > 0) {
                        state.copy(
                            phase = HangPhase.SET_REST,
                            secondsRemaining = p.setRestSeconds,
                        )
                    } else {
                        state.copy(
                            phase = HangPhase.HANG,
                            currentRep = 1,
                            currentSet = state.currentSet + 1,
                            secondsRemaining = p.hangSeconds.coerceAtLeast(1),
                        )
                    }
                } else {
                    state.copy(
                        phase = HangPhase.COMPLETED,
                        secondsRemaining = 0,
                        isRunning = false,
                    )
                }
            }
            HangPhase.REST -> state.copy(
                phase = HangPhase.HANG,
                currentRep = state.currentRep + 1,
                secondsRemaining = p.hangSeconds.coerceAtLeast(1),
            )
            HangPhase.SET_REST -> state.copy(
                phase = HangPhase.HANG,
                currentRep = 1,
                currentSet = state.currentSet + 1,
                secondsRemaining = p.hangSeconds.coerceAtLeast(1),
            )
            HangPhase.IDLE, HangPhase.COMPLETED -> state
        }
    }
}
