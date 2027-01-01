package com.android.axion.axpcmode.ui.components.taskbar

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun TaskbarBatteryIcon(
    level: Int,
    isCharging: Boolean,
    modifier: Modifier = Modifier,
    showPercentage: Boolean = true,
    contentColor: Color = MaterialTheme.colorScheme.onSurface,
) {
    val onFillColor = if (contentColor.luminance() > 0.5f) Color.Black else Color.White
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height
            val strokeWidth = 1.dp.toPx()
            val cornerRadius = 3.dp.toPx()

            drawRoundRect(
                color = contentColor,
                size = Size(width - 3.5.dp.toPx(), height),
                cornerRadius = CornerRadius(cornerRadius),
                style = Stroke(strokeWidth),
            )

            drawRoundRect(
                color = contentColor,
                topLeft = Offset(width - 3.dp.toPx(), height / 4),
                size = Size(3.dp.toPx(), height / 2),
                cornerRadius = CornerRadius(1.dp.toPx()),
            )

            val fillPadding = strokeWidth + 1.dp.toPx()
            val maxFillWidth = width - 3.5.dp.toPx() - (fillPadding * 2)
            val fillWidth = maxFillWidth * (level.coerceIn(0, 100) / 100f)

            if (fillWidth > 0) {
                drawRoundRect(
                    color =
                        if (isCharging) Color(0xFF4CAF50)
                        else if (level <= 15) Color(0xFFF44336) else contentColor,
                    topLeft = Offset(fillPadding, fillPadding),
                    size = Size(fillWidth, height - (fillPadding * 2)),
                    cornerRadius = CornerRadius(1.dp.toPx()),
                )
            }
        }

        if (showPercentage) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.padding(end = 3.5.dp),
            ) {
                Text(
                    text = if (level >= 0) "$level" else "",
                    style =
                        MaterialTheme.typography.labelSmall.copy(
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            lineHeight = 9.sp,
                            letterSpacing = (-0.5).sp,
                        ),
                    color = if (level > 55 || isCharging) onFillColor else contentColor,
                )
                if (isCharging) {
                    Spacer(modifier = Modifier.width(1.dp))
                    Canvas(modifier = Modifier.size(7.dp, 11.dp)) {
                        val w = size.width
                        val h = size.height
                        val path =
                            Path().apply {
                                moveTo(w * 0.75f, h * 0.05f)
                                lineTo(w * 0.1f, h * 0.55f)
                                lineTo(w * 0.55f, h * 0.55f)
                                lineTo(w * 0.25f, h * 0.95f)
                                lineTo(w * 0.9f, h * 0.45f)
                                lineTo(w * 0.45f, h * 0.45f)
                                close()
                            }
                        drawPath(path, color = onFillColor)
                    }
                }
            }
        }
    }
}

@Composable
fun VerticalBatteryBar(
    level: Int,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.onSurface,
) {
    Canvas(modifier = modifier) {
        val strokeWidth = 1.dp.toPx()
        val width = size.width
        val height = size.height

        drawRect(
            color = color.copy(alpha = 0.3f),
            style = Stroke(width = strokeWidth),
            size = Size(width, height),
            topLeft = Offset.Zero,
        )

        val fillHeight = (height - (2 * strokeWidth)) * (level / 100f)
        val fillTop = height - strokeWidth - fillHeight

        if (level > 0) {
            drawRect(
                color = color,
                topLeft = Offset(strokeWidth, fillTop),
                size = Size(width - (2 * strokeWidth), fillHeight),
            )
        }
    }
}
