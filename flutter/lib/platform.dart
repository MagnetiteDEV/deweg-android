// Platform bridge: the only native surface the app needs, via one
// MethodChannel implemented in MainActivity.kt. Zero third-party
// plugins — files dir, legacy SharedPreferences (deweg_prefs), gentle
// vibration with amplitude, German TTS and opening the Developer link
// all go through here so progress/prefs stay byte-compatible with the
// previous Compose build (same package, same filesDir/progress.json,
// same deweg_prefs keys).
import 'package:flutter/services.dart';

class PlatformBridge {
  PlatformBridge._();

  static const MethodChannel _channel =
      MethodChannel('dev.magnetite.deweg/platform');

  /// Android filesDir — where progress.json already lives.
  static Future<String> filesDir() async {
    final String? dir = await _channel.invokeMethod<String>('getFilesDir');
    return dir ?? '';
  }

  /// All entries of the legacy `deweg_prefs` SharedPreferences.
  static Future<Map<String, dynamic>> prefs() async {
    final Map<dynamic, dynamic>? raw =
        await _channel.invokeMapMethod<dynamic, dynamic>('getPrefs');
    if (raw == null) return <String, dynamic>{};
    return raw.map(
      (dynamic k, dynamic v) => MapEntry<String, dynamic>(k.toString(), v),
    );
  }

  static Future<void> setPref(String key, Object value) async {
    await _channel.invokeMethod<void>(
      'setPref',
      <String, dynamic>{'key': key, 'value': value},
    );
  }

  /// Waveform vibration: alternating wait/vibrate timings in ms with a
  /// matching amplitude (0-255) per segment.
  static Future<void> vibrate(List<int> timings, List<int> amplitudes) async {
    await _channel.invokeMethod<void>(
      'vibrate',
      <String, dynamic>{'timings': timings, 'amplitudes': amplitudes},
    );
  }

  /// German text-to-speech (native engine, de-DE, QUEUE_FLUSH).
  static Future<void> speak(String text) async {
    await _channel.invokeMethod<void>('speak', <String, dynamic>{
      'text': text,
    });
  }

  static Future<void> openUrl(String url) async {
    await _channel.invokeMethod<void>('openUrl', <String, dynamic>{
      'url': url,
    });
  }
}

/// Gentle, constant, preview-like haptics. Short ticks at moderate
/// amplitude, no escalation on hold. The drawer «لرزش» toggle gates
/// everything through [enabled]; when off, nothing here ever buzzes.
class Haptics {
  Haptics._();

  static bool enabled = true;

  static void _buzz(List<int> timings, List<int> amplitudes) {
    if (!enabled) return;
    // Fire and forget: haptics must never block or crash the UI.
    PlatformBridge.vibrate(timings, amplitudes).then((_) {}, onError: (Object _) {});
  }

  /// Button / node / tab press.
  static void press() => _buzz(<int>[0, 12], <int>[0, 140]);

  /// Slider step, theme dot, switch flip.
  static void tick() => _buzz(<int>[0, 8], <int>[0, 120]);

  /// Quiz correct: two short pulses.
  static void correct() =>
      _buzz(<int>[0, 10, 45, 10], <int>[0, 150, 0, 150]);

  /// Quiz wrong: one soft pulse.
  static void wrong() => _buzz(<int>[0, 25], <int>[0, 130]);

  /// Demo buzz when vibration is turned back on.
  static void demo() => press();
}
