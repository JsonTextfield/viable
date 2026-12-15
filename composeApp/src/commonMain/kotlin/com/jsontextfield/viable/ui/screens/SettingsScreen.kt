package com.jsontextfield.viable.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jsontextfield.viable.ui.model.ContrastMode
import com.jsontextfield.viable.ui.model.ThemeMode
import com.jsontextfield.viable.ui.model.TimeFormat
import com.jsontextfield.viable.ui.model.rememberAppVersion
import com.jsontextfield.viable.ui.viewmodels.SettingsViewModel
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import viable.composeapp.generated.resources.Res
import viable.composeapp.generated.resources.appearance
import viable.composeapp.generated.resources.back
import viable.composeapp.generated.resources.contrast
import viable.composeapp.generated.resources.round_arrow_back_24
import viable.composeapp.generated.resources.settings
import viable.composeapp.generated.resources.theme
import viable.composeapp.generated.resources.time_format
import viable.composeapp.generated.resources.version

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    settingsViewModel: SettingsViewModel = koinViewModel<SettingsViewModel>(),
    onBackPressed: () -> Unit = {},
) {
    val uiState by settingsViewModel.uiState.collectAsStateWithLifecycle()
    val appVersion = rememberAppVersion()

    Scaffold(topBar = {
        TopAppBar(title = {
            Text(stringResource(Res.string.settings))
        }, navigationIcon = {
            IconButton(onClick = onBackPressed) {
                Icon(
                    painterResource(Res.drawable.round_arrow_back_24),
                    contentDescription = stringResource(Res.string.back),
                )
            }
        })
    }) {
        Column(
            modifier = Modifier.fillMaxSize().padding(it)
                .verticalScroll(rememberScrollState())
        ) {
            SettingsSectionHeader(stringResource(Res.string.appearance))
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
            ) {
                ThemeSection(
                    theme = uiState.theme,
                    onItemSelected = settingsViewModel::setTheme,
                    modifier = Modifier.weight(1f)
                )
                ContrastSection(
                    contrast = uiState.contrast,
                    onItemSelected = settingsViewModel::setContrast,
                    modifier = Modifier.weight(1f)
                )
            }
            HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp))
            TimeFormatSection(
                timeFormat = uiState.timeFormat,
                onItemSelected = settingsViewModel::setTimeFormat,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
            )
            Text(
                text = stringResource(
                    Res.string.version,
                    appVersion.versionName,
                    appVersion.buildNumber
                ),
                style = MaterialTheme.typography.labelSmall,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 32.dp)
            )
        }
    }
}

@Composable
private fun ThemeSection(
    theme: ThemeMode,
    onItemSelected: (ThemeMode) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.selectableGroup()) {
        Text(
            text = stringResource(Res.string.theme),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        ThemeMode.entries.forEach { mode ->
            SettingsOption(
                text = stringResource(mode.key),
                selected = mode == theme,
                onClick = { onItemSelected(mode) }
            )
        }
    }
}

@Composable
private fun ContrastSection(
    contrast: ContrastMode,
    onItemSelected: (ContrastMode) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.selectableGroup()) {
        Text(
            text = stringResource(Res.string.contrast),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        ContrastMode.entries.forEach { mode ->
            SettingsOption(
                text = stringResource(mode.key),
                selected = mode == contrast,
                onClick = { onItemSelected(mode) }
            )
        }
    }
}

@Composable
private fun TimeFormatSection(
    timeFormat: TimeFormat,
    onItemSelected: (TimeFormat) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.selectableGroup()) {
        Text(
            text = stringResource(Res.string.time_format),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        TimeFormat.entries.forEach { format ->
            SettingsOption(
                text = stringResource(format.key),
                selected = format == timeFormat,
                onClick = { onItemSelected(format) }
            )
        }
    }
}

@Composable
private fun SettingsSectionHeader(
    text: String,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth().padding(16.dp)) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(8.dp))
        HorizontalDivider()
    }
}

@Composable
private fun SettingsOption(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .selectable(
                selected = selected,
                onClick = onClick,
                role = Role.RadioButton
            )
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(
            selected = selected,
            onClick = null,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodyLarge
        )
    }
}
