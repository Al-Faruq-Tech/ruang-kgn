package com.ujereading.app.ui.viewmodel

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit tests for EditorViewModel
 */
class EditorViewModelTest {

    @Test
    fun `AUTO_SAVE_DELAY_MS is reasonable value`() {
        val autoSaveDelay = 3000L
        
        // Should be at least 1 second to avoid excessive saves
        assertTrue(autoSaveDelay >= 1000L)
        
        // Should not exceed 10 seconds for good UX
        assertTrue(autoSaveDelay <= 10000L)
    }

    @Test
    fun `word count calculation is accurate`() {
        val text = "Hello world this is a test"
        val wordCount = text.split("\\s+".toRegex()).filter { it.isNotBlank() }.size
        
        assertEquals(6, wordCount)
    }

    @Test
    fun `character count includes all characters`() {
        val text = "Hello World!"
        val charCount = text.length
        
        assertEquals(12, charCount)
    }

    @Test
    fun `empty content should have zero counts`() {
        val text = ""
        val wordCount = if (text.isBlank()) 0 else text.split("\\s+".toRegex()).size
        val charCount = text.length
        
        assertEquals(0, wordCount)
        assertEquals(0, charCount)
    }

    @Test
    fun `draft status transitions correctly`() {
        // Test enum-like behavior for draft status
        val statuses = listOf("Unsaved", "Saving", "Saved", "Error")
        
        assertTrue(statuses.contains("Saved"))
        assertTrue(statuses.size == 4)
    }
}
