package com.ulrezaj.ozm_ai.domain.model

data class GrayImage(
    val width: Int,
    val height: Int,
    val pixels: FloatArray // values from 0.0f (black) to 1.0f (white), bright digit on black background
) {
    init {
        require(pixels.size == width * height) { "Pixels size must match width * height" }
    }

    operator fun get(x: Int, y: Int): Float {
        if (x < 0 || x >= width || y < 0 || y >= height) return 0f
        return pixels[y * width + x]
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as GrayImage

        if (width != other.width) return false
        if (height != other.height) return false
        if (!pixels.contentEquals(other.pixels)) return false

        return true
    }

    override fun hashCode(): Int {
        var result = width
        result = 31 * result + height
        result = 31 * result + pixels.contentHashCode()
        return result
    }
}
