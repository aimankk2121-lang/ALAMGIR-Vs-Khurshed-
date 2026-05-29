package com.example.game.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.sin

object GameAudio {
    private const val TAG = "GameAudio"
    private const val SAMPLE_RATE = 22050
    private val scope = CoroutineScope(Dispatchers.Default)

    @Volatile
    private var isMusicPlaying = false
    private var musicJob: Job? = null

    // Track state to avoid playing music multiple times or leaking resources
    private var activeMute = false

    fun toggleMute() {
        activeMute = !activeMute
    }

    fun isMuted(): Boolean = activeMute

    /**
     * Synthesize and play a retro beep/laser sound.
     */
    fun playSound(type: SoundType) {
        if (activeMute) return
        scope.launch {
            try {
                val durationMs = type.durMs
                val numSamples = (SAMPLE_RATE * (durationMs / 1000.0)).toInt()
                val buffer = ShortArray(numSamples)

                for (i in 0 until numSamples) {
                    val t = i.toDouble() / SAMPLE_RATE
                    // Frequency logic based on SoundType
                    val freq = when (type) {
                        SoundType.HIT_LIGHT -> {
                            // Quick pitch drop representing an impact
                            (400.0 - 200.0 * (i.toDouble() / numSamples))
                        }
                        SoundType.HIT_HEAVY -> {
                            // Deeper heavier impact with quick modulation
                            (250.0 - 150.0 * (i.toDouble() / numSamples))
                        }
                        SoundType.BLOCK -> {
                            // Very short fast decay click
                            (600.0 * (1.0 - i.toDouble() / numSamples))
                        }
                        SoundType.SPECIAL_LAUNCH -> {
                            // Retro rising laser wave
                            (300.0 + 800.0 * (i.toDouble() / numSamples))
                        }
                        SoundType.READY_FIGHT -> {
                            val phase = i.toDouble() / numSamples
                            if (phase < 0.4) 440.0 else 660.0
                        }
                        SoundType.KO_SLOW_MO -> {
                            // Falling deep sound
                            (180.0 - 120.0 * (i.toDouble() / numSamples))
                        }
                        SoundType.SELECT -> {
                            // Brief positive sound bleep
                            440.0
                        }
                        SoundType.COMBO -> {
                            // Playful high chime
                            880.0
                        }
                    }

                    // Sine wave logic with volume envelope
                    val envelope = when (type) {
                        SoundType.HIT_LIGHT, SoundType.HIT_HEAVY, SoundType.BLOCK -> {
                            // Rapid linear decay
                            1.0 - (i.toDouble() / numSamples)
                        }
                        SoundType.SPECIAL_LAUNCH -> {
                            // Maintain intensity
                            if (i < numSamples * 0.1) i.toDouble() / (numSamples * 0.1) else 1.0 - (i.toDouble() / numSamples) * 0.5
                        }
                        else -> 1.0 - (i.toDouble() / numSamples)
                    }

                    var volume = 13000.0 * envelope
                    if (type == SoundType.HIT_HEAVY) {
                        // Mix some clipping noise for high-impact crunch
                        val noise = (Math.random() - 0.5) * 4000.0
                        buffer[i] = (sin(2.0 * Math.PI * freq * t) * volume + noise).toInt().coerceIn(-32768, 32767).toShort()
                    } else {
                        buffer[i] = (sin(2.0 * Math.PI * freq * t) * volume).toInt().toShort()
                    }
                }

                val audioTrack = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(SAMPLE_RATE)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(buffer.size * 2)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                audioTrack.write(buffer, 0, buffer.size)
                audioTrack.play()
                // Auto release state once playback completes
                delay(durationMs.toLong() + 50)
                audioTrack.stop()
                audioTrack.release()
            } catch (e: Exception) {
                Log.e(TAG, "Error playing sound type $type: ${e.message}")
            }
        }
    }

    /**
     * Looping synth chip-tune background music. Runs in its own coroutine.
     */
    fun startBgm() {
        if (isMusicPlaying) return
        isMusicPlaying = true
        musicJob = scope.launch {
            // A simple 2D fighter arcade bassline and arpeggio loop!
            // Melody as notes frequencies
            val scale = doubleArrayOf(
                220.0, 261.63, 293.66, 329.63, 392.00, 440.00, 523.25, 587.33 // A minor pentatonic: A, C, D, E, G, A, C, D
            )
            // Bass pattern notes
            val bassPattern = intArrayOf(0, 0, 3, 3, 4, 4, 2, 2, 0, 0, 3, 3, 5, 5, 4, 4)
            val melodyPattern = intArrayOf(
                4, 5, 6, 7, 5, 4, 3, 2,
                4, 5, 7, 6, 5, 3, 4, 5,
                7, 6, 5, 4, 3, 4, 5, 6,
                5, 7, 4, 6, 3, 5, 2, 0
            )

            var step = 0
            val noteDurationMs = 150 // Speed of melody update (tempo)
            val samplesPerNote = (SAMPLE_RATE * (noteDurationMs / 1000.0)).toInt()

            Log.i(TAG, "Starting BGM synthesis thread...")

            while (isMusicPlaying) {
                if (activeMute) {
                    delay(300)
                    continue
                }

                try {
                    val buffer = ShortArray(samplesPerNote)
                    // Bass note
                    val bIndex = bassPattern[step % bassPattern.size]
                    val bFreq = scale[bIndex % scale.size] / 2.0 // Lower octave for bass

                    // Melodic note
                    val mIndex = melodyPattern[step % melodyPattern.size]
                    val mFreq = scale[mIndex % scale.size]

                    // Synthesize both and write to output
                    for (i in 0 until samplesPerNote) {
                        val t = i.toDouble() / SAMPLE_RATE
                        // Wave creation: square wave for retro lead, sine wave for bass
                        val bassWave = sin(2.0 * Math.PI * bFreq * t)
                        // Square wave simulation
                        val leadWaveVal = sin(2.0 * Math.PI * mFreq * t)
                        val leadWave = if (leadWaveVal > 0) 1.0 else -1.0

                        // Compose wave with relative volumes
                        val combined = (bassWave * 3000.0) + (leadWave * 1500.0)
                        buffer[i] = combined.toInt().toShort()
                    }

                    val track = AudioTrack.Builder()
                        .setAudioAttributes(
                            AudioAttributes.Builder()
                                .setUsage(AudioAttributes.USAGE_MEDIA)
                                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                                .build()
                        )
                        .setAudioFormat(
                            AudioFormat.Builder()
                                .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                                .setSampleRate(SAMPLE_RATE)
                                .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                                .build()
                        )
                        .setBufferSizeInBytes(buffer.size * 2)
                        .setTransferMode(AudioTrack.MODE_STATIC)
                        .build()

                    track.write(buffer, 0, buffer.size)
                    track.play()
                    
                    delay(noteDurationMs.toLong() - 10)
                    track.stop()
                    track.release()

                    step++
                } catch (e: Exception) {
                    Log.e(TAG, "BGM synthesis step crash: ${e.message}")
                    delay(500)
                }
            }
        }
    }

    fun stopBgm() {
        isMusicPlaying = false
        musicJob?.cancel()
        musicJob = null
        Log.i(TAG, "Stopped BGM synthesis.")
    }
}

enum class SoundType(val durMs: Int) {
    HIT_LIGHT(150),
    HIT_HEAVY(280),
    BLOCK(80),
    SPECIAL_LAUNCH(400),
    READY_FIGHT(800),
    KO_SLOW_MO(1000),
    SELECT(100),
    COMBO(350)
}
