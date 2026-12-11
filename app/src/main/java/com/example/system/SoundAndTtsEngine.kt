package com.example.system

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import com.example.data.model.MusicGenre
import com.example.data.model.SfxPack
import com.example.data.model.TtsAccent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.Locale
import java.util.UUID
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

class SoundAndTtsEngine(private val context: Context) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var musicJob: Job? = null
    @Volatile private var currentMusicVolume: Float = 0.35f
    @Volatile private var currentMusicEnabled: Boolean = false
    @Volatile private var currentGenre: MusicGenre = MusicGenre.PHONK_GYM

    private var tts: TextToSpeech? = null
    @Volatile private var ttsReady: Boolean = false

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            ttsReady = (status == TextToSpeech.SUCCESS)
        }
    }

    fun updateMusicState(enabled: Boolean, volume: Float, genre: MusicGenre) {
        currentMusicEnabled = enabled
        currentMusicVolume = volume.coerceIn(0f, 1f)
        currentGenre = genre
        if (enabled && currentMusicVolume > 0.01f) {
            if (musicJob?.isActive != true) {
                startAmbientLoop()
            }
        } else {
            stopMusicLoop()
        }
    }

    private fun startAmbientLoop() {
        musicJob?.cancel()
        musicJob = scope.launch {
            val sampleRate = 22050
            val minBuf = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(2048)

            val track = runCatching {
                AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(minBuf)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()
            }.getOrNull() ?: return@launch

            val chunkSamples = 1024
            val pcm = ShortArray(chunkSamples)
            var phase1 = 0.0
            var phase2 = 0.0
            var stepIndex = 0
            var sampleCounter = 0

            runCatching { track.play() }

            try {
                while (isActive && currentMusicEnabled && currentMusicVolume > 0.01f) {
                    val notes = when (currentGenre) {
                        MusicGenre.PHONK_GYM -> doubleArrayOf(110.0, 130.81, 146.83, 164.81)
                        MusicGenre.AMBIENT -> doubleArrayOf(174.61, 220.0, 261.63, 196.0)
                        MusicGenre.SYNTHWAVE -> doubleArrayOf(130.81, 164.81, 196.0, 246.94)
                        MusicGenre.LOFI -> doubleArrayOf(146.83, 174.61, 220.0, 261.63)
                        MusicGenre.EPIC -> doubleArrayOf(98.0, 146.83, 196.0, 220.0)
                    }
                    val vol = (currentMusicVolume * 0.16f).coerceIn(0f, 0.25f)
                    val stepIntervalSamples = when (currentGenre) {
                        MusicGenre.PHONK_GYM, MusicGenre.EPIC -> sampleRate / 2
                        MusicGenre.SYNTHWAVE -> (sampleRate * 0.6).toInt()
                        else -> sampleRate
                    }

                    for (i in 0 until chunkSamples) {
                        if (sampleCounter % stepIntervalSamples == 0) {
                            stepIndex = (stepIndex + 1) % notes.size
                        }
                        val freq = notes[stepIndex]
                        phase1 += 2.0 * PI * freq / sampleRate
                        phase2 += 2.0 * PI * (freq * 1.5) / sampleRate
                        if (phase1 > 2.0 * PI) phase1 -= 2.0 * PI
                        if (phase2 > 2.0 * PI) phase2 -= 2.0 * PI
                        val wave = 0.65 * sin(phase1) + 0.35 * sin(phase2)
                        pcm[i] = (wave * vol * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                        sampleCounter++
                    }
                    track.write(pcm, 0, chunkSamples)
                }
            } finally {
                runCatching {
                    track.stop()
                    track.release()
                }
            }
        }
    }

    private fun stopMusicLoop() {
        musicJob?.cancel()
        musicJob = null
    }

    fun playSfx(pack: SfxPack, volume: Float, enabled: Boolean, kind: SfxKind = SfxKind.TAP) {
        if (!enabled || volume <= 0.01f) return
        scope.launch {
            val sampleRate = 22050
            val durationMs = when (kind) {
                SfxKind.TAP -> 65
                SfxKind.COIN -> 180
                SfxKind.VICTORY -> 360
                SfxKind.TIMER -> 110
                SfxKind.ERROR -> 200
            }
            val totalSamples = (sampleRate * durationMs) / 1000
            val pcm = ShortArray(totalSamples)
            val base = pack.baseHz.toDouble()
            val vol = (volume * 0.35f).coerceIn(0f, 0.5f)

            for (i in 0 until totalSamples) {
                val t = i.toDouble() / sampleRate
                val freq = when (kind) {
                    SfxKind.TAP -> base
                    SfxKind.COIN -> if (i < totalSamples / 2) base * 1.25 else base * 1.65
                    SfxKind.VICTORY -> when {
                        i < totalSamples / 3 -> base
                        i < (totalSamples * 2) / 3 -> base * 1.25
                        else -> base * 1.5
                    }
                    SfxKind.TIMER -> base * 1.4
                    SfxKind.ERROR -> base * 0.55
                }
                val env = exp(-t * 14.0)
                val sample = sin(2.0 * PI * freq * t) * env * vol * Short.MAX_VALUE
                pcm[i] = sample.toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
            }

            val track = runCatching {
                AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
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
                    .setBufferSizeInBytes((totalSamples * 2).coerceAtLeast(2048))
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()
            }.getOrNull() ?: return@launch

            runCatching {
                track.write(pcm, 0, totalSamples)
                track.play()
                delay(durationMs.toLong() + 40L)
                track.stop()
                track.release()
            }
        }
    }

    fun vibrateTap(enabled: Boolean, strong: Boolean = false) {
        if (!enabled) return
        runCatching {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vm?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator?.vibrate(
                    VibrationEffect.createOneShot(if (strong) 45L else 18L, VibrationEffect.DEFAULT_AMPLITUDE)
                )
            } else {
                @Suppress("DEPRECATION")
                vibrator?.vibrate(if (strong) 45L else 18L)
            }
        }
    }

    fun speak(
        text: String,
        accent: TtsAccent,
        female: Boolean,
        speed: Float,
        pauseBetweenLines: Boolean
    ) {
        val engine = tts ?: return
        if (!ttsReady) return
        val locale = Locale.forLanguageTag(accent.localeTag)
        val res = engine.setLanguage(locale)
        if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
            engine.language = Locale.US
        }
        engine.setSpeechRate(speed.coerceIn(0.6f, 1.75f))
        engine.setPitch(if (female) 1.18f else 0.92f)

        val lines = text.split("\n").map { it.trim() }.filter { it.isNotBlank() }
        if (!pauseBetweenLines || lines.size <= 1) {
            engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, UUID.randomUUID().toString())
        } else {
            engine.stop()
            lines.forEachIndexed { idx, line ->
                val mode = if (idx == 0) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD
                engine.speak(line, mode, null, "line_$idx")
                engine.playSilentUtterance(420L, TextToSpeech.QUEUE_ADD, "pause_$idx")
            }
        }
    }

    fun buildSmartGreeting(rawName: String, isEnglish: Boolean): String {
        val clean = normalizeNicknameToPersian(rawName)
        return if (isEnglish) {
            "Welcome back to BashgahChi, $rawName! Ready to crush today's workout and calories?"
        } else {
            "خوش اومدی قهرمان $clean! امروز قراره با باشگاه چی بترکونیم و رکورد بزنیم."
        }
    }

    fun normalizeNicknameToPersian(input: String): String {
        val trimmed = input.trim().ifBlank { "ورزشکار" }
        val map = mapOf(
            "mr" to "آقای", "dr" to "دکتر", "pro" to "حرفه‌ای",
            "ali" to "علی", "reza" to "رضا", "amir" to "امیر",
            "mohammad" to "محمد", "sara" to "سارا", "maryam" to "مریم",
            "gym" to "جیم", "fit" to "فیت"
        )
        var out = trimmed.lowercase()
        map.forEach { (en, fa) ->
            out = out.replace(Regex("\\b$en\\b"), fa)
        }
        return if (out == trimmed.lowercase()) trimmed else out
    }

    fun release() {
        stopMusicLoop()
        runCatching {
            tts?.stop()
            tts?.shutdown()
        }
    }

    enum class SfxKind {
        TAP, COIN, VICTORY, TIMER, ERROR
    }
}
