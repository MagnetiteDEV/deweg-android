# DEweg WebView edition (v4.4.1)

The approved Flutter preview design, shipped exactly: the preview's
HTML/CSS is the app UI inside an Android WebView, extended with the
full DEweg functionality in JS. No redesign.

## Design fidelity

- `preview-base.html` is the pristine exported preview.
- `tools/build_index.py` generates `app/src/main/assets/www/index.html`
  from it and asserts the preview `<style>` block is byte-identical
  (zero changed rules).
- `app/src/main/assets/www/additions.css` holds only additions:
  fullscreen adaptation of the phone frame (frame/island/page-head
  hidden, safe-area padding), local `@font-face` (no INTERNET),
  components the preview lacked (chips, search, repo switcher, word
  cards, theme dots, backup area) in the preview's glass language,
  article colours, and theme-accent hooks whose defaults reproduce
  the preview blue exactly.
- Extra screens (groups, words, flashcards, group quiz, review)
  reuse the preview's cards/nodes/dock/drawer/sheet classes.

## Behaviour (port of the Flutter app)

- Word banks: the same 10 JSON files under `assets/data/`
  (current repo 4,785 words; Starten wir! 3,627 incl. shared B2),
  loaded offline through the JS bridge `readAsset()` — chosen over
  `fetch()` + `allowUniversalAccessFromFileURLs` because it needs no
  universal file access and cannot hit file-origin CORS rules.
- SRS/progress: `core.dart` semantics (intervals 1/3/7/14, mastery
  only on a correct answer at stage >= 4, streak with 120-day
  pruning, quiz kinds Meaning/Word/Article/Synonym, group quiz full /
  section cap 20 / quiz tab cap 10, pass 80%). `progress.json` v3
  schema identical, same file in `filesDir`, written atomically via
  the bridge. Prefs (`repository`, `daily_goal`, `auto_speak`,
  `haptic_enabled`, `theme`) in the same `deweg_prefs`
  SharedPreferences with native types, so data survives switching
  between Compose/Flutter/WebView builds.
- Haptics: strong Vibrator waveforms (press 40ms, tick 15ms,
  correct 30+40ms, wrong 60+90ms, amplitude 255), gated by the
  drawer «لرزش» toggle (persisted, default on).
- German TTS (de-DE) via bridge, auto-speak setting.
- Back button: sheet/drawer close first, then in-app navigation,
  exit on home.

## Android shell

Minimal Kotlin `MainActivity`, no Compose/Material. Package
`dev.magnetite.deweg`, versionCode 40401, versionName 4.4.1,
minSdk 26, `VIBRATE` permission only (no INTERNET), same debug
keystore and launcher icon as the Compose build (CI copies the
binaries from `compose/`; fonts likewise). WebView: JS + DOM
storage on, no zoom, dark background (no white flash), hardware
acceleration. Bridge `DewegBridge`: `readProgress`, `writeProgress`,
`getPref`, `setPref`, `readAsset`, `vibrate`, `speak`, `openUrl`,
`copyToClipboard`, `readClipboard`.

## Build

CI: `.github/workflows/build-webview.yml` (JDK 17, Gradle wrapper
scaffolded if missing, `assembleRelease`, artifact
`deweg-webview-apk`). Locally: place `app/debug.keystore`, the
launcher icon and `assets/fonts/*.ttf` (copied from `compose/` in
CI), then `./gradlew assembleRelease`.
