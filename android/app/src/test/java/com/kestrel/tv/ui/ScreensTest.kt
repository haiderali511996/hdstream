package com.kestrel.tv.ui

import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import com.github.takahirom.roborazzi.captureRoboImage
import com.kestrel.tv.MainActivity
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Drives the real app on the JVM and saves screenshots to build/outputs/roborazzi
 * when run with -Proborazzi.record=true.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w411dp-h891dp-xxhdpi")
class ScreensTest {
    @get:Rule val rule = createAndroidComposeRule<MainActivity>()

    private fun shot(name: String) {
        rule.waitForIdle()
        rule.onRoot().captureRoboImage("build/outputs/roborazzi/$name.png")
    }

    @Test fun phoneScreens() {
        rule.onNodeWithText("Categories".uppercase()).assertExists()
        shot("home")

        rule.onAllNodesWithText("Generative").onFirst().performClick()
        rule.onNodeWithText("Fractal Drift").assertExists()
        shot("guide-generative")

        rule.onNodeWithText("Countries").performClick()
        rule.onNodeWithText("Browse by country").assertExists()
        shot("countries")

        rule.onNodeWithText("Playlists").performClick()
        rule.onNodeWithText("Where your channels come from").assertExists()
        shot("playlists")

        rule.onNodeWithText("Search").performClick()
        shot("search")
    }

    @Test fun playerOpensAChannel() {
        rule.onAllNodesWithText("Colour Bars").onFirst().performClick()
        rule.onAllNodesWithText("CHANNELS").onFirst().assertExists()
        shot("player")
    }
}
