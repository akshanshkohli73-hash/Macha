package com.luna.app

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.isSelected
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodes
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.waitUntil
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.luna.core.data.settings.ThemeSettingsStore
import com.luna.core.domain.model.ThemeMode
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.BeforeClass
import org.junit.Rule
import org.junit.Test
import org.junit.rules.RuleChain
import org.junit.rules.TestRule
import org.junit.runners.model.Statement
import org.junit.runner.RunWith

/**
 * A choice saved before the app starts is the one Settings shows when it opens. The saved value is
 * written by a rule that runs before the activity launches, so the first frame already reads it.
 * This checks the saved-selection path. It does not kill the process; see the limitations report.
 */
@RunWith(AndroidJUnit4::class)
class SettingsSavedChoiceDeviceTest {

    private val store = ThemeSettingsStore(DeviceTestSupport.context)

    /** Writes the saved mode before the activity rule starts the app. */
    private val seedAmoled = TestRule { base, _ ->
        object : Statement() {
            override fun evaluate() {
                runBlocking { store.writeMode(ThemeMode.AMOLED_BLACK) }
                base.evaluate()
            }
        }
    }

    private val activity = createAndroidComposeRule<MainActivity>()

    @get:Rule
    val chain: RuleChain = RuleChain.outerRule(seedAmoled).around(activity)

    companion object {
        @JvmStatic
        @BeforeClass
        fun grantAccess() = DeviceTestSupport.grantAppPermissions()
    }

    @After
    fun restoreDefault() = runBlocking { store.writeMode(ThemeMode.MACHA_DARK) }

    @Test
    fun savedAmoledIsSelectedWhenSettingsOpensAfterLaunch() {
        activity.onNodeWithContentDescription("Settings").performClick()
        activity.waitUntil(10_000) {
            activity.onAllNodes(hasText("AMOLED black") and isSelected()).fetchSemanticsNodes().isNotEmpty()
        }
        activity.onNodeWithText("AMOLED black").assertIsDisplayed()
        activity.onAllNodes(hasText("Macha dark") and isSelected()).assertCountEquals(0)
    }
}
