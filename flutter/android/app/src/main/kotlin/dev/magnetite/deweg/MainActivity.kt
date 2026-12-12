package dev.magnetite.deweg

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.net.Uri
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.speech.tts.TextToSpeech
import io.flutter.embedding.android.FlutterActivity
import io.flutter.embedding.engine.FlutterEngine
import io.flutter.plugin.common.MethodChannel
import java.util.Locale

/**
 * Single platform channel for everything the Dart side needs from Android,
 * so the app needs zero third-party plugins:
 *  - getFilesDir -> String (app-private files dir; progress.json lives here)
 *  - getPrefs    -> Map<String, Any?> (all entries of 'deweg_prefs')
 *  - setPref     {key, value} String / Int / Boolean (null removes the key)
 *  - vibrate     {timings: List<Int>, amplitudes: List<Int>} waveform;
 *                amplitude 0 = gap. Dart composes the pattern.
 *  - speak       {text} German TTS, QUEUE_FLUSH
 *  - openUrl     {url} ACTION_VIEW
 */
class MainActivity : FlutterActivity() {

    private var tts: TextToSpeech? = null
    private var ttsReady = false
    private var pendingSpeak: String? = null

    private val prefs: SharedPreferences
        get() = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    override fun configureFlutterEngine(flutterEngine: FlutterEngine) {
        super.configureFlutterEngine(flutterEngine)
        MethodChannel(flutterEngine.dartExecutor.binaryMessenger, CHANNEL)
            .setMethodCallHandler { call, result ->
                when (call.method) {
                    "getFilesDir" -> result.success(filesDir.absolutePath)

                    "getPrefs" -> {
                        // StandardMessageCodec cannot encode Set values;
                        // a legacy Set<String> pref would throw inside the
                        // channel and could stall startup. Convert to List.
                        val safe = HashMap<String, Any?>()
                        for ((k, v) in prefs.all) {
                            safe[k] = if (v is Set<*>) v.map { it.toString() } else v
                        }
                        result.success(safe)
                    }

                    "setPref" -> {
                        val key = call.argument<String>("key")
                        if (key == null) {
                            result.error("bad_args", "setPref needs a key", null)
                        } else {
                            val editor = prefs.edit()
                            when (val value = call.argument<Any>("value")) {
                                null -> editor.remove(key)
                                is String -> editor.putString(key, value)
                                is Int -> editor.putInt(key, value)
                                is Long -> editor.putLong(key, value)
                                is Boolean -> editor.putBoolean(key, value)
                                is Double -> editor.putFloat(key, value.toFloat())
                                else -> {
                                    result.error(
                                        "bad_args",
                                        "Unsupported pref type: ${value.javaClass.simpleName}",
                                        null
                                    )
                                    return@setMethodCallHandler
                                }
                            }
                            editor.apply()
                            result.success(null)
                        }
                    }

                    "vibrate" -> {
                        val timings = call.argument<List<Int>>("timings")
                            ?.map { it.toLong() }?.toLongArray()
                        val amplitudes = call.argument<List<Int>>("amplitudes")
                            ?.map { it.coerceIn(0, 255) }?.toIntArray()
                        if (timings == null || timings.isEmpty()) {
                            result.error("bad_args", "vibrate needs timings", null)
                        } else {
                            vibrate(timings, amplitudes)
                            result.success(null)
                        }
                    }

                    "speak" -> {
                        val text = call.argument<String>("text")
                        if (text.isNullOrBlank()) {
                            result.success(false)
                        } else {
                            speak(text)
                            result.success(true)
                        }
                    }

                    "openUrl" -> {
                        val url = call.argument<String>("url")
                        if (url.isNullOrBlank()) {
                            result.success(false)
                        } else {
                            try {
                                startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                                result.success(true)
                            } catch (e: Exception) {
                                result.success(false)
                            }
                        }
                    }

                    else -> result.notImplemented()
                }
            }
    }

    private fun vibrate(timings: LongArray, amplitudes: IntArray?) {
        val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            (getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager)
                ?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
        if (vibrator == null || !vibrator.hasVibrator()) return

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val effect = if (amplitudes != null && amplitudes.size == timings.size) {
                VibrationEffect.createWaveform(timings, amplitudes, -1)
            } else {
                VibrationEffect.createWaveform(timings, -1)
            }
            vibrator.vibrate(effect)
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(timings.sum())
        }
    }

    private fun speak(text: String) {
        val engine = tts
        if (engine == null) {
            pendingSpeak = text
            tts = TextToSpeech(applicationContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    val available = tts?.isLanguageAvailable(Locale.GERMAN)
                    if (available != null && available >= TextToSpeech.LANG_AVAILABLE) {
                        tts?.language = Locale.GERMAN
                        ttsReady = true
                        pendingSpeak?.let { speakNow(it) }
                    }
                }
                pendingSpeak = null
            }
        } else if (ttsReady) {
            speakNow(text)
        }
        // If init is still in flight and a second speak arrives, the latest
        // text wins via pendingSpeak being overwritten before init completes;
        // after init, ttsReady gates direct playback.
        if (engine != null && !ttsReady) pendingSpeak = text
    }

    private fun speakNow(text: String) {
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, UTTERANCE_ID)
    }

    override fun onDestroy() {
        tts?.stop()
        tts?.shutdown()
        tts = null
        ttsReady = false
        super.onDestroy()
    }

    companion object {
        private const val CHANNEL = "dev.magnetite.deweg/platform"
        private const val PREFS_NAME = "deweg_prefs"
        private const val UTTERANCE_ID = "deweg"
    }
}
