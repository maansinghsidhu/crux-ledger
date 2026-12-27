package com.northfield.cruxledger.data.local

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import com.northfield.cruxledger.domain.model.BetaMarkupSheet
import com.northfield.cruxledger.domain.model.ClimbDiscipline
import com.northfield.cruxledger.domain.model.ClimbTick
import com.northfield.cruxledger.domain.model.GradeScale
import com.northfield.cruxledger.domain.model.GradeSystemTables
import com.northfield.cruxledger.domain.model.HangProtocol
import com.northfield.cruxledger.domain.model.PyramidCalculator
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
data class CruxBackupPayload(
    val schemaVersion: Int = 1,
    val exportedAtEpochMs: Long,
    val ticks: List<ClimbTick>,
    val protocols: List<HangProtocol>,
    val markups: List<BetaMarkupSheet>,
)

object ExportCodec {
    const val MAX_IMPORT_BYTES = 5 * 1024 * 1024
    const val MAX_IMPORT_RECORDS = 5000

    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
    }

    /**
     * Escapes formula-injection prefixes (=, +, -, @, tab, CR) and quotes CSV cells safely.
     */
    fun escapeCsvCell(raw: String): String {
        val sanitized = if (raw.isNotEmpty() && raw.first() in charArrayOf('=', '+', '-', '@', '\t', '\r')) {
            "'$raw"
        } else {
            raw
        }
        val doubled = sanitized.replace("\"", "\"\"")
        return "\"$doubled\""
    }

    fun exportTicksCsv(ticks: List<ClimbTick>, scale: GradeScale): String {
        val header = "id,route,crag_or_gym,discipline,grade,style,attempts,notes,logged_at_iso"
        val dateFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US)
        val rows = ticks.map { tick ->
            listOf(
                tick.id.toString(),
                escapeCsvCell(tick.routeName),
                escapeCsvCell(tick.cragOrGym),
                escapeCsvCell(tick.discipline.name),
                escapeCsvCell(GradeSystemTables.formatGrade(tick.canonicalRank, scale)),
                escapeCsvCell(tick.sendStyle.name),
                tick.attempts.toString(),
                escapeCsvCell(tick.notes),
                escapeCsvCell(dateFormat.format(Date(tick.loggedAtEpochMs))),
            ).joinToString(",")
        }
        return (listOf(header) + rows).joinToString("\n")
    }

    fun encodeBackupJson(
        ticks: List<ClimbTick>,
        protocols: List<HangProtocol>,
        markups: List<BetaMarkupSheet>,
        nowEpochMs: Long = System.currentTimeMillis(),
    ): String = json.encodeToString(
        CruxBackupPayload(
            exportedAtEpochMs = nowEpochMs,
            ticks = ticks,
            protocols = protocols,
            markups = markups,
        ),
    )

    fun decodeBackupJson(rawBytes: ByteArray): Result<CruxBackupPayload> = runCatching {
        require(rawBytes.size <= MAX_IMPORT_BYTES) {
            "Backup file exceeds 5 MB limit"
        }
        val decoded = json.decodeFromString<CruxBackupPayload>(rawBytes.decodeToString())
        val total = decoded.ticks.size + decoded.protocols.size + decoded.markups.size
        require(total <= MAX_IMPORT_RECORDS) {
            "Backup exceeds $MAX_IMPORT_RECORDS record cap"
        }
        decoded
    }

    fun writeExportFile(context: Context, fileName: String, content: String): File {
        val dir = File(context.cacheDir, "exports").apply { mkdirs() }
        val file = File(dir, fileName)
        file.writeText(content, Charsets.UTF_8)
        return file
    }

    fun writeSeasonalDossierPdf(
        context: Context,
        ticks: List<ClimbTick>,
        protocols: List<HangProtocol>,
        markups: List<BetaMarkupSheet>,
        scale: GradeScale,
    ): File {
        val dir = File(context.cacheDir, "exports").apply { mkdirs() }
        val file = File(dir, "cruxledger-seasonal-dossier.pdf")

        val doc = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = doc.startPage(pageInfo)
        drawDossierPage(page.canvas, ticks, protocols, markups, scale)
        doc.finishPage(page)

        file.outputStream().use { out -> doc.writeTo(out) }
        doc.close()
        return file
    }

    private fun drawDossierPage(
        canvas: Canvas,
        ticks: List<ClimbTick>,
        protocols: List<HangProtocol>,
        markups: List<BetaMarkupSheet>,
        scale: GradeScale,
    ) {
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#1C1A17")
            textSize = 22f
            typeface = Typeface.SERIF
        }
        val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#35302A")
            textSize = 11.5f
            typeface = Typeface.SANS_SERIF
        }
        val accentPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#9A4D00")
            textSize = 13f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }

        var y = 52f
        canvas.drawText("CruxLedger — Seasonal Training & Send Dossier", 40f, y, titlePaint)
        y += 22f
        val boulderReport = PyramidCalculator.buildReport(ticks, ClimbDiscipline.BOULDER, scale)
        val sportReport = PyramidCalculator.buildReport(ticks, ClimbDiscipline.SPORT, scale)
        val boulderApex = boulderReport.apexRank?.let { GradeSystemTables.formatGrade(it, scale) } ?: "—"
        val sportApex = sportReport.apexRank?.let { GradeSystemTables.formatGrade(it, scale) } ?: "—"

        val boulderStats = "Boulder Sends: ${boulderReport.totalSends} | " +
            "Apex: $boulderApex | Density: ${boulderReport.densityScore}/100"
        canvas.drawText(
            boulderStats,
            40f,
            y,
            bodyPaint,
        )
        y += 18f
        canvas.drawText(
            "Sport Sends: ${sportReport.totalSends} | Apex: $sportApex | Density: ${sportReport.densityScore}/100",
            40f,
            y,
            bodyPaint,
        )
        y += 28f
        canvas.drawText("Recent Sends", 40f, y, accentPaint)
        y += 18f
        ticks.take(18).forEach { tick ->
            val grade = GradeSystemTables.formatGrade(tick.canonicalRank, scale)
            canvas.drawText(
                "• $grade — ${tick.routeName} (${tick.cragOrGym}) [${tick.sendStyle.name}]",
                44f,
                y,
                bodyPaint,
            )
            y += 16f
        }
        y += 16f
        canvas.drawText(
            "Protocols: ${protocols.size} | Saved Beta Sheets: ${markups.size}",
            40f,
            y,
            accentPaint,
        )
    }
}
