package com.luna.core.designsystem.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.material3.MaterialTheme
import androidx.compose.animation.animateColorAsState
import androidx.compose.ui.graphics.luminance
import androidx.palette.graphics.Palette
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

/** Colours taken from one piece of artwork, before they are mixed into a surface. */
data class ArtworkSwatches(val vibrant: Int?, val dominant: Int?, val muted: Int?)

/** The tint the mini player draws behind its glass: a top colour and a deeper bottom colour. */
data class ArtworkTint(val accent: Color, val base: Color)

/**
 * Pure rules for turning artwork colours into a tint, so they can be unit-tested on the JVM.
 *
 * The artwork colour is blended into the surface at a low weight. That keeps the glass neutral and
 * the text readable. Vivi's mini player uses the palette the same way (gradientColors, see
 * docs/SOURCE_MANIFEST.md); the weights here are Luna's own.
 */
object ArtworkTintPolicy {
    /** Share of the artwork colour in the accent, by theme. Tuned to stay subtle. */
    const val ACCENT_WEIGHT_DARK: Float = 0.42f
    const val ACCENT_WEIGHT_LIGHT: Float = 0.26f

    /** Share of the base colour: the bottom of the gradient is darker, so less colour. */
    const val BASE_WEIGHT_DARK: Float = 0.18f
    const val BASE_WEIGHT_LIGHT: Float = 0.12f

    /** Vibrant first, because it is the most recognisable colour. Null when there is no colour. */
    fun chooseSource(swatches: ArtworkSwatches): Int? =
        swatches.vibrant ?: swatches.dominant ?: swatches.muted

    fun tintFor(swatches: ArtworkSwatches, surface: Color, dark: Boolean): ArtworkTint? {
        val argb = chooseSource(swatches) ?: return null
        val source = Color(argb)
        val accentWeight = if (dark) ACCENT_WEIGHT_DARK else ACCENT_WEIGHT_LIGHT
        val baseWeight = if (dark) BASE_WEIGHT_DARK else BASE_WEIGHT_LIGHT
        return ArtworkTint(
            accent = lerp(surface, source, accentWeight),
            base = lerp(surface, source, baseWeight),
        )
    }

    /** Alpha of the whole tint layer over the glass body. Lower in light mode. */
    fun layerAlpha(dark: Boolean): Float = if (dark) 0.85f else 0.7f
}

/** How long a track must stay current before its artwork is decoded. */
const val ARTWORK_DEBOUNCE_MS: Long = 150L

/**
 * Reads artwork and extracts its palette. Cached by URI, because the same album appears in many
 * rows and the mini player reuses the last track's colours when the track is paused.
 */
object ArtworkPaletteLoader {
    private const val MAX_SIDE_PX = 128
    private const val CACHE_SIZE = 32

    private val cache = object : LinkedHashMap<String, ArtworkSwatches?>(CACHE_SIZE, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, ArtworkSwatches?>?): Boolean =
            size > CACHE_SIZE
    }

    /** Null when the artwork is missing or cannot be decoded. The caller shows no tint then. */
    suspend fun swatches(context: Context, uri: String): ArtworkSwatches? {
        synchronized(cache) { if (cache.containsKey(uri)) return cache[uri] }
        val result = withContext(Dispatchers.IO) { extract(context, uri) }
        synchronized(cache) { cache[uri] = result }
        return result
    }

    private fun extract(context: Context, uri: String): ArtworkSwatches? {
        val parsed = runCatching { Uri.parse(uri) }.getOrNull() ?: return null
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        runCatching {
            context.contentResolver.openInputStream(parsed)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        }.getOrNull()
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
        var sample = 1
        while (bounds.outWidth / sample > MAX_SIDE_PX * 2 || bounds.outHeight / sample > MAX_SIDE_PX * 2) sample *= 2
        val decode = BitmapFactory.Options().apply { inSampleSize = sample }
        val bitmap: Bitmap = runCatching {
            context.contentResolver.openInputStream(parsed)?.use { BitmapFactory.decodeStream(it, null, decode) }
        }.getOrNull() ?: return null
        return try {
            val palette = Palette.from(bitmap).maximumColorCount(16).generate()
            ArtworkSwatches(
                vibrant = palette.getVibrantColor(-1).takeIf { it != -1 },
                dominant = palette.getDominantColor(-1).takeIf { it != -1 },
                muted = palette.getMutedColor(-1).takeIf { it != -1 },
            )
        } finally {
            bitmap.recycle()
        }
    }
}

/**
 * The tint for [artwork], or null when there is none. Extraction runs once per URI. Theme changes
 * only re-derive the colours from the cached swatches.
 */
@Composable
fun rememberArtworkTint(artwork: Any?): ArtworkTint? {
    val context = LocalContext.current
    val scheme = MaterialTheme.colorScheme
    val dark = scheme.surface.luminance() < 0.5f
    val uri = (artwork as? String)?.takeIf { it.isNotBlank() }
    var swatches by remember(uri) { mutableStateOf<ArtworkSwatches?>(null) }
    LaunchedEffect(uri) {
        // Debounce: when tracks are skipped quickly, only the track that stays current is decoded. The
        // state was reset to null for the new uri above, so no earlier track's colours can show meanwhile.
        if (uri != null) delay(ARTWORK_DEBOUNCE_MS)
        swatches = if (uri == null) null else ArtworkPaletteLoader.swatches(context, uri)
    }
    return remember(swatches, scheme.surface, dark) {
        swatches?.let { ArtworkTintPolicy.tintFor(it, scheme.surface, dark) }
    }
}

/**
 * The raw palette for [artwork], for the app-wide theme. Null while loading, and when there is no
 * artwork or it cannot be decoded. Uses the same debounce and cache as [rememberArtworkTint].
 */
@Composable
fun rememberArtworkSwatches(artwork: Any?): ArtworkSwatches? {
    val context = LocalContext.current
    val uri = (artwork as? String)?.takeIf { it.isNotBlank() }
    var swatches by remember(uri) { mutableStateOf<ArtworkSwatches?>(null) }
    LaunchedEffect(uri) {
        if (uri != null) delay(ARTWORK_DEBOUNCE_MS)
        swatches = if (uri == null) null else ArtworkPaletteLoader.swatches(context, uri)
    }
    return swatches
}

/** Animated colour for one end of the tint. Changes cross-fade instead of jumping. */
@Composable
fun animatedTintColor(target: Color?, fallback: Color): Color {
    val animated by animateColorAsState(
        targetValue = target ?: fallback,
        animationSpec = tween(durationMillis = 450),
        label = "artwork tint",
    )
    return animated
}
