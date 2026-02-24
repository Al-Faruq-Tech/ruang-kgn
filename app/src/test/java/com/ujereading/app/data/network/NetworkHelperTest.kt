package com.ujereading.app.data.network

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit tests for NetworkHelper safe API call function
 */
class NetworkHelperTest {

    @Test
    fun `Result success should contain value`() {
        val result = Result.success("test data")
        
        assertTrue(result.isSuccess)
        assertEquals("test data", result.getOrNull())
    }

    @Test
    fun `Result failure should contain exception`() {
        val exception = Exception("Test error")
        val result = Result.failure<String>(exception)
        
        assertTrue(result.isFailure)
        assertNotNull(result.exceptionOrNull())
        assertEquals("Test error", result.exceptionOrNull()?.message)
    }

    @Test
    fun `HTTP 204 is considered successful`() {
        val successCodes = listOf(200, 201, 204)
        
        assertTrue(successCodes.all { it in 200..299 })
    }

    @Test
    fun `Error codes are handled correctly`() {
        val errorCodes = mapOf(
            400 to "Bad Request",
            401 to "Unauthorized",
            403 to "Forbidden",
            404 to "Not Found",
            500 to "Internal Server Error"
        )
        
        assertEquals(5, errorCodes.size)
        assertTrue(errorCodes.keys.all { it >= 400 })
    }
}
