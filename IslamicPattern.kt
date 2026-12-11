package com.example.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.cos
import kotlin.math.sin

/**
 * Draws a subtle Islamic geometric 8-point star (Rub el Hizb) lattice pattern
 * across the background without obscuring foreground readability.
 */
@Composable
fun IslamicGeometricBackground(
    modifier: Modifier = Modifier,
    patternAlpha: Float = 0.06f,
    content: @Composable BoxScope.() -> Unit
) {
    val bgTop = MaterialTheme.colorScheme.background
    val bgBottom = MaterialTheme.colorScheme.surface
    val goldLine = LuxuryGold.copy(alpha = patternAlpha)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(bgTop, bgBottom, bgTop)
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cellSize = 68.dp.toPx()
            val cols = (size.width / cellSize).toInt() + 2
            val rows = (size.height / cellSize).toInt() + 2
            val r = cellSize * 0.38f

            for (row in 0..rows) {
                for (col in 0..cols) {
                    val cx = col * cellSize + if (row % 2 == 1) cellSize / 2f else 0f
                    val cy = row * cellSize
                    // Draw 8-point geometric star (two overlapping rotated squares)
                    val path1 = Path()
                    val path2 = Path()
                    for (i in 0 until 4) {
                        val a1 = Math.toRadians((i * 90.0))
                        val a2 = Math.toRadians((i * 90.0 + 45.0))
                        val x1 = cx + (r * cos(a1)).toFloat()
                        val y1 = cy + (r * sin(a1)).toFloat()
                        val x2 = cx + (r * cos(a2)).toFloat()
                        val y2 = cy + (r * sin(a2)).toFloat()
                        if (i == 0) {
                            path1.moveTo(x1, y1)
                            path2.moveTo(x2, y2)
                        } else {
                            path1.lineTo(x1, y1)
                            path2.lineTo(x2, y2)
                        }
                    }
                    path1.close()
                    path2.close()
                    drawPath(path1, color = goldLine, style = Stroke(width = 1.dp.toPx()))
                    drawPath(path2, color = goldLine, style = Stroke(width = 1.dp.toPx()))
                    drawCircle(color = goldLine, radius = r * 0.22f, center = Offset(cx, cy), style = Stroke(width = 0.8.dp.toPx()))
                }
            }
        }
        content()
    }
}

/**
 * Luxury dark-emerald rounded card with subtle gold border and soft ambient shadow.
 */
@Composable
fun LuxuryIslamicCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 20.dp,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    borderColor: Color = LuxuryGold.copy(alpha = 0.28f),
    elevation: Dp = 6.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier.shadow(
            elevation = elevation,
            shape = RoundedCornerShape(cornerRadius),
            ambientColor = Color.Black.copy(alpha = 0.45f),
            spotColor = LuxuryGold.copy(alpha = 0.2f)
        ),
        shape = RoundedCornerShape(cornerRadius),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = BorderStroke(1.dp, borderColor),
        content = content
    )
}
