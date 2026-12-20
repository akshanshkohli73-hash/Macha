package com.luna.app

import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertDoesNotExist
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelected
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodes
import androidx.compose.ui.test.onNode
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.waitUntil
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.uiautomator.UiDevice
import com.luna.core.data.settings.ThemeSettingsStore
import com.luna.core.domain.model.ThemeMode
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.BeforeClass
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Settings → Appearance on the real activity, with the real DataStore. Each test starts from Macha
 * dark, opens Settings from the Library header, and checks what the screen shows. Screenshots are
 * evidence for review in the CI evidence branch. They are not pixel-asserted.
 */
@RunWith(AndroidJUnit4::class)
class SettingsAppearanceDeviceTest {

    @get:Rule
    val rule = createAndroidComposeRule<MainActivity>()

    private val device = UiDevice.getInstance(DeviceTestSupport.instrumentation)
    private val store = ThemeSettingsStore(DeviceTestSupport.context)

    companion object {
        @JvmStatic
        @BeforeClass
        fun grantAccess() = DeviceTestSupport.grantAppPermissions()

        private val selectedMatcher = { label: String ->
            hasText(label) and isSelected()
        }
    }

    @Before
    fun startFromMachaDark() {
        runBlocking { store.writeMode(ThemeMode.MACHA_DARK) }
        rule.waitForIdle()
    }

    @After
    fun restoreDefault() {
        device.setOrientationNatural()
        device.unfreezeRotation()
        runBlocking { store.writeMode(ThemeMode.MACHA_DARK) }
    }

    private fun openSettings() {
        rule.onNodeWithContentDescription("Settings").performClick()
        rule.waitUntil(10_000) {
            rule.onAllNodesWithAppearanceHeading().fetchSemanticsNodes().isNotEmpty()
        }
    }

    private fun androidx.compose.ui.test.ComposeTestRule.onAllNodesWithAppearanceHeading() =
        onAllNodes(hasText("Appearance") and SemanticsMatcher.keyIsDefined(SemanticsProperties.Heading))

    private fun awaitSelected(label: String) {
        rule.waitUntil(10_000) {
            rule.onAllNodes(selectedMatcher(label)).fetchSemanticsNodes().isNotEmpty()
        }
    }

    private fun awaitSavedMode(expected: ThemeMode) {
        val deadline = System.currentTimeMillis() + 10_000
        while (runBlocking { store.readMode() } != expected && System.currentTimeMillis() < deadline) {
            Thread.sleep(100)
        }
        assertEquals(expected, runBlocking { store.readMode() })
    }

    @Test
    fun settingsOpensFromTheLibraryHeaderAndBackReturnsToLibrary() {
        openSettings()
        rule.onNodeWithText("Appearance").assertIsDisplayed()

        device.pressBack()
        rule.waitUntil(10_000) {
            rule.onAllNodes(hasText("Appearance")).fetchSemanticsNodes().isEmpty()
        }
        rule.onNodeWithContentDescription("Settings").assertIsDisplayed()
    }

    @Test
    fun appearanceShowsExactlyTheThreeChoicesWithTheSavedOneSelected() {
        openSettings()

        rule.onNodeWithText("Appearance").assertIsDisplayed()
        rule.onNode(selectedMatcher("Macha dark")).assertIsDisplayed()
        rule.onNode(hasText("AMOLED black") and !isSelected()).assertIsDisplayed()
        rule.onNode(hasText("Artwork") and !isSelected()).assertIsDisplayed()

        // Each choice is a radio button, and only three exist. Light and System are not offered.
        rule.onAllNodes(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.RadioButton))
            .assertCountEquals(3)
        rule.onNodeWithText("Light").assertDoesNotExist()
        rule.onNodeWithText("System").assertDoesNotExist()
    }

    @Test
    fun choosingAmoledAppliesAtOnceAndSavesIt() {
        openSettings()
        rule.onNode(hasText("AMOLED black")).performClick()
        awaitSelected("AMOLED black")
        awaitSavedMode(ThemeMode.AMOLED_BLACK)

        rule.onNodeWithText("Appearance").assertIsDisplayed()
        DeviceTestSupport.screenshot("settings-appearance-amoled-portrait")
    }

    @Test
    fun choosingArtworkWithNoTrackSavesItAndShowsTheMachaFallbackSample() {
        openSettings()
        rule.onNode(hasText("Artwork")).performClick()
        awaitSelected("Artwork")
        awaitSavedMode(ThemeMode.ARTWORK)

        // No track is playing, so the choice shows the Macha dark fallback and no crash.
        rule.onNodeWithText("Appearance").assertIsDisplayed()
        DeviceTestSupport.screenshot("settings-appearance-artwork-no-track-portrait")
    }

    @Test
    fun appearanceIsReadableInLandscape() {
        openSettings()
        device.setOrientationLandscape()
        rule.waitForIdle()
        rule.onNodeWithText("Appearance").assertIsDisplayed()
        rule.onNode(selectedMatcher("Macha dark")).assertIsDisplayed()
        DeviceTestSupport.screenshot("settings-appearance-landscape")
    }
}
