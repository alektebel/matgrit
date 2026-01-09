package com.matgrit.domain

import com.google.common.truth.Truth.assertThat
import com.matgrit.data.model.OperationType
import com.matgrit.data.model.Question
import org.junit.Test
import kotlin.random.Random

class QuestionGeneratorTest {

    @Test
    fun `generate question set reaches target score`() {
        val generator = QuestionGenerator(currentIntos = 5.0f, random = Random(42))
        val targetScore = 100
        val questions = generator.generateQuestionSet(targetScore)

        val totalScore = questions.sumOf { it.score }
        assertThat(totalScore).isAtLeast(targetScore)
    }

    @Test
    fun `beginner level generates simple questions`() {
        val generator = QuestionGenerator(currentIntos = 1.0f, random = Random(42))
        val questions = generator.generateQuestionSet(50)

        // Most questions should be additions
        val additions = questions.filterIsInstance<Question.Arithmetic>()
            .filter { it.operation == OperationType.ADD }
        assertThat(additions).isNotEmpty()

        // Operands should be small
        additions.forEach { q ->
            assertThat(q.operand1).isAtMost(50)
            assertThat(q.operand2).isAtMost(50)
        }
    }

    @Test
    fun `advanced level generates harder questions`() {
        val generator = QuestionGenerator(currentIntos = 20.0f, random = Random(42))
        val questions = generator.generateQuestionSet(500)

        // Should include multiplications and divisions
        val hasMultiply = questions.any {
            it is Question.Arithmetic && it.operation == OperationType.MULTIPLY
        }
        val hasDivide = questions.any {
            it is Question.Arithmetic && it.operation == OperationType.DIVIDE
        }

        assertThat(hasMultiply || hasDivide).isTrue()
    }

    @Test
    fun `matrix questions placed at end`() {
        val generator = QuestionGenerator(currentIntos = 15.0f, random = Random(42))
        val questions = generator.generateQuestionSet(200)

        val matrixIndices = questions.mapIndexedNotNull { index, question ->
            if (question is Question.Matrix) index else null
        }

        if (matrixIndices.isNotEmpty()) {
            val lastMatrixIndex = matrixIndices.last()
            val lastQuestionIndex = questions.size - 1

            // Matrix questions should be near the end
            assertThat(lastMatrixIndex).isAtLeast(questions.size - matrixIndices.size - 1)
        }
    }

    @Test
    fun `operation mix respected`() {
        val mix = QuestionGenerator.OperationMix(
            addPercent = 1.0f,
            subtractPercent = 0.0f,
            multiplyPercent = 0.0f,
            dividePercent = 0.0f,
            matrixPercent = 0.0f,
            matrixEnabled = false
        )

        val generator = QuestionGenerator(currentIntos = 5.0f, random = Random(42))
        val questions = generator.generateQuestionSet(100, mix)

        // All should be additions
        questions.filterIsInstance<Question.Arithmetic>().forEach { q ->
            assertThat(q.operation).isEqualTo(OperationType.ADD)
        }
    }

    @Test
    fun `matrix disabled when not enabled`() {
        val mix = QuestionGenerator.OperationMix(matrixEnabled = false)
        val generator = QuestionGenerator(currentIntos = 20.0f, random = Random(42))
        val questions = generator.generateQuestionSet(200, mix)

        val hasMatrix = questions.any { it is Question.Matrix }
        assertThat(hasMatrix).isFalse()
    }

    @Test
    fun `division always produces integer results`() {
        val generator = QuestionGenerator(currentIntos = 10.0f, random = Random(42))
        val questions = generator.generateQuestionSet(200)

        val divisions = questions.filterIsInstance<Question.Arithmetic>()
            .filter { it.operation == OperationType.DIVIDE }

        divisions.forEach { q ->
            // Check that division is exact
            assertThat(q.operand1 % q.operand2).isEqualTo(0)
            assertThat(q.correctAnswer).isEqualTo(q.operand1 / q.operand2)
        }
    }

    @Test
    fun `subtraction produces positive results`() {
        val generator = QuestionGenerator(currentIntos = 10.0f, random = Random(42))
        val questions = generator.generateQuestionSet(200)

        val subtractions = questions.filterIsInstance<Question.Arithmetic>()
            .filter { it.operation == OperationType.SUBTRACT }

        subtractions.forEach { q ->
            assertThat(q.correctAnswer).isAtLeast(0)
        }
    }

    @Test
    fun `progression level descriptions`() {
        assertThat(QuestionGenerator.getProgressionLevel(1.0f)).contains("Beginner")
        assertThat(QuestionGenerator.getProgressionLevel(4.0f)).contains("Learning")
        assertThat(QuestionGenerator.getProgressionLevel(8.0f)).contains("Intermediate")
        assertThat(QuestionGenerator.getProgressionLevel(12.0f)).contains("Advanced")
        assertThat(QuestionGenerator.getProgressionLevel(25.0f)).contains("Expert")
        assertThat(QuestionGenerator.getProgressionLevel(50.0f)).contains("Master")
    }

    @Test
    fun `arithmetic questions have correct answers`() {
        val generator = QuestionGenerator(currentIntos = 5.0f, random = Random(42))
        val questions = generator.generateQuestionSet(100)

        questions.filterIsInstance<Question.Arithmetic>().forEach { q ->
            val expected = when (q.operation) {
                OperationType.ADD -> q.operand1 + q.operand2
                OperationType.SUBTRACT -> q.operand1 - q.operand2
                OperationType.MULTIPLY -> q.operand1 * q.operand2
                OperationType.DIVIDE -> q.operand1 / q.operand2
                OperationType.MATRIX -> 0 // Not tested here
            }
            assertThat(q.correctAnswer).isEqualTo(expected)
        }
    }
}
