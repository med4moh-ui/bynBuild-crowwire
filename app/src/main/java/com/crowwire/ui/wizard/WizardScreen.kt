package com.crowwire.ui.wizard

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.crowwire.ui.components.CrowChip
import com.crowwire.ui.components.GridBackground
import com.crowwire.ui.components.PrimaryButton
import com.crowwire.ui.theme.CrowWireColors

@Composable
fun WizardScreen(
    onBack: () -> Unit,
    onCreated: (String) -> Unit,
    viewModel: WizardViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    BackHandler { if (!viewModel.back()) onBack() }

    GridBackground {
        Column(Modifier.fillMaxSize().padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { if (!viewModel.back()) onBack() }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, "رجوع")
                }
                Text("مشروع جديد", style = MaterialTheme.typography.headlineMedium)
            }
            Spacer(Modifier.height(10.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                repeat(3) { index ->
                    Box(
                        Modifier
                            .weight(1f)
                            .height(4.dp)
                            .background(
                                if (index <= state.step) CrowWireColors.Cyan400 else CrowWireColors.Navy700,
                                RoundedCornerShape(2.dp)
                            )
                    )
                }
            }
            Spacer(Modifier.height(24.dp))
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                when (state.step) {
                    0 -> BasicStep(state, viewModel)
                    1 -> ContextStep(state, viewModel)
                    else -> StarterStep(state, viewModel)
                }
            }
            if (state.error != null) {
                Text(state.error!!, color = CrowWireColors.Red500, style = MaterialTheme.typography.bodySmall)
                Spacer(Modifier.height(8.dp))
            }
            PrimaryButton(
                text = if (state.step == 2) if (state.isSaving) "جارٍ الإنشاء..." else "إنشاء المشروع" else "التالي",
                enabled = state.canContinue && !state.isSaving,
                modifier = Modifier.fillMaxWidth(),
                onClick = {
                    if (state.step < 2) viewModel.next()
                    else viewModel.create(onCreated)
                }
            )
        }
    }
}

@Composable
private fun BasicStep(state: WizardUiState, vm: WizardViewModel) {
    Text("المعلومات الأساسية", style = MaterialTheme.typography.titleMedium)
    Spacer(Modifier.height(16.dp))
    OutlinedTextField(
        value = state.name,
        onValueChange = vm::updateName,
        label = { Text("اسم المشروع") },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        supportingText = { Text(if (state.name.trim().length < 2) "أدخل حرفين على الأقل" else "${state.name.length}/80") },
        colors = fieldColors()
    )
    Spacer(Modifier.height(12.dp))
    OutlinedTextField(
        value = state.description,
        onValueChange = vm::updateDescription,
        label = { Text("وصف مختصر") },
        modifier = Modifier.fillMaxWidth(),
        minLines = 3,
        supportingText = { Text("${state.description.length}/240") },
        colors = fieldColors()
    )
}

@Composable
private fun ContextStep(state: WizardUiState, vm: WizardViewModel) {
    Text("سياق التقنية", style = MaterialTheme.typography.titleMedium)
    Spacer(Modifier.height(16.dp))
    Text("التصنيف", color = CrowWireColors.TextSecondary)
    Spacer(Modifier.height(8.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf("E-Commerce", "Social & Auth", "Productivity").forEach {
            CrowChip(it, state.category == it) { vm.setCategory(it) }
        }
    }
    Spacer(Modifier.height(20.dp))
    Text("الاتصال", color = CrowWireColors.TextSecondary)
    Spacer(Modifier.height(8.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf("Offline-First", "Online / API").forEach {
            CrowChip(it, state.connectivity == it) { vm.setConnectivity(it) }
        }
    }
    Spacer(Modifier.height(20.dp))
    Text("التقنية", color = CrowWireColors.TextSecondary)
    Spacer(Modifier.height(8.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf("Jetpack Compose", "Flutter", "React Native").forEach {
            CrowChip(it, state.techStack == it) { vm.setTech(it) }
        }
    }
}

@Composable
private fun StarterStep(state: WizardUiState, vm: WizardViewModel) {
    Text("نقطة البداية", style = MaterialTheme.typography.titleMedium)
    Spacer(Modifier.height(8.dp))
    Text("اختر القوالب الأولية لشاشات المشروع.", color = CrowWireColors.TextSecondary)
    Spacer(Modifier.height(16.dp))
    listOf("Core" to "شاشتان مترابطتان: رئيسية + تفاصيل", "Blank" to "شاشة واحدة فارغة").forEach { (value, description) ->
        Column(
            Modifier
                .fillMaxWidth()
                .background(if (state.starter == value) CrowWireColors.Cyan500.copy(alpha = 0.12f) else CrowWireColors.Navy850, RoundedCornerShape(12.dp))
                .border(1.dp, if (state.starter == value) CrowWireColors.Cyan400 else CrowWireColors.Navy700, RoundedCornerShape(12.dp))
                .clickable { vm.setStarter(value) }
                .padding(16.dp)
        ) {
            Text(value, style = MaterialTheme.typography.titleMedium)
            Text(description, style = MaterialTheme.typography.bodySmall, color = CrowWireColors.TextSecondary)
        }
        Spacer(Modifier.height(10.dp))
    }
}

@Composable
private fun fieldColors() = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = CrowWireColors.Navy950,
    unfocusedContainerColor = CrowWireColors.Navy950,
    focusedBorderColor = CrowWireColors.Cyan400,
    unfocusedBorderColor = CrowWireColors.Navy700
)
