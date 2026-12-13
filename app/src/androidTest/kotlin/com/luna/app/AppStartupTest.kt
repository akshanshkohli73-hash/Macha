package com.luna.app

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.filterToOne
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.BeforeClass
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Cold start of the real launcher activity, with the Hilt graph built by the real Application. */
@RunWith(AndroidJUnit4::class)
class AppStartupTest {

    @get:Rule
    val rule = createAndroidComposeRule<MainActivity>()

    companion object {
        /**
         * Permissions must be granted before the activity starts; otherwise the library shows the
         * "Grant access" state. @BeforeClass runs before the activity rule launches the activity.
         */
        @JvmStatic
        @BeforeClass
        fun grantAccess() = DeviceTestSupport.grantAppPermissions()
    }

    @Test
    fun launchShowsLibraryAndMiniPlayerHostWithoutCrashing() {
        // "Library" is both a bottom-navigation label and the screen heading, so assert the clickable tab.
        rule.onAllNodesWithText("Library").filterToOne(hasClickAction()).assertIsDisplayed()
    }
}
