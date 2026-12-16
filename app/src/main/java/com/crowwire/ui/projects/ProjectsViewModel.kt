package com.crowwire.ui.projects

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.crowwire.data.local.entity.ProjectEntity
import com.crowwire.data.repository.ProjectRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ProjectsUiState(
    val projects: List<ProjectEntity> = emptyList(),
    val query: String = "",
    val isLoading: Boolean = true
)

@OptIn(FlowPreview::class)
@HiltViewModel
class ProjectsViewModel @Inject constructor(
    private val repository: ProjectRepository
) : ViewModel() {

    private val query = MutableStateFlow("")
    val searchQuery: StateFlow<String> = query

    val uiState: StateFlow<ProjectsUiState> = combine(
        repository.observeProjects(),
        query.debounce(120).distinctUntilChanged()
    ) { projects, text ->
        val filtered = if (text.isBlank()) projects else projects.filter {
            it.name.contains(text, ignoreCase = true) || it.description.contains(text, ignoreCase = true)
        }
        ProjectsUiState(filtered, text, false)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ProjectsUiState())

    fun setQuery(value: String) { query.value = value }

    fun deleteProject(id: String) = viewModelScope.launch { repository.deleteProject(id) }

    fun duplicateProject(id: String, onCreated: (String) -> Unit) = viewModelScope.launch {
        repository.duplicateProject(id)?.let(onCreated)
    }
}
