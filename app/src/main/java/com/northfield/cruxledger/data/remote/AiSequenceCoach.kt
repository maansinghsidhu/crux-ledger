package com.northfield.cruxledger.data.remote

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.content
import com.northfield.cruxledger.domain.model.BetaAnalysisResult
import com.northfield.cruxledger.domain.model.BetaMarker
import com.northfield.cruxledger.domain.model.GradeScale
import com.northfield.cruxledger.domain.model.GradeSystemTables
import com.northfield.cruxledger.domain.model.HoldBreakdown
import com.northfield.cruxledger.domain.model.HoldGripType
import com.northfield.cruxledger.domain.model.HoldRole
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.serialization.json.Json

class AiSequenceCoach(private val context: Context) {
    private val json = Json { ignoreUnknownKeys = true }

    suspend fun analyzeRouteBeta(
        problemTitle: String,
        photoUriString: String,
        markers: List<BetaMarker>,
        apexRank: Int?,
    ): BetaAnalysisResult = withContext(Dispatchers.IO) {
        val hasFirebase = runCatching { FirebaseApp.getApps(context).isNotEmpty() }.getOrDefault(false)
        if (!hasFirebase) {
            return@withContext deterministicFallback(problemTitle, markers, apexRank)
        }

        val bitmap = loadScaledBitmap(photoUriString)
        runCatching {
            val model = Firebase.ai(backend = GenerativeBackend.googleAI())
                .generativeModel("gemini-2.5-flash")
            val markerSummary = if (markers.isEmpty()) {
                "No manual markers placed yet."
            } else {
                markers.joinToString("; ") { m ->
                    "#${m.sequenceOrder} ${m.role.name} (${m.gripType.name}) at " +
                        "(${"%.2f".format(m.normalizedX)}, ${"%.2f".format(m.normalizedY)})"
                }
            }
            val prompt = """
                You are an expert climbing coach analyzing boulder/route "$problemTitle".
                Marked holds: $markerSummary.
                Return ONLY valid JSON matching this schema:
                {
                  "holdBreakdown": {"crimpPct": 40, "sloperPct": 25, "pinchPct": 20, "jugPct": 15},
                  "suggestedVGrade": "V5",
                  "suggestedFontGrade": "6C",
                  "sequenceNotes": ["Tip 1", "Tip 2"],
                  "hangboardFocus": "20mm half-crimp 7-3s repeaters"
                }
            """.trimIndent()

            val response = withTimeoutOrNull(8_000L) {
                model.generateContent(
                    content {
                        if (bitmap != null) {
                            image(bitmap)
                        }
                        text(prompt)
                    },
                )
            } ?: return@runCatching deterministicFallback(problemTitle, markers, apexRank)
            val raw = response.text.orEmpty()
            val cleaned = extractJsonObject(raw)
            json.decodeFromString<BetaAnalysisResult>(cleaned).copy(isOfflinePreview = false)
        }.getOrElse {
            deterministicFallback(problemTitle, markers, apexRank)
        }
    }

    fun deterministicFallback(
        problemTitle: String,
        markers: List<BetaMarker>,
        apexRank: Int?,
    ): BetaAnalysisResult {
        val total = markers.size.coerceAtLeast(1)
        val crimps = markers.count { it.gripType == HoldGripType.CRIMP || it.role == HoldRole.CRUX }
        val slopers = markers.count { it.gripType == HoldGripType.SLOPER }
        val pinches = markers.count { it.gripType == HoldGripType.PINCH }

        val crimpPct = if (markers.isEmpty()) 45 else ((crimps * 100) / total).coerceIn(10, 75)
        val sloperPct = if (markers.isEmpty()) 25 else ((slopers * 100) / total).coerceIn(5, 60)
        val pinchPct = if (markers.isEmpty()) 15 else ((pinches * 100) / total).coerceIn(5, 50)
        val jugPct = (100 - crimpPct - sloperPct - pinchPct).coerceAtLeast(5)

        val targetRank = ((apexRank ?: 4) + if (markers.any { it.role == HoldRole.CRUX }) 1 else 0)
            .coerceIn(1, 14)
        val vGrade = GradeSystemTables.formatGrade(targetRank, GradeScale.V_SCALE)
        val fontGrade = GradeSystemTables.formatGrade(targetRank, GradeScale.FONT)

        val cruxCount = markers.count { it.role == HoldRole.CRUX }
        val footCount = markers.count { it.role == HoldRole.FOOT }
        val notes = listOf(
            "Link ${markers.size.coerceAtLeast(2)} holds on ${problemTitle.ifBlank { "this problem" }} " +
                "with $footCount precision foot placements before the crux.",
            if (cruxCount > 0) {
                "Pre-tension hips into the wall before latching crux hold #$cruxCount to cut swing."
            } else {
                "Mark your crux hold in amber to target sequence pacing and breathing."
            },
        )
        return BetaAnalysisResult(
            holdBreakdown = HoldBreakdown(
                crimpPct = crimpPct,
                sloperPct = sloperPct,
                pinchPct = pinchPct,
                jugPct = jugPct,
            ),
            suggestedVGrade = vGrade,
            suggestedFontGrade = fontGrade,
            sequenceNotes = notes,
            hangboardFocus = if (crimpPct >= sloperPct) {
                "20mm half-crimp · 7-3s repeaters"
            } else {
                "Open-hand drag · 10-5s power repeaters"
            },
            isOfflinePreview = true,
        )
    }

    private fun extractJsonObject(raw: String): String {
        val start = raw.indexOf('{')
        val end = raw.lastIndexOf('}')
        return if (start >= 0 && end > start) raw.substring(start, end + 1) else raw
    }

    private fun loadScaledBitmap(uriString: String): Bitmap? {
        if (uriString.isBlank()) return null
        return runCatching {
            val uri = Uri.parse(uriString)
            val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() } ?: return null
            val opts = BitmapFactory.Options().apply { inSampleSize = 2 }
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size, opts)
        }.getOrNull()
    }
}
