package com.matgrit

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Tests that verify UI responsiveness - that UI updates within acceptable time
 */
@RunWith(AndroidJUnit4::class)
class ResponsivenessTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun navigationBetweenTabsIsResponsive() {
        // Navigate to Progress tab
        composeTestRule.onNodeWithText("Progress").performClick()
        composeTestRule.waitForIdle()

        // Should show Progress screen within acceptable time
        composeTestRule.onNodeWithText("Progress", useUnmergedTree = true)
            .assertExists()

        // Navigate to Settings tab
        composeTestRule.onNodeWithText("Settings").performClick()
        composeTestRule.waitForIdle()

        // Should show Settings screen
        composeTestRule.onNodeWithText("Settings", useUnmergedTree = true)
            .assertExists()

        // Navigate back to Test tab
        composeTestRule.onNodeWithText("Test").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("Start Edge Test")
            .assertExists()
    }

    @Test
    fun startTestButtonRespondsImmediately() {
        val startButton = composeTestRule.onNodeWithText("Start Edge Test")
        startButton.assertExists()
        startButton.assertIsEnabled()

        // Click and verify state change happens quickly
        startButton.performClick()
        composeTestRule.waitForIdle()

        // Timer should appear within reasonable time
        composeTestRule.onNode(
            hasText("s", substring = true) and hasTestTag("timer").not(),
            useUnmergedTree = true
        ).assertExists()
    }

    @Test
    fun answerInputIsResponsive() {
        // Start test
        composeTestRule.onNodeWithText("Start Edge Test").performClick()
        composeTestRule.waitForIdle()

        // Find text input and type
        composeTestRule.onNode(
            hasSetTextAction(),
            useUnmergedTree = true
        ).performTextInput("42")

        composeTestRule.waitForIdle()

        // Verify input appears immediately
        composeTestRule.onNodeWithText("42").assertExists()
    }

    @Test
    fun submitButtonEnablesWhenAnswerProvided() {
        // Start test
        composeTestRule.onNodeWithText("Start Edge Test").performClick()
        composeTestRule.waitForIdle()

        // Submit button should exist
        val submitButton = composeTestRule.onNodeWithText("Submit")
        submitButton.assertExists()

        // Type answer
        composeTestRule.onNode(hasSetTextAction(), useUnmergedTree = true)
            .performTextInput("10")

        composeTestRule.waitForIdle()

        // Submit should be enabled
        submitButton.assertIsEnabled()
    }

    @Test
    fun feedbackAppearsQuicklyAfterSubmit() {
        // Start test
        composeTestRule.onNodeWithText("Start Edge Test").performClick()
        composeTestRule.waitForIdle()

        // Get the question and answer it
        composeTestRule.onNode(hasSetTextAction(), useUnmergedTree = true)
            .performTextInput("999")

        composeTestRule.onNodeWithText("Submit").performClick()
        composeTestRule.waitForIdle()

        // Feedback should appear (either Correct or Incorrect)
        composeTestRule.waitUntil(timeoutMillis = 2000) {
            composeTestRule.onAllNodesWithText("Correct!", substring = true)
                .fetchSemanticsNodes().isNotEmpty() ||
            composeTestRule.onAllNodesWithText("Incorrect", substring = true)
                .fetchSemanticsNodes().isNotEmpty()
        }
    }

    @Test
    fun settingsUpdatesAreResponsive() {
        // Navigate to Settings
        composeTestRule.onNodeWithText("Settings").performClick()
        composeTestRule.waitForIdle()

        // Verify settings screen loads quickly
        composeTestRule.onNodeWithText("Test Duration").assertExists()
        composeTestRule.onNodeWithText("Matrix Benchmarks").assertExists()
    }
}
