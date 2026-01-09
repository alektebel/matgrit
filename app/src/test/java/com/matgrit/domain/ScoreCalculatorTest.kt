package com.matgrit.domain

import com.google.common.truth.Truth.assertThat
import com.matgrit.data.model.OperationType
import org.junit.Test

class ScoreCalculatorTest {

    @Test
    fun `single digit addition without carry`() {
        val score = ScoreCalculator.calculateArithmeticScore(6, 3, OperationType.ADD)
        assertThat(score).isEqualTo(1)
    }

    @Test
    fun `single digit addition with carry`() {
        val score = ScoreCalculator.calculateArithmeticScore(8, 5, OperationType.ADD)
        assertThat(score).isEqualTo(2)
    }

    @Test
    fun `teen plus single with carry`() {
        val score = ScoreCalculator.calculateArithmeticScore(17, 8, OperationType.ADD)
        assertThat(score).isEqualTo(3)
    }

    @Test
    fun `two digit addition`() {
        val score = ScoreCalculator.calculateArithmeticScore(23, 19, OperationType.ADD)
        assertThat(score).isAtLeast(4)
    }

    @Test
    fun `two digit addition with multiple carries`() {
        val score = ScoreCalculator.calculateArithmeticScore(47, 38, OperationType.ADD)
        assertThat(score).isAtLeast(5)
    }

    @Test
    fun `subtraction same as addition`() {
        val addScore = ScoreCalculator.calculateArithmeticScore(23, 19, OperationType.ADD)
        val subScore = ScoreCalculator.calculateArithmeticScore(23, 19, OperationType.SUBTRACT)
        assertThat(subScore).isEqualTo(addScore)
    }

    @Test
    fun `small multiplication`() {
        val score = ScoreCalculator.calculateArithmeticScore(4, 5, OperationType.MULTIPLY)
        assertThat(score).isAtLeast(2)
        assertThat(score).isAtMost(6)
    }

    @Test
    fun `larger multiplication`() {
        val score = ScoreCalculator.calculateArithmeticScore(7, 8, OperationType.MULTIPLY)
        assertThat(score).isAtLeast(7)
    }

    @Test
    fun `multiplication with teen`() {
        val score = ScoreCalculator.calculateArithmeticScore(12, 7, OperationType.MULTIPLY)
        assertThat(score).isAtLeast(7)
    }

    @Test
    fun `division score`() {
        val score = ScoreCalculator.calculateArithmeticScore(24, 6, OperationType.DIVIDE)
        assertThat(score).isGreaterThan(0)
    }

    @Test
    fun `matrix 2x2 score`() {
        val score = ScoreCalculator.calculateMatrixScore(2, 2, 2, 2, avgMultScore = 4, avgAddScore = 1)
        // 2×2×2 matrix: 4 elements, each needs 2 mults + 1 add = 4*2 + 4*1 = 12
        // Total: 4 * (2*4 + 1*1) = 4 * 9 = 36
        assertThat(score).isEqualTo(36)
    }

    @Test
    fun `matrix 3x3 score`() {
        val score = ScoreCalculator.calculateMatrixScore(3, 3, 3, 3, avgMultScore = 4, avgAddScore = 1)
        // 3×3×3 matrix: 9 elements, each needs 3 mults + 2 adds = 3*4 + 2*1 = 14
        // Total: 9 * 14 = 126
        assertThat(score).isEqualTo(126)
    }

    @Test
    fun `has carry detection`() {
        assertThat(ScoreCalculator.hasCarry(8, 5)).isTrue()
        assertThat(ScoreCalculator.hasCarry(6, 3)).isFalse()
        assertThat(ScoreCalculator.hasCarry(47, 38)).isTrue()
    }

    @Test
    fun `score increases with complexity`() {
        val score1 = ScoreCalculator.calculateArithmeticScore(2, 3, OperationType.ADD)
        val score2 = ScoreCalculator.calculateArithmeticScore(8, 9, OperationType.ADD)
        val score3 = ScoreCalculator.calculateArithmeticScore(47, 38, OperationType.ADD)

        assertThat(score2).isAtLeast(score1)
        assertThat(score3).isAtLeast(score2)
    }
}
