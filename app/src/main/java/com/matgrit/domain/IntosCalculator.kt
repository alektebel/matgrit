package com.matgrit.domain

/**
 * INTOS (Integer Operations Per Second) calculation and smoothing
 */
object IntosCalculator {

    /**
     * Calculate INTOS for a single test session
     *
     * INTOS = (total_correct_score / duration_seconds) × accuracy_factor
     * where accuracy_factor = correct_questions / total_questions
     */
    fun calculateIntos(
        totalScore: Int,
        durationSeconds: Int,
        correctCount: Int,
        questionCount: Int
    ): Float {
        if (durationSeconds <= 0 || questionCount <= 0) return 0f

        val accuracyFactor = correctCount.toFloat() / questionCount.toFloat()
        val rawIntos = totalScore.toFloat() / durationSeconds.toFloat()

        return rawIntos * accuracyFactor
    }

    /**
     * Apply Exponential Moving Average (EMA) smoothing
     *
     * new_INTOS = alpha × current_test_INTOS + (1 - alpha) × old_INTOS
     * Default alpha = 0.3 (30% weight to new test, 70% to old average)
     */
    fun applyEma(oldIntos: Float, newIntos: Float, alpha: Float = 0.3f): Float {
        if (oldIntos <= 0f) return newIntos // First test
        return alpha * newIntos + (1 - alpha) * oldIntos
    }

    /**
     * Calculate current INTOS from recent test history
     * Uses simple average of last N tests
     */
    fun calculateCurrentIntos(recentIntosValues: List<Float>): Float {
        if (recentIntosValues.isEmpty()) return 1.0f // Beginner default
        return recentIntosValues.average().toFloat()
    }

    /**
     * Calculate target difficulty for next test
     * Target = current_intos × duration_seconds × 1.10
     * (Aim ~10% harder than recent performance)
     */
    fun calculateTargetScore(currentIntos: Float, durationSeconds: Int): Int {
        return (currentIntos * durationSeconds * 1.10f).toInt()
    }
}
