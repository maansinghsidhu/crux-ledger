package com.northfield.cruxledger.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.SkipNext
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.northfield.cruxledger.R
import com.northfield.cruxledger.domain.model.AppTier
import com.northfield.cruxledger.domain.model.HangPhase
import com.northfield.cruxledger.domain.model.HangProtocol
import com.northfield.cruxledger.domain.model.HangTimerState
import com.northfield.cruxledger.domain.model.HangboardPresets
import com.northfield.cruxledger.ui.components.HangTimerArcCanvas
import com.northfield.cruxledger.ui.theme.TabularSmallStyle

@Composable
fun HangboardScreen(
    timerState: HangTimerState,
    protocols: List<HangProtocol>,
    bodyWeightKg: Float,
    activeTier: AppTier,
    onStartOrResume: () -> Unit,
    onPause: () -> Unit,
    onSkip: () -> Unit,
    onReset: () -> Unit,
    onSelectProtocol: (HangProtocol) -> Unit,
    onSaveCustomProtocol: (String, Int, Int, Int, Int, Int, Int) -> Unit,
    onOpenPaywall: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showCustomSheet by rememberSaveable { mutableStateOf(false) }
    var promptedNotif by rememberSaveable { mutableStateOf(false) }
    val context = LocalContext.current
    val notifPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { }
    val triggerStartWithNotifCheck: () -> Unit = {
        onStartOrResume()
        if (!promptedNotif &&
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            promptedNotif = true
            notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    val phaseText = when (timerState.phase) {
        HangPhase.IDLE -> stringResource(R.string.timer_phase_idle)
        HangPhase.PREP -> stringResource(R.string.timer_phase_prep)
        HangPhase.HANG -> stringResource(R.string.timer_phase_hang)
        HangPhase.REST -> stringResource(R.string.timer_phase_rest)
        HangPhase.SET_REST -> stringResource(R.string.timer_phase_set_rest)
        HangPhase.COMPLETED -> stringResource(R.string.timer_phase_completed)
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("hangboard_screen"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(
                        text = timerState.protocol.name,
                        style = MaterialTheme.typography.headlineSmall,
                    )
                    HangTimerArcCanvas(
                        timerState = timerState,
                        phaseLabel = phaseText,
                    )
                    Text(
                        text = stringResource(
                            R.string.timer_rep_counter,
                            timerState.currentRep,
                            timerState.protocol.repsPerSet,
                            timerState.currentSet,
                            timerState.protocol.sets,
                        ),
                        style = TabularSmallStyle,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.testTag("timer_rep_set_text"),
                    )

                    if (timerState.isRunning) {
                        Button(
                            onClick = onPause,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 54.dp)
                                .testTag("btn_timer_pause"),
                        ) {
                            Icon(Icons.Outlined.Pause, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text(stringResource(R.string.timer_btn_pause))
                        }
                    } else {
                        Button(
                            onClick = triggerStartWithNotifCheck,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 54.dp)
                                .testTag("btn_timer_start"),
                        ) {
                            Icon(Icons.Outlined.PlayArrow, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text(
                                if (timerState.phase == HangPhase.IDLE ||
                                    timerState.phase == HangPhase.COMPLETED
                                ) {
                                    stringResource(R.string.timer_btn_start)
                                } else {
                                    stringResource(R.string.timer_btn_resume)
                                },
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        OutlinedButton(
                            onClick = onSkip,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 52.dp)
                                .testTag("btn_timer_skip"),
                        ) {
                            Icon(Icons.Outlined.SkipNext, contentDescription = null)
                            Spacer(Modifier.width(4.dp))
                            Text(stringResource(R.string.timer_btn_skip))
                        }

                        OutlinedButton(
                            onClick = onReset,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 52.dp)
                                .testTag("btn_timer_reset"),
                        ) {
                            Icon(Icons.Outlined.Refresh, contentDescription = null)
                            Spacer(Modifier.width(4.dp))
                            Text(stringResource(R.string.timer_btn_reset))
                        }
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.timer_protocols_heading),
                    style = MaterialTheme.typography.headlineSmall,
                )
                OutlinedButton(
                    onClick = { showCustomSheet = true },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("btn_new_protocol"),
                ) {
                    Icon(Icons.Outlined.Add, contentDescription = null)
                    Spacer(Modifier.width(4.dp))
                    Text(stringResource(R.string.timer_custom_protocol_cta))
                }
            }
        }

        items(protocols, key = { "${it.id}_${it.name}" }) { protocol ->
            val selected = timerState.protocol.name == protocol.name
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (selected) {
                        MaterialTheme.colorScheme.secondaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceContainer
                    },
                ),
                border = BorderStroke(
                    1.dp,
                    if (selected) {
                        MaterialTheme.colorScheme.secondary
                    } else {
                        MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                    },
                ),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(protocol.name, style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = stringResource(
                                R.string.timer_protocol_summary,
                                protocol.hangSeconds,
                                protocol.restSeconds,
                                protocol.repsPerSet,
                                protocol.sets,
                            ),
                            style = TabularSmallStyle,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectProtocol(protocol) },
                        label = { Text(stringResource(R.string.timer_btn_start)) },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("chip_protocol_${protocol.id}"),
                    )
                }
            }
        }

        item {
            EdgeDepthMatrixCard(
                activeTier = activeTier,
                bodyWeightKg = bodyWeightKg,
                addedWeightKg = timerState.protocol.addedWeightKg,
                onOpenPaywall = onOpenPaywall,
            )
        }

        item { Spacer(Modifier.height(16.dp)) }
    }

    if (showCustomSheet) {
        CustomProtocolSheet(
            onDismiss = { showCustomSheet = false },
            onSave = { name, hang, rest, reps, sets, setRest, edgeMm ->
                onSaveCustomProtocol(name, hang, rest, reps, sets, setRest, edgeMm)
                showCustomSheet = false
            },
        )
    }
}

@Composable
private fun EdgeDepthMatrixCard(
    activeTier: AppTier,
    bodyWeightKg: Float,
    addedWeightKg: Float,
    onOpenPaywall: () -> Unit,
) {
    val rows = remember(bodyWeightKg, addedWeightKg) {
        HangboardPresets.buildEdgeProgressionMatrix(bodyWeightKg, addedWeightKg)
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("card_edge_matrix"),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (activeTier == AppTier.PRO) Icons.Outlined.Verified else Icons.Outlined.Lock,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.timer_edge_matrix_title),
                    style = MaterialTheme.typography.titleMedium,
                )
            }
            if (activeTier == AppTier.PRO) {
                rows.forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = stringResource(R.string.timer_edge_depth_mm, row.edgeDepthMm),
                            style = TabularSmallStyle,
                        )
                        Text(
                            text = stringResource(
                                R.string.timer_added_load_kg,
                                row.addedLoadKg,
                                row.percentBodyWeight,
                            ),
                            style = TabularSmallStyle,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            } else {
                Text(
                    text = stringResource(R.string.timer_edge_matrix_locked),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                OutlinedButton(
                    onClick = onOpenPaywall,
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Text(stringResource(R.string.action_upgrade_pro))
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CustomProtocolSheet(
    onDismiss: () -> Unit,
    onSave: (String, Int, Int, Int, Int, Int, Int) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var name by rememberSaveable { mutableStateOf("6-4s Endurance") }
    var hang by rememberSaveable { mutableStateOf("6") }
    var rest by rememberSaveable { mutableStateOf("4") }
    var reps by rememberSaveable { mutableStateOf("6") }
    var sets by rememberSaveable { mutableStateOf("4") }
    var setRest by rememberSaveable { mutableStateOf("120") }
    var edgeMm by rememberSaveable { mutableStateOf("20") }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 10.dp)
                .semantics { testTagsAsResourceId = true }
                .testTag("custom_protocol_sheet"),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = stringResource(R.string.timer_custom_sheet_title),
                style = MaterialTheme.typography.headlineSmall,
            )
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text(stringResource(R.string.timer_custom_name)) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_protocol_name"),
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = hang,
                    onValueChange = { hang = it.filter(Char::isDigit).take(3) },
                    label = { Text(stringResource(R.string.timer_custom_hang_s)) },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                )
                OutlinedTextField(
                    value = rest,
                    onValueChange = { rest = it.filter(Char::isDigit).take(3) },
                    label = { Text(stringResource(R.string.timer_custom_rest_s)) },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = reps,
                    onValueChange = { reps = it.filter(Char::isDigit).take(2) },
                    label = { Text(stringResource(R.string.timer_custom_reps)) },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                )
                OutlinedTextField(
                    value = sets,
                    onValueChange = { sets = it.filter(Char::isDigit).take(2) },
                    label = { Text(stringResource(R.string.timer_custom_sets)) },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = setRest,
                    onValueChange = { setRest = it.filter(Char::isDigit).take(3) },
                    label = { Text(stringResource(R.string.timer_custom_set_rest_s)) },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                )
                OutlinedTextField(
                    value = edgeMm,
                    onValueChange = { edgeMm = it.filter(Char::isDigit).take(2) },
                    label = { Text(stringResource(R.string.timer_custom_edge_mm)) },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
            ) {
                TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
                    Text(stringResource(R.string.action_cancel))
                }
                Spacer(Modifier.width(8.dp))
                Button(
                    onClick = {
                        onSave(
                            name,
                            hang.toIntOrNull() ?: 7,
                            rest.toIntOrNull() ?: 3,
                            reps.toIntOrNull() ?: 6,
                            sets.toIntOrNull() ?: 4,
                            setRest.toIntOrNull() ?: 120,
                            edgeMm.toIntOrNull() ?: 20,
                        )
                    },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("btn_save_custom_protocol"),
                ) {
                    Text(stringResource(R.string.action_save))
                }
            }
            Spacer(Modifier.height(14.dp))
        }
    }
}
