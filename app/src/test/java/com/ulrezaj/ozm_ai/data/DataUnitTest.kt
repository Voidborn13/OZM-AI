package com.ulrezaj.ozm_ai.data

import com.ulrezaj.ozm_ai.data.encoder.BmpEncoder
import com.ulrezaj.ozm_ai.domain.model.GrayImage
import org.junit.Assert.*
import org.junit.Test

class DataUnitTest {

    @Test
    fun testBmpEncoder() {
        val image = GrayImage(10, 10, FloatArray(100) { 0.5f })
        val encoder = BmpEncoder()
        val bytes = encoder.encodeToBytes(image)

        assertTrue(bytes.size > 54)
        assertEquals('B'.code.toByte(), bytes[0])
        assertEquals('M'.code.toByte(), bytes[1])
    }
}
