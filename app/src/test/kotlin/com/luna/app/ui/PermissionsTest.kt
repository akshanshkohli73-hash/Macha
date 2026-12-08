package com.luna.app.ui

import android.Manifest
import org.junit.Assert.assertEquals
import org.junit.Test

class PermissionsTest {

    @Test
    fun `API 33 and later request media audio and notifications`() {
        assertEquals(
            listOf(Manifest.permission.READ_MEDIA_AUDIO, Manifest.permission.POST_NOTIFICATIONS),
            requiredRuntimePermissions(33),
        )
        assertEquals(
            listOf(Manifest.permission.READ_MEDIA_AUDIO, Manifest.permission.POST_NOTIFICATIONS),
            requiredRuntimePermissions(35),
        )
    }

    @Test
    fun `API 32 and earlier request only external storage, because notifications need no permission`() {
        assertEquals(listOf(Manifest.permission.READ_EXTERNAL_STORAGE), requiredRuntimePermissions(32))
        assertEquals(listOf(Manifest.permission.READ_EXTERNAL_STORAGE), requiredRuntimePermissions(24))
    }
}
