package com.matgrit.domain

import com.matgrit.data.model.OperationType
import com.matgrit.data.model.Question
import kotlin.math.min
import kotlin.random.Random

/**
 * Generates mental math questions based on current skill level (INTOS)
 * Following strategy from docs/question-generation.md
 */
class QuestionGenerator(
    private val currentIntos: Float = 1.0f,
    private val random: Random = Random.Default
) {

    data class OperationMix(
        val addPercent: Float = 0.40f,
        val subtractPercent: Float = 0.20f,
        val multiplyPercent: Float = 0.20f,
        val dividePercent: Float = 0.10f,
        val matrixPercent: Float = 0.10f,
        val matrixEnabled: Boolean = true
    )

    /**
     * Generate a set of questions targeting a specific total score
     */
    fun generateQuestionSet(
        targetScore: Int,
        operationMix: OperationMix = OperationMix()
    ): List<Question> {
        val questions = mutableListOf<Question>()
        var currentScore = 0

        val matrixQuestions = mutableListOf<Question>()

        while (currentScore < targetScore) {
            val operation = selectOperation(operationMix)

            val question = if (operation == OperationType.MATRIX && operationMix.matrixEnabled) {
                generateMatrixQuestion().also { matrixQuestions.add(it) }
            } else {
                generateArithmeticQuestion(operation)
            }

            questions.add(question)
            currentScore += question.score
        }

        // Shuffle non-matrix questions, then append matrix questions at the end
        val nonMatrix = questions.filter { it !is Question.Matrix }.shuffled(random)
        return nonMatrix + matrixQuestions
    }

    /**
     * Select operation type based on mix percentages
     */
    private fun selectOperation(mix: OperationMix): OperationType {
        val rand = random.nextFloat()
        var cumulative = 0f

        val effectiveMix = if (!mix.matrixEnabled) {
            // Redistribute matrix percentage to other operations
            val total = mix.addPercent + mix.subtractPercent + mix.multiplyPercent + mix.dividePercent
            OperationMix(
                addPercent = mix.addPercent / total,
                subtractPercent = mix.subtractPercent / total,
                multiplyPercent = mix.multiplyPercent / total,
                dividePercent = mix.dividePercent / total,
                matrixPercent = 0f,
                matrixEnabled = false
            )
        } else mix

        cumulative += effectiveMix.addPercent
        if (rand < cumulative) return OperationType.ADD

        cumulative += effectiveMix.subtractPercent
        if (rand < cumulative) return OperationType.SUBTRACT

        cumulative += effectiveMix.multiplyPercent
        if (rand < cumulative) return OperationType.MULTIPLY

        cumulative += effectiveMix.dividePercent
        if (rand < cumulative) return OperationType.DIVIDE

        return OperationType.MATRIX
    }

    /**
     * Generate arithmetic question based on operation type and skill level
     */
    private fun generateArithmeticQuestion(operation: OperationType): Question.Arithmetic {
        val (operand1, operand2) = when (operation) {
            OperationType.ADD -> generateAdditionOperands()
            OperationType.SUBTRACT -> generateSubtractionOperands()
            OperationType.MULTIPLY -> generateMultiplicationOperands()
            OperationType.DIVIDE -> generateDivisionOperands()
            OperationType.MATRIX -> Pair(0, 0) // Not used
        }

        val answer = when (operation) {
            OperationType.ADD -> operand1 + operand2
            OperationType.SUBTRACT -> operand1 - operand2
            OperationType.MULTIPLY -> operand1 * operand2
            OperationType.DIVIDE -> operand1 / operand2
            OperationType.MATRIX -> 0
        }

        val score = ScoreCalculator.calculateArithmeticScore(operand1, operand2, operation)

        return Question.Arithmetic(operand1, operand2, operation, score, answer)
    }

    /**
     * Generate addition operands based on skill level
     */
    private fun generateAdditionOperands(): Pair<Int, Int> {
        return when {
            currentIntos < 3 -> {
                // Very beginner: single digit
                val a = random.nextInt(1, 10)
                val b = random.nextInt(1, 10)
                Pair(a, b)
            }
            currentIntos < 10 -> {
                // Intermediate: mix of single and two-digit
                val a = random.nextInt(1, 50)
                val b = random.nextInt(1, 20)
                Pair(a, b)
            }
            currentIntos < 20 -> {
                // Advanced: two-digit with carries
                val a = random.nextInt(10, 99)
                val b = random.nextInt(10, 99)
                Pair(a, b)
            }
            else -> {
                // Expert: larger numbers
                val a = random.nextInt(10, 999)
                val b = random.nextInt(10, 999)
                Pair(a, b)
            }
        }
    }

    /**
     * Generate subtraction operands (similar to addition)
     */
    private fun generateSubtractionOperands(): Pair<Int, Int> {
        val (a, b) = generateAdditionOperands()
        // Ensure a >= b for positive results
        return if (a >= b) Pair(a, b) else Pair(b, a)
    }

    /**
     * Generate multiplication operands based on skill level
     */
    private fun generateMultiplicationOperands(): Pair<Int, Int> {
        return when {
            currentIntos < 5 -> {
                // Beginner: single digit
                val a = random.nextInt(2, 10)
                val b = random.nextInt(2, 10)
                Pair(a, b)
            }
            currentIntos < 15 -> {
                // Intermediate: one larger factor
                val a = random.nextInt(2, 20)
                val b = random.nextInt(2, 12)
                Pair(a, b)
            }
            else -> {
                // Advanced: larger factors
                val a = random.nextInt(10, 30)
                val b = random.nextInt(5, 20)
                Pair(a, b)
            }
        }
    }

    /**
     * Generate division operands (ensure clean division)
     */
    private fun generateDivisionOperands(): Pair<Int, Int> {
        val divisor = when {
            currentIntos < 5 -> random.nextInt(2, 10)
            currentIntos < 15 -> random.nextInt(2, 12)
            else -> random.nextInt(2, 20)
        }

        val quotient = when {
            currentIntos < 5 -> random.nextInt(2, 10)
            currentIntos < 15 -> random.nextInt(2, 20)
            else -> random.nextInt(5, 50)
        }

        val dividend = divisor * quotient
        return Pair(dividend, divisor)
    }

    /**
     * Generate matrix multiplication question
     */
    private fun generateMatrixQuestion(): Question.Matrix {
        // Choose matrix size based on skill level
        val (rows1, cols1rows2, cols2) = when {
            currentIntos < 15 -> Triple(2, 2, 2) // 2×2 × 2×2
            currentIntos < 30 -> Triple(2, 2, 3) // 2×2 × 2×3
            else -> Triple(3, 3, 3) // 3×3 × 3×3
        }

        // Generate random matrices with small integers
        val maxValue = if (currentIntos < 20) 5 else 9
        val matrix1 = List(rows1) { List(cols1rows2) { random.nextInt(1, maxValue) } }
        val matrix2 = List(cols1rows2) { List(cols2) { random.nextInt(1, maxValue) } }

        // Pick a random result element to ask for
        val resultRow = random.nextInt(0, rows1)
        val resultCol = random.nextInt(0, cols2)

        // Calculate the correct answer for that element
        val answer = (0 until cols1rows2).sumOf { k ->
            matrix1[resultRow][k] * matrix2[k][resultCol]
        }

        val score = ScoreCalculator.calculateMatrixScore(rows1, cols1rows2, cols1rows2, cols2)

        return Question.Matrix(matrix1, matrix2, resultRow, resultCol, score, answer)
    }

    companion object {
        /**
         * Get progression level description based on INTOS
         */
        fun getProgressionLevel(intos: Float): String {
            return when {
                intos < 3 -> "Beginner - Single digit operations"
                intos < 5 -> "Learning - Introducing × and ÷"
                intos < 10 -> "Intermediate - Two-digit numbers"
                intos < 15 -> "Advanced - Carries and small matrices"
                intos < 40 -> "Expert - Complex operations"
                else -> "Master - Large numbers and matrices"
            }
        }
    }
}
