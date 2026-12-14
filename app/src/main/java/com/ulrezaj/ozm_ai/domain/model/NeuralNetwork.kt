package com.ulrezaj.ozm_ai.domain.model

import kotlin.math.exp
import kotlin.math.sqrt
import kotlin.random.Random

class NeuralNetwork(
    val inputSize: Int = 196,
    val hiddenSize: Int = 64,
    val outputSize: Int = 10
) {
    private val limitHidden = sqrt(6f / (inputSize + hiddenSize))
    val weightsHidden: Array<FloatArray> = Array(hiddenSize) {
        FloatArray(inputSize) { (Random.nextFloat() * 2f - 1f) * limitHidden }
    }
    val biasesHidden: FloatArray = FloatArray(hiddenSize) { 0f }

    private val limitOutput = sqrt(6f / (hiddenSize + outputSize))
    val weightsOutput: Array<FloatArray> = Array(outputSize) {
        FloatArray(hiddenSize) { (Random.nextFloat() * 2f - 1f) * limitOutput }
    }
    val biasesOutput: FloatArray = FloatArray(outputSize) { 0f }

    fun sigmoid(x: Float): Float {
        return (1f / (1f + exp(-x.coerceIn(-45f, 45f))))
    }

    fun sigmoidDerivative(output: Float): Float {
        return output * (1f - output)
    }

    fun softmax(logits: FloatArray): FloatArray {
        var maxVal = logits[0]
        for (i in 1 until logits.size) {
            if (logits[i] > maxVal) maxVal = logits[i]
        }
        val exps = FloatArray(logits.size)
        var sum = 0f
        for (i in logits.indices) {
            exps[i] = exp((logits[i] - maxVal).coerceIn(-45f, 45f))
            sum += exps[i]
        }
        if (sum == 0f) sum = 1f
        for (i in exps.indices) {
            exps[i] /= sum
        }
        return exps
    }

    fun forward(inputs: FloatArray): Pair<FloatArray, FloatArray> {
        val hiddenOutputs = FloatArray(hiddenSize)
        for (h in 0 until hiddenSize) {
            var sum = biasesHidden[h]
            val wRow = weightsHidden[h]
            for (i in 0 until inputSize) {
                sum += inputs[i] * wRow[i]
            }
            hiddenOutputs[h] = sigmoid(sum)
        }

        val outputLogits = FloatArray(outputSize)
        for (o in 0 until outputSize) {
            var sum = biasesOutput[o]
            val wRow = weightsOutput[o]
            for (h in 0 until hiddenSize) {
                sum += hiddenOutputs[h] * wRow[h]
            }
            outputLogits[o] = sum
        }

        val probabilities = softmax(outputLogits)
        return Pair(hiddenOutputs, probabilities)
    }

    fun predict(inputs: FloatArray): FloatArray {
        val (_, probs) = forward(inputs)
        return probs
    }

    fun trainSample(inputs: FloatArray, targetLabel: Int, learningRate: Float): Float {
        val (hiddenOutputs, probabilities) = forward(inputs)

        val outputGradients = FloatArray(outputSize) { i ->
            val target = if (i == targetLabel) 1f else 0f
            probabilities[i] - target
        }

        val hiddenGradients = FloatArray(hiddenSize)
        for (h in 0 until hiddenSize) {
            var error = 0f
            for (o in 0 until outputSize) {
                error += outputGradients[o] * weightsOutput[o][h]
            }
            hiddenGradients[h] = error * sigmoidDerivative(hiddenOutputs[h])
        }

        for (o in 0 until outputSize) {
            val gradO = outputGradients[o]
            val wRow = weightsOutput[o]
            for (h in 0 until hiddenSize) {
                wRow[h] -= learningRate * gradO * hiddenOutputs[h]
            }
            biasesOutput[o] -= learningRate * gradO
        }

        for (h in 0 until hiddenSize) {
            val gradH = hiddenGradients[h]
            val wRow = weightsHidden[h]
            for (i in 0 until inputSize) {
                wRow[i] -= learningRate * gradH * inputs[i]
            }
            biasesHidden[h] -= learningRate * gradH
        }

        val probTarget = probabilities[targetLabel].coerceIn(1e-7f, 1f)
        return -kotlin.math.ln(probTarget)
    }
}
