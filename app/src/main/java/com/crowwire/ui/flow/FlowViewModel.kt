package com.crowwire.ui.flow

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.crowwire.data.local.entity.ComponentEntity
import com.crowwire.data.local.entity.ProjectEntity
import com.crowwire.data.local.entity.ScreenEntity
import com.crowwire.data.repository.ProjectRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class FlowFilter { ALL, USER, API, WARNINGS }

data class FlowEdge(val from: String, val to: String, val isApi: Boolean = false)

data class FlowUiState(
    val project: ProjectEntity? = null,
    val screens: List<ScreenEntity> = emptyList(),
    val components: List<ComponentEntity> = emptyList(),
    val filter: FlowFilter = FlowFilter.ALL,
    val connectFrom: String? = null,
    val isLoading: Boolean = true,
    val error: String? = null
) {
    val edges: List<FlowEdge>
        get() = components.mapNotNull { component ->
            component.targetScreenId?.takeIf { component.actionType.name == "SCREEN" }
                ?.let { FlowEdge(component.screenId, it) }
        }.distinctBy { it.from to it.to }

    val isolated: Set<String>
        get() {
            if (screens.size < 2) return emptySet()
            val linked = edges.flatMap { listOf(it.from, it.to) }.toSet()
            return screens.map { it.id }.filterNot { it in linked }.toSet()
        }

    val visibleEdges: List<FlowEdge>
        get() = when (filter) {
            FlowFilter.ALL -> edges
            FlowFilter.USER -> edges.filterNot { it.isApi }
            FlowFilter.API -> edges.filter { it.isApi }
            FlowFilter.WARNINGS -> edges.filter { it.from in isolated || it.to in isolated }
        }
}

@HiltViewModel
class FlowViewModel @Inject constructor(
    private val repository: ProjectRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {
    private val projectId: String = savedStateHandle.get<String>("projectId").orEmpty()
    private val _uiState = MutableStateFlow(FlowUiState())
    val uiState: StateFlow<FlowUiState> = _uiState.asStateFlow()

    init {
        if (projectId.isBlank()) {
            _uiState.update { it.copy(isLoading = false, error = "معرّف المشروع غير صالح") }
        } else {
            viewModelScope.launch {
                runCatching { repository.getProject(projectId) }
                    .onSuccess { project ->
                        if (project == null) {
                            _uiState.update { it.copy(isLoading = false, error = "المشروع غير موجود") }
                        } else {
                            _uiState.update { it.copy(project = project) }
                            repository.observeScreens(projectId).collect { screens ->
                                _uiState.update { it.copy(screens = screens, isLoading = false) }
                            }
                        }
                    }
                    .onFailure { _uiState.update { it.copy(isLoading = false, error = it.message) } }
                repository.observeAllComponents(projectId).collect { components ->
                    _uiState.update { it.copy(components = components) }
                }
            }
        }
    }

    fun setFilter(filter: FlowFilter) = _uiState.update { it.copy(filter = filter) }

    fun moveScreen(id: String, dx: Float, dy: Float) = _uiState.update { state ->
        state.copy(screens = state.screens.map {
            if (it.id == id) it.copy(x = (it.x + dx).coerceIn(0f, 1040f), y = (it.y + dy).coerceIn(0f, 580f)) else it
        })
    }

    fun persistPosition(screenId: String) {
        val screen = _uiState.value.screens.find { it.id == screenId } ?: return
        viewModelScope.launch { repository.updateScreenPosition(screenId, screen.x, screen.y) }
    }

    fun quickConnectTap(screenId: String) {
        val state = _uiState.value
        val first = state.connectFrom
        if (first == null) {
            _uiState.update { it.copy(connectFrom = screenId) }
        } else if (first == screenId) {
            _uiState.update { it.copy(connectFrom = null) }
        } else {
            viewModelScope.launch {
                runCatching { repository.addConnection(first, screenId) }
                _uiState.update { it.copy(connectFrom = null) }
            }
        }
    }

    fun addScreen() = viewModelScope.launch { runCatching { repository.addScreen(projectId) } }
}
