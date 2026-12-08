package com.luna.core.designsystem

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.luna.core.designsystem.components.LunaEmptyState
import com.luna.core.designsystem.theme.LunaTheme
import org.junit.Rule
import org.junit.Test

class ComponentsSmokeTest {
    @get:Rule
    val rule = createComposeRule()

    @Test
    fun emptyStateShowsTitleAndMessage() {
        rule.setContent {
            LunaTheme {
                LunaEmptyState(
                    icon = Icons.Filled.MusicNote,
                    title = "No songs yet",
                    message = "Scan your device to add music.",
                )
            }
        }
        rule.onNodeWithText("No songs yet").assertIsDisplayed()
        rule.onNodeWithText("Scan your device to add music.").assertIsDisplayed()
    }
}
