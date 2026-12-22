package com.jsontextfield.viable.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.painterResource
import viable.composeapp.generated.resources.Res
import viable.composeapp.generated.resources.round_train_24

private val TrainGoldTop = Color(0xFFFFCF54)
private val TrainGoldBottom = Color(0xFFE5A91C)
private val TrainInk = Color(0xFF151922)
private val TrainLiveDot = Color(0xFF22C55E)

private val StationSlateTop = Color(0xFF28486B)
private val StationSlateBottom = Color(0xFF1A334E)
private val StationRingAccent = Color(0xFF93C5FD)

@Composable
fun TrainMapMarker(
    routeNumber: String,
    modifier: Modifier = Modifier,
) {
    val pillShape = RoundedCornerShape(50)
    val borderColor = Color.White

    Column(
        modifier = modifier.padding(horizontal = 4.dp, vertical = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .background(
                    color = Color.Black.copy(alpha = 0.24f),
                    shape = pillShape,
                )
                .padding(bottom = 2.dp)
                .clip(pillShape)
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(TrainGoldTop, TrainGoldBottom),
                    ),
                )
                .border(
                    width = 2.dp,
                    color = borderColor,
                    shape = pillShape,
                )
                .padding(
                    start = 7.dp,
                    end = if (routeNumber.isNotBlank()) 10.dp else 7.dp,
                    top = 5.dp,
                    bottom = 5.dp,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .background(color = TrainInk, shape = CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painter = painterResource(Res.drawable.round_train_24),
                        contentDescription = null,
                        tint = TrainGoldTop,
                        modifier = Modifier.size(14.dp),
                    )
                }

                if (routeNumber.isNotBlank()) {
                    Text(
                        text = routeNumber,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.sp,
                            letterSpacing = (-0.2).sp,
                            fontFeatureSettings = "tnum",
                        ),
                        color = TrainInk,
                        maxLines = 1,
                    )
                }

                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .background(color = TrainLiveDot, shape = CircleShape)
                        .border(width = 1.dp, color = TrainInk, shape = CircleShape),
                )
            }
        }

        MarkerPointer(
            fillColor = TrainGoldBottom,
            borderColor = borderColor,
            anchorDotColor = TrainInk,
            width = 16.dp,
            height = 10.dp,
            modifier = Modifier.offset(y = (-3).dp),
        )
    }
}

@Composable
fun StationMapMarker(
    stationCode: String,
    modifier: Modifier = Modifier,
) {
    val pillShape = RoundedCornerShape(50)
    val borderColor = Color.White

    Column(
        modifier = modifier.padding(horizontal = 4.dp, vertical = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .background(
                    color = Color.Black.copy(alpha = 0.24f),
                    shape = pillShape,
                )
                .padding(bottom = 2.dp)
                .clip(pillShape)
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(StationSlateTop, StationSlateBottom),
                    ),
                )
                .border(
                    width = 2.dp,
                    color = borderColor,
                    shape = pillShape,
                )
                .padding(
                    start = 8.dp,
                    end = if (stationCode.isNotBlank()) 10.dp else 8.dp,
                    top = 5.dp,
                    bottom = 5.dp,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Canvas(modifier = Modifier.size(12.dp)) {
                    val center = Offset(size.width / 2f, size.height / 2f)
                    drawCircle(
                        color = StationRingAccent,
                        radius = size.minDimension / 2f,
                        center = center,
                    )
                    drawCircle(
                        color = Color.White,
                        radius = size.minDimension * 0.26f,
                        center = center,
                    )
                }

                if (stationCode.isNotBlank()) {
                    Text(
                        text = stationCode,
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            letterSpacing = 0.5.sp,
                            fontFeatureSettings = "tnum",
                        ),
                        color = Color.White,
                        maxLines = 1,
                    )
                }
            }
        }

        MarkerPointer(
            fillColor = StationSlateBottom,
            borderColor = borderColor,
            anchorDotColor = StationRingAccent,
            width = 14.dp,
            height = 9.dp,
            modifier = Modifier.offset(y = (-3).dp),
        )
    }
}

@Composable
private fun MarkerPointer(
    fillColor: Color,
    borderColor: Color,
    anchorDotColor: Color,
    width: Dp,
    height: Dp,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier.size(width = width, height = height + 8.dp)) {
        val w = size.width
        val tipY = height.toPx()
        val centerX = w / 2f
        val halfBase = w * 0.42f

        // Soft ground shadow oval under anchor point
        drawOval(
            color = Color.Black.copy(alpha = 0.26f),
            topLeft = Offset(centerX - 5.dp.toPx(), tipY + 1.5.dp.toPx()),
            size = Size(10.dp.toPx(), 4.5.dp.toPx()),
        )

        // Seamless pointer triangle overlapping the pill's bottom border
        val triangleFill = Path().apply {
            moveTo(centerX - halfBase, 0f)
            lineTo(centerX, tipY)
            lineTo(centerX + halfBase, 0f)
            close()
        }
        drawPath(path = triangleFill, color = fillColor)

        val triangleStroke = Path().apply {
            moveTo(centerX - halfBase, 1.5.dp.toPx())
            lineTo(centerX, tipY)
            lineTo(centerX + halfBase, 1.5.dp.toPx())
        }
        drawPath(
            path = triangleStroke,
            color = borderColor,
            style = Stroke(
                width = 1.85.dp.toPx(),
                cap = StrokeCap.Round,
                join = StrokeJoin.Round,
            ),
        )

        // Crisp anchor target dot right at the map coordinate
        val dotCenter = Offset(centerX, tipY + 3.dp.toPx())
        drawCircle(
            color = borderColor,
            radius = 3.5.dp.toPx(),
            center = dotCenter,
        )
        drawCircle(
            color = anchorDotColor,
            radius = 2.dp.toPx(),
            center = dotCenter,
        )
    }
}
