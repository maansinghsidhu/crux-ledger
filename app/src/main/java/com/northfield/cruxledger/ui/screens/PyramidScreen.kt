package com.northfield.cruxledger.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.northfield.cruxledger.R
import com.northfield.cruxledger.domain.model.AppTier
import com.northfield.cruxledger.domain.model.ClimbDiscipline
import com.northfield.cruxledger.domain.model.ClimbTick
import com.northfield.cruxledger.domain.model.GradeScale
import com.northfield.cruxledger.domain.model.GradeSystemTables
import com.northfield.cruxledger.domain.model.PyramidReport
import com.northfield.cruxledger.domain.model.SeasonComparison
import com.northfield.cruxledger.domain.model.SendStyle
import com.northfield.cruxledger.ui.components.PyramidCanvas
import com.northfield.cruxledger.ui.theme.TabularMetricStyle
import com.northfield.cruxledger.ui.theme.TabularSmallStyle

@Composable
fun PyramidScreen(
    ticks: List<ClimbTick>,
    report: PyramidReport,
    seasonComparison: SeasonComparison,
    discipline: ClimbDiscipline,
    scale: GradeScale,
    selectedRankFilter: Int?,
    activeTier: AppTier,
    onSelectDiscipline: (ClimbDiscipline) -> Unit,
    onSelectScale: (GradeScale) -> Unit,
    onToggleRankFilter: (Int?) -> Unit,
    onOpenLogSheet: () -> Unit,
    onDeleteTick: (Long) -> Unit,
    onOpenPaywall: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var pendingDeleteTick by remember { mutableStateOf<ClimbTick?>(null) }

    val visibleTicks = remember(ticks, discipline, selectedRankFilter) {
        ticks.filter { tick ->
            tick.discipline == discipline &&
                (selectedRankFilter == null || tick.canonicalRank == selectedRankFilter)
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("pyramid_screen"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            ScaleAndDisciplineBar(
                discipline = discipline,
                scale = scale,
                onSelectDiscipline = onSelectDiscipline,
                onSelectScale = onSelectScale,
            )
        }

        item {
            PyramidKpiStrip(report = report, scale = scale)
        }

        item {
            PyramidCanvasCard(
                report = report,
                selectedRankFilter = selectedRankFilter,
                onToggleRankFilter = onToggleRankFilter,
                onOpenLogSheet = onOpenLogSheet,
            )
        }

        item {
            SeasonDeltaCard(
                activeTier = activeTier,
                comparison = seasonComparison,
                onOpenPaywall = onOpenPaywall,
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.pyramid_recent_sends),
                    style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp),
                )
                Button(
                    onClick = onOpenLogSheet,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("btn_open_log_send"),
                ) {
                    Icon(Icons.Outlined.Add, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.pyramid_log_send_cta))
                }
            }
        }

        if (visibleTicks.isEmpty()) {
            item {
                EmptyPyramidCard(onOpenLogSheet = onOpenLogSheet)
            }
        } else {
            items(visibleTicks, key = { it.id }) { tick ->
                TickLedgerRow(
                    tick = tick,
                    scale = scale,
                    onRequestDelete = { pendingDeleteTick = tick },
                )
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }

    pendingDeleteTick?.let { target ->
        AlertDialog(
            onDismissRequest = { pendingDeleteTick = null },
            title = {
                Text(
                    text = stringResource(R.string.pyramid_delete_confirm_title),
                    modifier = Modifier.semantics { testTagsAsResourceId = true },
                )
            },
            text = {
                val gradeLabel = GradeSystemTables.formatGrade(target.canonicalRank, scale)
                Text(stringResource(R.string.pyramid_delete_confirm_body, target.routeName, gradeLabel))
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteTick(target.id)
                        pendingDeleteTick = null
                    },
                    modifier = Modifier.testTag("btn_confirm_delete_tick"),
                ) {
                    Text(stringResource(R.string.action_delete))
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteTick = null }) {
                    Text(stringResource(R.string.action_cancel))
                }
            },
        )
    }
}

@Composable
private fun ScaleAndDisciplineBar(
    discipline: ClimbDiscipline,
    scale: GradeScale,
    onSelectDiscipline: (ClimbDiscipline) -> Unit,
    onSelectScale: (GradeScale) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            FilterChip(
                selected = discipline == ClimbDiscipline.BOULDER,
                onClick = { onSelectDiscipline(ClimbDiscipline.BOULDER) },
                label = { Text(stringResource(R.string.pyramid_discipline_boulder)) },
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("chip_discipline_boulder"),
            )
            FilterChip(
                selected = discipline == ClimbDiscipline.SPORT,
                onClick = { onSelectDiscipline(ClimbDiscipline.SPORT) },
                label = { Text(stringResource(R.string.pyramid_discipline_sport)) },
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("chip_discipline_sport"),
            )
        }
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                FilterChip(
                    selected = scale == GradeScale.V_SCALE,
                    onClick = { onSelectScale(GradeScale.V_SCALE) },
                    label = { Text(stringResource(R.string.pyramid_scale_v)) },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("chip_scale_v"),
                )
            }
            item {
                FilterChip(
                    selected = scale == GradeScale.FONT,
                    onClick = { onSelectScale(GradeScale.FONT) },
                    label = { Text(stringResource(R.string.pyramid_scale_font)) },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("chip_scale_font"),
                )
            }
            item {
                FilterChip(
                    selected = scale == GradeScale.YDS,
                    onClick = { onSelectScale(GradeScale.YDS) },
                    label = { Text(stringResource(R.string.pyramid_scale_yds)) },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("chip_scale_yds"),
                )
            }
        }
    }
}

@Composable
private fun PyramidKpiStrip(report: PyramidReport, scale: GradeScale) {
    val apexLabel = report.apexRank?.let { GradeSystemTables.formatGrade(it, scale) } ?: "—"
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        KpiCard(
            label = stringResource(R.string.pyramid_density_score),
            value = "${report.densityScore}/100",
            modifier = Modifier
                .weight(1f)
                .testTag("kpi_density_score"),
        )
        KpiCard(
            label = stringResource(R.string.pyramid_apex_grade),
            value = apexLabel,
            modifier = Modifier
                .weight(1f)
                .testTag("kpi_apex_grade"),
        )
        KpiCard(
            label = stringResource(R.string.pyramid_total_sends),
            value = report.totalSends.toString(),
            valueTag = "kpi_total_sends",
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun KpiCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    valueTag: String? = null,
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = value,
                style = TabularMetricStyle,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = if (valueTag != null) Modifier.testTag(valueTag) else Modifier,
            )
        }
    }
}

@Composable
private fun PyramidCanvasCard(
    report: PyramidReport,
    selectedRankFilter: Int?,
    onToggleRankFilter: (Int?) -> Unit,
    onOpenLogSheet: () -> Unit,
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.pyramid_title),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    val balanceText = if (report.isBalancedFoundation) {
                        stringResource(R.string.pyramid_balance_healthy)
                    } else {
                        stringResource(R.string.pyramid_balance_top_heavy)
                    }
                    val baseLabel = stringResource(R.string.pyramid_base_ratio)
                    Text(
                        text = "$baseLabel: ${report.baseToApexRatio} · $balanceText",
                        style = TabularSmallStyle,
                        color = MaterialTheme.colorScheme.secondary,
                    )
                }
                if (selectedRankFilter != null) {
                    TextButton(onClick = { onToggleRankFilter(null) }) {
                        Text(stringResource(R.string.pyramid_clear_filter))
                    }
                }
            }

            if (report.rungs.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    OutlinedButton(
                        onClick = onOpenLogSheet,
                        modifier = Modifier.heightIn(min = 48.dp),
                    ) {
                        Text(stringResource(R.string.pyramid_log_send_cta))
                    }
                }
            } else {
                PyramidCanvas(
                    rungs = report.rungs,
                    selectedRank = selectedRankFilter,
                    onSelectRank = { onToggleRankFilter(it) },
                )
            }
        }
    }
}

@Composable
private fun SeasonDeltaCard(
    activeTier: AppTier,
    comparison: SeasonComparison,
    onOpenPaywall: () -> Unit,
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
        modifier = Modifier.testTag("card_season_comparison"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (activeTier == AppTier.PRO) Icons.Outlined.Verified else Icons.Outlined.Lock,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.pyramid_season_compare_title),
                    style = MaterialTheme.typography.titleMedium,
                )
            }
            if (activeTier == AppTier.PRO) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = stringResource(R.string.pyramid_season_current, comparison.currentWindowCount),
                        style = TabularSmallStyle,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = stringResource(R.string.pyramid_season_previous, comparison.previousWindowCount),
                        style = TabularSmallStyle,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f),
                    )
                }
            } else {
                Text(
                    text = stringResource(R.string.pyramid_season_locked),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                OutlinedButton(
                    onClick = onOpenPaywall,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("btn_unlock_season_pro"),
                ) {
                    Text(stringResource(R.string.action_upgrade_pro))
                }
            }
        }
    }
}

@Composable
private fun EmptyPyramidCard(onOpenLogSheet: () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("empty_pyramid_card"),
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = stringResource(R.string.pyramid_empty_title),
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = stringResource(R.string.pyramid_empty_body),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Button(
                onClick = onOpenLogSheet,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("btn_empty_log_send"),
            ) {
                Text(stringResource(R.string.pyramid_log_send_cta))
            }
        }
    }
}

@Composable
private fun TickLedgerRow(
    tick: ClimbTick,
    scale: GradeScale,
    onRequestDelete: () -> Unit,
) {
    val gradeText = GradeSystemTables.formatGrade(tick.canonicalRank, scale)
    val equivText = GradeSystemTables.convertEquivalents(tick.canonicalRank, scale)
    val styleLabel = when (tick.sendStyle) {
        SendStyle.ONSIGHT -> stringResource(R.string.style_onsight)
        SendStyle.FLASH -> stringResource(R.string.style_flash)
        SendStyle.REDPOINT -> stringResource(R.string.style_redpoint)
        SendStyle.REPEAT -> stringResource(R.string.style_repeat)
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("tick_row_${tick.id}"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
            ) {
                Text(
                    text = gradeText,
                    style = TabularSmallStyle,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = tick.routeName,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                val equivLabel = stringResource(R.string.pyramid_grade_equiv, equivText)
                Text(
                    text = "${tick.cragOrGym} · $styleLabel · $equivLabel",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            IconButton(
                onClick = onRequestDelete,
                modifier = Modifier.testTag("btn_delete_tick_${tick.id}"),
            ) {
                Icon(
                    imageVector = Icons.Outlined.DeleteOutline,
                    contentDescription = stringResource(R.string.action_delete),
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LogSendSheet(
    discipline: ClimbDiscipline,
    scale: GradeScale,
    onDismiss: () -> Unit,
    onSaveSend: (
        routeName: String,
        cragOrGym: String,
        discipline: ClimbDiscipline,
        canonicalRank: Int,
        sendStyle: SendStyle,
        attempts: Int,
        notes: String,
    ) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var routeName by rememberSaveable { mutableStateOf("") }
    var cragOrGym by rememberSaveable { mutableStateOf("") }
    var chosenDiscipline by rememberSaveable { mutableStateOf(discipline) }
    var selectedRank by rememberSaveable { mutableIntStateOf(4) }
    var chosenStyle by rememberSaveable { mutableStateOf(SendStyle.REDPOINT) }
    var attemptsText by rememberSaveable { mutableStateOf("2") }
    var notes by rememberSaveable { mutableStateOf("") }
    var showValidationError by rememberSaveable { mutableStateOf(false) }

    val availableGrades = remember(chosenDiscipline) {
        GradeSystemTables.gradesFor(chosenDiscipline)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 10.dp)
                .semantics { testTagsAsResourceId = true }
                .testTag("log_send_sheet"),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = stringResource(R.string.log_send_title),
                style = MaterialTheme.typography.headlineSmall,
            )

            OutlinedTextField(
                value = routeName,
                onValueChange = {
                    routeName = it
                    showValidationError = false
                },
                label = { Text(stringResource(R.string.log_send_route_label)) },
                placeholder = { Text(stringResource(R.string.log_send_route_hint)) },
                isError = showValidationError,
                supportingText = if (showValidationError) {
                    { Text(stringResource(R.string.validation_route_required)) }
                } else {
                    null
                },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_route_name"),
            )

            OutlinedTextField(
                value = cragOrGym,
                onValueChange = { cragOrGym = it },
                label = { Text(stringResource(R.string.log_send_crag_label)) },
                placeholder = { Text(stringResource(R.string.log_send_crag_hint)) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_crag_name"),
            )

            Text(
                text = stringResource(R.string.log_send_grade_label),
                style = MaterialTheme.typography.labelLarge,
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(availableGrades) { spec ->
                    val label = GradeSystemTables.formatGrade(spec.canonicalRank, scale)
                    FilterChip(
                        selected = selectedRank == spec.canonicalRank,
                        onClick = { selectedRank = spec.canonicalRank },
                        label = { Text(label, style = TabularSmallStyle) },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("chip_grade_${spec.vLabel}"),
                    )
                }
            }

            Text(
                text = stringResource(R.string.log_send_style_label),
                style = MaterialTheme.typography.labelLarge,
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(SendStyle.entries) { style ->
                    val text = when (style) {
                        SendStyle.ONSIGHT -> stringResource(R.string.style_onsight)
                        SendStyle.FLASH -> stringResource(R.string.style_flash)
                        SendStyle.REDPOINT -> stringResource(R.string.style_redpoint)
                        SendStyle.REPEAT -> stringResource(R.string.style_repeat)
                    }
                    FilterChip(
                        selected = chosenStyle == style,
                        onClick = { chosenStyle = style },
                        label = { Text(text) },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("chip_style_${style.name}"),
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = attemptsText,
                    onValueChange = { attemptsText = it.filter { ch -> ch.isDigit() }.take(3) },
                    label = { Text(stringResource(R.string.log_send_attempts_label)) },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                )
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text(stringResource(R.string.log_send_notes_label)) },
                    singleLine = true,
                    modifier = Modifier.weight(2f),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
            ) {
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Text(stringResource(R.string.action_cancel))
                }
                Spacer(Modifier.width(8.dp))
                Button(
                    onClick = {
                        if (routeName.trim().isEmpty()) {
                            showValidationError = true
                        } else {
                            onSaveSend(
                                routeName,
                                cragOrGym,
                                chosenDiscipline,
                                selectedRank,
                                chosenStyle,
                                attemptsText.toIntOrNull() ?: 1,
                                notes,
                            )
                            onDismiss()
                        }
                    },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("btn_save_send"),
                ) {
                    Text(stringResource(R.string.action_save))
                }
            }
            Spacer(Modifier.height(14.dp))
        }
    }
}
