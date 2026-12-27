package com.northfield.cruxledger.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.northfield.cruxledger.MainActivity
import com.northfield.cruxledger.R
import com.northfield.cruxledger.data.local.CruxLedgerDatabase
import com.northfield.cruxledger.data.local.SettingsStore
import com.northfield.cruxledger.data.local.toDomain
import com.northfield.cruxledger.domain.model.ClimbDiscipline
import com.northfield.cruxledger.domain.model.GradeSystemTables
import com.northfield.cruxledger.domain.model.PyramidCalculator

class CruxPyramidWidget : GlanceAppWidget() {

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val db = CruxLedgerDatabase.getInstance(context)
        val settings = SettingsStore(context).getSnapshot()
        val ticks = db.climbTickDao().getAllSnapshot().map { it.toDomain() }
        val report = PyramidCalculator.buildReport(
            ticks = ticks,
            discipline = ClimbDiscipline.BOULDER,
            scale = settings.preferredScale,
        )
        val apexText = report.apexRank?.let {
            GradeSystemTables.formatGrade(it, settings.preferredScale)
        } ?: "—"

        provideContent {
            PyramidWidgetContent(
                context = context,
                densityScore = report.densityScore,
                apexLabel = apexText,
                totalSends = report.totalSends,
            )
        }
    }
}

@Composable
private fun PyramidWidgetContent(
    context: Context,
    densityScore: Int,
    apexLabel: String,
    totalSends: Int,
) {
    val bgPaper = ColorProvider(Color(0xFFF4F1EA))
    val inkPrimary = ColorProvider(Color(0xFF1C1A17))
    val amberAccent = ColorProvider(Color(0xFF9A4D00))
    val mutedInk = ColorProvider(Color(0xFF524C42))

    Column(
        modifier = GlanceModifier
            .fillMaxSize()
            .background(bgPaper)
            .clickable(actionStartActivity<MainActivity>())
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = context.getString(R.string.app_name),
            style = TextStyle(
                color = inkPrimary,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
            ),
        )
        Spacer(modifier = GlanceModifier.height(8.dp))
        Row(modifier = GlanceModifier.fillMaxWidth()) {
            Column(modifier = GlanceModifier.defaultWeight()) {
                Text(
                    text = context.getString(R.string.widget_density_label),
                    style = TextStyle(color = mutedInk, fontSize = 11.sp),
                )
                Text(
                    text = "$densityScore/100",
                    style = TextStyle(
                        color = amberAccent,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                )
            }
            Spacer(modifier = GlanceModifier.width(8.dp))
            Column(modifier = GlanceModifier.defaultWeight()) {
                Text(
                    text = context.getString(R.string.widget_apex_label),
                    style = TextStyle(color = mutedInk, fontSize = 11.sp),
                )
                Text(
                    text = apexLabel,
                    style = TextStyle(
                        color = inkPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                )
            }
            Spacer(modifier = GlanceModifier.width(8.dp))
            Column(modifier = GlanceModifier.defaultWeight()) {
                Text(
                    text = context.getString(R.string.widget_sends_label),
                    style = TextStyle(color = mutedInk, fontSize = 11.sp),
                )
                Text(
                    text = "$totalSends",
                    style = TextStyle(
                        color = inkPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                )
            }
        }
        Spacer(modifier = GlanceModifier.height(8.dp))
        Text(
            text = context.getString(R.string.widget_open_cta),
            style = TextStyle(
                color = amberAccent,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
            ),
        )
    }
}

class CruxPyramidWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = CruxPyramidWidget()
}
