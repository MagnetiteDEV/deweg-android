package dev.magnetite.deweg;

import android.app.Activity;
import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.view.ViewGroup;
import android.webkit.JavascriptInterface;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Calendar;
import java.util.Locale;

/**
 * DEweg Android shell: serves the bundled web app from assets under a virtual https
 * origin (so ES modules and localStorage behave like on the web), provides native
 * German text-to-speech, progress backup export, and an optional daily reminder.
 */
public class MainActivity extends Activity {

    private static final String ASSET_HOST = "appassets.androidplatform.net";
    private static final String START_URL =
            "https://" + ASSET_HOST + "/assets/www/index.html?android=1";
    private static final int REQ_CREATE_BACKUP = 1001;
    private static final int REQ_PICK_FILE = 1002;
    private static final int REQ_NOTIFICATIONS = 1003;

    static final String PREFS = "deweg";
    static final String PREF_REMINDER = "daily_reminder";

    private WebView webView;
    private TextToSpeech tts;
    private boolean ttsReady = false;
    private boolean ttsGermanAvailable = false;
    private String pendingTtsText = null;
    private String pendingBackupJson = null;
    private ValueCallback<Uri[]> filePathCallback = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        tts = new TextToSpeech(this, status -> {
            if (status == TextToSpeech.SUCCESS) {
                int result = tts.setLanguage(Locale.GERMAN);
                tts.setSpeechRate(0.9f);
                ttsGermanAvailable = result != TextToSpeech.LANG_MISSING_DATA
                        && result != TextToSpeech.LANG_NOT_SUPPORTED;
                ttsReady = true;
                if (pendingTtsText != null) {
                    tts.speak(pendingTtsText, TextToSpeech.QUEUE_FLUSH, null, "deweg");
                    pendingTtsText = null;
                }
            } else {
                ttsReady = false;
                pendingTtsText = null;
            }
        });

        webView = new WebView(this);
        webView.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setAllowFileAccess(false);
        settings.setAllowContentAccess(false);
        settings.setMediaPlaybackRequiresUserGesture(false);
        settings.setTextZoom(100);

        webView.setWebViewClient(new AssetWebViewClient());
        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public boolean onShowFileChooser(WebView view, ValueCallback<Uri[]> callback,
                                             FileChooserParams params) {
                if (filePathCallback != null) {
                    filePathCallback.onReceiveValue(null);
                }
                filePathCallback = callback;
                Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
                intent.addCategory(Intent.CATEGORY_OPENABLE);
                intent.setType("*/*"); // backup files are validated in the web UI
                try {
                    startActivityForResult(intent, REQ_PICK_FILE);
                    return true;
                } catch (Exception e) {
                    filePathCallback = null;
                    return false;
                }
            }
        });

        webView.addJavascriptInterface(new TtsBridge(), "AndroidTTS");
        webView.addJavascriptInterface(new AppBridge(), "AndroidApp");

        setContentView(webView);
        webView.loadUrl(START_URL);
    }

    /** Serves bundled assets for the virtual https origin; external pages open in the browser
     *  so the JavaScript bridges are only ever exposed to the bundled app. */
    private class AssetWebViewClient extends WebViewClient {
        @Override
        public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
            Uri url = request.getUrl();
            if (url == null) return false;
            if (ASSET_HOST.equals(url.getHost())) return false;
            String scheme = url.getScheme();
            if ("http".equals(scheme) || "https".equals(scheme)) {
                try {
                    startActivity(new Intent(Intent.ACTION_VIEW, url));
                } catch (Exception ignored) {
                    // No browser available; stay in the app.
                }
            }
            return true;
        }

        @Override
        public WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest request) {
            Uri url = request.getUrl();
            if (url == null || !ASSET_HOST.equals(url.getHost())) {
                return null;
            }
            String path = url.getPath();
            if (path == null || !path.startsWith("/assets/")) {
                return null;
            }
            String assetPath = path.substring("/assets/".length());
            try {
                InputStream in = getAssets().open(assetPath);
                return new WebResourceResponse(mimeType(assetPath), "UTF-8", in);
            } catch (IOException e) {
                return new WebResourceResponse("text/plain", "UTF-8", null);
            }
        }

        private String mimeType(String path) {
            String p = path.toLowerCase(Locale.ROOT);
            if (p.endsWith(".html")) return "text/html";
            if (p.endsWith(".js")) return "text/javascript";
            if (p.endsWith(".css")) return "text/css";
            if (p.endsWith(".json") || p.endsWith(".webmanifest")) return "application/json";
            if (p.endsWith(".png")) return "image/png";
            if (p.endsWith(".jpg") || p.endsWith(".jpeg")) return "image/jpeg";
            if (p.endsWith(".svg")) return "image/svg+xml";
            if (p.endsWith(".woff2")) return "font/woff2";
            if (p.endsWith(".woff")) return "font/woff";
            if (p.endsWith(".ttf")) return "font/ttf";
            return "application/octet-stream";
        }
    }

    private class TtsBridge {
        @JavascriptInterface
        public boolean speak(String text) {
            if (text == null || text.trim().isEmpty() || tts == null) return false;
            runOnUiThread(() -> {
                if (ttsReady) {
                    tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "deweg");
                } else {
                    pendingTtsText = text; // spoken as soon as the engine finishes starting
                }
            });
            return true;
        }

        @JavascriptInterface
        public boolean isGermanAvailable() {
            return ttsGermanAvailable;
        }
    }

    private class AppBridge {
        @JavascriptInterface
        public void exportProgress(String json) {
            runOnUiThread(() -> {
                pendingBackupJson = json;
                Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
                intent.addCategory(Intent.CATEGORY_OPENABLE);
                intent.setType("application/json");
                intent.putExtra(Intent.EXTRA_TITLE, "deweg-progress.json");
                try {
                    startActivityForResult(intent, REQ_CREATE_BACKUP);
                } catch (Exception e) {
                    Toast.makeText(MainActivity.this, "ذخیره‌ی فایل ممکن نشد.", Toast.LENGTH_SHORT).show();
                }
            });
        }

        @JavascriptInterface
        public void setDailyReminder(boolean on) {
            runOnUiThread(() -> {
                SharedPreferences prefs = getSharedPreferences(PREFS, Context.MODE_PRIVATE);
                prefs.edit().putBoolean(PREF_REMINDER, on).apply();
                if (on) {
                    if (Build.VERSION.SDK_INT >= 33) {
                        requestPermissions(
                                new String[]{"android.permission.POST_NOTIFICATIONS"}, REQ_NOTIFICATIONS);
                    }
                    scheduleDailyReminder(MainActivity.this);
                } else {
                    cancelDailyReminder(MainActivity.this);
                }
            });
        }

        @JavascriptInterface
        public boolean isDailyReminderOn() {
            return getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean(PREF_REMINDER, false);
        }
    }

    static void scheduleDailyReminder(Context context) {
        AlarmManager am = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (am == null) return;
        Calendar next = Calendar.getInstance();
        next.set(Calendar.HOUR_OF_DAY, 19);
        next.set(Calendar.MINUTE, 0);
        next.set(Calendar.SECOND, 0);
        next.set(Calendar.MILLISECOND, 0);
        if (next.getTimeInMillis() <= System.currentTimeMillis()) {
            next.add(Calendar.DAY_OF_YEAR, 1);
        }
        am.setInexactRepeating(AlarmManager.RTC_WAKEUP, next.getTimeInMillis(),
                AlarmManager.INTERVAL_DAY, reminderPendingIntent(context));
    }

    static void cancelDailyReminder(Context context) {
        AlarmManager am = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (am != null) {
            am.cancel(reminderPendingIntent(context));
        }
    }

    private static PendingIntent reminderPendingIntent(Context context) {
        Intent intent = new Intent(context, ReminderReceiver.class);
        return PendingIntent.getBroadcast(context, 42, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQ_CREATE_BACKUP) {
            if (resultCode == RESULT_OK && data != null && data.getData() != null
                    && pendingBackupJson != null) {
                try (OutputStream out = getContentResolver().openOutputStream(data.getData())) {
                    if (out != null) {
                        out.write(pendingBackupJson.getBytes(StandardCharsets.UTF_8));
                        Toast.makeText(this, "پشتیبان ذخیره شد ✓", Toast.LENGTH_SHORT).show();
                    }
                } catch (IOException e) {
                    Toast.makeText(this, "ذخیره‌ی پشتیبان ممکن نشد.", Toast.LENGTH_SHORT).show();
                }
            }
            pendingBackupJson = null;
        } else if (requestCode == REQ_PICK_FILE) {
            if (filePathCallback != null) {
                Uri[] result = null;
                if (resultCode == RESULT_OK && data != null && data.getData() != null) {
                    result = new Uri[]{data.getData()};
                }
                filePathCallback.onReceiveValue(result);
                filePathCallback = null;
            }
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQ_NOTIFICATIONS
                && (grantResults.length == 0 || grantResults[0] != android.content.pm.PackageManager.PERMISSION_GRANTED)) {
            getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putBoolean(PREF_REMINDER, false).apply();
            cancelDailyReminder(this);
            Toast.makeText(this, "بدون اجازه‌ی اعلان، یادآوری روزانه کار نمی‌کند.", Toast.LENGTH_SHORT).show();
            if (webView != null) {
                webView.evaluateJavascript(
                        "window.A1App && window.A1App.initAndroidExtras && window.A1App.initAndroidExtras()", null);
            }
        }
    }

    @Override
    public void onBackPressed() {
        if (webView == null) {
            super.onBackPressed();
            return;
        }
        // Let the web UI navigate back inside the app first; exit only at its home screen.
        webView.evaluateJavascript(
                "(window.dewegHandleBack && window.dewegHandleBack()) ? 'handled' : 'exit'",
                value -> {
                    if (value == null || !value.contains("handled")) {
                        if (webView.canGoBack()) {
                            webView.goBack();
                        } else {
                            finish();
                        }
                    }
                });
    }

    @Override
    protected void onPause() {
        if (webView != null) webView.onPause();
        super.onPause();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (webView != null) webView.onResume();
    }

    @Override
    protected void onDestroy() {
        if (tts != null) {
            tts.stop();
            tts.shutdown();
        }
        if (webView != null) {
            webView.destroy();
        }
        super.onDestroy();
    }
}
