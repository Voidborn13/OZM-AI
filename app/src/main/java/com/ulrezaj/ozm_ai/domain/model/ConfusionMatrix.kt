package com.ulrezaj.ozm_ai.domain.model

data class ConfusionMatrix(
    val matrix: Array<IntArray> = Array(10) { IntArray(10) }
) {
    fun add(actual: Int, predicted: Int) {
        if (actual in 0..9 && predicted in 0..9) {
            matrix[actual][predicted]++
        }
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false
        other as ConfusionMatrix
        return matrix.contentDeepEquals(other.matrix)
    }

    override fun hashCode(): Int {
        return matrix.contentDeepHashCode()
    }
}
