package com.crowwire.ui.editor

import android.graphics.Color.parseColor
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.crowwire.data.local.entity.Align as CrowAlign
import com.crowwire.data.local.entity.ComponentEntity
import com.crowwire.data.local.entity.ComponentType
import com.crowwire.data.local.entity.ScreenEntity
import com.crowwire.ui.components.GridBackground
import com.crowwire.ui.theme.CrowWireColors

@Composable
fun EditorScreen(
    onBack: () -> Unit,
    onPreview: () -> Unit,
    onFlow: () -> Unit,
    onExport: () -> Unit,
    viewModel: EditorViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showAdd by remember { mutableStateOf(false) }
    var pendingDeleteScreen by remember { mutableStateOf<ScreenEntity?>(null) }

    Scaffold(containerColor = Color.Transparent) { padding ->
        GridBackground {
            Column(Modifier.fillMaxSize().padding(padding)) {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "رجوع") }
                    Column(Modifier.weight(1f)) {
                        Text(state.project?.name ?: "المحرر", style = MaterialTheme.typography.titleMedium, maxLines = 1)
                        Text("${state.screens.size} شاشات", style = MaterialTheme.typography.labelSmall, color = CrowWireColors.TextMuted)
                    }
                    IconButton(onClick = onPreview) { Icon(Icons.Default.PlayArrow, "معاينة", tint = CrowWireColors.Cyan400) }
                    IconButton(onClick = onFlow) { Icon(Icons.Default.Share, "مخطط التدفق", tint = CrowWireColors.Cyan400) }
                    IconButton(onClick = onExport) { Icon(Icons.Default.Download, "تصدير", tint = CrowWireColors.Cyan400) }
                    TextButton(onClick = { showAdd = true }, enabled = state.selectedScreenId != null) {
                        Icon(Icons.Default.Add, null, tint = CrowWireColors.Cyan400)
                        Text("عنصر", color = CrowWireColors.Cyan400)
                    }
                }
                HorizontalDivider(color = CrowWireColors.Navy700)
                if (state.isLoading) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = CrowWireColors.Cyan400) }
                } else if (state.error != null) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text(state.error!!, color = CrowWireColors.Red500) }
                } else {
                    ScreenTabs(
                        screens = state.screens,
                        selectedId = state.selectedScreenId,
                        onSelect = viewModel::selectScreen,
                        onAdd = viewModel::addScreen,
                        onDelete = { pendingDeleteScreen = it }
                    )
                    Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
                        Column(Modifier.verticalScroll(rememberScrollState()).padding(vertical = 14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            PhonePreview(
                                components = state.components,
                                selectedId = state.selectedComponentId,
                                onSelect = viewModel::selectComponent
                            )
                            Spacer(Modifier.height(12.dp))
                            Text("اضغط على عنصر لتعديله • التغييرات تُحفظ تلقائياً", style = MaterialTheme.typography.labelSmall, color = CrowWireColors.TextMuted)
                        }
                    }
                    Inspector(
                        component = state.components.find { it.id == state.selectedComponentId },
                        onLabel = viewModel::updateLabel,
                        onAlign = viewModel::updateAlign,
                        onRadius = viewModel::updateRadius,
                        onDelete = viewModel::deleteComponent
                    )
                }
            }
        }
    }

    if (showAdd) {
        AlertDialog(
            onDismissRequest = { showAdd = false },
            title = { Text("إضافة عنصر") },
            text = {
                Column {
                    ComponentType.entries.forEach { type ->
                        Text(
                            text = when (type) {
                                ComponentType.BUTTON -> "زر"
                                ComponentType.INPUT -> "حقل إدخال"
                                ComponentType.CARD -> "بطاقة"
                                ComponentType.HEADER -> "عنوان"
                                ComponentType.IMAGE -> "صورة"
                            },
                            modifier = Modifier.fillMaxWidth().clickable {
                                viewModel.addComponent(type); showAdd = false
                            }.padding(vertical = 14.dp),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            },
            confirmButton = {},
            dismissButton = { TextButton(onClick = { showAdd = false }) { Text("إلغاء") } }
        )
    }

    pendingDeleteScreen?.let { screen ->
        AlertDialog(
            onDismissRequest = { pendingDeleteScreen = null },
            title = { Text("حذف الشاشة") },
            text = { Text("سيتم حذف «${screen.titleAr}» وكل عناصرها.") },
            confirmButton = {
                TextButton(onClick = { viewModel.deleteScreen(screen.id); pendingDeleteScreen = null }) {
                    Text("حذف", color = CrowWireColors.Red500)
                }
            },
            dismissButton = { TextButton(onClick = { pendingDeleteScreen = null }) { Text("إلغاء") } }
        )
    }
}

@Composable
private fun ScreenTabs(
    screens: List<ScreenEntity>,
    selectedId: String?,
    onSelect: (String) -> Unit,
    onAdd: () -> Unit,
    onDelete: (ScreenEntity) -> Unit
) {
    LazyRow(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        items(screens, key = { it.id }) { screen ->
            val selected = screen.id == selectedId
            Row(
                modifier = Modifier
                    .background(if (selected) CrowWireColors.Cyan500.copy(alpha = 0.16f) else CrowWireColors.Navy850, RoundedCornerShape(8.dp))
                    .border(1.dp, if (selected) CrowWireColors.Cyan400 else CrowWireColors.Navy700, RoundedCornerShape(8.dp))
                    .clickable { onSelect(screen.id) }
                    .padding(start = 12.dp, top = 7.dp, bottom = 7.dp, end = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(screen.titleAr, style = MaterialTheme.typography.bodySmall)
                if (selected) {
                    IconButton(onClick = { onDelete(screen) }, modifier = Modifier.size(30.dp)) {
                        Icon(Icons.Default.Delete, "حذف الشاشة", tint = CrowWireColors.TextMuted, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
        item {
            AssistChip(
                onClick = onAdd,
                label = { Text("+ شاشة") },
                border = androidx.compose.foundation.BorderStroke(1.dp, CrowWireColors.Navy700)
            )
        }
    }
}

@Composable
private fun PhonePreview(
    components: List<ComponentEntity>,
    selectedId: String?,
    onSelect: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .width(248.dp)
            .background(CrowWireColors.Navy950, RoundedCornerShape(28.dp))
            .border(2.dp, CrowWireColors.Cyan400, RoundedCornerShape(28.dp))
            .padding(14.dp)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("9:41", style = MaterialTheme.typography.labelSmall, color = CrowWireColors.TextSecondary)
            Text("CrowWire", style = MaterialTheme.typography.labelSmall, color = CrowWireColors.Cyan400)
        }
        HorizontalDivider(Modifier.padding(vertical = 8.dp), color = CrowWireColors.Navy700)
        if (components.isEmpty()) {
            Box(Modifier.fillMaxWidth().height(260.dp), contentAlignment = Alignment.Center) {
                Text("أضف عنصراً للبدء", color = CrowWireColors.TextMuted, style = MaterialTheme.typography.bodySmall)
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                components.forEach { component ->
                    ComponentView(component, selected = component.id == selectedId) { onSelect(component.id) }
                }
                Spacer(Modifier.height(120.dp))
            }
        }
    }
}

@Composable
private fun ComponentView(component: ComponentEntity, selected: Boolean, onClick: () -> Unit) {
    val shape = RoundedCornerShape(component.radius.dp)
    val bg = remember(component.color) { runCatching { Color(parseColor(component.color)) }.getOrDefault(CrowWireColors.Navy800) }
    val fg = remember(component.textColor) { runCatching { Color(parseColor(component.textColor)) }.getOrDefault(CrowWireColors.TextPrimary) }
    val alignment = when (component.align) {
        CrowAlign.START -> Alignment.Start
        CrowAlign.CENTER -> Alignment.CenterHorizontally
        CrowAlign.END -> Alignment.End
    }
    val height = when (component.type) {
        ComponentType.HEADER -> 44.dp
        ComponentType.BUTTON -> 44.dp
        ComponentType.INPUT -> 46.dp
        ComponentType.CARD -> 78.dp
        ComponentType.IMAGE -> 96.dp
    }
    Column(Modifier.fillMaxWidth(), horizontalAlignment = alignment) {
        Box(
            modifier = Modifier
                .fillMaxWidth(if (component.type == ComponentType.BUTTON) 0.72f else 1f)
                .height(height)
                .background(if (component.type == ComponentType.IMAGE) CrowWireColors.GridBg else bg, shape)
                .border(
                    if (component.type == ComponentType.IMAGE) 1.dp else 0.dp,
                    if (component.type == ComponentType.IMAGE) CrowWireColors.Cyan400 else Color.Transparent,
                    shape
                )
                .clickable(onClick = onClick)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            contentAlignment = when (component.type) {
                ComponentType.HEADER -> Alignment.CenterStart
                ComponentType.BUTTON -> Alignment.Center
                else -> Alignment.TopStart
            }
        ) {
            Text(
                text = when (component.type) {
                    ComponentType.INPUT -> "⌕  ${component.label}"
                    ComponentType.IMAGE -> "[ صورة 16:9 ]"
                    else -> component.label
                },
                color = fg,
                fontSize = if (component.type == ComponentType.HEADER) 15.sp else 12.sp,
                fontWeight = if (component.type == ComponentType.HEADER) FontWeight.Bold else FontWeight.Normal,
                textAlign = if (component.type == ComponentType.BUTTON) TextAlign.Center else TextAlign.Start
            )
        }
    }
    if (selected) {
        Box(
            Modifier
                .fillMaxWidth(if (component.type == ComponentType.BUTTON) 0.72f else 1f)
                .height(2.dp)
                .background(CrowWireColors.Cyan400)
        )
    }
}

@Composable
private fun Inspector(
    component: ComponentEntity?,
    onLabel: (String) -> Unit,
    onAlign: (CrowAlign) -> Unit,
    onRadius: (Int) -> Unit,
    onDelete: (String) -> Unit
) {
    Column(
        Modifier
            .fillMaxWidth()
            .background(CrowWireColors.Navy850, RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
            .border(1.dp, CrowWireColors.Navy700, RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
            .padding(14.dp)
    ) {
        if (component == null) {
            Text("اختر عنصراً لعرض خصائصه", style = MaterialTheme.typography.bodySmall, color = CrowWireColors.TextMuted)
            Spacer(Modifier.height(8.dp))
        } else {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("خصائص العنصر", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                IconButton(onClick = { onDelete(component.id) }) {
                    Icon(Icons.Default.Delete, "حذف العنصر", tint = CrowWireColors.Red500)
                }
            }
            OutlinedTextField(
                value = component.label,
                onValueChange = onLabel,
                label = { Text("النص") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = CrowWireColors.Navy950,
                    unfocusedContainerColor = CrowWireColors.Navy950
                )
            )
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("المحاذاة", style = MaterialTheme.typography.bodySmall, color = CrowWireColors.TextSecondary)
                CrowAlign.entries.forEach { align ->
                    AssistChip(
                        onClick = { onAlign(align) },
                        label = { Text(if (align == CrowAlign.START) "بداية" else if (align == CrowAlign.CENTER) "وسط" else "نهاية") },
                        border = androidx.compose.foundation.BorderStroke(1.dp, if (component.align == align) CrowWireColors.Cyan400 else CrowWireColors.Navy700)
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("الاستدارة", style = MaterialTheme.typography.bodySmall, color = CrowWireColors.TextSecondary)
                listOf(0, 10, 14, 28).forEach { radius ->
                    AssistChip(
                        onClick = { onRadius(radius) },
                        label = { Text("$radius") },
                        border = androidx.compose.foundation.BorderStroke(1.dp, if (component.radius == radius) CrowWireColors.Cyan400 else CrowWireColors.Navy700)
                    )
                }
            }
        }
    }
}
