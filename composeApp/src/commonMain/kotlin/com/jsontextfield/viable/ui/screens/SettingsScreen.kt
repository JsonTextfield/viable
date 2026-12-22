package com.jsontextfield.viable.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jsontextfield.viable.ui.model.ContrastMode
import com.jsontextfield.viable.ui.model.ThemeMode
import com.jsontextfield.viable.ui.model.TimeFormat
import com.jsontextfield.viable.ui.model.rememberAppVersion
import com.jsontextfield.viable.ui.theme.ViableThemeDefaults
import com.jsontextfield.viable.ui.viewmodels.SettingsViewModel
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import viable.composeapp.generated.resources.Res
import viable.composeapp.generated.resources.appearance
import viable.composeapp.generated.resources.back
import viable.composeapp.generated.resources.contrast
import viable.composeapp.generated.resources.on_time
import viable.composeapp.generated.resources.preferences
import viable.composeapp.generated.resources.round_arrow_back_24
import viable.composeapp.generated.resources.round_palette_24
import viable.composeapp.generated.resources.round_schedule_24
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

    Scaffold(
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                ),
                title = {
                    Text(
                        text = stringResource(Res.string.settings),
                        style = MaterialTheme.typography.titleLarge,
                    )
                },
                navigationIcon = {
                    Surface(
                        onClick = onBackPressed,
                        modifier = Modifier
                            .padding(start = 12.dp, end = 4.dp)
                            .size(40.dp),
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(
                            width = 1.dp,
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
                        ),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                painter = painterResource(Res.drawable.round_arrow_back_24),
                                contentDescription = stringResource(Res.string.back),
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                },
            )
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                SettingsGroupCard(
                    iconRes = Res.drawable.round_palette_24,
                    title = stringResource(Res.string.appearance),
                ) {
                    LiveStylePreviewBanner(timeFormat = uiState.timeFormat)

                    Spacer(modifier = Modifier.height(16.dp))

                    ThemeSection(
                        theme = uiState.theme,
                        onItemSelected = settingsViewModel::setTheme,
                    )

                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 16.dp),
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
                    )

                    ContrastSection(
                        contrast = uiState.contrast,
                        onItemSelected = settingsViewModel::setContrast,
                    )
                }

                SettingsGroupCard(
                    iconRes = Res.drawable.round_schedule_24,
                    title = stringResource(Res.string.preferences),
                ) {
                    TimeFormatSection(
                        timeFormat = uiState.timeFormat,
                        onItemSelected = settingsViewModel::setTimeFormat,
                    )
                }

                Spacer(modifier = Modifier.weight(1f, fill = true))

                Text(
                    text = stringResource(
                        Res.string.version,
                        appVersion.versionName,
                        appVersion.buildNumber,
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                )
            }
        }
    }
}

@Composable
private fun LiveStylePreviewBanner(
    timeFormat: TimeFormat,
    modifier: Modifier = Modifier,
) {
    val sampleEta = when (timeFormat) {
        TimeFormat.RELATIVE -> "14 min"
        TimeFormat.TWELVE_HOUR -> "2:45 p.m."
        TimeFormat.TWENTY_FOUR_HOUR -> "14:45"
    }
    val extendedColors = ViableThemeDefaults.extendedColors

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.primary,
            ) {
                Text(
                    text = "64",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Bold,
                        fontFeatureSettings = "tnum",
                    ),
                    color = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Text(
                    text = "Toronto → Montréal",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .background(extendedColors.liveDot, CircleShape),
                    )
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = extendedColors.onTime.colorContainer,
                    ) {
                        Text(
                            text = stringResource(Res.string.on_time),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.SemiBold,
                            ),
                            color = extendedColors.onTime.onColorContainer,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                        )
                    }
                }
            }
            Text(
                text = sampleEta,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontFeatureSettings = "tnum",
                ),
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

@Composable
private fun SettingsGroupCard(
    iconRes: DrawableResource,
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest,
        border = BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f),
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.padding(bottom = 14.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                    modifier = Modifier.size(34.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            painter = painterResource(iconRes),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            content()
        }
    }
}

@Composable
private fun ThemeSection(
    theme: ThemeMode,
    onItemSelected: (ThemeMode) -> Unit,
    modifier: Modifier = Modifier,
) {
    SettingsSegmentedSection(
        title = stringResource(Res.string.theme),
        options = ThemeMode.entries,
        selectedOption = theme,
        labelRes = { it.key },
        onItemSelected = onItemSelected,
        modifier = modifier,
    )
}

@Composable
private fun ContrastSection(
    contrast: ContrastMode,
    onItemSelected: (ContrastMode) -> Unit,
    modifier: Modifier = Modifier,
) {
    SettingsSegmentedSection(
        title = stringResource(Res.string.contrast),
        options = ContrastMode.entries,
        selectedOption = contrast,
        labelRes = { it.key },
        onItemSelected = onItemSelected,
        modifier = modifier,
    )
}

@Composable
private fun TimeFormatSection(
    timeFormat: TimeFormat,
    onItemSelected: (TimeFormat) -> Unit,
    modifier: Modifier = Modifier,
) {
    SettingsSegmentedSection(
        title = stringResource(Res.string.time_format),
        options = TimeFormat.entries,
        selectedOption = timeFormat,
        labelRes = { it.key },
        onItemSelected = onItemSelected,
        modifier = modifier,
    )
}

@Composable
private fun <T> SettingsSegmentedSection(
    title: String,
    options: List<T>,
    selectedOption: T,
    labelRes: (T) -> StringResource,
    onItemSelected: (T) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 10.dp),
        )
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            options.forEachIndexed { index, option ->
                SegmentedButton(
                    shape = SegmentedButtonDefaults.itemShape(
                        index = index,
                        count = options.size,
                    ),
                    colors = SegmentedButtonDefaults.colors(
                        activeContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        activeContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        activeBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f),
                        inactiveContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        inactiveContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        inactiveBorderColor = MaterialTheme.colorScheme.outlineVariant,
                    ),
                    onClick = { onItemSelected(option) },
                    selected = option == selectedOption,
                    label = {
                        Text(
                            text = stringResource(labelRes(option)),
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    },
                )
            }
        }
    }
}
