package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import kotlinx.coroutines.*
import java.util.Locale
import kotlin.math.sin

class SoundEngine(context: Context) {
    private val appContext = context.applicationContext
    private var tts: TextToSpeech? = null
    private var isTtsReady = false
    private val scope = CoroutineScope(Dispatchers.Default + SupervisorJob())

    var isSoundEnabled: Boolean = true
    var isMusicEnabled: Boolean = true
        set(value) {
            field = value
            if (value) {
                startBackgroundMusic()
            } else {
                stopBackgroundMusic()
            }
        }

    private var musicJob: Job? = null
    private var isMusicRunning = false

    init {
        initTts()
    }

    private fun initTts() {
        tts = TextToSpeech(appContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val result = tts?.setLanguage(Locale.US)
                if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                    Log.w("SoundEngine", "US English TTS not supported, falling back to default")
                    tts?.setLanguage(Locale.getDefault())
                }
                tts?.setPitch(1.15f) // Friendly, bright tone for kids
                tts?.setSpeechRate(0.85f) // Slightly slower for clear child comprehension
                isTtsReady = true
            }
        }
    }

    fun speak(text: String, flush: Boolean = true) {
        if (!isSoundEnabled) return
        if (isTtsReady && tts != null) {
            val queueMode = if (flush) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD
            tts?.speak(text, queueMode, null, "kid_speech_${System.currentTimeMillis()}")
        }
    }

    fun playCorrectChime() {
        if (!isSoundEnabled) return
        scope.launch {
            // Cheerful ascending arpeggio (C5, E5, G5, C6)
            playTone(523.25, 90, 0.5f)
            delay(80)
            playTone(659.25, 90, 0.55f)
            delay(80)
            playTone(783.99, 90, 0.6f)
            delay(80)
            playTone(1046.50, 200, 0.65f)
        }
    }

    fun playEncouragingBoop() {
        if (!isSoundEnabled) return
        scope.launch {
            // Gentle warm dual boop (G4, E4)
            playTone(392.00, 110, 0.4f)
            delay(100)
            playTone(329.63, 150, 0.35f)
        }
    }

    fun playBalloonPop() {
        if (!isSoundEnabled) return
        scope.launch {
            // Quick sweeping frequency pop
            val sampleRate = 22050
            val durationMs = 60
            val numSamples = (durationMs * sampleRate) / 1000
            val buffer = ShortArray(numSamples)
            for (i in 0 until numSamples) {
                val progress = i.toDouble() / numSamples
                val freq = 800.0 - progress * 500.0
                val envelope = 1.0 - progress
                val sample = (sin(2.0 * Math.PI * i * freq / sampleRate) * 32767 * 0.5 * envelope).toInt()
                buffer[i] = sample.toShort()
            }
            playPcmBuffer(buffer, sampleRate)
        }
    }

    fun playStarCollect() {
        if (!isSoundEnabled) return
        scope.launch {
            // Sparkle chime
            playTone(880.0, 70, 0.4f)
            delay(60)
            playTone(1174.66, 70, 0.45f)
            delay(60)
            playTone(1396.91, 140, 0.5f)
        }
    }

    fun playButtonClick() {
        if (!isSoundEnabled) return
        scope.launch {
            playTone(600.0, 40, 0.3f)
        }
    }

    private fun playTone(freqHz: Double, durationMs: Int, volume: Float) {
        val sampleRate = 22050
        val numSamples = (durationMs * sampleRate) / 1000
        val buffer = ShortArray(numSamples)
        for (i in 0 until numSamples) {
            val progress = i.toDouble() / numSamples
            // Smooth attack and decay envelope
            val envelope = when {
                progress < 0.1 -> progress / 0.1
                progress > 0.8 -> (1.0 - progress) / 0.2
                else -> 1.0
            }
            val sample = (sin(2.0 * Math.PI * i * freqHz / sampleRate) * 32767 * volume * envelope).toInt()
            buffer[i] = sample.coerceIn(-32768, 32767).toShort()
        }
        playPcmBuffer(buffer, sampleRate)
    }

    private fun playPcmBuffer(buffer: ShortArray, sampleRate: Int) {
        try {
            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(buffer.size * 2)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()

            track.write(buffer, 0, buffer.size)
            track.play()
            scope.launch {
                delay((buffer.size * 1000L / sampleRate) + 50)
                try {
                    track.stop()
                    track.release()
                } catch (_: Exception) {}
            }
        } catch (e: Exception) {
            Log.e("SoundEngine", "AudioTrack error", e)
        }
    }

    fun startBackgroundMusic() {
        if (!isMusicEnabled || isMusicRunning) return
        isMusicRunning = true
        musicJob?.cancel()
        musicJob = scope.launch {
            // Cheerful procedural nursery lullaby melody notes (C major pentatonic: C4, D4, E4, G4, A4, C5)
            val melody = listOf(
                Pair(523.25, 300), // C5
                Pair(523.25, 300), // C5
                Pair(783.99, 300), // G5
                Pair(783.99, 300), // G5
                Pair(880.00, 300), // A5
                Pair(880.00, 300), // A5
                Pair(783.99, 600), // G5
                Pair(698.46, 300), // F5
                Pair(698.46, 300), // F5
                Pair(659.25, 300), // E5
                Pair(659.25, 300), // E5
                Pair(587.33, 300), // D5
                Pair(587.33, 300), // D5
                Pair(523.25, 600)  // C5
            )

            while (isActive && isMusicEnabled) {
                for ((freq, dur) in melody) {
                    if (!isActive || !isMusicEnabled) break
                    // Play soft gentle bell note
                    playTone(freq, dur, 0.12f)
                    delay(dur + 60L)
                }
                delay(1200L) // Peaceful pause before repeating loop
            }
            isMusicRunning = false
        }
    }

    fun stopBackgroundMusic() {
        isMusicRunning = false
        musicJob?.cancel()
        musicJob = null
    }

    fun release() {
        stopBackgroundMusic()
        scope.cancel()
        try {
            tts?.stop()
            tts?.shutdown()
        } catch (_: Exception) {}
    }
}
