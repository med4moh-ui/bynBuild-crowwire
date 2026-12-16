package com.crowwire.ui.flow

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.crowwire.data.local.entity.ScreenEntity
import com.crowwire.ui.theme.CrowWireColors

private const val NODE_W = 132f
private const val NODE_H = 68f

@Composable
fun FlowScreen(
    onBack: () -> Unit,
    onExport: () -> Unit,
    viewModel: FlowViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showValidation by remember { mutableStateOf(false) }
    val density = LocalDensity.current

    Scaffold(containerColor = CrowWireColors.Navy900) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "رجوع") }
                Column(Modifier.weight(1f)) {
                    Text("مخطط التطبيق", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "${state.screens.size} شاشات • ${state.edges.size} روابط",
                        style = MaterialTheme.typography.labelSmall,
                        color = CrowWireColors.TextMuted
                    )
                }
                TextButton(onClick = onExport) { Text("تصدير", color = CrowWireColors.Cyan400) }
            }
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AssistChip(onClick = { viewModel.setFilter(FlowFilter.ALL) }, label = { Text("الكل") }, border = chipBorder(state.filter == FlowFilter.ALL))
                AssistChip(onClick = { viewModel.setFilter(FlowFilter.USER) }, label = { Text("مستخدم") }, border = chipBorder(state.filter == FlowFilter.USER))
                AssistChip(onClick = { viewModel.setFilter(FlowFilter.API) }, label = { Text("API") }, border = chipBorder(state.filter == FlowFilter.API))
                AssistChip(
                    onClick = { viewModel.setFilter(FlowFilter.WARNINGS) },
                    label = { Text("تحذيرات: ${state.isolated.size}") },
                    border = chipBorder(state.filter == FlowFilter.WARNINGS)
                )
            }
            if (state.isLoading) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = CrowWireColors.Cyan400) }
            } else if (state.error != null) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text(state.error!!, color = CrowWireColors.Red500) }
            } else {
                val h = rememberScrollState()
                val v = rememberScrollState()
                Box(
                    Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .background(CrowWireColors.GridBg)
                        .horizontalScroll(h)
                        .verticalScroll(v)
                ) {
                    Box(Modifier.size(1120.dp, 620.dp)) {
                        Canvas(Modifier.fillMaxSize()) {
                            val scale = this.density
                            state.visibleEdges.forEach { edge ->
                                val from = state.screens.find { it.id == edge.from } ?: return@forEach
                                val to = state.screens.find { it.id == edge.to } ?: return@forEach
                                val start = Offset((from.x + NODE_W) * scale, (from.y + NODE_H / 2) * scale)
                                val end = Offset(to.x * scale, (to.y + NODE_H / 2) * scale)
                                val dx = (end.x - start.x).coerceAtLeast(50f) * 0.55f
                                val path = Path().apply {
                                    moveTo(start.x, start.y)
                                    cubicTo(start.x + dx, start.y, end.x - dx, end.y, end.x, end.y)
                                }
                                drawPath(path, CrowWireColors.Cyan400, style = Stroke(width = 2.2f * scale))
                                val angle = kotlin.math.atan2(end.y - start.y, end.x - start.x)
                                val size = 7f * scale
                                val a1 = angle + 2.5f
                                val a2 = angle - 2.5f
                                val arrow = Path().apply {
                                    moveTo(end.x, end.y)
                                    lineTo(end.x + size * kotlin.math.cos(a1), end.y + size * kotlin.math.sin(a1))
                                    lineTo(end.x + size * kotlin.math.cos(a2), end.y + size * kotlin.math.sin(a2))
                                    close()
                                }
                                drawPath(arrow, CrowWireColors.Cyan400)
                            }
                        }
                        state.screens.forEach { screen ->
                            FlowNode(
                                screen = screen,
                                selectedForConnect = state.connectFrom == screen.id,
                                isolated = screen.id in state.isolated,
                                onClick = {
                                    if (state.connectFrom != null) viewModel.quickConnectTap(screen.id)
                                },
                                onDrag = { dx, dy ->
                                    viewModel.moveScreen(screen.id, dx / density.density, dy / density.density)
                                },
                                onDragEnd = { viewModel.persistPosition(screen.id) }
                            )
                        }
                    }
                }
                Row(
                    Modifier.fillMaxWidth().padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = viewModel::addScreen) {
                        Icon(Icons.Default.Add, null)
                        Text("شاشة")
                    }
                    TextButton(onClick = { viewModel.quickConnectTap(state.screens.firstOrNull()?.id ?: return@TextButton) }) {
                        Icon(Icons.Default.Add, null)
                        Text(if (state.connectFrom == null) "ربط سريع" else "اختر الهدف")
                    }
                    Spacer(Modifier.weight(1f))
                    TextButton(onClick = { showValidation = true }) {
                        Icon(Icons.Default.CheckCircle, null, tint = CrowWireColors.Emerald500)
                        Text("تحقق", color = CrowWireColors.Emerald500)
                    }
                }
            }
        }
    }

    if (showValidation) {
        AlertDialog(
            onDismissRequest = { showValidation = false },
            icon = {
                Icon(
                    if (state.isolated.isEmpty()) Icons.Default.CheckCircle else Icons.Default.Warning,
                    null,
                    tint = if (state.isolated.isEmpty()) CrowWireColors.Emerald500 else CrowWireColors.Amber400
                )
            },
            title = { Text(if (state.isolated.isEmpty()) "المخطط سليم" else "شاشات معزولة") },
            text = {
                Text(
                    if (state.isolated.isEmpty()) "كل الشاشات مرتبطة بمسار واضح."
                    else "هذه الشاشات لا تملك أي رابط: " + state.screens.filter { it.id in state.isolated }.joinToString { it.titleAr }
                )
            },
            confirmButton = { TextButton(onClick = { showValidation = false }) { Text("حسناً") } }
        )
    }
}

@Composable
private fun FlowNode(
    screen: ScreenEntity,
    selectedForConnect: Boolean,
    isolated: Boolean,
    onClick: () -> Unit,
    onDrag: (Float, Float) -> Unit,
    onDragEnd: () -> Unit
) {
    val border = when {
        selectedForConnect -> CrowWireColors.Cyan400
        isolated -> CrowWireColors.Amber400
        else -> CrowWireColors.Navy700
    }
    Box(
        Modifier
            .offset(x = screen.x.dp, y = screen.y.dp)
            .size(NODE_W.dp, NODE_H.dp)
            .background(CrowWireColors.Navy850, RoundedCornerShape(12.dp))
            .border(if (isolated || selectedForConnect) 2.dp else 1.dp, border, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .pointerInput(screen.id) {
                detectDragGestures(
                    onDragEnd = onDragEnd,
                    onDrag = { change, amount ->
                        change.consume()
                        onDrag(amount.x, amount.y)
                    }
                )
            }
            .padding(10.dp)
    ) {
        Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center) {
            Text(screen.titleAr, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
            Text(screen.title, style = MaterialTheme.typography.labelSmall, color = CrowWireColors.TextMuted)
        }
    }
}

@Composable
private fun chipBorder(selected: Boolean) = androidx.compose.foundation.BorderStroke(
    1.dp,
    if (selected) CrowWireColors.Cyan400 else CrowWireColors.Navy700
)
