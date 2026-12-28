package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.core.engine.Localization
import com.example.core.model.AppLanguage
import com.example.core.model.GameCatalog
import com.example.core.model.ThemeMode
import com.example.ui.MindVerseUiState
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.RoseError
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(
    state: MindVerseUiState,
    onUpdateProfile: (String, Int) -> Unit,
    onThemeChange: (ThemeMode) -> Unit,
    onLanguageChange: (AppLanguage) -> Unit,
    onSoundChange: (Boolean) -> Unit,
    onMusicChange: (Boolean) -> Unit,
    onHapticsChange: (Boolean) -> Unit,
    onExportJson: suspend () -> String,
    onImportJson: (String, String, String) -> Unit,
    onMessage: (String) -> Unit,
    onResetAll: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val lang = state.settings.language
    val strings = Localization.strings(lang)

    var nameInput by remember(state.profile.name) { mutableStateOf(state.profile.name) }
    var avatarInput by remember(state.profile.avatarId) { mutableIntStateOf(state.profile.avatarId) }
    var showResetDialog by remember { mutableStateOf(false) }

    // Zero-permission Android document picker for local backup & restore
    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                try {
                    val json = onExportJson()
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(json.toByteArray(Charsets.UTF_8))
                    }
                    onMessage(strings.backupSuccess)
                } catch (_: Throwable) {
                    onMessage(strings.backupError)
                }
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                try {
                    val json = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                    if (json != null) onImportJson(json, strings.restoreSuccess, strings.backupError)
                    else onMessage(strings.backupError)
                } catch (_: Throwable) {
                    onMessage(strings.backupError)
                }
            }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("settings_screen"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Text(strings.navSettings, style = MaterialTheme.typography.headlineLarge)
        }

        // Local Profile Card
        item {
            SettingsCard(title = strings.profile) {
                OutlinedTextField(
                    value = nameInput,
                    onValueChange = { if (it.length <= 24) nameInput = it },
                    label = { Text(strings.displayName) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().testTag("profile_name_input"),
                )
                Text(strings.avatar, style = MaterialTheme.typography.labelLarge)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    GameCatalog.avatars.take(6).forEach { av ->
                        val selected = av.id == avatarInput
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHighest)
                                .clickable { avatarInput = av.id },
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = av.symbol,
                                style = MaterialTheme.typography.titleLarge,
                                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }
                Button(
                    onClick = {
                        onUpdateProfile(nameInput, avatarInput)
                        onMessage(strings.save)
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.align(Alignment.End).testTag("save_profile_button"),
                ) { Text(strings.save) }
            }
        }

        // Appearance & Language
        item {
            SettingsCard(title = strings.appearance) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        ThemeMode.DARK to strings.themeDark,
                        ThemeMode.LIGHT to strings.themeLight,
                        ThemeMode.SYSTEM to strings.themeSystem,
                    ).forEach { (mode, lbl) ->
                        FilterChip(
                            selected = state.settings.themeMode == mode,
                            onClick = { onThemeChange(mode) },
                            label = { Text(lbl) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Text(strings.language, style = MaterialTheme.typography.labelLarge)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AppLanguage.entries.forEach { l ->
                        FilterChip(
                            selected = state.settings.language == l,
                            onClick = { onLanguageChange(l) },
                            label = { Text(l.label) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }

        // Audio & Haptics
        item {
            SettingsCard(title = strings.audioHaptics) {
                ToggleRow(strings.soundEffects, state.settings.soundEnabled, onSoundChange)
                ToggleRow(strings.backgroundMusic, state.settings.musicEnabled, onMusicChange)
                ToggleRow(strings.hapticFeedback, state.settings.hapticsEnabled, onHapticsChange)
            }
        }

        // Offline Privacy & Backup/Restore
        item {
            SettingsCard(title = strings.dataPrivacy) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = EmeraldSuccess.copy(alpha = 0.12f),
                ) {
                    Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(Icons.Filled.Shield, contentDescription = null, tint = EmeraldSuccess)
                        Text(strings.offlineNotice, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                    }
                }
                OutlinedButton(
                    onClick = { exportLauncher.launch("mindverse_backup.json") },
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("export_backup_button"),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Icon(Icons.Filled.UploadFile, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(strings.exportBackup)
                }
                OutlinedButton(
                    onClick = { importLauncher.launch(arrayOf("application/json", "*/*")) },
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("import_backup_button"),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Icon(Icons.Filled.Download, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(strings.importBackup)
                }
                TextButton(
                    onClick = { showResetDialog = true },
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("reset_data_button"),
                ) {
                    Icon(Icons.Filled.DeleteForever, contentDescription = null, tint = RoseError)
                    Spacer(Modifier.width(8.dp))
                    Text(strings.resetAllData, color = RoseError)
                }
            }
        }
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text(strings.resetConfirmTitle) },
            text = { Text(strings.resetConfirmMsg) },
            confirmButton = {
                TextButton(onClick = {
                    showResetDialog = false
                    onResetAll()
                }) { Text(strings.confirm, color = RoseError) }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) { Text(strings.cancel) }
            }
        )
    }
}

@Composable
private fun SettingsCard(title: String, content: @Composable ColumnScope.() -> Unit) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            content = {
                Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                content()
            },
        )
    }
}

@Composable
private fun ToggleRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge)
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
