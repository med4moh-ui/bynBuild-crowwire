package com.crowwire.ui.flow

import com.crowwire.data.local.entity.ActionType
import com.crowwire.data.local.entity.ComponentEntity
import com.crowwire.data.local.entity.ComponentType
import com.crowwire.data.local.entity.ScreenEntity
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class FlowUiStateTest {

    private fun screen(id: String) = ScreenEntity(
        id = id,
        projectId = "p1",
        title = id,
        titleAr = id
    )

    private fun component(id: String, from: String, to: String? = null) = ComponentEntity(
        id = id,
        screenId = from,
        type = ComponentType.BUTTON,
        label = "انتقل",
        actionType = if (to == null) ActionType.NONE else ActionType.SCREEN,
        targetScreenId = to
    )

    @Test
    fun `edges are extracted from screen actions only`() {
        val state = FlowUiState(
            screens = listOf(screen("s1"), screen("s2")),
            components = listOf(
                component("c1", "s1", "s2"),
                component("c2", "s2", null)
            )
        )
        assertEquals(1, state.edges.size)
        assertEquals("s1", state.edges.first().from)
        assertEquals("s2", state.edges.first().to)
    }

    @Test
    fun `isolated screens exclude linked screens`() {
        val state = FlowUiState(
            screens = listOf(screen("s1"), screen("s2"), screen("s3")),
            components = listOf(component("c1", "s1", "s2"))
        )
        assertEquals(setOf("s3"), state.isolated)
    }

    @Test
    fun `single screen is never reported as isolated`() {
        val state = FlowUiState(screens = listOf(screen("s1")), components = emptyList())
        assertTrue(state.isolated.isEmpty())
    }
}
