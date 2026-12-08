package com.luna.app.ui

import android.Manifest

/**
 * Runtime permissions Luna asks for, as a pure function of the API level so the decision is
 * unit-testable.
 *
 * - Audio: READ_MEDIA_AUDIO on API 33+, READ_EXTERNAL_STORAGE before that (manifest maxSdk 32).
 * - Notifications: POST_NOTIFICATIONS on API 33+. Without it Android hides the media notification,
 *   and the lock-screen media controls are built on that notification, so they would not appear.
 */
fun requiredRuntimePermissions(sdkInt: Int): List<String> =
    if (sdkInt >= API_TIRAMISU) {
        listOf(Manifest.permission.READ_MEDIA_AUDIO, Manifest.permission.POST_NOTIFICATIONS)
    } else {
        listOf(Manifest.permission.READ_EXTERNAL_STORAGE)
    }

/** Only the notification permission has a separate request step (see [requiredRuntimePermissions]). */
fun notificationPermission(): String = Manifest.permission.POST_NOTIFICATIONS

private const val API_TIRAMISU = 33
