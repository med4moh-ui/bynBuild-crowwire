package com.crowwire.data.repository

import androidx.room.withTransaction
import com.crowwire.data.local.CrowWireDatabase
import com.crowwire.data.local.entity.ActionType
import com.crowwire.data.local.entity.ApiNodeEntity
import com.crowwire.data.local.entity.ComponentEntity
import com.crowwire.data.local.entity.ComponentType
import com.crowwire.data.local.entity.ProjectEntity
import com.crowwire.data.local.entity.ScreenEntity
import kotlinx.coroutines.flow.Flow
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProjectRepository @Inject constructor(private val db: CrowWireDatabase) {

    fun observeProjects(): Flow<List<ProjectEntity>> = db.projectDao().observeAll()

    fun observeScreens(projectId: String): Flow<List<ScreenEntity>> = db.screenDao().observeByProject(projectId)

    fun observeComponents(screenId: String): Flow<List<ComponentEntity>> = db.componentDao().observeByScreen(screenId)

    fun observeApiNodes(projectId: String): Flow<List<ApiNodeEntity>> = db.apiNodeDao().observeByProject(projectId)

    fun observeAllComponents(projectId: String): Flow<List<ComponentEntity>> = db.componentDao().observeByProject(projectId)

    suspend fun getProject(projectId: String): ProjectEntity? = db.projectDao().getById(projectId)

    suspend fun getScreens(projectId: String): List<ScreenEntity> = db.screenDao().getByProject(projectId)

    suspend fun getComponents(screenId: String): List<ComponentEntity> = db.componentDao().getByScreen(screenId)

    suspend fun getAllComponents(projectId: String): List<ComponentEntity> = db.componentDao().getByProject(projectId)

    suspend fun createProject(
        name: String,
        description: String,
        category: String,
        connectivity: String,
        techStack: String,
        starter: String
    ): ProjectEntity {
        val now = System.currentTimeMillis()
        val project = ProjectEntity(
            id = UUID.randomUUID().toString(),
            name = name.trim(),
            description = description.trim(),
            category = category,
            connectivity = connectivity,
            techStack = techStack,
            lastEdited = now,
            createdAt = now
        )
        db.withTransaction {
            db.projectDao().upsert(project)
            val titles = if (starter == "Core") listOf("Home" to "الرئيسية", "Details" to "التفاصيل") else listOf("Screen 1" to "الشاشة 1")
            val screens = titles.mapIndexed { index, (title, titleAr) ->
                ScreenEntity(
                    id = UUID.randomUUID().toString(),
                    projectId = project.id,
                    title = title,
                    titleAr = titleAr,
                    x = 40f + index * 190f,
                    y = 120f,
                    orderIndex = index
                )
            }
            db.screenDao().upsertAll(screens)
            if (starter == "Core") {
                val home = screens[0]
                db.componentDao().upsertAll(
                    listOf(
                        ComponentEntity(UUID.randomUUID().toString(), home.id, ComponentType.HEADER, "CrowWire", radius = 4, orderIndex = 0),
                        ComponentEntity(UUID.randomUUID().toString(), home.id, ComponentType.CARD, "مرحباً بك في تطبيقك", orderIndex = 1),
                        ComponentEntity(UUID.randomUUID().toString(), home.id, ComponentType.BUTTON, "ابدأ الآن", actionType = ActionType.SCREEN, targetScreenId = screens[1].id, orderIndex = 2)
                    )
                )
            }
        }
        return project
    }

    suspend fun deleteProject(projectId: String) = db.projectDao().delete(projectId)

    suspend fun duplicateProject(projectId: String): String? {
        val original = db.projectDao().getById(projectId) ?: return null
        val newId = UUID.randomUUID().toString()
        db.withTransaction {
            db.projectDao().upsert(
                original.copy(
                    id = newId,
                    name = "${original.name} - نسخة",
                    createdAt = System.currentTimeMillis(),
                    lastEdited = System.currentTimeMillis()
                )
            )
            val oldScreens = db.screenDao().getByProject(projectId)
            val idMap = oldScreens.associate { it.id to UUID.randomUUID().toString() }
            val newScreens = oldScreens.map { screen ->
                screen.copy(id = idMap.getValue(screen.id), projectId = newId)
            }
            db.screenDao().upsertAll(newScreens)
            oldScreens.forEach { oldScreen ->
                val components = db.componentDao().getByScreen(oldScreen.id)
                val cloned = components.map { component ->
                    component.copy(
                        id = UUID.randomUUID().toString(),
                        screenId = idMap.getValue(oldScreen.id),
                        targetScreenId = component.targetScreenId?.let { idMap[it] }
                    )
                }
                if (cloned.isNotEmpty()) db.componentDao().upsertAll(cloned)
            }
        }
        return newId
    }

    suspend fun addScreen(projectId: String): String {
        val count = db.screenDao().count(projectId)
        val screen = ScreenEntity(
            id = UUID.randomUUID().toString(),
            projectId = projectId,
            title = "Screen ${count + 1}",
            titleAr = "الشاشة ${count + 1}",
            x = 60f + count * 190f,
            y = 120f,
            orderIndex = count
        )
        db.screenDao().upsert(screen)
        return screen.id
    }

    suspend fun deleteScreen(screenId: String) = db.screenDao().delete(screenId)

    suspend fun updateScreenPosition(screenId: String, x: Float, y: Float) =
        db.screenDao().updatePosition(screenId, x.coerceAtLeast(0f), y.coerceAtLeast(0f))

    suspend fun addConnection(fromScreenId: String, toScreenId: String) {
        val count = db.componentDao().count(fromScreenId)
        db.componentDao().upsert(
            ComponentEntity(
                id = UUID.randomUUID().toString(),
                screenId = fromScreenId,
                type = ComponentType.BUTTON,
                label = "انتقل",
                actionType = ActionType.SCREEN,
                targetScreenId = toScreenId,
                orderIndex = count
            )
        )
    }

    suspend fun addComponent(screenId: String, type: ComponentType): String {
        val count = db.componentDao().count(screenId)
        val defaults = when (type) {
            ComponentType.BUTTON -> Triple("زر جديد", "#0EA5E9", "#090D16")
            ComponentType.INPUT -> Triple("اكتب هنا...", "#0F172A", "#F8FAFC")
            ComponentType.CARD -> Triple("بطاقة", "#1E293B", "#F8FAFC")
            ComponentType.HEADER -> Triple("عنوان الشاشة", "#141E33", "#F8FAFC")
            ComponentType.IMAGE -> Triple("صورة توضيحية", "#0B1120", "#38BDF8")
        }
        val component = ComponentEntity(
            id = UUID.randomUUID().toString(),
            screenId = screenId,
            type = type,
            label = defaults.first,
            color = defaults.second,
            textColor = defaults.third,
            radius = if (type == ComponentType.HEADER) 4 else if (type == ComponentType.BUTTON) 10 else 14,
            orderIndex = count
        )
        db.componentDao().upsert(component)
        return component.id
    }

    suspend fun updateComponent(component: ComponentEntity) = db.componentDao().upsert(component)

    suspend fun deleteComponent(componentId: String) = db.componentDao().delete(componentId)
}
