package com.northfield.cruxledger.domain.model

import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlinx.serialization.Serializable

@Serializable
data class ClimbTick(
    val id: Long = 0L,
    val routeName: String,
    val cragOrGym: String,
    val discipline: ClimbDiscipline,
    val canonicalRank: Int,
    val sendStyle: SendStyle,
    val attempts: Int,
    val notes: String = "",
    val loggedAtEpochMs: Long,
)

data class PyramidRungSummary(
    val canonicalRank: Int,
    val displayLabel: String,
    val sendCount: Int,
    val targetCount: Int,
    val completionFraction: Float,
)

data class SeasonComparison(
    val currentWindowCount: Int,
    val previousWindowCount: Int,
    val currentApexRank: Int?,
    val previousApexRank: Int?,
    val deltaCount: Int,
)

data class PyramidReport(
    val rungs: List<PyramidRungSummary>,
    val totalSends: Int,
    val apexRank: Int?,
    val densityScore: Int,
    val baseToApexRatio: Double,
    val isBalancedFoundation: Boolean,
)

object PyramidCalculator {
    private const val WINDOW_90_DAYS_MS = 90L * 24L * 60L * 60L * 1000L

    /**
     * Computes a bottom-to-top pyramid breakdown (rendered apex-first) and weighted density score (0..100).
     */
    fun buildReport(
        ticks: List<ClimbTick>,
        discipline: ClimbDiscipline,
        scale: GradeScale,
    ): PyramidReport {
        val filtered = ticks.filter { it.discipline == discipline }
        if (filtered.isEmpty()) {
            return PyramidReport(
                rungs = emptyList(),
                totalSends = 0,
                apexRank = null,
                densityScore = 0,
                baseToApexRatio = 0.0,
                isBalancedFoundation = false,
            )
        }

        val countsByRank = filtered.groupingBy { it.canonicalRank }.eachCount()
        val apex = countsByRank.keys.maxOrNull() ?: 0
        val minRank = countsByRank.keys.minOrNull() ?: 0
        val floorRank = min(minRank, max(0, apex - 4))
        val tierCount = (apex - floorRank) + 1

        val rungs = (apex downTo floorRank).mapIndexed { indexFromApex, rank ->
            val count = countsByRank[rank] ?: 0
            // Classic 1-2-4-8 geometric pyramid targets capped reasonably
            val target = when {
                indexFromApex == 0 -> 1
                indexFromApex == 1 -> 2
                indexFromApex == 2 -> 4
                indexFromApex == 3 -> 6
                else -> 8
            }
            val fraction = min(1f, count.toFloat() / target.toFloat())
            PyramidRungSummary(
                canonicalRank = rank,
                displayLabel = GradeSystemTables.formatGrade(rank, scale),
                sendCount = count,
                targetCount = target,
                completionFraction = fraction,
            )
        }

        val apexCount = countsByRank[apex] ?: 1
        val baseSends = rungs.drop(1).sumOf { it.sendCount }
        val baseToApexRatio = if (apexCount > 0) baseSends.toDouble() / apexCount.toDouble() else 0.0

        val weightedFulfillment = if (rungs.isEmpty()) {
            0.0
        } else {
            rungs.mapIndexed { idx, rung ->
                val weight = 1.0 + (idx * 0.25)
                rung.completionFraction * weight
            }.sum() / rungs.indices.sumOf { 1.0 + (it * 0.25) }
        }

        val spanBonus = min(1.0, tierCount / 5.0)
        val rawScore = (weightedFulfillment * 82.0 + spanBonus * 18.0).roundToInt()
        val densityScore = rawScore.coerceIn(0, 100)
        val balanced = baseToApexRatio >= 2.0 && tierCount >= 3

        return PyramidReport(
            rungs = rungs,
            totalSends = filtered.size,
            apexRank = apex,
            densityScore = densityScore,
            baseToApexRatio = (baseToApexRatio * 10.0).roundToInt() / 10.0,
            isBalancedFoundation = balanced,
        )
    }

    fun compareSeasons(
        ticks: List<ClimbTick>,
        discipline: ClimbDiscipline,
        nowEpochMs: Long,
    ): SeasonComparison {
        val currentStart = nowEpochMs - WINDOW_90_DAYS_MS
        val prevStart = currentStart - WINDOW_90_DAYS_MS
        val scoped = ticks.filter { it.discipline == discipline }
        val current = scoped.filter { it.loggedAtEpochMs in currentStart..nowEpochMs }
        val previous = scoped.filter { it.loggedAtEpochMs in prevStart until currentStart }
        return SeasonComparison(
            currentWindowCount = current.size,
            previousWindowCount = previous.size,
            currentApexRank = current.maxOfOrNull { it.canonicalRank },
            previousApexRank = previous.maxOfOrNull { it.canonicalRank },
            deltaCount = current.size - previous.size,
        )
    }
}
