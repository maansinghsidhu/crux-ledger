package com.northfield.cruxledger

import com.northfield.cruxledger.data.local.CruxBackupPayload
import com.northfield.cruxledger.data.local.ExportCodec
import com.northfield.cruxledger.data.remote.AiSequenceCoach
import com.northfield.cruxledger.domain.model.BetaMarker
import com.northfield.cruxledger.domain.model.ClimbDiscipline
import com.northfield.cruxledger.domain.model.ClimbTick
import com.northfield.cruxledger.domain.model.GradeScale
import com.northfield.cruxledger.domain.model.GradeSystemTables
import com.northfield.cruxledger.domain.model.HangPhase
import com.northfield.cruxledger.domain.model.HangProtocol
import com.northfield.cruxledger.domain.model.HangTimerState
import com.northfield.cruxledger.domain.model.HangboardPresets
import com.northfield.cruxledger.domain.model.HangboardStateMachine
import com.northfield.cruxledger.domain.model.HoldGripType
import com.northfield.cruxledger.domain.model.HoldRole
import com.northfield.cruxledger.domain.model.PyramidCalculator
import com.northfield.cruxledger.domain.model.SendStyle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment

class DomainEngineTest {

    @Test
    fun gradeTablesConvertAcrossVFontAndYds() {
        assertEquals("7A", GradeSystemTables.formatGrade(6, GradeScale.FONT))
        assertEquals("V6", GradeSystemTables.formatGrade(6, GradeScale.V_SCALE))
        assertEquals("5.13a", GradeSystemTables.formatGrade(6, GradeScale.YDS))
        assertEquals(6, GradeSystemTables.parseLabelToRank("7a"))
        assertEquals(17, GradeSystemTables.parseLabelToRank("9A"))
        assertEquals("7A / 5.13a", GradeSystemTables.convertEquivalents(6, GradeScale.V_SCALE))
    }

    @Test
    fun pyramidCalculatorDistinguishesBalancedVsTopHeavy() {
        val now = 1_700_000_000_000L
        val balancedTicks = listOf(
            ClimbTick(1, "Apex", "Crag", ClimbDiscipline.BOULDER, 6, SendStyle.REDPOINT, 5, "", now),
            ClimbTick(2, "Sub1", "Crag", ClimbDiscipline.BOULDER, 5, SendStyle.REDPOINT, 3, "", now),
            ClimbTick(3, "Sub2", "Crag", ClimbDiscipline.BOULDER, 5, SendStyle.FLASH, 1, "", now),
            ClimbTick(4, "Base1", "Crag", ClimbDiscipline.BOULDER, 4, SendStyle.FLASH, 1, "", now),
            ClimbTick(5, "Base2", "Crag", ClimbDiscipline.BOULDER, 4, SendStyle.ONSIGHT, 1, "", now),
            ClimbTick(6, "Base3", "Crag", ClimbDiscipline.BOULDER, 3, SendStyle.ONSIGHT, 1, "", now),
        )
        val report = PyramidCalculator.buildReport(balancedTicks, ClimbDiscipline.BOULDER, GradeScale.V_SCALE)
        assertEquals(6, report.totalSends)
        assertEquals(6, report.apexRank)
        assertTrue(report.isBalancedFoundation)
        assertTrue(report.densityScore >= 50)

        val topHeavy = listOf(
            ClimbTick(1, "OnlyApex", "Crag", ClimbDiscipline.BOULDER, 7, SendStyle.REDPOINT, 9, "", now),
        )
        val topReport = PyramidCalculator.buildReport(topHeavy, ClimbDiscipline.BOULDER, GradeScale.V_SCALE)
        assertFalse(topReport.isBalancedFoundation)
    }

    @Test
    fun hangboardStateMachineTransitionsDeterministically() {
        val protocol = HangProtocol(
            id = 99L,
            name = "Test 2-1",
            hangSeconds = 2,
            restSeconds = 1,
            repsPerSet = 2,
            sets = 2,
            setRestSeconds = 5,
            prepSeconds = 1,
        )
        var state = HangTimerState(protocol = protocol)
        state = HangboardStateMachine.startOrResume(state)
        assertEquals(HangPhase.PREP, state.phase)
        assertTrue(state.isRunning)

        // PREP (1s) -> HANG rep 1 set 1
        state = HangboardStateMachine.tickSecond(state)
        assertEquals(HangPhase.HANG, state.phase)
        assertEquals(2, state.secondsRemaining)

        // HANG 2s -> REST
        state = HangboardStateMachine.tickSecond(state)
        state = HangboardStateMachine.tickSecond(state)
        assertEquals(HangPhase.REST, state.phase)

        // REST 1s -> HANG rep 2 set 1
        state = HangboardStateMachine.tickSecond(state)
        assertEquals(HangPhase.HANG, state.phase)
        assertEquals(2, state.currentRep)

        // Skip rep 2 -> SET_REST
        state = HangboardStateMachine.skipPhase(state)
        assertEquals(HangPhase.SET_REST, state.phase)

        // Skip SET_REST -> HANG rep 1 set 2
        state = HangboardStateMachine.skipPhase(state)
        assertEquals(HangPhase.HANG, state.phase)
        assertEquals(2, state.currentSet)
        assertEquals(1, state.currentRep)

        // Skip rep 1 -> REST -> skip -> HANG rep 2 -> skip -> COMPLETED
        state = HangboardStateMachine.skipPhase(state)
        state = HangboardStateMachine.skipPhase(state)
        state = HangboardStateMachine.skipPhase(state)
        assertEquals(HangPhase.COMPLETED, state.phase)
        assertFalse(state.isRunning)
    }

    @Test
    fun edgeProgressionMatrixScalesLoadsByEdgeDepth() {
        val rows = HangboardPresets.buildEdgeProgressionMatrix(bodyWeightKg = 70f, currentAddedKg = 10f)
        assertEquals(3, rows.size)
        assertEquals(20, rows[0].edgeDepthMm)
        assertEquals(80f, rows[0].targetTotalLoadKg, 0.01f)
        assertTrue(rows[1].targetTotalLoadKg < rows[0].targetTotalLoadKg)
        assertTrue(rows[2].targetTotalLoadKg < rows[1].targetTotalLoadKg)
    }

    @Test
    fun csvExportEscapesFormulaInjectionPrefixes() {
        val ticks = listOf(
            ClimbTick(
                id = 1L,
                routeName = "=CMD('calc')",
                cragOrGym = "+Malicious",
                discipline = ClimbDiscipline.BOULDER,
                canonicalRank = 4,
                sendStyle = SendStyle.FLASH,
                attempts = 1,
                notes = "@inject",
                loggedAtEpochMs = 1_700_000_000_000L,
            ),
        )
        val csv = ExportCodec.exportTicksCsv(ticks, GradeScale.V_SCALE)
        assertTrue(csv.contains("\"'=CMD('calc')\""))
        assertTrue(csv.contains("\"'+Malicious\""))
        assertTrue(csv.contains("\"'@inject\""))
    }

    @Test
    fun jsonBackupDecodeEnforcesSizeAndRecordBounds() {
        val oversized = ByteArray(ExportCodec.MAX_IMPORT_BYTES + 1)
        assertTrue(ExportCodec.decodeBackupJson(oversized).isFailure)

        val tooManyTicks = (1..(ExportCodec.MAX_IMPORT_RECORDS + 1)).map { idx ->
            ClimbTick(
                id = idx.toLong(),
                routeName = "R$idx",
                cragOrGym = "Gym",
                discipline = ClimbDiscipline.BOULDER,
                canonicalRank = 3,
                sendStyle = SendStyle.REDPOINT,
                attempts = 1,
                loggedAtEpochMs = 1000L,
            )
        }
        val jsonText = kotlinx.serialization.json.Json.encodeToString(
            CruxBackupPayload(
                exportedAtEpochMs = 1000L,
                ticks = tooManyTicks,
                protocols = emptyList(),
                markups = emptyList(),
            ),
        )
        assertTrue(ExportCodec.decodeBackupJson(jsonText.toByteArray()).isFailure)
    }
}

@RunWith(RobolectricTestRunner::class)
class AiFallbackRobolectricTest {

    @Test
    fun aiCoachReturnsDeterministicOfflineAnalysisWhenUnprovisioned() {
        val context = RuntimeEnvironment.getApplication()
        val coach = AiSequenceCoach(context)
        val markers = listOf(
            BetaMarker("1", 0.3f, 0.7f, 1, HoldRole.HAND, HoldGripType.CRIMP),
            BetaMarker("2", 0.5f, 0.4f, 2, HoldRole.CRUX, HoldGripType.CRIMP),
            BetaMarker("3", 0.7f, 0.2f, 3, HoldRole.FINISH, HoldGripType.JUG),
        )
        val result = coach.deterministicFallback("Midnight Lightning", markers, apexRank = 6)
        assertTrue(result.isOfflinePreview)
        assertTrue(result.sequenceNotes.isNotEmpty())
        assertTrue(result.hangboardFocus.isNotBlank())
    }
}
