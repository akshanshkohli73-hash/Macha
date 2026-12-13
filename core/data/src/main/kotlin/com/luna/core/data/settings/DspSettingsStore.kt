package com.luna.core.data.settings

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dspSettings by preferencesDataStore(name = "dsp_settings")

/**
 * Stores the EQ state as one text value in DataStore (Preferences). The text format belongs to
 * `EqStateCodec` in `:core:audio-dsp`; this class only stores and returns the string, so `:core:data`
 * does not depend on the DSP module.
 */
@Singleton
class DspSettingsStore @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val key = stringPreferencesKey(KEY_EQ_STATE)

    /** The stored text, or null when nothing has been saved yet. */
    suspend fun read(): String? = context.dspSettings.data.first()[key]

    suspend fun write(text: String) {
        context.dspSettings.edit { it[key] = text }
    }

    companion object {
        const val KEY_EQ_STATE = "eq_state_v1"
    }
}
