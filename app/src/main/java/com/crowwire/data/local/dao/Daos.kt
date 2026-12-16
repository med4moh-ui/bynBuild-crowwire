package com.crowwire.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.crowwire.data.local.entity.ApiNodeEntity
import com.crowwire.data.local.entity.ComponentEntity
import com.crowwire.data.local.entity.ProjectEntity
import com.crowwire.data.local.entity.ScreenEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ProjectDao {
    @Query("SELECT * FROM projects ORDER BY lastEdited DESC")
    fun observeAll(): Flow<List<ProjectEntity>>

    @Query("SELECT * FROM projects WHERE id = :id")
    suspend fun getById(id: String): ProjectEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(project: ProjectEntity)

    @Update
    suspend fun update(project: ProjectEntity)

    @Query("DELETE FROM projects WHERE id = :id")
    suspend fun delete(id: String)
}

@Dao
interface ScreenDao {
    @Query("SELECT * FROM screens WHERE projectId = :projectId ORDER BY orderIndex ASC")
    fun observeByProject(projectId: String): Flow<List<ScreenEntity>>

    @Query("SELECT * FROM screens WHERE projectId = :projectId ORDER BY orderIndex ASC")
    suspend fun getByProject(projectId: String): List<ScreenEntity>

    @Query("SELECT * FROM screens WHERE id = :id")
    suspend fun getById(id: String): ScreenEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(screen: ScreenEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(screens: List<ScreenEntity>)

    @Query("DELETE FROM screens WHERE id = :id")
    suspend fun delete(id: String)

    @Query("SELECT COUNT(*) FROM screens WHERE projectId = :projectId")
    suspend fun count(projectId: String): Int

    @Query("UPDATE screens SET x = :x, y = :y WHERE id = :id")
    suspend fun updatePosition(id: String, x: Float, y: Float)
}

@Dao
interface ComponentDao {
    @Query("SELECT * FROM components WHERE screenId = :screenId ORDER BY orderIndex ASC")
    fun observeByScreen(screenId: String): Flow<List<ComponentEntity>>

    @Query("SELECT * FROM components WHERE screenId = :screenId ORDER BY orderIndex ASC")
    suspend fun getByScreen(screenId: String): List<ComponentEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(component: ComponentEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(components: List<ComponentEntity>)

    @Query("DELETE FROM components WHERE id = :id")
    suspend fun delete(id: String)

    @Query("SELECT COUNT(*) FROM components WHERE screenId = :screenId")
    suspend fun count(screenId: String): Int

    @Query("SELECT components.* FROM components INNER JOIN screens ON components.screenId = screens.id WHERE screens.projectId = :projectId")
    fun observeByProject(projectId: String): Flow<List<ComponentEntity>>

    @Query("SELECT components.* FROM components INNER JOIN screens ON components.screenId = screens.id WHERE screens.projectId = :projectId")
    suspend fun getByProject(projectId: String): List<ComponentEntity>
}

@Dao
interface ApiNodeDao {
    @Query("SELECT * FROM api_nodes WHERE projectId = :projectId")
    fun observeByProject(projectId: String): Flow<List<ApiNodeEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(node: ApiNodeEntity)
}
