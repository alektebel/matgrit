package com.matgrit

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Test that the app compiles and launches successfully
 */
@RunWith(AndroidJUnit4::class)
class CompilationTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun appLaunchesSuccessfully() {
        // If we get here, the app compiled and launched
        assertThat(composeTestRule.activity).isNotNull()
    }

    @Test
    fun activityIsNotFinishing() {
        assertThat(composeTestRule.activity.isFinishing).isFalse()
    }

    @Test
    fun activityIsNotDestroyed() {
        assertThat(composeTestRule.activity.isDestroyed).isFalse()
    }
}
