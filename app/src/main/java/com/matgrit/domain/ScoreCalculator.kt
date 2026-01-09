package com.matgrit.domain

import com.matgrit.data.model.OperationType
import kotlin.math.min

/**
 * Calculates the score for mental math questions based on the decomposition
 * strategy from docs/scoring-system.md
 */
object ScoreCalculator {

    /**
     * Calculate score for an arithmetic operation
     */
    fun calculateArithmeticScore(operand1: Int, operand2: Int, operation: OperationType): Int {
        return when (operation) {
            OperationType.ADD -> calculateAdditionScore(operand1, operand2)
            OperationType.SUBTRACT -> calculateSubtractionScore(operand1, operand2)
            OperationType.MULTIPLY -> calculateMultiplicationScore(operand1, operand2)
            OperationType.DIVIDE -> calculateDivisionScore(operand1, operand2)
            OperationType.MATRIX -> 0 // Matrix handled separately
        }
    }

    /**
     * Addition score based on carry complexity
     */
    private fun calculateAdditionScore(a: Int, b: Int): Int {
        // Single digit + single digit
        if (a < 10 && b < 10) {
            return if (a + b < 10) 1 else 2 // with or without carry
        }

        // Teen + single digit
        if (a in 10..19 && b < 10 || b in 10..19 && a < 10) {
            return 3
        }

        // Two-digit + two-digit
        if (a >= 10 && b >= 10) {
            val carries = countCarries(a, b)
            return 4 + carries // Base 4, +1 per additional carry
        }

        return 3 // Default for mixed cases
    }

    /**
     * Subtraction score (symmetric to addition)
     */
    private fun calculateSubtractionScore(a: Int, b: Int): Int {
        return calculateAdditionScore(a, b)
    }

    /**
     * Multiplication score ≈ smaller factor (repeated addition strategy)
     */
    private fun calculateMultiplicationScore(a: Int, b: Int): Int {
        val smallerFactor = min(a, b)
        val largerFactor = if (a == smallerFactor) b else a

        // Single digit × single digit
        if (largerFactor < 10) {
            return smallerFactor.coerceAtLeast(2)
        }

        // With larger numbers, complexity increases
        return smallerFactor
    }

    /**
     * Division score (roughly same as multiplication inverse)
     */
    private fun calculateDivisionScore(dividend: Int, divisor: Int): Int {
        // Approximate as multiplication complexity
        return calculateMultiplicationScore(dividend / divisor, divisor)
    }

    /**
     * Matrix multiplication score
     * For n×m × m×p: total = n × p × (m × mult_score + (m-1) × add_score)
     */
    fun calculateMatrixScore(
        rows1: Int,
        cols1: Int,
        rows2: Int,
        cols2: Int,
        avgMultScore: Int = 4,
        avgAddScore: Int = 1
    ): Int {
        // cols1 must equal rows2 for valid matrix multiplication
        val m = cols1
        val n = rows1
        val p = cols2

        val scorePerElement = m * avgMultScore + (m - 1) * avgAddScore
        return n * p * scorePerElement
    }

    /**
     * Count carries in addition
     */
    private fun countCarries(a: Int, b: Int): Int {
        var carries = 0
        var num1 = a
        var num2 = b
        var carry = 0

        while (num1 > 0 || num2 > 0) {
            val digit1 = num1 % 10
            val digit2 = num2 % 10
            val sum = digit1 + digit2 + carry

            if (sum >= 10) {
                carries++
                carry = 1
            } else {
                carry = 0
            }

            num1 /= 10
            num2 /= 10
        }

        return carries
    }

    /**
     * Helper to check if an addition has a carry
     */
    fun hasCarry(a: Int, b: Int): Boolean {
        return countCarries(a, b) > 0
    }
}
