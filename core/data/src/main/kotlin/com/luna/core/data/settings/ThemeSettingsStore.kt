package com.luna.core.data.settings

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.luna.core.domain.model.ThemeMode
import com.luna.core.domain.model.ThemeModeCodec
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.themeSettings by preferencesDataStore(name = "theme_settings")

/**
 * Persists the user's theme choice in its own DataStore file, separate from playback settings.
 *
 * Reads never throw: a missing key, an unknown value or an unreadable file all yield
 * [ThemeModeCodec.DEFAULT] (Macha dark), so a bad store cannot stop the app from starting.
 */
@Singleton
class ThemeSettingsStore @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val modeKey = stringPreferencesKey(KEY_MODE)

    /** The saved theme, emitting once on subscription and again after each change. */
    val mode: Flow<ThemeMode> = context.themeSettings.data
        .catch { error ->
            // Only a storage failure is absorbed here; anything else is a real bug and is rethrown.
            if (error is IOException) emit(emptyPreferences()) else throw error
        }
        .map { prefs: Preferences -> ThemeModeCodec.decode(prefs[modeKey]) }
        .distinctUntilChanged()

    /** The saved theme, or the default when none is saved. */
    suspend fun readMode(): ThemeMode = mode.first()

    suspend fun writeMode(mode: ThemeMode) {
        context.themeSettings.edit { it[modeKey] = ThemeModeCodec.encode(mode) }
    }

    companion object {
        const val KEY_MODE = "theme_mode"
    }
}
