package com.matgrit.domain

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class IntosCalculatorTest {

    @Test
    fun `calculate INTOS with perfect accuracy`() {
        val intos = IntosCalculator.calculateIntos(
            totalScore = 100,
            durationSeconds = 60,
            correctCount = 20,
            questionCount = 20
        )
        // 100 / 60 * (20/20) = 1.667 * 1.0 = 1.667
        assertThat(intos).isWithin(0.01f).of(1.667f)
    }

    @Test
    fun `calculate INTOS with 50 percent accuracy`() {
        val intos = IntosCalculator.calculateIntos(
            totalScore = 100,
            durationSeconds = 60,
            correctCount = 10,
            questionCount = 20
        )
        // 100 / 60 * (10/20) = 1.667 * 0.5 = 0.833
        assertThat(intos).isWithin(0.01f).of(0.833f)
    }

    @Test
    fun `calculate INTOS with zero correct answers`() {
        val intos = IntosCalculator.calculateIntos(
            totalScore = 100,
            durationSeconds = 60,
            correctCount = 0,
            questionCount = 20
        )
        assertThat(intos).isEqualTo(0f)
    }

    @Test
    fun `calculate INTOS with zero duration returns zero`() {
        val intos = IntosCalculator.calculateIntos(
            totalScore = 100,
            durationSeconds = 0,
            correctCount = 20,
            questionCount = 20
        )
        assertThat(intos).isEqualTo(0f)
    }

    @Test
    fun `apply EMA smoothing`() {
        val oldIntos = 10.0f
        val newIntos = 20.0f
        val smoothed = IntosCalculator.applyEma(oldIntos, newIntos, alpha = 0.3f)

        // 0.3 * 20 + 0.7 * 10 = 6 + 7 = 13
        assertThat(smoothed).isWithin(0.01f).of(13.0f)
    }

    @Test
    fun `apply EMA with zero old INTOS returns new INTOS`() {
        val oldIntos = 0.0f
        val newIntos = 15.0f
        val smoothed = IntosCalculator.applyEma(oldIntos, newIntos)

        assertThat(smoothed).isEqualTo(newIntos)
    }

    @Test
    fun `calculate current INTOS from history`() {
        val history = listOf(1.0f, 2.0f, 3.0f, 4.0f, 5.0f)
        val current = IntosCalculator.calculateCurrentIntos(history)

        // Average: (1+2+3+4+5)/5 = 3.0
        assertThat(current).isWithin(0.01f).of(3.0f)
    }

    @Test
    fun `calculate current INTOS from empty history returns default`() {
        val current = IntosCalculator.calculateCurrentIntos(emptyList())
        assertThat(current).isEqualTo(1.0f)
    }

    @Test
    fun `calculate target score`() {
        val currentIntos = 5.0f
        val durationSeconds = 60
        val targetScore = IntosCalculator.calculateTargetScore(currentIntos, durationSeconds)

        // 5.0 * 60 * 1.10 = 330
        assertThat(targetScore).isEqualTo(330)
    }

    @Test
    fun `target score is 10 percent harder than current performance`() {
        val currentIntos = 10.0f
        val durationSeconds = 120
        val targetScore = IntosCalculator.calculateTargetScore(currentIntos, durationSeconds)

        // Expected baseline: 10 * 120 = 1200
        // With 10% increase: 1200 * 1.10 = 1320
        assertThat(targetScore).isEqualTo(1320)
    }
}
