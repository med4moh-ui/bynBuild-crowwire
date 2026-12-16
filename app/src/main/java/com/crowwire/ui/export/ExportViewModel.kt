package com.crowwire.ui.export

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.crowwire.data.local.entity.ActionType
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
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray
import javax.inject.Inject

enum class ExportFormat(val label: String, val extension: String) {
    MARKDOWN("Markdown", "md"),
    JSON("JSON", "json"),
    STORIES("User Stories", "md")
}

data class ExportUiState(
    val project: ProjectEntity? = null,
    val screens: List<ScreenEntity> = emptyList(),
    val components: List<ComponentEntity> = emptyList(),
    val format: ExportFormat = ExportFormat.MARKDOWN,
    val includeComponents: Boolean = true,
    val includeFlow: Boolean = true,
    val includeApi: Boolean = false,
    val text: String = "",
    val isLoading: Boolean = true,
    val error: String? = null
)

@HiltViewModel
class ExportViewModel @Inject constructor(
    private val repository: ProjectRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {
    private val projectId: String = savedStateHandle.get<String>("projectId").orEmpty()
    private val _uiState = MutableStateFlow(ExportUiState())
    val uiState: StateFlow<ExportUiState> = _uiState.asStateFlow()

    init {
        if (projectId.isBlank()) {
            _uiState.update { it.copy(isLoading = false, error = "معرّف المشروع غير صالح") }
        } else {
            load()
        }
    }

    private fun load() = viewModelScope.launch {
        runCatching {
            val project = repository.getProject(projectId) ?: error("المشروع غير موجود")
            val screens = repository.getScreens(projectId)
            val components = repository.getAllComponents(projectId)
            Triple(project, screens, components)
        }.onSuccess { (project, screens, components) ->
            _uiState.update {
                it.copy(project = project, screens = screens, components = components, isLoading = false)
            }
            rebuild()
        }.onFailure { _uiState.update { it.copy(isLoading = false, error = it.message ?: "تعذر تجهيز التصدير") } }
    }

    fun setFormat(format: ExportFormat) {
        _uiState.update { it.copy(format = format) }
        rebuild()
    }

    fun toggleComponents(value: Boolean) { _uiState.update { it.copy(includeComponents = value) }; rebuild() }
    fun toggleFlow(value: Boolean) { _uiState.update { it.copy(includeFlow = value) }; rebuild() }
    fun toggleApi(value: Boolean) { _uiState.update { it.copy(includeApi = value) }; rebuild() }

    private fun rebuild() {
        val state = _uiState.value
        val content = when (state.format) {
            ExportFormat.MARKDOWN -> markdown(state)
            ExportFormat.JSON -> json(state)
            ExportFormat.STORIES -> stories(state)
        }
        _uiState.update { it.copy(text = content) }
    }

    private fun markdown(state: ExportUiState): String {
        val project = state.project ?: return ""
        val byScreen = state.components.groupBy { it.screenId }
        val ids = state.screens.mapIndexed { index, screen -> screen.id to "S${index + 1}" }.toMap()
        val lines = mutableListOf<String>()
        lines += "# ${project.name}"
        if (project.description.isNotBlank()) lines += "\n> ${project.description}"
        lines += "\n## السياق"
        lines += "- التصنيف: ${project.category}"
        lines += "- الاتصال: ${project.connectivity}"
        lines += "- التقنية: ${project.techStack}"
        lines += "- الشاشات: ${state.screens.size}"
        lines += "\n## الشاشات"
        state.screens.forEachIndexed { index, screen ->
            lines += "\n### ${index + 1}. ${screen.titleAr} (${screen.title})"
            if (state.includeComponents) {
                val items = byScreen[screen.id].orEmpty()
                if (items.isEmpty()) {
                    lines += "- لا توجد عناصر"
                } else {
                    items.forEach { component ->
                        val action = when (component.actionType) {
                            ActionType.SCREEN -> " ← ${state.screens.find { it.id == component.targetScreenId }?.titleAr ?: "شاشة"}"
                            ActionType.API -> " ← API: ${component.apiEndpoint.orEmpty()}"
                            ActionType.NONE -> ""
                        }
                        lines += "- [${component.type.name}] \"${component.label}\"$action"
                    }
                }
            }
        }
        if (state.includeFlow) {
            lines += "\n## مخطط التدفق"
            lines += "\n${"```"}mermaid"
            lines += "flowchart TD"
            state.screens.forEach { screen ->
                lines += "    ${ids[screen.id]}[\"${screen.titleAr.replace("\"", "")}\"]"
            }
            state.components.filter { it.actionType == ActionType.SCREEN && it.targetScreenId != null }.forEach { component ->
                val from = ids[component.screenId] ?: return@forEach
                val to = ids[component.targetScreenId] ?: return@forEach
                lines += "    $from -->|\"${component.label.replace("\"", "")}\"| $to"
            }
            lines += "```"
        }
        if (state.includeApi) {
            val apiComponents = state.components.filter { it.actionType == ActionType.API }
            if (apiComponents.isNotEmpty()) {
                lines += "\n## نقاط API"
                apiComponents.forEach { lines += "- ${it.label}: `${it.apiEndpoint.orEmpty()}`" }
            }
        }
        return lines.joinToString("\n")
    }

    private fun json(state: ExportUiState): String {
        val project = state.project ?: return "{}"
        val byScreen = state.components.groupBy { it.screenId }
        val root = buildJsonObject {
            put("project", buildJsonObject {
                put("id", project.id)
                put("name", project.name)
                put("description", project.description)
                put("category", project.category)
                put("connectivity", project.connectivity)
                put("techStack", project.techStack)
            })
            putJsonArray("screens") {
                state.screens.forEach { screen ->
                    add(buildJsonObject {
                        put("id", screen.id)
                        put("title", screen.title)
                        put("titleAr", screen.titleAr)
                        put("x", screen.x)
                        put("y", screen.y)
                        if (state.includeComponents) {
                            putJsonArray("components") {
                                byScreen[screen.id].orEmpty().forEach { component ->
                                    add(buildJsonObject {
                                        put("id", component.id)
                                        put("type", component.type.name)
                                        put("label", component.label)
                                        put("align", component.align.name)
                                        put("radius", component.radius)
                                        put("color", component.color)
                                        put("actionType", component.actionType.name)
                                        put("targetScreenId", component.targetScreenId ?: "")
                                        if (state.includeApi) put("apiEndpoint", component.apiEndpoint ?: "")
                                    })
                                }
                            }
                        }
                    })
                }
            }
            if (state.includeFlow) {
                putJsonArray("flow") {
                    state.components.filter { it.actionType == ActionType.SCREEN && it.targetScreenId != null }.forEach { component ->
                        add(buildJsonObject {
                            put("from", component.screenId)
                            put("to", component.targetScreenId)
                            put("label", component.label)
                        })
                    }
                }
            }
        }
        return Json { prettyPrint = true }.encodeToString(kotlinx.serialization.json.JsonObject.serializer(), root)
    }

    private fun stories(state: ExportUiState): String {
        val project = state.project ?: return ""
        val byScreen = state.components.groupBy { it.screenId }
        val lines = mutableListOf<String>()
        lines += "# User Stories — ${project.name}"
        if (project.description.isNotBlank()) lines += "\n${project.description}"
        state.screens.forEachIndexed { index, screen ->
            lines += "\n## ${index + 1}. ${screen.titleAr}"
            lines += "بصفتي مستخدمًا، أريد الوصول إلى **${screen.titleAr}** وإنجاز المهمة الأساسية بسهولة."
            if (state.includeComponents) {
                val interactive = byScreen[screen.id].orEmpty().filter {
                    it.type.name == "BUTTON" || it.type.name == "INPUT"
                }
                interactive.forEach { component ->
                    val action = when (component.actionType) {
                        ActionType.SCREEN -> "، والانتقال إلى ${state.screens.find { s -> s.id == component.targetScreenId }?.titleAr ?: "الشاشة التالية"}"
                        ActionType.API -> "، مع انتظار نتيجة الخادم"
                        ActionType.NONE -> ""
                    }
                    lines += "- **${component.label}**: يجب أن يعمل$action."
                }
            }
        }
        return lines.joinToString("\n")
    }

    fun suggestedFileName(): String {
        val name = _uiState.value.project?.name?.replace(Regex("[^A-Za-z0-9\\u0600-\\u06FF_-]"), "_") ?: "crowwire"
        return "$name.${_uiState.value.format.extension}"
    }
}
