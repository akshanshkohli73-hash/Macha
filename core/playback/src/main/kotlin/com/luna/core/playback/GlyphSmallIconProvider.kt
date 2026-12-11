package com.luna.core.playback

import android.app.Notification
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.Icon
import android.os.Build
import android.os.Bundle
import androidx.core.content.ContextCompat
import androidx.media3.session.CommandButton
import androidx.media3.session.MediaNotification
import androidx.media3.session.MediaSession
import com.google.common.collect.ImmutableList

/**
 * Gives the media notification its small icon as a bitmap rasterised from `ic_stat_luna`, instead of as a
 * package resource reference.
 *
 * Why: a resource icon is resolved by SystemUI through this package's resources, on SystemUI's own thread
 * (MediaDataManager). When the app is removed while its media notification is still posted, that lookup
 * returns null and SystemUI crashes with "sbn.notification.smallIcon.loadDrawable(context) must not be null".
 * A bitmap icon needs no package lookup. The glyph is the same vector, rasterised at 96 px, a single colour
 * (white) with its alpha as the mask, which is what Android uses for small icons.
 *
 * Below API 26 the notification cannot be rebuilt (Notification.Builder.recoverBuilder is API 26), so the
 * resource icon is kept there. That exposure is not fixed on API 24-25 and is reported as such.
 */
internal class GlyphSmallIconProvider(
    private val context: Context,
    private val delegate: MediaNotification.Provider,
) : MediaNotification.Provider {

    private val glyph: Icon? by lazy { buildGlyph() }

    override fun createNotification(
        mediaSession: MediaSession,
        customLayout: ImmutableList<CommandButton>,
        actionFactory: MediaNotification.ActionFactory,
        onNotificationChangedCallback: MediaNotification.Provider.Callback,
    ): MediaNotification {
        // Updates from the delegate (for example artwork arriving later) also get the bitmap icon.
        val relay = MediaNotification.Provider.Callback { changed ->
            onNotificationChangedCallback.onNotificationChanged(withGlyph(changed))
        }
        val original = delegate.createNotification(mediaSession, customLayout, actionFactory, relay)
        return withGlyph(original)
    }

    override fun handleCustomCommand(session: MediaSession, action: String, extras: Bundle): Boolean =
        delegate.handleCustomCommand(session, action, extras)

    private fun withGlyph(notification: MediaNotification): MediaNotification {
        // recoverBuilder is API 26+; below that the resource icon stays (see class comment).
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return notification
        val icon = glyph ?: return notification
        val rebuilt = Notification.Builder.recoverBuilder(context, notification.notification)
            .setSmallIcon(icon)
            .build()
        return MediaNotification(notification.notificationId, rebuilt)
    }

    private fun buildGlyph(): Icon? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return null
        val drawable = ContextCompat.getDrawable(context, R.drawable.ic_stat_luna) ?: return null
        val size = GLYPH_PX
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        drawable.setBounds(0, 0, size, size)
        drawable.draw(Canvas(bitmap))
        return Icon.createWithBitmap(bitmap)
    }

    private companion object {
        const val GLYPH_PX = 96
    }
}
