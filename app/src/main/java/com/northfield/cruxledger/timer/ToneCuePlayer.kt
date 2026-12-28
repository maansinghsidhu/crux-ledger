package com.northfield.cruxledger.timer

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlin.math.PI
import kotlin.math.sin
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class ToneCuePlayer {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    fun playHangStart() = playTone(freqHz = 880.0, durationMs = 180)
    fun playCountdownBeep() = playTone(freqHz = 660.0, durationMs = 90)
    fun playRestChime() = playTone(freqHz = 523.25, durationMs = 200)
    fun playSessionComplete() = playTone(freqHz = 1046.5, durationMs = 320)

    fun release() {
        scope.cancel()
    }

    private fun playTone(freqHz: Double, durationMs: Int) {
        scope.launch {
            runCatching {
                val sampleRate = 22050
                val numSamples = (sampleRate * durationMs) / 1000
                val samples = ShortArray(numSamples)
                for (i in 0 until numSamples) {
                    val angle = 2.0 * PI * i / (sampleRate / freqHz)
                    val envelope = if (i > numSamples - 200) {
                        (numSamples - i) / 200.0
                    } else {
                        1.0
                    }
                    samples[i] = (sin(angle) * Short.MAX_VALUE * 0.35 * envelope).toInt().toShort()
                }
                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build(),
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build(),
                    )
                    .setBufferSizeInBytes(samples.size * 2)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()
                track.write(samples, 0, samples.size)
                track.play()
                delay(durationMs.toLong() + 40L)
                track.release()
            }
        }
    }
}
