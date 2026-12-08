@file:OptIn(androidx.media3.common.util.UnstableApi::class)
package com.luna.core.audiodsp

import androidx.media3.common.C
import androidx.media3.common.audio.AudioProcessor
import androidx.media3.common.audio.BaseAudioProcessor
import com.luna.core.dsp.core.BiquadFilter
import com.luna.core.dsp.core.ParametricEQ
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.pow

/**
 * Media3 [AudioProcessor] that applies a [ParametricEQ] to PCM 16-bit and float audio.
 *
 * Threading: [submit] may be called from any thread. It publishes an immutable snapshot which the
 * playback thread picks up at the next buffer boundary, so the audio path never takes a lock.
 *
 * Bit-exact passthrough when the EQ is flat: no filter work is done and input is copied through.
 * Unsupported encodings (e.g. compressed passthrough) are left inactive instead of being mangled.
 */
class ParametricEqProcessor : BaseAudioProcessor() {

    @Volatile private var pending: ParametricEQ? = null
    @Volatile private var pendingVersion = 0
    private var appliedVersion = -1

    private var eq: ParametricEQ = ParametricEQ.FLAT
    private var preampLinear = 1f
    private var encoding = C.ENCODING_INVALID
    private var channels = 0
    private var sampleRate = 0
    // [channel][band]
    private var filters: Array<Array<BiquadFilter>> = emptyArray()

    /** Publish a new EQ. Takes effect on the next processed buffer. */
    fun submit(newEq: ParametricEQ) {
        pending = newEq
        pendingVersion++
    }

    override fun onConfigure(inputAudioFormat: AudioProcessor.AudioFormat): AudioProcessor.AudioFormat {
        val supported = inputAudioFormat.encoding == C.ENCODING_PCM_16BIT ||
            inputAudioFormat.encoding == C.ENCODING_PCM_FLOAT
        if (!supported) throw AudioProcessor.UnhandledAudioFormatException(inputAudioFormat)
        encoding = inputAudioFormat.encoding
        channels = inputAudioFormat.channelCount
        sampleRate = inputAudioFormat.sampleRate
        rebuildFilters(eq)
        // Output format equals input: this processor never changes layout or rate.
        return inputAudioFormat
    }

    override fun queueInput(inputBuffer: ByteBuffer) {
        applyPendingIfNeeded()
        val remaining = inputBuffer.remaining()
        if (remaining == 0) return

        // Little-endian, as DefaultAudioSink requires for the AudioTrack input.
        val out = replaceOutputBuffer(remaining).order(ByteOrder.LITTLE_ENDIAN)
        if (!isEqActive()) {
            out.put(inputBuffer)
            out.flip()
            return
        }
        when (encoding) {
            C.ENCODING_PCM_16BIT -> processPcm16(inputBuffer, out)
            C.ENCODING_PCM_FLOAT -> processFloat(inputBuffer, out)
            else -> { out.put(inputBuffer) }
        }
        out.flip()
    }

    override fun onFlush() {
        // Seeking or track change: clear filter memory so no tail of the previous audio leaks.
        filters.forEach { channel -> channel.forEach { it.reset() } }
    }

    override fun onReset() {
        filters = emptyArray()
        appliedVersion = -1
        eq = ParametricEQ.FLAT
        preampLinear = 1f
    }

    private fun applyPendingIfNeeded() {
        if (pendingVersion == appliedVersion) return
        val target = pending ?: return
        appliedVersion = pendingVersion
        eq = target
        preampLinear = 10.0.pow(target.preampDb / 20.0).toFloat()
        if (isInitializedForFormat()) rebuildFilters(target)
    }

    private fun isInitializedForFormat() = channels > 0 && sampleRate > 0

    private fun rebuildFilters(target: ParametricEQ) {
        if (!isInitializedForFormat()) return
        filters = Array(channels) {
            Array(target.bands.size) { i ->
                val band = target.bands[i]
                BiquadFilter(
                    type = band.type,
                    frequencyHz = band.frequencyHz,
                    gainDb = band.gainDb,
                    q = band.q,
                    sampleRateHz = sampleRate,
                )
            }
        }
    }

    private fun isEqActive(): Boolean =
        isInitializedForFormat() && (preampLinear != 1f || filters.any { it.isNotEmpty() })

    private fun processPcm16(input: ByteBuffer, out: ByteBuffer) {
        val src = input.order(ByteOrder.LITTLE_ENDIAN)
        val frame = channels
        val scale = 1f / 32768f
        while (src.remaining() >= 2 * frame) {
            for (ch in 0 until frame) {
                val s = src.short.toFloat() * scale
                val y = processSample(ch, s * preampLinear)
                val v = (y * 32768f).toInt().coerceIn(-32768, 32767)
                out.putShort(v.toShort())
            }
        }
        // Discard incomplete trailing frame bytes, if any, so the buffer stays frame-aligned.
        if (src.hasRemaining()) src.position(src.limit())
    }

    private fun processFloat(input: ByteBuffer, out: ByteBuffer) {
        val src = input.order(ByteOrder.LITTLE_ENDIAN)
        val frame = channels
        while (src.remaining() >= 4 * frame) {
            for (ch in 0 until frame) {
                val y = processSample(ch, src.float * preampLinear).coerceIn(-1f, 1f)
                out.putFloat(y)
            }
        }
        if (src.hasRemaining()) src.position(src.limit())
    }

    private fun processSample(channel: Int, x: Float): Float {
        var v = x
        val chain = filters[channel]
        for (f in chain) v = f.process(v)
        return v
    }
}
