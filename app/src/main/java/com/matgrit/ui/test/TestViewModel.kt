package com.matgrit.ui.test

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.matgrit.data.database.TestSession
import com.matgrit.data.model.Question
import com.matgrit.data.repository.TestSessionRepository
import com.matgrit.domain.IntosCalculator
import com.matgrit.domain.QuestionGenerator
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TestUiState(
    val testState: TestState = TestState.Idle,
    val currentQuestion: Question? = null,
    val questionIndex: Int = 0,
    val totalQuestions: Int = 0,
    val timeRemainingSeconds: Int = 0,
    val userAnswer: String = "",
    val answerFeedback: AnswerFeedback? = null,
    val testSummary: TestSummary? = null
)

sealed class TestState {
    object Idle : TestState()
    object InProgress : TestState()
    object Completed : TestState()
}

data class AnswerFeedback(
    val isCorrect: Boolean,
    val correctAnswer: Int,
    val showTime: Long = System.currentTimeMillis()
)

data class TestSummary(
    val totalScore: Int,
    val correctCount: Int,
    val questionCount: Int,
    val durationSeconds: Int,
    val intos: Float,
    val accuracyPercent: Int
)

class TestViewModel(
    private val repository: TestSessionRepository,
    private val durationSeconds: Int = 60
) : ViewModel() {

    private val _uiState = MutableStateFlow(TestUiState())
    val uiState: StateFlow<TestUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null
    private var questions: List<Question> = emptyList()
    private var answers: MutableList<Pair<Question, Int?>> = mutableListOf()
    private var testStartTime: Long = 0

    /**
     * Start a new edge test
     */
    fun startTest() {
        viewModelScope.launch {
            // Get current skill level
            val currentIntos = repository.getCurrentIntos()

            // Calculate target score
            val targetScore = IntosCalculator.calculateTargetScore(currentIntos, durationSeconds)

            // Generate questions
            val generator = QuestionGenerator(currentIntos)
            val mix = QuestionGenerator.OperationMix() // Use default mix for now
            questions = generator.generateQuestionSet(targetScore, mix)

            // Initialize test state
            answers = MutableList(questions.size) { questions[it] to null }
            testStartTime = System.currentTimeMillis()

            _uiState.update {
                it.copy(
                    testState = TestState.InProgress,
                    currentQuestion = questions.firstOrNull(),
                    questionIndex = 0,
                    totalQuestions = questions.size,
                    timeRemainingSeconds = durationSeconds,
                    userAnswer = "",
                    answerFeedback = null
                )
            }

            startTimer()
        }
    }

    /**
     * Start countdown timer
     */
    private fun startTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (_uiState.value.timeRemainingSeconds > 0 && _uiState.value.testState == TestState.InProgress) {
                delay(1000)
                _uiState.update { it.copy(timeRemainingSeconds = it.timeRemainingSeconds - 1) }
            }

            // Time's up
            if (_uiState.value.testState == TestState.InProgress) {
                completeTest()
            }
        }
    }

    /**
     * Update user's answer input
     */
    fun updateAnswer(answer: String) {
        // Only allow digits and minus sign
        val filtered = answer.filter { it.isDigit() || it == '-' }
        _uiState.update { it.copy(userAnswer = filtered) }
    }

    /**
     * Submit current answer and move to next question
     */
    fun submitAnswer() {
        val currentState = _uiState.value
        val question = currentState.currentQuestion ?: return
        val userAnswer = currentState.userAnswer.toIntOrNull()

        // Record answer
        answers[currentState.questionIndex] = question to userAnswer

        // Check correctness
        val isCorrect = userAnswer == question.correctAnswer
        val feedback = AnswerFeedback(isCorrect, question.correctAnswer)

        _uiState.update { it.copy(answerFeedback = feedback) }

        // Move to next question after brief delay
        viewModelScope.launch {
            delay(800) // Show feedback briefly

            val nextIndex = currentState.questionIndex + 1
            if (nextIndex < questions.size) {
                // Next question
                _uiState.update {
                    it.copy(
                        currentQuestion = questions[nextIndex],
                        questionIndex = nextIndex,
                        userAnswer = "",
                        answerFeedback = null
                    )
                }
            } else {
                // Test complete
                completeTest()
            }
        }
    }

    /**
     * Complete the test and save results
     */
    private fun completeTest() {
        timerJob?.cancel()

        val correctCount = answers.count { (question, answer) ->
            answer == question.correctAnswer
        }
        val totalScore = answers
            .filter { (question, answer) -> answer == question.correctAnswer }
            .sumOf { (question, _) -> question.score }

        val questionCount = questions.size
        val actualDuration = durationSeconds // Use requested duration per docs

        val intos = IntosCalculator.calculateIntos(
            totalScore,
            actualDuration,
            correctCount,
            questionCount
        )

        val accuracyPercent = if (questionCount > 0) {
            ((correctCount * 100) / questionCount)
        } else 0

        val summary = TestSummary(
            totalScore = totalScore,
            correctCount = correctCount,
            questionCount = questionCount,
            durationSeconds = actualDuration,
            intos = intos,
            accuracyPercent = accuracyPercent
        )

        // Save to database
        viewModelScope.launch {
            val session = TestSession(
                timestamp = System.currentTimeMillis(),
                durationSeconds = actualDuration,
                totalScore = totalScore,
                correctCount = correctCount,
                questionCount = questionCount,
                intos = intos,
                mode = "normal"
            )
            repository.insertTestSession(session)
        }

        _uiState.update {
            it.copy(
                testState = TestState.Completed,
                testSummary = summary
            )
        }
    }

    /**
     * Reset to idle state
     */
    fun resetTest() {
        timerJob?.cancel()
        _uiState.value = TestUiState()
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }
}
