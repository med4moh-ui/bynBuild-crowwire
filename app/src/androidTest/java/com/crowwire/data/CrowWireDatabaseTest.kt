package com.crowwire.data

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.crowwire.data.local.CrowWireDatabase
import com.crowwire.data.local.entity.ProjectEntity
import com.crowwire.data.local.entity.ScreenEntity
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CrowWireDatabaseTest {

    private lateinit var db: CrowWireDatabase

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, CrowWireDatabase::class.java)
            .allowMainThreadQueries()
            .build()
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun projectAndScreenRoundTrip() = runBlocking {
        val project = ProjectEntity(
            id = "p1",
            name = "Test",
            description = "",
            category = "Productivity",
            connectivity = "Offline-First",
            techStack = "Jetpack Compose",
            lastEdited = 1L,
            createdAt = 1L
        )
        db.projectDao().upsert(project)
        assertEquals("Test", db.projectDao().getById("p1")?.name)

        db.screenDao().upsert(ScreenEntity("s1", "p1", "Home", "الرئيسية"))
        assertEquals("Home", db.screenDao().getById("s1")?.title)

        db.projectDao().delete("p1")
        assertNull(db.projectDao().getById("p1"))
        assertNull(db.screenDao().getById("s1"))
    }
}
