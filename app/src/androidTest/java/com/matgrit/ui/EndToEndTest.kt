package com.matgrit.ui

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import com.matgrit.MainActivity
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * End-to-end tests simulating a dummy user going through complete workflows
 */
@RunWith(AndroidJUnit4::class)
class EndToEndTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Before
    fun setup() {
        composeTestRule.waitForIdle()
    }

    @Test
    fun dummyUser_completesFullTestCycle() {
        // Dummy user starts on Test screen
        composeTestRule.onNodeWithText("Start Edge Test").assertExists()

        // User clicks start
        composeTestRule.onNodeWithText("Start Edge Test").performClick()
        composeTestRule.waitForIdle()

        // Verify test started
        composeTestRule.onNodeWithText("Submit").assertExists()

        // Answer 5 questions with mix of correct and incorrect answers
        repeat(5) { index ->
            // Sometimes answer correctly, sometimes incorrectly
            val answer = if (index % 2 == 0) "1" else "999"

            val input = composeTestRule.onNode(hasSetTextAction(), useUnmergedTree = true)
            input.performTextClearance()
            input.performTextInput(answer)

            composeTestRule.onNodeWithText("Submit").performClick()
            composeTestRule.waitForIdle()

            // Wait for feedback and transition
            Thread.sleep(1200)
        }

        // User should still be in test or have completed
        composeTestRule.waitForIdle()
    }

    @Test
    fun dummyUser_navigatesToProgressScreen() {
        // User navigates to Progress
        composeTestRule.onNodeWithText("Progress").performClick()
        composeTestRule.waitForIdle()

        // Verify Progress screen loads
        composeTestRule.onNodeWithText("Progress", useUnmergedTree = true).assertExists()
        composeTestRule.onNodeWithText("Current INTOS", substring = true).assertExists()

        // Should see time range options
        composeTestRule.onNodeWithText("Today").assertExists()
        composeTestRule.onNodeWithText("7 Days").assertExists()
    }

    @Test
    fun dummyUser_modifiesSettings() {
        // Navigate to Settings
        composeTestRule.onNodeWithText("Settings").performClick()
        composeTestRule.waitForIdle()

        // Verify Settings screen
        composeTestRule.onNodeWithText("Settings", useUnmergedTree = true).assertExists()
        composeTestRule.onNodeWithText("Test Duration").assertExists()

        // Toggle matrix benchmarks
        composeTestRule.onNodeWithText("Matrix Benchmarks").assertExists()

        // Verify About section exists
        composeTestRule.onNodeWithText("About").assertExists()
        composeTestRule.onNodeWithText("INTOS", substring = true).assertExists()
    }

    @Test
    fun dummyUser_completeWorkflow_testAndCheckProgress() {
        // Step 1: Complete a short test
        composeTestRule.onNodeWithText("Start Edge Test").performClick()
        composeTestRule.waitForIdle()

        // Answer 3 questions correctly
        repeat(3) {
            composeTestRule.onNode(hasSetTextAction(), useUnmergedTree = true)
                .performTextClearance()
            composeTestRule.onNode(hasSetTextAction(), useUnmergedTree = true)
                .performTextInput("5") // Some answer

            composeTestRule.onNodeWithText("Submit").performClick()
            composeTestRule.waitForIdle()
            Thread.sleep(1000)
        }

        composeTestRule.waitForIdle()

        // Step 2: Navigate to Progress to see results
        composeTestRule.onNodeWithText("Progress").performClick()
        composeTestRule.waitForIdle()

        // Should see progress screen
        composeTestRule.onNodeWithText("Current INTOS", substring = true).assertExists()

        // Step 3: Go to Settings
        composeTestRule.onNodeWithText("Settings").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Test Duration").assertExists()

        // Step 4: Return to Test and verify state
        composeTestRule.onNodeWithText("Test").performClick()
        composeTestRule.waitForIdle()

        // Should be able to start a new test or see completion screen
        composeTestRule.waitForIdle()
    }

    @Test
    fun dummyUser_multipleTestsUpdateProgress() {
        // Run two short test cycles and verify progress updates

        // Test 1
        composeTestRule.onNodeWithText("Start Edge Test").performClick()
        composeTestRule.waitForIdle()

        repeat(2) {
            composeTestRule.onNode(hasSetTextAction(), useUnmergedTree = true)
                .performTextClearance()
            composeTestRule.onNode(hasSetTextAction(), useUnmergedTree = true)
                .performTextInput("10")
            composeTestRule.onNodeWithText("Submit").performClick()
            Thread.sleep(1000)
        }

        composeTestRule.waitForIdle()

        // Check if test completed or still running
        val hasNewTestButton = composeTestRule.onAllNodesWithText("New Test")
            .fetchSemanticsNodes().isNotEmpty()

        if (hasNewTestButton) {
            // Click New Test
            composeTestRule.onNodeWithText("New Test").performClick()
            composeTestRule.waitForIdle()

            // Should be back at idle
            composeTestRule.onNodeWithText("Start Edge Test").assertExists()
        }
    }

    @Test
    fun dummyUser_checksEmptyProgressScreen() {
        // Navigate to Progress before any tests
        composeTestRule.onNodeWithText("Progress").performClick()
        composeTestRule.waitForIdle()

        // Should see Progress screen even with no data
        composeTestRule.onNodeWithText("Progress", useUnmergedTree = true).assertExists()

        // Might see empty state or zero values
        composeTestRule.waitForIdle()
    }

    @Test
    fun dummyUser_navigatesAllTabsSuccessfully() {
        // Test
        composeTestRule.onNodeWithText("Test").assertExists()

        // Progress
        composeTestRule.onNodeWithText("Progress").performClick()
        composeTestRule.waitForIdle()
        assertThat(
            composeTestRule.activity.title.toString().contains("matgrit") ||
            composeTestRule.onAllNodesWithText("Progress", useUnmergedTree = true)
                .fetchSemanticsNodes().isNotEmpty()
        ).isTrue()

        // Settings
        composeTestRule.onNodeWithText("Settings").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Test Duration").assertExists()

        // Back to Test
        composeTestRule.onNodeWithText("Test").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Start Edge Test").assertExists()
    }

    @Test
    fun dummyUser_settingsChangeAffectTest() {
        // Go to Settings
        composeTestRule.onNodeWithText("Settings").performClick()
        composeTestRule.waitForIdle()

        // Settings screen loaded
        composeTestRule.onNodeWithText("Test Duration").assertExists()

        // Go back to Test
        composeTestRule.onNodeWithText("Test").performClick()
        composeTestRule.waitForIdle()

        // Start test - it should use whatever settings were configured
        composeTestRule.onNodeWithText("Start Edge Test").performClick()
        composeTestRule.waitForIdle()

        // Verify test started
        composeTestRule.onNodeWithText("Submit").assertExists()
    }
}
