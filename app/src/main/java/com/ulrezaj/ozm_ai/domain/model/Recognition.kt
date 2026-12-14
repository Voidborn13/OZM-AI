package com.ulrezaj.ozm_ai.domain.model

data class Recognition(
    val digit: Int,
    val probabilities: FloatArray, // 10 probabilities for digits 0-9
    val timeMs: Long
) {
    init {
        require(probabilities.size == 10) { "Probabilities size must be 10" }
        require(digit in 0..9) { "Digit must be between 0 and 9" }
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as Recognition

        if (digit != other.digit) return false
        if (timeMs != other.timeMs) return false
        if (!probabilities.contentEquals(other.probabilities)) return false

        return true
    }

    override fun hashCode(): Int {
        var result = digit
        result = 31 * result + probabilities.contentHashCode()
        result = 31 * result + timeMs.hashCode()
        return result
    }
}
