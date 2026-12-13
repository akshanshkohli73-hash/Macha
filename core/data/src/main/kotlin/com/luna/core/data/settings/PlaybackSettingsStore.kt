package com.luna.core.data.settings

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

private val Context.playbackSettings by preferencesDataStore(name = "playback_settings")

/** Persisted playback settings. Only the speed is stored so far. Missing values read as null. */
@Singleton
class PlaybackSettingsStore @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val speedKey = floatPreferencesKey(KEY_SPEED)

    /** The saved playback speed, or null when none has been saved. */
    suspend fun readSpeed(): Float? = context.playbackSettings.data.first()[speedKey]

    suspend fun writeSpeed(speed: Float) {
        context.playbackSettings.edit { it[speedKey] = speed }
    }

    companion object {
        const val KEY_SPEED = "playback_speed"
    }
}
