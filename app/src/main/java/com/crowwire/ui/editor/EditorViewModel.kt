package com.crowwire.ui.editor

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.crowwire.data.local.entity.Align
import com.crowwire.data.local.entity.ComponentEntity
import com.crowwire.data.local.entity.ComponentType
import com.crowwire.data.local.entity.ProjectEntity
import com.crowwire.data.local.entity.ScreenEntity
import com.crowwire.data.repository.ProjectRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class EditorUiState(
    val project: ProjectEntity? = null,
    val screens: List<ScreenEntity> = emptyList(),
    val selectedScreenId: String? = null,
    val components: List<ComponentEntity> = emptyList(),
    val selectedComponentId: String? = null,
    val isLoading: Boolean = true,
    val error: String? = null
)

@HiltViewModel
class EditorViewModel @Inject constructor(
    private val repository: ProjectRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val projectId: String = savedStateHandle.get<String>("projectId").orEmpty()
    private val _uiState = MutableStateFlow(EditorUiState())
    val uiState: StateFlow<EditorUiState> = _uiState.asStateFlow()
    private var componentJob: Job? = null

    init {
        if (projectId.isBlank()) {
            _uiState.update { it.copy(isLoading = false, error = "معرّف المشروع غير صالح") }
        } else {
            load()
        }
    }

    private fun load() = viewModelScope.launch {
        runCatching { repository.getProject(projectId) }
            .onSuccess { project ->
                if (project == null) {
                    _uiState.update { it.copy(isLoading = false, error = "المشروع غير موجود") }
                    return@onSuccess
                }
                _uiState.update { it.copy(project = project) }
                repository.observeScreens(projectId).collect { screens ->
                    val selected = _uiState.value.selectedScreenId
                        ?.takeIf { id -> screens.any { it.id == id } }
                        ?: screens.firstOrNull()?.id
                    _uiState.update {
                        it.copy(
                            screens = screens,
                            selectedScreenId = selected,
                            isLoading = false,
                            selectedComponentId = it.selectedComponentId?.takeIf { id -> it.components.any { c -> c.id == id } }
                        )
                    }
                    selected?.let(::observeComponents)
                }
            }
            .onFailure { error ->
                _uiState.update { it.copy(isLoading = false, error = error.message ?: "تعذر تحميل المشروع") }
            }
    }

    private fun observeComponents(screenId: String) {
        componentJob?.cancel()
        componentJob = viewModelScope.launch {
            repository.observeComponents(screenId).collect { components ->
                _uiState.update { it.copy(components = components) }
            }
        }
    }

    fun selectScreen(screenId: String) {
        _uiState.update { it.copy(selectedScreenId = screenId, selectedComponentId = null) }
        observeComponents(screenId)
    }

    fun selectComponent(componentId: String?) = _uiState.update { it.copy(selectedComponentId = componentId) }

    fun addScreen() = viewModelScope.launch {
        runCatching { repository.addScreen(projectId) }
            .onSuccess { screenId ->
                _uiState.update { it.copy(selectedScreenId = screenId, selectedComponentId = null) }
                observeComponents(screenId)
            }
    }

    fun deleteScreen(screenId: String) = viewModelScope.launch {
        runCatching { repository.deleteScreen(screenId) }
    }

    fun addComponent(type: ComponentType) {
        val screenId = _uiState.value.selectedScreenId ?: return
        viewModelScope.launch { runCatching { repository.addComponent(screenId, type) } }
    }

    fun deleteComponent(componentId: String) = viewModelScope.launch {
        runCatching { repository.deleteComponent(componentId) }
            .onSuccess { _uiState.update { it.copy(selectedComponentId = null) } }
    }

    fun updateLabel(value: String) {
        val state = _uiState.value
        val component = state.components.find { it.id == state.selectedComponentId } ?: return
        viewModelScope.launch { repository.updateComponent(component.copy(label = value.take(80))) }
    }

    fun updateAlign(align: Align) {
        val state = _uiState.value
        val component = state.components.find { it.id == state.selectedComponentId } ?: return
        viewModelScope.launch { repository.updateComponent(component.copy(align = align)) }
    }

    fun updateRadius(radius: Int) {
        val state = _uiState.value
        val component = state.components.find { it.id == state.selectedComponentId } ?: return
        viewModelScope.launch { repository.updateComponent(component.copy(radius = radius.coerceIn(0, 28))) }
    }
}
