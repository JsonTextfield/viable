package com.jsontextfield.viable.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.jsontextfield.viable.replaceHtmlEntities
import com.jsontextfield.viable.ui.model.Stop
import com.jsontextfield.viable.ui.model.TimeFormat
import com.jsontextfield.viable.ui.theme.ViableThemeDefaults
import org.jetbrains.compose.resources.stringResource
import viable.composeapp.generated.resources.Res
import viable.composeapp.generated.resources.delayed_minutes
import viable.composeapp.generated.resources.departed
import viable.composeapp.generated.resources.early_minutes
import viable.composeapp.generated.resources.local_time
import viable.composeapp.generated.resources.next_label
import viable.composeapp.generated.resources.on_time

@Composable
fun StopListItem(
    stop: Stop,
    modifier: Modifier = Modifier,
    timeFormat: TimeFormat = TimeFormat.RELATIVE,
    isSelected: Boolean = false,
    isNextStop: Boolean = false,
    isFirst: Boolean = false,
    isLast: Boolean = false,
    onClick: () -> Unit = {},
) {
    val isDeparted = stop.eta == "ARR"
    val extendedColors = ViableThemeDefaults.extendedColors

    val cardContainerColor by animateColorAsState(
        targetValue = when {
            isSelected -> MaterialTheme.colorScheme.primaryContainer
                .copy(alpha = 0.72f)
                .compositeOver(MaterialTheme.colorScheme.surface)
            isDeparted -> MaterialTheme.colorScheme.surfaceContainerLow
                .copy(alpha = 0.65f)
                .compositeOver(MaterialTheme.colorScheme.surface)
            else -> MaterialTheme.colorScheme.surfaceContainerLowest
        },
        animationSpec = tween(220),
    )

    val cardBorderColor by animateColorAsState(
        targetValue = when {
            isSelected -> MaterialTheme.colorScheme.primary
            isNextStop -> MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
            isDeparted -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
            else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)
        },
        animationSpec = tween(220),
    )

    val primaryTextColor = when {
        isSelected -> MaterialTheme.colorScheme.onPrimaryContainer
        isDeparted -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f)
        else -> MaterialTheme.colorScheme.onSurface
    }

    val secondaryTextColor = when {
        isSelected -> MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
        isDeparted -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    val primaryTimeText = if (isDeparted) {
        null
    } else {
        when (timeFormat) {
            TimeFormat.TWELVE_HOUR -> stop.estimatedTwelveHourTime ?: stop.eta
            TimeFormat.TWENTY_FOUR_HOUR -> stop.estimatedTwentyFourHourTime ?: stop.eta
            TimeFormat.RELATIVE -> stop.eta
        }.orEmpty().replaceHtmlEntities()
    }

    val estimatedLocalTime = if (isDeparted) {
        null
    } else {
        when (timeFormat) {
            TimeFormat.TWELVE_HOUR -> stop.estimatedLocalTwelveHourTime
            TimeFormat.TWENTY_FOUR_HOUR -> stop.estimatedLocalTwentyFourHourTime
            TimeFormat.RELATIVE -> null
        }
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RouteTimelineRail(
            isFirst = isFirst,
            isLast = isLast,
            isDeparted = isDeparted,
            isNextStop = isNextStop,
            isSelected = isSelected,
            modifier = Modifier
                .width(34.dp)
                .fillMaxHeight(),
        )

        Surface(
            onClick = onClick,
            modifier = Modifier
                .weight(1f)
                .padding(vertical = 4.dp),
            shape = RoundedCornerShape(16.dp),
            color = cardContainerColor,
            shadowElevation = if (isNextStop || isSelected) 1.5.dp else 0.dp,
            border = BorderStroke(
                width = if (isSelected || isNextStop) 1.25.dp else 1.dp,
                color = cardBorderColor,
            ),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = stop.name.orEmpty(),
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = if (isNextStop || isSelected) {
                                    FontWeight.Bold
                                } else {
                                    FontWeight.SemiBold
                                },
                            ),
                            color = primaryTextColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        if (stop.code.isNotBlank()) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = if (isSelected) {
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
                                } else {
                                    MaterialTheme.colorScheme.surfaceContainerHigh
                                },
                            ) {
                                Text(
                                    text = stop.code,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.SemiBold,
                                        fontFeatureSettings = "tnum",
                                    ),
                                    color = if (isSelected) {
                                        MaterialTheme.colorScheme.onPrimaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                )
                            }
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        if (isNextStop && !isDeparted) {
                            StatusPill(
                                text = stringResource(Res.string.next_label),
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary,
                            )
                        }

                        if (isDeparted) {
                            StatusPill(
                                text = stringResource(Res.string.departed),
                                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        } else {
                            val diffMin = stop.diffMin
                            when {
                                diffMin == null -> Unit
                                diffMin > 0 -> StatusPill(
                                    text = stringResource(Res.string.delayed_minutes, diffMin),
                                    containerColor = extendedColors.delayed.colorContainer,
                                    contentColor = extendedColors.delayed.onColorContainer,
                                )
                                diffMin == 0 -> StatusPill(
                                    text = stringResource(Res.string.on_time),
                                    containerColor = extendedColors.onTime.colorContainer,
                                    contentColor = extendedColors.onTime.onColorContainer,
                                )
                                else -> StatusPill(
                                    text = stringResource(Res.string.early_minutes, -diffMin),
                                    containerColor = extendedColors.onTime.colorContainer,
                                    contentColor = extendedColors.onTime.onColorContainer,
                                )
                            }
                        }
                    }

                    estimatedLocalTime?.let { localTime ->
                        Text(
                            text = stringResource(Res.string.local_time, stop.name.orEmpty(), localTime),
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFeatureSettings = "tnum",
                            ),
                            color = secondaryTextColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                if (!primaryTimeText.isNullOrBlank()) {
                    Column(
                        horizontalAlignment = Alignment.End,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Text(
                            text = primaryTimeText,
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontFeatureSettings = "tnum",
                            ),
                            color = when {
                                isSelected -> MaterialTheme.colorScheme.onPrimaryContainer
                                isNextStop -> MaterialTheme.colorScheme.primary
                                else -> MaterialTheme.colorScheme.onSurface
                            },
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StatusPill(
    text: String,
    containerColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = containerColor,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.SemiBold,
                fontFeatureSettings = "tnum",
            ),
            color = contentColor,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
        )
    }
}

@Composable
private fun RouteTimelineRail(
    isFirst: Boolean,
    isLast: Boolean,
    isDeparted: Boolean,
    isNextStop: Boolean,
    isSelected: Boolean,
    modifier: Modifier = Modifier,
) {
    val activeTrackColor = MaterialTheme.colorScheme.primary
    val completedTrackColor = MaterialTheme.colorScheme.outlineVariant
    val nodeSurfaceColor = MaterialTheme.colorScheme.surfaceContainerLowest
    val haloColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)

    Canvas(modifier = modifier) {
        val centerX = size.width / 2f
        val centerY = size.height / 2f
        val trackWidth = 3.dp.toPx()

        if (!isFirst) {
            drawLine(
                color = if (isDeparted || isNextStop) completedTrackColor else activeTrackColor.copy(alpha = 0.7f),
                start = Offset(centerX, 0f),
                end = Offset(centerX, centerY),
                strokeWidth = trackWidth,
                cap = StrokeCap.Butt,
            )
        }

        if (!isLast) {
            drawLine(
                color = if (isDeparted) completedTrackColor else activeTrackColor.copy(alpha = 0.7f),
                start = Offset(centerX, centerY),
                end = Offset(centerX, size.height),
                strokeWidth = trackWidth,
                cap = StrokeCap.Butt,
            )
        }

        when {
            isNextStop -> {
                drawCircle(
                    color = haloColor,
                    radius = 11.dp.toPx(),
                    center = Offset(centerX, centerY),
                )
                drawCircle(
                    color = activeTrackColor,
                    radius = 6.5.dp.toPx(),
                    center = Offset(centerX, centerY),
                )
                drawCircle(
                    color = nodeSurfaceColor,
                    radius = 2.5.dp.toPx(),
                    center = Offset(centerX, centerY),
                )
            }
            isDeparted -> {
                drawCircle(
                    color = if (isSelected) activeTrackColor else completedTrackColor,
                    radius = 4.5.dp.toPx(),
                    center = Offset(centerX, centerY),
                )
            }
            else -> {
                val radius = if (isFirst || isLast || isSelected) 6.dp.toPx() else 5.dp.toPx()
                drawCircle(
                    color = if (isSelected) activeTrackColor else nodeSurfaceColor,
                    radius = radius,
                    center = Offset(centerX, centerY),
                )
                drawCircle(
                    color = activeTrackColor,
                    radius = radius,
                    center = Offset(centerX, centerY),
                    style = Stroke(width = 2.25.dp.toPx()),
                )
            }
        }
    }
}
