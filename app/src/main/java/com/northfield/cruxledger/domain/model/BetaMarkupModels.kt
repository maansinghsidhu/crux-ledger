package com.northfield.cruxledger.domain.model

import kotlinx.serialization.Serializable

@Serializable
enum class HoldRole {
    HAND,
    FOOT,
    CRUX,
    FINISH,
}

@Serializable
enum class HoldGripType {
    CRIMP,
    SLOPER,
    PINCH,
    JUG,
    POCKET,
}

@Serializable
data class BetaMarker(
    val id: String,
    val normalizedX: Float,
    val normalizedY: Float,
    val sequenceOrder: Int,
    val role: HoldRole,
    val gripType: HoldGripType = HoldGripType.CRIMP,
    val note: String = "",
)

@Serializable
data class BetaMarkupSheet(
    val id: Long = 0L,
    val title: String,
    val photoUri: String = "",
    val markers: List<BetaMarker> = emptyList(),
    val aiAnalysisSummary: String = "",
    val updatedAtEpochMs: Long = 0L,
)

@Serializable
data class HoldBreakdown(
    val crimpPct: Int,
    val sloperPct: Int,
    val pinchPct: Int,
    val jugPct: Int,
)

@Serializable
data class BetaAnalysisResult(
    val holdBreakdown: HoldBreakdown,
    val suggestedVGrade: String,
    val suggestedFontGrade: String,
    val sequenceNotes: List<String>,
    val hangboardFocus: String,
    val isOfflinePreview: Boolean = false,
)
