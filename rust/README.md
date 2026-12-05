# DEweg Rust

Full Rust rewrite of DEweg (Android): Slint Material 3 UI, Rust core logic
(spaced repetition, quizzes, search, progress store), 2,525 words
(A1 778 + B1 760 + B2 987). The B1 section grew by 195 new entries
(15 per theme) on top of the previous 565.

Layout:
- `crates/deweg-core` — pure-std Rust logic + data (host-testable: `cargo test -p deweg-core`)
- `app` — Slint UI (`app/ui/main.slint`) + Android entry + JNI text-to-speech
- `data/words.json` — vocabulary converted from the web app
- `data/b1-extension.json` — the 195 new B1 entries (append-only IDs)

Build the APK with cargo-apk (Android SDK + NDK required), or let the
GitHub Actions workflow `build-rust.yml` build it. The APK keeps package
`dev.magnetite.deweg` and the project debug keystore so it installs as an
update over the WebView version. Progress is stored on-device as JSON in
the same card format as the web backup, so web backups can be imported.
