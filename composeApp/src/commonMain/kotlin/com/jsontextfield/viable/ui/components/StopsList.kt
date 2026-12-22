package com.jsontextfield.viable.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.semantics.CollectionInfo
import androidx.compose.ui.semantics.CollectionItemInfo
import androidx.compose.ui.semantics.collectionInfo
import androidx.compose.ui.semantics.collectionItemInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.jsontextfield.viable.data.database.entities.Station
import com.jsontextfield.viable.replaceHtmlEntities
import com.jsontextfield.viable.ui.model.Alert
import com.jsontextfield.viable.ui.model.Stop
import com.jsontextfield.viable.ui.model.TimeFormat
import com.jsontextfield.viable.ui.model.Train
import com.jsontextfield.viable.ui.theme.ViableThemeDefaults
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import viable.composeapp.generated.resources.Res
import viable.composeapp.generated.resources.alerts
import viable.composeapp.generated.resources.arrived
import viable.composeapp.generated.resources.live
import viable.composeapp.generated.resources.loading_trains
import viable.composeapp.generated.resources.next_stop
import viable.composeapp.generated.resources.round_train_24
import viable.composeapp.generated.resources.stops
import viable.composeapp.generated.resources.stops_progress

internal fun stopListItemIndex(
    selectedTrain: Train?,
    alerts: List<Alert>,
    stops: List<Stop>,
    stationCode: String,
): Int? {
    val stopIndex = stops.indexOfFirst { it.code == stationCode }
    if (stopIndex < 0) return null

    var prefixItemsCount = 0
    if (selectedTrain != null && selectedTrain.totalStopsCount > 0) {
        prefixItemsCount += 1 // journey_summary
    }
    if (alerts.isNotEmpty()) {
        prefixItemsCount += 1 + alerts.size + 1 // alerts_header, alerts, alerts_spacer
    }
    prefixItemsCount += 1 // stops_header
    return prefixItemsCount + stopIndex
}

@Composable
fun StopsList(
    modifier: Modifier = Modifier,
    selectedTrain: Train? = null,
    selectedStation: Station? = null,
    timeFormat: TimeFormat = TimeFormat.RELATIVE,
    alerts: List<Alert> = emptyList(),
    stops: List<Stop> = emptyList(),
    listState: LazyListState = rememberLazyListState(),
    onItemClick: (Stop) -> Unit = {},
) {
    val startInset = WindowInsets.safeDrawing.asPaddingValues()
        .calculateStartPadding(LayoutDirection.Ltr)
    val bottomInset = WindowInsets.safeDrawing.asPaddingValues().calculateBottomPadding()

    if (stops.isEmpty() && alerts.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 32.dp),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                    modifier = Modifier.size(56.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            painter = painterResource(Res.drawable.round_train_24),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(28.dp),
                        )
                    }
                }
                Text(
                    text = stringResource(Res.string.loading_trains),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    strokeWidth = 2.5.dp,
                    strokeCap = StrokeCap.Round,
                )
            }
        }
        return
    }

    val nextStopCode = stops.firstOrNull { it.eta != "ARR" }?.code

    LazyColumn(
        modifier = modifier.semantics {
            collectionInfo = CollectionInfo(
                rowCount = stops.size + alerts.size,
                columnCount = 1,
            )
        },
        state = listState,
        contentPadding = PaddingValues(
            start = startInset + 12.dp,
            end = 12.dp,
            top = 12.dp,
            bottom = bottomInset + 96.dp,
        ),
    ) {
        if (selectedTrain != null && selectedTrain.totalStopsCount > 0) {
            item(key = "journey_summary") {
                TrainJourneySummaryCard(
                    train = selectedTrain,
                    modifier = Modifier.padding(bottom = 14.dp),
                )
            }
        }

        if (alerts.isNotEmpty()) {
            item(key = "alerts_header") {
                SectionHeader(
                    text = stringResource(Res.string.alerts),
                    count = alerts.size,
                    badgeContainerColor = MaterialTheme.colorScheme.errorContainer,
                    badgeContentColor = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.padding(start = 4.dp, top = 4.dp, bottom = 8.dp),
                )
            }
            itemsIndexed(alerts, key = { index, _ -> "alert_$index" }) { index, alert ->
                if (index > 0) {
                    Spacer(modifier = Modifier.height(8.dp))
                }
                AlertListItem(alert = alert)
            }
            item(key = "alerts_spacer") {
                Spacer(modifier = Modifier.height(14.dp))
            }
        }

        if (stops.isNotEmpty()) {
            item(key = "stops_header") {
                SectionHeader(
                    text = stringResource(Res.string.stops),
                    count = stops.size,
                    modifier = Modifier.padding(start = 4.dp, top = 2.dp, bottom = 6.dp),
                )
            }
            itemsIndexed(stops, key = { _, stop -> stop.code }) { index, stop ->
                StopListItem(
                    stop = stop,
                    timeFormat = timeFormat,
                    isSelected = stop.code == selectedStation?.code,
                    isNextStop = stop.code == nextStopCode,
                    isFirst = index == 0,
                    isLast = index == stops.lastIndex,
                    onClick = { onItemClick(stop) },
                    modifier = Modifier.semantics {
                        collectionItemInfo = CollectionItemInfo(
                            rowIndex = index + if (alerts.isNotEmpty()) alerts.size + 1 else 0,
                            columnIndex = 1,
                            rowSpan = 1,
                            columnSpan = 1,
                        )
                    },
                )
            }
        }
    }
}

@Composable
private fun TrainJourneySummaryCard(
    train: Train,
    modifier: Modifier = Modifier,
) {
    val progressTarget = if (train.totalStopsCount > 0) {
        train.completedStopsCount.toFloat() / train.totalStopsCount.toFloat()
    } else {
        0f
    }
    val animatedProgress by animateFloatAsState(
        targetValue = progressTarget.coerceIn(0f, 1f),
        animationSpec = tween(450),
    )

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    if (train.hasLocation) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = ViableThemeDefaults.extendedColors.onTime.colorContainer,
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .background(
                                            color = ViableThemeDefaults.extendedColors.liveDot,
                                            shape = CircleShape,
                                        ),
                                )
                                Text(
                                    text = stringResource(Res.string.live),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                    ),
                                    color = ViableThemeDefaults.extendedColors.onTime.onColorContainer,
                                )
                            }
                        }
                    }

                    val summaryText = when {
                        train.arrived == true -> stringResource(Res.string.arrived)
                        train.nextStop != null -> stringResource(
                            Res.string.next_stop,
                            train.nextStop.name.orEmpty(),
                            train.nextStop.eta.orEmpty().replaceHtmlEntities(),
                        )
                        else -> train.routeLabel
                    }
                    Text(
                        text = summaryText,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontFeatureSettings = "tnum",
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Text(
                    text = stringResource(
                        Res.string.stops_progress,
                        train.completedStopsCount,
                        train.totalStopsCount,
                    ),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFeatureSettings = "tnum",
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 8.dp),
                )
            }

            LinearProgressIndicator(
                progress = { animatedProgress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(50)),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                strokeCap = StrokeCap.Round,
            )
        }
    }
}
