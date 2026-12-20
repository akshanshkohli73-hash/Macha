package com.luna.app.ui

import com.luna.core.domain.model.ThemeMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AppearanceChoicesTest {

    @Test
    fun choicesAreMachaDarkAmoledAndArtworkInThatOrder() {
        assertEquals(
            listOf(ThemeMode.MACHA_DARK, ThemeMode.AMOLED_BLACK, ThemeMode.ARTWORK),
            AppearanceChoices.map { it.mode },
        )
    }

    @Test
    fun everyStoredModeHasExactlyOneChoice() {
        assertEquals(ThemeMode.entries.toSet(), AppearanceChoices.map { it.mode }.toSet())
        assertEquals(ThemeMode.entries.size, AppearanceChoices.size)
    }

    @Test
    fun noChoiceIsLightSystemOrDynamic() {
        val titles = AppearanceChoices.map { it.title.lowercase() }
        assertFalse(titles.any { it.contains("light") || it.contains("system") || it.contains("dynamic") })
    }

    @Test
    fun everyChoiceHasATitleAndADescription() {
        AppearanceChoices.forEach { choice ->
            assertTrue(choice.title.isNotBlank())
            assertTrue(choice.description.isNotBlank())
        }
    }
}
