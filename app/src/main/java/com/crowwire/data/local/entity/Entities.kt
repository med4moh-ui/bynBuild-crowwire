package com.crowwire.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "projects")
data class ProjectEntity(
    @PrimaryKey val id: String,
    val name: String,
    val description: String,
    val category: String,
    val connectivity: String,
    val techStack: String,
    val lastEdited: Long,
    val createdAt: Long,
    val globalComponentDefaults: String = "{}",
    val globalScreenSettings: String = "{}"
)

@Entity(
    tableName = "screens",
    foreignKeys = [ForeignKey(ProjectEntity::class, ["id"], ["projectId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index("projectId")]
)
data class ScreenEntity(
    @PrimaryKey val id: String,
    val projectId: String,
    val title: String,
    val titleAr: String,
    val x: Float = 0f,
    val y: Float = 0f,
    val bgMode: String = "normal",
    val orderIndex: Int = 0
)

enum class ComponentType { BUTTON, INPUT, CARD, HEADER, IMAGE }
enum class Align { START, CENTER, END }
enum class MotionPreset { SNAPPY, SMOOTH, SPRING }
enum class ActionType { NONE, SCREEN, API }

@Entity(
    tableName = "components",
    foreignKeys = [
        ForeignKey(ScreenEntity::class, ["id"], ["screenId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(ScreenEntity::class, ["id"], ["targetScreenId"], onDelete = ForeignKey.SET_NULL)
    ],
    indices = [Index("screenId"), Index("targetScreenId")]
)
data class ComponentEntity(
    @PrimaryKey val id: String,
    val screenId: String,
    val type: ComponentType,
    val label: String,
    val align: Align = Align.CENTER,
    val radius: Int = 10,
    val border: String = "1px solid #334155",
    val color: String = "#0EA5E9",
    val textColor: String = "#090D16",
    val motion: MotionPreset = MotionPreset.SNAPPY,
    val actionType: ActionType = ActionType.NONE,
    val targetScreenId: String? = null,
    val apiEndpoint: String? = null,
    val orderIndex: Int = 0
)

@Entity(
    tableName = "api_nodes",
    foreignKeys = [ForeignKey(ProjectEntity::class, ["id"], ["projectId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index("projectId")]
)
data class ApiNodeEntity(
    @PrimaryKey val id: String,
    val projectId: String,
    val label: String,
    val endpoint: String
)
