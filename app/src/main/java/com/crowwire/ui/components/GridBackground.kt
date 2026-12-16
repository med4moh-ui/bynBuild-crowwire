package com.crowwire.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.crowwire.ui.theme.CrowWireColors

enum class GridDensity(val step: Float, val alpha: Float) {
    Normal(20f, 0.07f),
    Dense(10f, 0.12f),
    Off(0f, 0f)
}

@Composable
fun GridBackground(
    density: GridDensity = GridDensity.Normal,
    content: @Composable () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CrowWireColors.Navy900)
            .drawBehind {
                if (density == GridDensity.Off) return@drawBehind
                val step = density.step.dp.toPx()
                val color = CrowWireColors.Cyan400.copy(alpha = density.alpha)
                var x = 0f
                while (x <= size.width) {
                    drawLine(color, Offset(x, 0f), Offset(x, size.height), 1f)
                    x += step
                }
                var y = 0f
                while (y <= size.height) {
                    drawLine(color, Offset(0f, y), Offset(size.width, y), 1f)
                    y += step
                }
            }
    ) { content() }
}
