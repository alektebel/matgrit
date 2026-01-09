package com.matgrit.ui.test

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.google.common.truth.Truth.assertThat
import com.matgrit.data.database.TestSession
import com.matgrit.data.database.TestSessionDao
import com.matgrit.data.repository.TestSessionRepository
import io.mockk.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class TestViewModelTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    private val testDispatcher = StandardTestDispatcher()

    private lateinit var dao: TestSessionDao
    private lateinit var repository: TestSessionRepository
    private lateinit var viewModel: TestViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)

        dao = mockk(relaxed = true)
        repository = mockk(relaxed = true)

        // Mock default INTOS
        coEvery { repository.getCurrentIntos() } returns 5.0f
        coEvery { repository.insertTestSession(any()) } just Runs

        viewModel = TestViewModel(repository, durationSeconds = 30)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initial state is idle`() = runTest {
        assertThat(viewModel.uiState.value.testState).isInstanceOf(TestState.Idle::class.java)
    }

    @Test
    fun `start test transitions to in progress`() = runTest {
        viewModel.startTest()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertThat(state.testState).isInstanceOf(TestState.InProgress::class.java)
        assertThat(state.currentQuestion).isNotNull()
        assertThat(state.totalQuestions).isGreaterThan(0)
        assertThat(state.timeRemainingSeconds).isEqualTo(30)
    }

    @Test
    fun `timer counts down`() = runTest {
        viewModel.startTest()
        advanceUntilIdle()

        val initialTime = viewModel.uiState.value.timeRemainingSeconds
        assertThat(initialTime).isEqualTo(30)

        // Advance 1 second
        advanceTimeBy(1000)
        assertThat(viewModel.uiState.value.timeRemainingSeconds).isEqualTo(29)

        // Advance 5 more seconds
        advanceTimeBy(5000)
        assertThat(viewModel.uiState.value.timeRemainingSeconds).isEqualTo(24)
    }

    @Test
    fun `update answer filters invalid characters`() = runTest {
        viewModel.startTest()
        advanceUntilIdle()

        viewModel.updateAnswer("123abc")
        assertThat(viewModel.uiState.value.userAnswer).isEqualTo("123")

        viewModel.updateAnswer("-45")
        assertThat(viewModel.uiState.value.userAnswer).isEqualTo("-45")
    }

    @Test
    fun `submit correct answer shows positive feedback`() = runTest {
        viewModel.startTest()
        advanceUntilIdle()

        val question = viewModel.uiState.value.currentQuestion
        assertThat(question).isNotNull()

        viewModel.updateAnswer(question!!.correctAnswer.toString())
        viewModel.submitAnswer()
        advanceTimeBy(100)

        val feedback = viewModel.uiState.value.answerFeedback
        assertThat(feedback).isNotNull()
        assertThat(feedback?.isCorrect).isTrue()
    }

    @Test
    fun `submit incorrect answer shows negative feedback`() = runTest {
        viewModel.startTest()
        advanceUntilIdle()

        val question = viewModel.uiState.value.currentQuestion
        assertThat(question).isNotNull()

        val wrongAnswer = question!!.correctAnswer + 999
        viewModel.updateAnswer(wrongAnswer.toString())
        viewModel.submitAnswer()
        advanceTimeBy(100)

        val feedback = viewModel.uiState.value.answerFeedback
        assertThat(feedback).isNotNull()
        assertThat(feedback?.isCorrect).isFalse()
        assertThat(feedback?.correctAnswer).isEqualTo(question.correctAnswer)
    }

    @Test
    fun `test completes after all questions answered`() = runTest {
        viewModel.startTest()
        advanceUntilIdle()

        val totalQuestions = viewModel.uiState.value.totalQuestions

        // Answer all questions
        repeat(totalQuestions) {
            val question = viewModel.uiState.value.currentQuestion
            viewModel.updateAnswer(question!!.correctAnswer.toString())
            viewModel.submitAnswer()
            advanceTimeBy(1000) // Wait for transition
        }

        advanceUntilIdle()

        assertThat(viewModel.uiState.value.testState).isInstanceOf(TestState.Completed::class.java)
        assertThat(viewModel.uiState.value.testSummary).isNotNull()
    }

    @Test
    fun `test completes when timer expires`() = runTest {
        viewModel.startTest()
        advanceUntilIdle()

        // Advance time to expiry
        advanceTimeBy(31_000) // 31 seconds
        advanceUntilIdle()

        assertThat(viewModel.uiState.value.testState).isInstanceOf(TestState.Completed::class.java)
    }

    @Test
    fun `test summary calculates INTOS correctly`() = runTest {
        viewModel.startTest()
        advanceUntilIdle()

        // Answer all questions correctly
        val totalQuestions = viewModel.uiState.value.totalQuestions
        repeat(totalQuestions) {
            val question = viewModel.uiState.value.currentQuestion
            viewModel.updateAnswer(question!!.correctAnswer.toString())
            viewModel.submitAnswer()
            advanceTimeBy(1000)
        }

        advanceUntilIdle()

        val summary = viewModel.uiState.value.testSummary
        assertThat(summary).isNotNull()
        assertThat(summary?.correctCount).isEqualTo(totalQuestions)
        assertThat(summary?.questionCount).isEqualTo(totalQuestions)
        assertThat(summary?.accuracyPercent).isEqualTo(100)
        assertThat(summary?.intos).isGreaterThan(0f)
    }

    @Test
    fun `reset test returns to idle state`() = runTest {
        viewModel.startTest()
        advanceUntilIdle()

        viewModel.resetTest()

        assertThat(viewModel.uiState.value.testState).isInstanceOf(TestState.Idle::class.java)
        assertThat(viewModel.uiState.value.currentQuestion).isNull()
    }

    @Test
    fun `completed test saves to repository`() = runTest {
        viewModel.startTest()
        advanceUntilIdle()

        // Complete the test by timeout
        advanceTimeBy(31_000)
        advanceUntilIdle()

        // Verify repository was called to insert test session
        coVerify { repository.insertTestSession(any()) }
    }
}
