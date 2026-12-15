package com.jsontextfield.viable.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jsontextfield.viable.ui.model.ContrastMode
import com.jsontextfield.viable.ui.model.ThemeMode
import com.jsontextfield.viable.ui.model.TimeFormat
import com.jsontextfield.viable.ui.model.rememberAppVersion
import com.jsontextfield.viable.ui.viewmodels.SettingsViewModel
import org.jetbrains.compose.resources.StringResource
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
            ThemeSection(
                theme = uiState.theme,
                onItemSelected = settingsViewModel::setTheme,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            ContrastSection(
                contrast = uiState.contrast,
                onItemSelected = settingsViewModel::setContrast,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
            )
            HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp))
            TimeFormatSection(
                timeFormat = uiState.timeFormat,
                onItemSelected = settingsViewModel::setTimeFormat,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
            )
            HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp))
            Text(
                text = stringResource(
                    Res.string.version,
                    appVersion.versionName,
                    appVersion.buildNumber
                ),
                style = MaterialTheme.typography.labelSmall,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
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
    SettingsSegmentedSection(
        title = stringResource(Res.string.theme),
        options = ThemeMode.entries,
        selectedOption = theme,
        labelRes = { it.key },
        onItemSelected = onItemSelected,
        modifier = modifier
    )
}

@Composable
private fun ContrastSection(
    contrast: ContrastMode,
    onItemSelected: (ContrastMode) -> Unit,
    modifier: Modifier = Modifier
) {
    SettingsSegmentedSection(
        title = stringResource(Res.string.contrast),
        options = ContrastMode.entries,
        selectedOption = contrast,
        labelRes = { it.key },
        onItemSelected = onItemSelected,
        modifier = modifier
    )
}

@Composable
private fun TimeFormatSection(
    timeFormat: TimeFormat,
    onItemSelected: (TimeFormat) -> Unit,
    modifier: Modifier = Modifier
) {
    SettingsSegmentedSection(
        title = stringResource(Res.string.time_format),
        options = TimeFormat.entries,
        selectedOption = timeFormat,
        labelRes = { it.key },
        onItemSelected = onItemSelected,
        modifier = modifier
    )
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
private fun <T> SettingsSegmentedSection(
    title: String,
    options: List<T>,
    selectedOption: T,
    labelRes: (T) -> StringResource,
    onItemSelected: (T) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            options.forEachIndexed { index, option ->
                SegmentedButton(
                    shape = SegmentedButtonDefaults.itemShape(
                        index = index,
                        count = options.size
                    ),
                    onClick = { onItemSelected(option) },
                    selected = option == selectedOption,
                    label = {
                        Text(
                            text = stringResource(labelRes(option)),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                )
            }
        }
    }
}
