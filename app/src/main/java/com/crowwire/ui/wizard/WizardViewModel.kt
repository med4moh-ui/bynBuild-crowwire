package com.crowwire.ui.wizard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.crowwire.data.repository.ProjectRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class WizardUiState(
    val step: Int = 0,
    val name: String = "",
    val description: String = "",
    val category: String = "E-Commerce",
    val connectivity: String = "Offline-First",
    val techStack: String = "Jetpack Compose",
    val starter: String = "Core",
    val isSaving: Boolean = false,
    val error: String? = null
) {
    val canContinue: Boolean
        get() = when (step) {
            0 -> name.trim().length >= 2
            else -> true
        }
}

@HiltViewModel
class WizardViewModel @Inject constructor(
    private val repository: ProjectRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(WizardUiState())
    val uiState: StateFlow<WizardUiState> = _uiState.asStateFlow()

    fun updateName(value: String) = _uiState.update { it.copy(name = value.take(80), error = null) }
    fun updateDescription(value: String) = _uiState.update { it.copy(description = value.take(240)) }
    fun setCategory(value: String) = _uiState.update { it.copy(category = value) }
    fun setConnectivity(value: String) = _uiState.update { it.copy(connectivity = value) }
    fun setTech(value: String) = _uiState.update { it.copy(techStack = value) }
    fun setStarter(value: String) = _uiState.update { it.copy(starter = value) }

    fun next() = _uiState.update {
        if (it.step < 2 && it.canContinue) it.copy(step = it.step + 1) else it
    }

    fun back(): Boolean {
        val current = _uiState.value.step
        if (current == 0) return false
        _uiState.update { it.copy(step = current - 1) }
        return true
    }

    fun create(onCreated: (String) -> Unit) {
        val state = _uiState.value
        if (!state.canContinue || state.isSaving) return
        _uiState.update { it.copy(isSaving = true, error = null) }
        viewModelScope.launch {
            runCatching {
                repository.createProject(
                    name = state.name,
                    description = state.description,
                    category = state.category,
                    connectivity = state.connectivity,
                    techStack = state.techStack,
                    starter = state.starter
                )
            }.onSuccess { project ->
                _uiState.update { it.copy(isSaving = false) }
                onCreated(project.id)
            }.onFailure { error ->
                _uiState.update { it.copy(isSaving = false, error = error.message ?: "تعذر إنشاء المشروع") }
            }
        }
    }
}
