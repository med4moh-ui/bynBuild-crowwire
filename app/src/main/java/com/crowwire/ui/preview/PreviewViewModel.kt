package com.crowwire.ui.preview

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.crowwire.data.local.entity.ActionType
import com.crowwire.data.local.entity.ComponentEntity
import com.crowwire.data.local.entity.ProjectEntity
import com.crowwire.data.local.entity.ScreenEntity
import com.crowwire.data.repository.ProjectRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class PreviewUiState(
    val project: ProjectEntity? = null,
    val screens: List<ScreenEntity> = emptyList(),
    val currentScreen: ScreenEntity? = null,
    val components: List<ComponentEntity> = emptyList(),
    val canGoBack: Boolean = false,
    val apiLoading: Boolean = false,
    val isLoading: Boolean = true,
    val error: String? = null
)

@HiltViewModel
class PreviewViewModel @Inject constructor(
    private val repository: ProjectRepository,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {
    private val projectId: String = savedStateHandle.get<String>("projectId").orEmpty()
    private val history: ArrayList<String> = savedStateHandle.get<ArrayList<String>>("previewHistory") ?: arrayListOf()
    private val _uiState = MutableStateFlow(PreviewUiState())
    val uiState: StateFlow<PreviewUiState> = _uiState.asStateFlow()
    private var componentJob: Job? = null

    init {
        if (projectId.isBlank()) {
            _uiState.update { it.copy(isLoading = false, error = "معرّف المشروع غير صالح") }
        } else {
            viewModelScope.launch {
                runCatching { repository.getProject(projectId) }
                    .onSuccess { project ->
                        if (project == null) {
                            _uiState.update { it.copy(isLoading = false, error = "المشروع غير موجود") }
                            return@onSuccess
                        }
                        _uiState.update { it.copy(project = project) }
                        repository.observeScreens(projectId).collect { screens ->
                            if (screens.isEmpty()) {
                                _uiState.update { it.copy(screens = screens, isLoading = false, currentScreen = null) }
                                return@collect
                            }
                            val currentId = savedStateHandle.get<String>("currentScreenId")
                            val current = screens.find { it.id == currentId } ?: screens.first()
                            _uiState.update {
                                it.copy(
                                    screens = screens,
                                    currentScreen = current,
                                    canGoBack = history.isNotEmpty(),
                                    isLoading = false
                                )
                            }
                            observe(current.id)
                        }
                    }
                    .onFailure { _uiState.update { it.copy(isLoading = false, error = it.message) } }
            }
        }
    }

    private fun observe(screenId: String) {
        savedStateHandle["currentScreenId"] = screenId
        componentJob?.cancel()
        componentJob = viewModelScope.launch {
            repository.observeComponents(screenId).collect { components ->
                _uiState.update { it.copy(components = components) }
            }
        }
    }

    fun handle(component: ComponentEntity) {
        when (component.actionType) {
            ActionType.SCREEN -> component.targetScreenId?.let(::navigateTo)
            ActionType.API -> {
                if (_uiState.value.apiLoading) return
                viewModelScope.launch {
                    _uiState.update { it.copy(apiLoading = true) }
                    delay(800)
                    _uiState.update { it.copy(apiLoading = false) }
                }
            }
            ActionType.NONE -> Unit
        }
    }

    private fun navigateTo(screenId: String) {
        val screens = _uiState.value.screens
        val target = screens.find { it.id == screenId } ?: return
        _uiState.value.currentScreen?.id?.let { history.add(it) }
        savedStateHandle["previewHistory"] = history
        _uiState.update { it.copy(currentScreen = target, canGoBack = history.isNotEmpty()) }
        observe(target.id)
    }

    fun goBack(): Boolean {
        val previousId = history.removeLastOrNull() ?: return false
        savedStateHandle["previewHistory"] = history
        val screen = _uiState.value.screens.find { it.id == previousId } ?: return false
        _uiState.update { it.copy(currentScreen = screen, canGoBack = history.isNotEmpty()) }
        observe(screen.id)
        return true
    }
}
