package com.macha.core.designsystem

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.macha.core.designsystem.components.MachaEmptyState
import com.macha.core.designsystem.theme.MachaTheme
import org.junit.Rule
import org.junit.Test

class ComponentsSmokeTest {
    @get:Rule
    val rule = createComposeRule()

    @Test
    fun emptyStateShowsTitleAndMessage() {
        rule.setContent {
            MachaTheme {
                MachaEmptyState(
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
