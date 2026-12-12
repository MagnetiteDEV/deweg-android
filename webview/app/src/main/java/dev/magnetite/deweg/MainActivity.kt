package dev.magnetite.deweg

import android.annotation.SuppressLint
import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.graphics.Color
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.speech.tts.TextToSpeech
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import org.json.JSONObject
import java.io.File
import java.util.Locale

/**
 * DEweg WebView edition: the approved preview (HTML/CSS/JS) shipped
 * verbatim inside a WebView, extended with the full app logic in JS.
 * This shell is deliberately minimal — no Compose, no Material UI,
 * no INTERNET permission. The JS bridge below is the only native
 * surface, and it preserves the previous builds' data exactly:
 * filesDir/progress.json (schema v3) and the `deweg_prefs`
 * SharedPreferences with the same keys and native value types.
 */
class MainActivity : Activity() {

    private lateinit var webView: WebView
    private var tts: TextToSpeech? = null
    private var ttsReady = false
    private var pendingSpeak: String? = null

    private val prefs: SharedPreferences
        get() = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        webView = WebView(this)
        webView.setBackgroundColor(Color.parseColor("#050506"))
        with(webView.settings) {
            javaScriptEnabled = true
            domStorageEnabled = true
            allowFileAccess = true
            allowContentAccess = false
            // Word banks come through the bridge (readAsset), so file
            // pages never need universal access to other origins.
            @Suppress("DEPRECATION")
            allowUniversalAccessFromFileURLs = false
            @Suppress("DEPRECATION")
            allowFileAccessFromFileURLs = false
            setSupportZoom(false)
            builtInZoomControls = false
            displayZoomControls = false
            loadWithOverviewMode = false
            useWideViewPort = false
            mediaPlaybackRequiresUserGesture = false
        }
        webView.webChromeClient = WebChromeClient()
        webView.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(
                view: WebView,
                request: WebResourceRequest
            ): Boolean {
                val url = request.url.toString()
                if (url.startsWith("file:///android_asset/")) return false
                // External links (Developer) leave the app.
                return try {
                    startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                    true
                } catch (e: Exception) {
                    true
                }
            }
        }
        webView.addJavascriptInterface(Bridge(), "DewegBridge")
        setContentView(webView)
        if (savedInstanceState == null) {
            webView.loadUrl("file:///android_asset/www/index.html")
        } else {
            webView.restoreState(savedInstanceState)
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        webView.saveState(outState)
    }

    /** Back: sheet/drawer close first, then in-app navigation, exit on home. */
    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        webView.evaluateJavascript(
            "(window.__dewegBack && window.__dewegBack()) ? 'handled' : 'exit'"
        ) { result ->
            if (result == null || result.contains("exit")) finish()
        }
    }

    override fun onDestroy() {
        tts?.stop()
        tts?.shutdown()
        tts = null
        ttsReady = false
        webView.destroy()
        super.onDestroy()
    }

    inner class Bridge {

        /** progress.json contents, or "" when no progress exists yet. */
        @JavascriptInterface
        fun readProgress(): String {
            val file = File(filesDir, "progress.json")
            return try {
                if (file.exists()) file.readText(Charsets.UTF_8) else ""
            } catch (e: Exception) {
                ""
            }
        }

        /** Atomic write (tmp + rename), same file the old builds used. */
        @JavascriptInterface
        fun writeProgress(text: String) {
            try {
                val target = File(filesDir, "progress.json")
                val tmp = File(filesDir, "progress.json.tmp")
                tmp.writeText(text, Charsets.UTF_8)
                if (!tmp.renameTo(target)) {
                    target.writeText(text, Charsets.UTF_8)
                    tmp.delete()
                }
            } catch (e: Exception) {
                // Disk errors must never crash learning; next grade retries.
            }
        }

        /** Pref value as JSON ("null" when absent), types preserved. */
        @JavascriptInterface
        fun getPref(key: String): String {
            val value = prefs.all[key] ?: return "null"
            return JSONObject.quote(value.toString()).let {
                when (value) {
                    is String -> it
                    is Boolean, is Int, is Long, is Float -> value.toString()
                    else -> it
                }
            }
        }

        /** Stores the JSON value with its native type (String/Int/Boolean). */
        @JavascriptInterface
        fun setPref(key: String, jsonValue: String) {
            val editor = prefs.edit()
            val trimmed = jsonValue.trim()
            when {
                trimmed == "null" -> editor.remove(key)
                trimmed == "true" -> editor.putBoolean(key, true)
                trimmed == "false" -> editor.putBoolean(key, false)
                trimmed.startsWith("\"") -> {
                    val parsed = try {
                        JSONObject("{\"v\":$trimmed}").getString("v")
                    } catch (e: Exception) {
                        trimmed.removeSurrounding("\"")
                    }
                    editor.putString(key, parsed)
                }
                else -> trimmed.toIntOrNull()?.let { editor.putInt(key, it) }
                    ?: trimmed.toFloatOrNull()?.let { editor.putFloat(key, it) }
            }
            editor.apply()
        }

        /** Bundled asset text (word banks). Path is app-controlled. */
        @JavascriptInterface
        fun readAsset(path: String): String {
            if (path.contains("..")) return ""
            return try {
                assets.open(path).bufferedReader(Charsets.UTF_8).use { it.readText() }
            } catch (e: Exception) {
                ""
            }
        }

        /**
         * Gentle Taptic-style haptics: short, crisp, soft ticks —
         * never a heavy buzz. Gated in JS by the drawer «لرزش» toggle.
         */
        @JavascriptInterface
        fun vibrate(kind: String) {
            val (timings, amplitudes) = when (kind) {
                "press" -> longArrayOf(0, 15) to intArrayOf(0, 100)
                "tick" -> longArrayOf(0, 10) to intArrayOf(0, 80)
                "correct" -> longArrayOf(0, 12, 55, 12) to intArrayOf(0, 110, 0, 110)
                "wrong" -> longArrayOf(0, 30) to intArrayOf(0, 130)
                else -> return
            }
            val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                (getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager)
                    ?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
            if (vibrator == null || !vibrator.hasVibrator()) return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createWaveform(timings, amplitudes, -1))
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(timings.sum())
            }
        }

        /** German text-to-speech (native engine, de-DE, QUEUE_FLUSH). */
        @JavascriptInterface
        fun speak(text: String) {
            if (text.isBlank()) return
            runOnUiThread { speakInternal(text) }
        }

        @JavascriptInterface
        fun openUrl(url: String) {
            if (url.isBlank()) return
            runOnUiThread {
                try {
                    startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                } catch (e: Exception) {
                    // No browser installed; nothing else to do.
                }
            }
        }

        @JavascriptInterface
        fun copyToClipboard(text: String) {
            runOnUiThread {
                val clipboard =
                    getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                clipboard.setPrimaryClip(ClipData.newPlainText("DEweg progress", text))
            }
        }

        @JavascriptInterface
        fun readClipboard(): String {
            val clipboard =
                getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            val clip = clipboard.primaryClip ?: return ""
            if (clip.itemCount == 0) return ""
            return clip.getItemAt(0).coerceToText(this@MainActivity)?.toString() ?: ""
        }
    }

    private fun speakInternal(text: String) {
        val engine = tts
        if (engine == null) {
            pendingSpeak = text
            tts = TextToSpeech(applicationContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    val available = tts?.isLanguageAvailable(Locale.GERMAN)
                    if (available != null && available >= TextToSpeech.LANG_AVAILABLE) {
                        tts?.language = Locale.GERMAN
                        tts?.setSpeechRate(0.9f)
                        ttsReady = true
                        pendingSpeak?.let { speakNow(it) }
                    }
                }
                pendingSpeak = null
            }
        } else if (ttsReady) {
            speakNow(text)
        } else {
            pendingSpeak = text
        }
    }

    private fun speakNow(text: String) {
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, UTTERANCE_ID)
    }

    companion object {
        private const val PREFS_NAME = "deweg_prefs"
        private const val UTTERANCE_ID = "deweg"
    }
}
