//! UniFFI bridge between deweg-core (Rust) and the Kotlin/Compose UI.
//! The progress store crosses the boundary as its JSON string, exactly as
//! the web app and the previous Rust UI persisted it.

use deweg_core::*;
use std::sync::{OnceLock, RwLock};

uniffi::setup_scaffolding!();

/// Repository names. "current" is the default so existing installs see
/// no change; "starten-wir" is the Starten wir! A1–B1 (Lektionen) + B2
/// (Goethe) repository.
pub const REPO_CURRENT: &str = "current";
pub const REPO_STARTEN_WIR: &str = "starten-wir";

#[derive(uniffi::Record)]
pub struct SectionInfo {
    pub key: String,
    pub title: String,
    pub source: String,
    pub word_count: u32,
    pub group_count: u32,
    pub due: u32,
    pub learning: u32,
    pub mastered: u32,
}

#[derive(uniffi::Record)]
pub struct GroupInfo {
    pub id: String,
    pub de: String,
    pub fa: String,
    pub emoji: String,
    pub word_count: u32,
    pub seen: u32,
}

#[derive(uniffi::Record)]
pub struct WordInfo {
    pub id: String,
    pub sec: String,
    pub group: String,
    pub word: String,
    pub meaning: String,
    pub extra_label: String,
    pub extra: String,
    pub syn: String,
    pub beispiel: String,
    pub tarjomeh: String,
    pub speech: String,
}

#[derive(uniffi::Record)]
pub struct QuestionInfo {
    pub word_id: String,
    pub prompt: String,
    pub options: Vec<String>,
    pub correct_index: u32,
    pub ltr_options: bool,
}

/// Active repository, selected with `set_repository` (default "current").
/// The two repositories live behind SEPARATE OnceLocks: the inactive one
/// is never parsed, so its ~3,600 words never sit in RAM until the user
/// first switches to it. The only moment both are loaded at once is the
/// switch itself (the old one stays reachable until the next `data()` call
/// resolves to the new one; nothing holds both word lists together).
static ACTIVE_REPO: RwLock<&'static str> = RwLock::new(REPO_CURRENT);

fn active_repo() -> &'static str {
    *ACTIVE_REPO.read().unwrap_or_else(|e| e.into_inner())
}

#[uniffi::export]
pub fn set_repository(repo: String) {
    let mut w = ACTIVE_REPO.write().unwrap_or_else(|e| e.into_inner());
    *w = if repo == REPO_STARTEN_WIR { REPO_STARTEN_WIR } else { REPO_CURRENT };
}

#[uniffi::export]
pub fn current_repository() -> String {
    active_repo().to_string()
}

fn data() -> &'static Data {
    match active_repo() {
        REPO_STARTEN_WIR => {
            static DATA_STARTEN_WIR: OnceLock<Data> = OnceLock::new();
            DATA_STARTEN_WIR.get_or_init(load_starten_wir)
        }
        _ => {
            static DATA_CURRENT: OnceLock<Data> = OnceLock::new();
            DATA_CURRENT.get_or_init(load_data)
        }
    }
}

fn store_of(json: &str) -> Store {
    Store::from_json(json).unwrap_or_default()
}

fn word_info(w: &Word) -> WordInfo {
    WordInfo {
        id: w.id.clone(),
        sec: w.sec.clone(),
        group: w.group.clone(),
        word: w.word.clone(),
        meaning: w.meaning.clone(),
        extra_label: display_extra(w),
        extra: w.extra.clone(),
        syn: w.syn.clone(),
        beispiel: w.beispiel.clone(),
        tarjomeh: w.tarjomeh.clone(),
        speech: speech_text(&w.word),
    }
}

#[uniffi::export]
pub fn sections(store_json: String, today: i64) -> Vec<SectionInfo> {
    let d = data();
    let store = store_of(&store_json);
    SECTION_KEYS.iter().map(|k| {
        let s = d.section(k);
        let st = section_stats(d, &store, k, today);
        SectionInfo {
            key: s.key.clone(),
            title: s.title.clone(),
            source: s.source.clone(),
            word_count: s.words.len() as u32,
            group_count: s.groups.len() as u32,
            due: st.due as u32,
            learning: st.learning as u32,
            mastered: st.mastered as u32,
        }
    }).collect()
}

#[uniffi::export]
pub fn groups(sec: String, store_json: String) -> Vec<GroupInfo> {
    let d = data();
    let store = store_of(&store_json);
    let s = d.section(&sec);
    s.groups.iter().map(|g| {
        let (seen, total) = group_progress(d, &store, &sec, &g.id);
        GroupInfo {
            id: g.id.clone(),
            de: g.de.clone(),
            fa: g.fa.clone(),
            emoji: g.emoji.clone(),
            word_count: total as u32,
            seen: seen as u32,
        }
    }).collect()
}

#[uniffi::export]
pub fn words(sec: String, group: String) -> Vec<WordInfo> {
    let d = data();
    let s = d.section(&sec);
    s.words.iter()
        .filter(|w| group.is_empty() || w.group == group)
        .map(word_info)
        .collect()
}

#[uniffi::export]
pub fn search_words(sec: String, query: String) -> Vec<WordInfo> {
    let d = data();
    search(d.section(&sec), &query, 200).into_iter().map(word_info).collect()
}

#[uniffi::export]
pub fn due_words(sec: String, store_json: String, today: i64) -> Vec<WordInfo> {
    let d = data();
    let store = store_of(&store_json);
    store.due_words(d, &sec, today).into_iter().map(word_info).collect()
}

#[uniffi::export]
pub fn grade(store_json: String, sec: String, word_id: String, correct: bool, today: i64) -> String {
    let mut store = store_of(&store_json);
    store.grade(&sec, &word_id, correct, today);
    store.to_json()
}

#[uniffi::export]
pub fn quiz(sec: String, group: String, seed: u64) -> Vec<QuestionInfo> {
    let d = data();
    let s = d.section(&sec);
    let pool: Vec<Word> = s.words.clone();
    let target: Vec<Word> = s.words.iter()
        .filter(|w| group.is_empty() || w.group == group)
        .cloned()
        .collect();
    build_quiz(&target, &pool, seed, 10).into_iter().map(|q| QuestionInfo {
        word_id: q.word_id,
        prompt: q.prompt,
        options: q.options,
        correct_index: q.correct_index as u32,
        ltr_options: q.ltr_options,
    }).collect()
}

#[uniffi::export]
pub fn word_by_id(id: String) -> Option<WordInfo> {
    data().word_by_id(&id).map(word_info)
}
