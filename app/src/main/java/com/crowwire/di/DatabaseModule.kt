package com.crowwire.di

import android.content.Context
import androidx.room.Room
import com.crowwire.data.local.CrowWireDatabase
import com.crowwire.data.local.dao.ApiNodeDao
import com.crowwire.data.local.dao.ComponentDao
import com.crowwire.data.local.dao.ProjectDao
import com.crowwire.data.local.dao.ScreenDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): CrowWireDatabase =
        Room.databaseBuilder(context, CrowWireDatabase::class.java, "crowwire.db").build()

    @Provides fun provideProjectDao(db: CrowWireDatabase): ProjectDao = db.projectDao()
    @Provides fun provideScreenDao(db: CrowWireDatabase): ScreenDao = db.screenDao()
    @Provides fun provideComponentDao(db: CrowWireDatabase): ComponentDao = db.componentDao()
    @Provides fun provideApiNodeDao(db: CrowWireDatabase): ApiNodeDao = db.apiNodeDao()
}
