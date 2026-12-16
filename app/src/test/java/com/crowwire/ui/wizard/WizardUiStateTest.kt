package com.crowwire.ui.wizard

import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class WizardUiStateTest {

    @Test
    fun `first step requires at least two characters`() {
        assertFalse(WizardUiState(name = " ").canContinue)
        assertFalse(WizardUiState(name = "A").canContinue)
        assertTrue(WizardUiState(name = "AB").canContinue)
    }

    @Test
    fun `later steps do not repeat name validation`() {
        assertTrue(WizardUiState(step = 1, name = "").canContinue)
        assertTrue(WizardUiState(step = 2, name = "").canContinue)
    }
}
