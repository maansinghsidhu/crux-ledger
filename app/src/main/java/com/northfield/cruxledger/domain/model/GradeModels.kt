package com.northfield.cruxledger.domain.model

import kotlinx.serialization.Serializable

@Serializable
enum class GradeScale {
    V_SCALE,
    FONT,
    YDS,
}

@Serializable
enum class ClimbDiscipline {
    BOULDER,
    SPORT,
}

@Serializable
enum class SendStyle {
    ONSIGHT,
    FLASH,
    REDPOINT,
    REPEAT,
}

@Serializable
data class GradeSpec(
    val canonicalRank: Int,
    val vLabel: String,
    val fontLabel: String,
    val ydsLabel: String,
)

object GradeSystemTables {
    val unifiedGrades: List<GradeSpec> = listOf(
        GradeSpec(0, "V0", "4", "5.10a"),
        GradeSpec(1, "V1", "5", "5.10c"),
        GradeSpec(2, "V2", "5+", "5.11a"),
        GradeSpec(3, "V3", "6A", "5.11c"),
        GradeSpec(4, "V4", "6B", "5.12a"),
        GradeSpec(5, "V5", "6C", "5.12c"),
        GradeSpec(6, "V6", "7A", "5.13a"),
        GradeSpec(7, "V7", "7A+", "5.13b"),
        GradeSpec(8, "V8", "7B+", "5.13c"),
        GradeSpec(9, "V9", "7C", "5.13d"),
        GradeSpec(10, "V10", "7C+", "5.14a"),
        GradeSpec(11, "V11", "8A", "5.14b"),
        GradeSpec(12, "V12", "8A+", "5.14c"),
        GradeSpec(13, "V13", "8B", "5.14d"),
        GradeSpec(14, "V14", "8B+", "5.15a"),
        GradeSpec(15, "V15", "8C", "5.15b"),
        GradeSpec(16, "V16", "8C+", "5.15c"),
        GradeSpec(17, "V17", "9A", "5.15d"),
    )

    val sportGrades: List<GradeSpec> = listOf(
        GradeSpec(-4, "VB", "3", "5.6"),
        GradeSpec(-3, "VB", "3+", "5.7"),
        GradeSpec(-2, "VB+", "4-", "5.8"),
        GradeSpec(-1, "V0-", "4", "5.9"),
    ) + unifiedGrades

    fun gradesFor(discipline: ClimbDiscipline): List<GradeSpec> =
        when (discipline) {
            ClimbDiscipline.BOULDER -> unifiedGrades
            ClimbDiscipline.SPORT -> sportGrades
        }

    fun formatGrade(rank: Int, scale: GradeScale): String {
        val spec = sportGrades.firstOrNull { it.canonicalRank == rank }
            ?: unifiedGrades.last()
        return when (scale) {
            GradeScale.V_SCALE -> spec.vLabel
            GradeScale.FONT -> spec.fontLabel
            GradeScale.YDS -> spec.ydsLabel
        }
    }

    fun convertEquivalents(rank: Int, activeScale: GradeScale): String {
        val spec = sportGrades.firstOrNull { it.canonicalRank == rank } ?: return ""
        return when (activeScale) {
            GradeScale.V_SCALE -> "${spec.fontLabel} / ${spec.ydsLabel}"
            GradeScale.FONT -> "${spec.vLabel} / ${spec.ydsLabel}"
            GradeScale.YDS -> "${spec.vLabel} / ${spec.fontLabel}"
        }
    }

    fun parseLabelToRank(label: String): Int? {
        val normalized = label.trim().uppercase()
        return sportGrades.firstOrNull { spec ->
            spec.vLabel.uppercase() == normalized ||
                spec.fontLabel.uppercase() == normalized ||
                spec.ydsLabel.uppercase() == normalized
        }?.canonicalRank
    }
}
