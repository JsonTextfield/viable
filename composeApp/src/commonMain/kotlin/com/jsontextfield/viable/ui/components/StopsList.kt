package com.jsontextfield.viable.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.semantics.CollectionInfo
import androidx.compose.ui.semantics.CollectionItemInfo
import androidx.compose.ui.semantics.collectionInfo
import androidx.compose.ui.semantics.collectionItemInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.jsontextfield.viable.data.database.entities.Station
import com.jsontextfield.viable.ui.model.Alert
import com.jsontextfield.viable.ui.model.Stop
import com.jsontextfield.viable.ui.model.TimeFormat
import org.jetbrains.compose.resources.stringResource
import viable.composeapp.generated.resources.Res
import viable.composeapp.generated.resources.alerts
import viable.composeapp.generated.resources.stops

@Composable
fun StopsList(
    modifier: Modifier = Modifier,
    selectedStation: Station? = null,
    timeFormat: TimeFormat = TimeFormat.RELATIVE,
    alerts: List<Alert> = emptyList(),
    stops: List<Stop> = emptyList(),
    listState: LazyListState = rememberLazyListState(),
    onItemClick: (Stop) -> Unit = {},
) {
    LazyColumn(
        modifier = modifier.semantics {
            collectionInfo = CollectionInfo(
                rowCount = stops.size + alerts.size,
                columnCount = 1
            )
        },
        state = listState,
        contentPadding = PaddingValues(
            bottom = WindowInsets.safeDrawing.asPaddingValues().calculateBottomPadding() + 100.dp
        )
    ) {
        if (alerts.isNotEmpty()) {
            item {
                SectionHeader(
                    stringResource(Res.string.alerts), modifier = Modifier
                        .padding(12.dp)
                        .padding(
                            start = WindowInsets.safeDrawing.asPaddingValues()
                                .calculateStartPadding(LayoutDirection.Ltr),
                        )
                )
            }
            itemsIndexed(alerts, key = { index, alert -> index }) { index, alert ->
                if (index > 0) {
                    Spacer(modifier = Modifier.size(4.dp))
                }
                AlertListItem(
                    alert,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.errorContainer)
                        .padding(12.dp),
                )
            }
        }
        if (stops.isNotEmpty()) {
            item {
                SectionHeader(
                    stringResource(Res.string.stops), modifier = Modifier
                        .padding(12.dp)
                        .padding(
                            start = WindowInsets.safeDrawing.asPaddingValues()
                                .calculateStartPadding(LayoutDirection.Ltr),
                        )
                )
            }
            itemsIndexed(stops, key = { _, stop -> stop.code }) { index, stop ->
                StopListItem(
                    stop,
                    timeFormat = timeFormat,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 80.dp)
                        .background(
                            if (stop.code == selectedStation?.code) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surface
                            }
                        )
                        .alpha(if (stop.eta != "ARR") 1f else 0.5f)
                        .clickable { onItemClick(stop) }
                        .padding(12.dp)
                        .semantics {
                            collectionItemInfo = CollectionItemInfo(
                                rowIndex = index + if (alerts.isNotEmpty()) alerts.size + 1 else 0,
                                columnIndex = 1,
                                rowSpan = 1,
                                columnSpan = 1,
                            )
                        },
                    isSelected = stop.code == selectedStation?.code,
                )
            }
        }
    }
}
