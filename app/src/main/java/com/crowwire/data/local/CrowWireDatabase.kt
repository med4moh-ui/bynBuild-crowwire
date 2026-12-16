package com.crowwire.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.crowwire.data.local.dao.ApiNodeDao
import com.crowwire.data.local.dao.ComponentDao
import com.crowwire.data.local.dao.ProjectDao
import com.crowwire.data.local.dao.ScreenDao
import com.crowwire.data.local.entity.ApiNodeEntity
import com.crowwire.data.local.entity.ComponentEntity
import com.crowwire.data.local.entity.ProjectEntity
import com.crowwire.data.local.entity.ScreenEntity

@Database(
    entities = [ProjectEntity::class, ScreenEntity::class, ComponentEntity::class, ApiNodeEntity::class],
    version = 1,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class CrowWireDatabase : RoomDatabase() {
    abstract fun projectDao(): ProjectDao
    abstract fun screenDao(): ScreenDao
    abstract fun componentDao(): ComponentDao
    abstract fun apiNodeDao(): ApiNodeDao
}
