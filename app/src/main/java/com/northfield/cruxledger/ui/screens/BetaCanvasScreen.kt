package com.northfield.cruxledger.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.automirrored.outlined.Undo
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Clear
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.northfield.cruxledger.R
import com.northfield.cruxledger.domain.model.AppTier
import com.northfield.cruxledger.domain.model.BetaMarkupSheet
import com.northfield.cruxledger.domain.model.HoldRole
import com.northfield.cruxledger.ui.BetaCanvasDraft
import com.northfield.cruxledger.ui.components.BetaPhotoCanvas
import com.northfield.cruxledger.ui.theme.TabularSmallStyle

@Composable
fun BetaCanvasScreen(
    draft: BetaCanvasDraft,
    savedMarkups: List<BetaMarkupSheet>,
    activeTier: AppTier,
    onTitleChange: (String) -> Unit,
    onPhotoSelected: (String) -> Unit,
    onSelectRole: (HoldRole) -> Unit,
    onAddMarker: (Float, Float) -> Unit,
    onUndoMarker: () -> Unit,
    onClearMarkers: () -> Unit,
    onSaveMarkup: () -> Unit,
    onLoadMarkup: (BetaMarkupSheet) -> Unit,
    onAnalyzeBeta: () -> Unit,
    onOpenPaywall: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var resetSignal by remember { mutableIntStateOf(0) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            onPhotoSelected(uri.toString())
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("beta_canvas_screen"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedTextField(
                    value = draft.title,
                    onValueChange = onTitleChange,
                    label = { Text(stringResource(R.string.beta_sheet_name_label)) },
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("input_beta_title"),
                )
                Button(
                    onClick = onSaveMarkup,
                    modifier = Modifier
                        .heightIn(min = 52.dp)
                        .testTag("btn_save_beta"),
                ) {
                    Icon(Icons.Outlined.Save, contentDescription = null)
                    Spacer(Modifier.width(4.dp))
                    Text(stringResource(R.string.beta_save_markup))
                }
            }
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    OutlinedButton(
                        onClick = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                            )
                        },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("btn_pick_photo"),
                    ) {
                        Icon(Icons.Outlined.PhotoLibrary, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text(stringResource(R.string.beta_pick_photo))
                    }
                }
                item {
                    OutlinedButton(
                        onClick = { onPhotoSelected("") },
                        modifier = Modifier.heightIn(min = 48.dp),
                    ) {
                        Text(stringResource(R.string.beta_sample_wall))
                    }
                }
                item {
                    TextButton(
                        onClick = { resetSignal += 1 },
                        modifier = Modifier.heightIn(min = 48.dp),
                    ) {
                        Text(stringResource(R.string.beta_reset_zoom))
                    }
                }
            }
        }

        item {
            BetaPhotoCanvas(
                photoUri = draft.photoUri,
                markers = draft.markers,
                resetTransformSignal = resetSignal,
                onAddMarker = onAddMarker,
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.beta_hint_tap),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = stringResource(R.string.beta_saved_count, draft.markers.size),
                    style = TabularSmallStyle,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.testTag("text_marker_count"),
                )
            }
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(HoldRole.entries) { role ->
                    val label = when (role) {
                        HoldRole.HAND -> stringResource(R.string.beta_role_hand)
                        HoldRole.FOOT -> stringResource(R.string.beta_role_foot)
                        HoldRole.CRUX -> stringResource(R.string.beta_role_crux)
                        HoldRole.FINISH -> stringResource(R.string.beta_role_finish)
                    }
                    FilterChip(
                        selected = draft.activeRole == role,
                        onClick = { onSelectRole(role) },
                        label = { Text(label) },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("chip_role_${role.name}"),
                    )
                }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = onUndoMarker,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("btn_undo_marker"),
                ) {
                    Icon(Icons.AutoMirrored.Outlined.Undo, contentDescription = null)
                    Spacer(Modifier.width(4.dp))
                    Text(stringResource(R.string.beta_undo_marker))
                }
                OutlinedButton(
                    onClick = onClearMarkers,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("btn_clear_markers"),
                ) {
                    Icon(Icons.Outlined.Clear, contentDescription = null)
                    Spacer(Modifier.width(4.dp))
                    Text(stringResource(R.string.beta_clear_markers))
                }
            }
        }

        item {
            AiSequenceCoachCard(
                draft = draft,
                activeTier = activeTier,
                onAnalyzeBeta = onAnalyzeBeta,
                onOpenPaywall = onOpenPaywall,
            )
        }

        if (savedMarkups.isNotEmpty()) {
            item {
                Text(
                    text = stringResource(R.string.beta_saved_sheets_title),
                    style = MaterialTheme.typography.titleMedium,
                )
            }
            items(savedMarkups, key = { it.id }) { sheet ->
                Card(
                    onClick = { onLoadMarkup(sheet) },
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(sheet.title, style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = stringResource(R.string.beta_saved_count, sheet.markers.size),
                                style = TabularSmallStyle,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        IconButton(onClick = { onLoadMarkup(sheet) }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.OpenInNew,
                                contentDescription = stringResource(R.string.beta_title),
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun AiSequenceCoachCard(
    draft: BetaCanvasDraft,
    activeTier: AppTier,
    onAnalyzeBeta: () -> Unit,
    onOpenPaywall: () -> Unit,
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("card_ai_coach"),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (activeTier == AppTier.PRO) {
                        Icons.Outlined.AutoAwesome
                    } else {
                        Icons.Outlined.Lock
                    },
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.beta_ai_coach_title),
                    style = MaterialTheme.typography.titleMedium,
                )
            }

            if (activeTier == AppTier.PRO) {
                Button(
                    onClick = onAnalyzeBeta,
                    enabled = !draft.isAnalyzing,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("btn_analyze_beta"),
                ) {
                    if (draft.isAnalyzing) {
                        CircularProgressIndicator(strokeWidth = 2.dp)
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.beta_ai_analyzing))
                    } else {
                        Text(stringResource(R.string.beta_ai_analyze_cta))
                    }
                }
                draft.aiResult?.let { res ->
                    Column(
                        modifier = Modifier.testTag("ai_analysis_result"),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = stringResource(
                                R.string.beta_ai_suggested_grade,
                                res.suggestedVGrade,
                                res.suggestedFontGrade,
                            ),
                            style = TabularSmallStyle,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            text = stringResource(R.string.beta_ai_focus, res.hangboardFocus),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                        res.sequenceNotes.forEach { tip ->
                            Text(
                                text = "• $tip",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            } else {
                Text(
                    text = stringResource(R.string.beta_ai_locked),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                OutlinedButton(
                    onClick = onOpenPaywall,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("btn_unlock_ai_pro"),
                ) {
                    Text(stringResource(R.string.action_upgrade_pro))
                }
            }
        }
    }
}
