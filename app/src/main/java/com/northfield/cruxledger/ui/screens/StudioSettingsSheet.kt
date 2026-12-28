package com.northfield.cruxledger.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.unit.dp
import com.northfield.cruxledger.BuildConfig
import com.northfield.cruxledger.R
import com.northfield.cruxledger.data.local.UserSettings
import com.northfield.cruxledger.domain.model.AppTier
import com.northfield.cruxledger.domain.model.CloudSyncState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudioSettingsSheet(
    settings: UserSettings,
    activeTier: AppTier,
    cloudSyncState: CloudSyncState,
    onToggleDynamicColor: (Boolean) -> Unit,
    onToggleAudioCues: (Boolean) -> Unit,
    onToggleKeepScreenOn: (Boolean) -> Unit,
    onBodyWeightChange: (Float) -> Unit,
    onToggleProPreview: (Boolean) -> Unit,
    onExportCsv: () -> Unit,
    onExportJson: () -> Unit,
    onImportJson: (Uri) -> Unit,
    onExportPdf: () -> Unit,
    onGoogleSignIn: () -> Unit,
    onSyncNow: () -> Unit,
    onSignOut: () -> Unit,
    onOpenPaywall: () -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var weightInput by remember {
        mutableStateOf(settings.bodyWeightKg.toInt().toString())
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) onImportJson(uri)
    }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 10.dp)
                .semantics { testTagsAsResourceId = true }
                .testTag("studio_settings_sheet"),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = stringResource(R.string.settings_title),
                style = MaterialTheme.typography.headlineMedium,
            )

            Text(
                text = stringResource(R.string.settings_section_appearance),
                style = MaterialTheme.typography.titleMedium,
            )
            SettingSwitchRow(
                label = stringResource(R.string.settings_dynamic_color),
                checked = settings.dynamicColorEnabled,
                onCheckedChange = onToggleDynamicColor,
                tag = "switch_dynamic_color",
            )
            SettingSwitchRow(
                label = stringResource(R.string.settings_audio_cues),
                checked = settings.audioCuesEnabled,
                onCheckedChange = onToggleAudioCues,
                tag = "switch_audio_cues",
            )
            SettingSwitchRow(
                label = stringResource(R.string.settings_keep_screen_on),
                checked = settings.keepScreenOn,
                onCheckedChange = onToggleKeepScreenOn,
                tag = "switch_keep_screen_on",
            )

            OutlinedTextField(
                value = weightInput,
                onValueChange = { raw ->
                    val clean = raw.filter { it.isDigit() }.take(3)
                    weightInput = clean
                    val parsed = clean.toFloatOrNull()
                    if (parsed != null && parsed >= 35f) {
                        onBodyWeightChange(parsed)
                    }
                },
                label = { Text(stringResource(R.string.settings_body_weight)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )

            HorizontalDivider()

            Text(
                text = stringResource(R.string.settings_section_export),
                style = MaterialTheme.typography.titleMedium,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = onExportCsv,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("btn_export_csv"),
                ) {
                    Text(stringResource(R.string.settings_export_csv))
                }
                OutlinedButton(
                    onClick = onExportJson,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("btn_export_json"),
                ) {
                    Text(stringResource(R.string.settings_export_json))
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = { importLauncher.launch(arrayOf("application/json", "text/plain")) },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("btn_import_json"),
                ) {
                    Text(stringResource(R.string.settings_import_json))
                }
                Button(
                    onClick = {
                        if (activeTier == AppTier.PRO) onExportPdf() else onOpenPaywall()
                    },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("btn_export_pdf"),
                ) {
                    Text(stringResource(R.string.settings_export_pdf))
                }
            }

            HorizontalDivider()

            Text(
                text = stringResource(R.string.settings_section_cloud),
                style = MaterialTheme.typography.titleMedium,
            )
            if (cloudSyncState.signedInUid == null) {
                Text(
                    text = cloudSyncState.statusMessage
                        ?: stringResource(R.string.settings_cloud_signed_out),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                OutlinedButton(
                    onClick = onGoogleSignIn,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("btn_cloud_sign_in"),
                ) {
                    Text(stringResource(R.string.settings_cloud_sign_in))
                }
            } else {
                Text(
                    text = cloudSyncState.signedInEmail ?: cloudSyncState.signedInUid,
                    style = MaterialTheme.typography.bodyMedium,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = onSyncNow,
                        enabled = !cloudSyncState.isSyncing,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp),
                    ) {
                        Text(stringResource(R.string.settings_cloud_sync_now))
                    }
                    OutlinedButton(
                        onClick = onSignOut,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp),
                    ) {
                        Text(stringResource(R.string.settings_cloud_sign_out))
                    }
                }
            }

            HorizontalDivider()

            Text(
                text = stringResource(R.string.settings_section_qa),
                style = MaterialTheme.typography.titleMedium,
            )
            SettingSwitchRow(
                label = stringResource(R.string.settings_pro_preview_toggle),
                checked = settings.proPreviewOverride,
                onCheckedChange = onToggleProPreview,
                tag = "switch_pro_preview",
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                TextButton(
                    onClick = {
                        runCatching {
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(BuildConfig.PRIVACY_POLICY_URL))
                            context.startActivity(intent)
                        }
                    },
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Text(stringResource(R.string.settings_privacy_policy))
                }
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("btn_close_settings"),
                ) {
                    Text(stringResource(R.string.action_close))
                }
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun SettingSwitchRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    tag: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp),
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(tag),
        )
    }
}
