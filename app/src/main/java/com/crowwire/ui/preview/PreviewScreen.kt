package com.crowwire.ui.preview

import android.graphics.Color.parseColor
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.crowwire.data.local.entity.ComponentEntity
import com.crowwire.data.local.entity.ComponentType
import com.crowwire.ui.components.GridBackground
import com.crowwire.ui.theme.CrowWireColors

@Composable
fun PreviewScreen(
    onClose: () -> Unit,
    viewModel: PreviewViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    BackHandler { if (!viewModel.goBack()) onClose() }

    Column(Modifier.fillMaxSize().background(CrowWireColors.Navy900)) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onClose) { Icon(Icons.Default.Close, "إغلاق المعاينة") }
            Column(Modifier.weight(1f)) {
                Text(state.project?.name ?: "معاينة", style = MaterialTheme.typography.titleMedium)
                Text("المعاينة التفاعلية", style = MaterialTheme.typography.labelSmall, color = CrowWireColors.TextMuted)
            }
            TextButton(onClick = { viewModel.goBack() }, enabled = state.canGoBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, null)
                Text("رجوع")
            }
        }
        if (state.isLoading) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = CrowWireColors.Cyan400) }
        } else if (state.error != null) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text(state.error!!, color = CrowWireColors.Red500) }
        } else if (state.currentScreen == null) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("لا توجد شاشات للمعاينة", color = CrowWireColors.TextSecondary) }
        } else {
            GridBackground {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(
                        Modifier
                            .width(286.dp)
                            .height(570.dp)
                            .background(CrowWireColors.Navy950, RoundedCornerShape(30.dp))
                            .border(2.dp, CrowWireColors.Cyan400, RoundedCornerShape(30.dp))
                            .padding(16.dp)
                    ) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("9:41", style = MaterialTheme.typography.labelSmall, color = CrowWireColors.TextSecondary)
                            Text(state.currentScreen!!.title, style = MaterialTheme.typography.labelSmall, color = CrowWireColors.Cyan400)
                        }
                        HorizontalDivider(Modifier.padding(vertical = 10.dp), color = CrowWireColors.Navy700)
                        Column(
                            Modifier.weight(1f).verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(9.dp)
                        ) {
                            state.components.forEach { component ->
                                PreviewComponent(component) { viewModel.handle(component) }
                            }
                        }
                        HorizontalDivider(color = CrowWireColors.Navy700)
                        Row(Modifier.fillMaxWidth().padding(top = 10.dp), horizontalArrangement = Arrangement.SpaceAround) {
                            Text("الرئيسية", style = MaterialTheme.typography.labelSmall, color = CrowWireColors.Cyan400)
                            Text("استكشاف", style = MaterialTheme.typography.labelSmall, color = CrowWireColors.TextMuted)
                            Text("الحساب", style = MaterialTheme.typography.labelSmall, color = CrowWireColors.TextMuted)
                        }
                    }
                    if (state.apiLoading) {
                        Box(
                            Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.45f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                CircularProgressIndicator(color = CrowWireColors.Cyan400)
                                Spacer(Modifier.height(10.dp))
                                Text("محاكاة طلب API...", color = CrowWireColors.TextPrimary)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PreviewComponent(component: ComponentEntity, onClick: () -> Unit) {
    val bg = remember(component.color) { runCatching { Color(parseColor(component.color)) }.getOrDefault(CrowWireColors.Navy800) }
    val fg = remember(component.textColor) { runCatching { Color(parseColor(component.textColor)) }.getOrDefault(CrowWireColors.TextPrimary) }
    val shape = RoundedCornerShape(component.radius.dp)
    val height = when (component.type) {
        ComponentType.HEADER -> 46.dp
        ComponentType.BUTTON -> 46.dp
        ComponentType.INPUT -> 48.dp
        ComponentType.CARD -> 84.dp
        ComponentType.IMAGE -> 104.dp
    }
    val horizontal = when (component.align.name) {
        "START" -> Alignment.Start
        "END" -> Alignment.End
        else -> Alignment.CenterHorizontally
    }
    Column(Modifier.fillMaxWidth(), horizontalAlignment = horizontal) {
        Box(
            Modifier
                .fillMaxWidth(if (component.type == ComponentType.BUTTON) 0.74f else 1f)
                .height(height)
                .background(if (component.type == ComponentType.IMAGE) CrowWireColors.GridBg else bg, shape)
                .border(
                    if (component.type == ComponentType.IMAGE) 1.dp else 0.dp,
                    if (component.type == ComponentType.IMAGE) CrowWireColors.Cyan400 else Color.Transparent,
                    shape
                )
                .clickable(onClick = onClick)
                .padding(horizontal = 12.dp, vertical = 9.dp),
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
                fontSize = if (component.type == ComponentType.HEADER) 16.sp else 12.sp,
                fontWeight = if (component.type == ComponentType.HEADER) FontWeight.Bold else FontWeight.Normal,
                textAlign = if (component.type == ComponentType.BUTTON) TextAlign.Center else TextAlign.Start
            )
        }
    }
}
