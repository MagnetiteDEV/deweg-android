// DEweg core: vocabulary data, spaced repetition, quizzes and progress store.
// Pure std Rust; shared by the Android app and host tests.
pub mod json;

use json::Json;
use std::collections::HashMap;

#[derive(Clone, Debug)]
pub struct Word {
    pub id: String,
    pub sec: String,
    pub group: String,
    pub theme: Option<String>,
    pub word: String,
    pub meaning: String,
    pub extra_label: String,
    pub extra: String,
    pub syn: String,
    pub beispiel: String,
    pub tarjomeh: String,
    pub meta: String,
}

#[derive(Clone, Debug)]
pub struct Group {
    pub id: String,
    pub de: String,
    pub fa: String,
    pub emoji: String,
    pub themes: Vec<(String, String)>, // (theme id, title) for B2 Lektionen
}

#[derive(Clone, Debug)]
pub struct Section {
    pub key: String,
    pub title: String,
    pub source: String,
    pub groups: Vec<Group>,
    pub words: Vec<Word>,
}

pub struct Data {
    pub sections: Vec<Section>,
}

const WORDS_JSON: &str = include_str!("../../../data/words.json");
const B1_EXT_JSON: &str = include_str!("../../../data/b1-extension.json");

pub fn load_data() -> Data {
    let root = json::parse(WORDS_JSON).expect("bundled words.json must parse");
    let mut sections = Vec::new();
    for key in ["a1", "b1", "b2"] {
        let s = root.get(key).cloned().unwrap_or(Json::Null);
        let groups = s.get("groups").map(|g| g.as_arr()).unwrap_or(&[]).iter().map(|g| {
            let themes = g.get("themes").map(|t| t.as_arr()).unwrap_or(&[]).iter().map(|t| {
                (t.get("id").map(|v| v.as_str().to_string()).unwrap_or_default(),
                 t.get("title").map(|v| v.as_str().to_string()).unwrap_or_default())
            }).collect();
            Group {
                id: g.get("id").map(|v| v.as_str().to_string()).unwrap_or_default(),
                de: g.get("de").map(|v| v.as_str().to_string()).unwrap_or_default(),
                fa: g.get("fa").map(|v| v.as_str().to_string()).unwrap_or_default(),
                emoji: g.get("emoji").map(|v| v.as_str().to_string()).unwrap_or_default(),
                themes,
            }
        }).collect();
        let mut words: Vec<Word> = s.get("words").map(|w| w.as_arr()).unwrap_or(&[]).iter().map(|w| Word {
            id: w.get("id").map(|v| v.as_str().to_string()).unwrap_or_default(),
            sec: w.get("sec").map(|v| v.as_str().to_string()).unwrap_or_default(),
            group: w.get("group").map(|v| v.as_str().to_string()).unwrap_or_default(),
            theme: w.get("theme").and_then(|v| if v.is_null() { None } else { Some(v.as_str().to_string()) }),
            word: w.get("word").map(|v| v.as_str().to_string()).unwrap_or_default(),
            meaning: w.get("meaning").map(|v| v.as_str().to_string()).unwrap_or_default(),
            extra_label: w.get("extraLabel").map(|v| v.as_str().to_string()).unwrap_or_default(),
            extra: w.get("extra").map(|v| v.as_str().to_string()).unwrap_or_default(),
            syn: w.get("syn").map(|v| v.as_str().to_string()).unwrap_or_default(),
            beispiel: w.get("beispiel").map(|v| v.as_str().to_string()).unwrap_or_default(),
            tarjomeh: w.get("tarjomeh").map(|v| v.as_str().to_string()).unwrap_or_default(),
            meta: w.get("meta").map(|v| v.as_str().to_string()).unwrap_or_default(),
        }).collect();
        if key == "b1" {
            // Append-only B1 extension: IDs continue each theme's numbering.
            let ext = json::parse(B1_EXT_JSON).expect("b1 extension must parse");
            let mut next: HashMap<String, usize> = HashMap::new();
            for w in &words { *next.entry(w.group.clone()).or_insert(0) += 1; }
            for row in ext.as_arr() {
                let r = row.as_arr();
                if r.len() < 8 { continue; }
                let group = r[0].as_str().to_string();
                let pos = { let n = next.entry(group.clone()).or_insert(0); *n += 1; *n };
                words.push(Word {
                    id: format!("b1-T{}-{:03}", group, pos),
                    sec: "b1".into(),
                    group: group.clone(),
                    theme: None,
                    word: r[1].as_str().to_string(),
                    meaning: r[2].as_str().to_string(),
                    extra_label: r[3].as_str().to_string(),
                    extra: r[4].as_str().to_string(),
                    syn: r[5].as_str().to_string(),
                    beispiel: r[6].as_str().to_string(),
                    tarjomeh: r[7].as_str().to_string(),
                    meta: format!("B1 · Thema {}", group),
                });
            }
        }
        sections.push(Section {
            key: key.to_string(),
            title: s.get("title").map(|v| v.as_str().to_string()).unwrap_or_default(),
            source: s.get("source").map(|v| v.as_str().to_string()).unwrap_or_default(),
            groups,
            words,
        });
    }
    Data { sections }
}

impl Data {
    pub fn section(&self, key: &str) -> &Section {
        self.sections.iter().find(|s| s.key == key).unwrap_or(&self.sections[0])
    }
    pub fn word_by_id(&self, id: &str) -> Option<&Word> {
        self.sections.iter().flat_map(|s| s.words.iter()).find(|w| w.id == id)
    }
    pub fn total_words(&self) -> usize { self.sections.iter().map(|s| s.words.len()).sum() }
}

// ---------- Dates (days since 1970-01-01) ----------
pub fn days_from_civil(y: i64, m: u32, d: u32) -> i64 {
    let y = if m <= 2 { y - 1 } else { y };
    let era = if y >= 0 { y } else { y - 399 } / 400;
    let yoe = y - era * 400;
    let mp = ((m + 9) % 12) as i64;
    let doy = (153 * mp + 2) / 5 + d as i64 - 1;
    let doe = yoe * 365 + yoe / 4 - yoe / 100 + doy;
    era * 146097 + doe - 719468
}
pub fn civil_from_days(z: i64) -> (i64, u32, u32) {
    let z = z + 719468;
    let era = if z >= 0 { z } else { z - 146096 } / 146097;
    let doe = z - era * 146097;
    let yoe = (doe - doe / 1460 + doe / 36524 - doe / 146096) / 365;
    let y = yoe + era * 400;
    let doy = doe - (365 * yoe + yoe / 4 - yoe / 100);
    let mp = (5 * doy + 2) / 153;
    let d = (doy - (153 * mp + 2) / 5 + 1) as u32;
    let m = if mp < 10 { mp + 3 } else { mp - 9 } as u32;
    (if m <= 2 { y + 1 } else { y }, m, d)
}
pub fn parse_date(s: &str) -> Option<i64> {
    let parts: Vec<&str> = s.split('-').collect();
    if parts.len() != 3 { return None; }
    Some(days_from_civil(parts[0].parse().ok()?, parts[1].parse().ok()?, parts[2].parse().ok()?))
}
pub fn format_date(days: i64) -> String {
    let (y, m, d) = civil_from_days(days);
    format!("{:04}-{:02}-{:02}", y, m, d)
}

// ---------- Progress store ----------
#[derive(Clone, Debug, Default)]
pub struct Card {
    pub stage: u8,          // 0..=4 (SRS step), 4 = graduated step pending
    pub due: Option<i64>,   // day number
    pub correct: u32,
    pub last_day: Option<i64>,
    pub mastered: bool,
}

#[derive(Clone, Debug, Default)]
pub struct SectionStore {
    pub cards: HashMap<String, Card>,
    pub streak: u32,
    pub best: u32,
    pub last_day: Option<i64>,
    pub days: HashMap<i64, u32>,
}

#[derive(Clone, Debug, Default)]
pub struct Store {
    pub last_section: Option<String>,
    pub sections: HashMap<String, SectionStore>,
}

pub const SRS_INTERVALS: [i64; 4] = [1, 3, 7, 14];

impl Store {
    pub fn section_mut(&mut self, key: &str) -> &mut SectionStore {
        self.sections.entry(key.to_string()).or_default()
    }
    pub fn section(&self, key: &str) -> Option<&SectionStore> { self.sections.get(key) }

    fn touch_day(&mut self, sec: &str, today: i64) {
        let st = self.section_mut(sec);
        *st.days.entry(today).or_insert(0) += 1;
        match st.last_day {
            Some(d) if d == today => {}
            Some(d) if d == today - 1 => { st.streak += 1; }
            _ => { st.streak = 1; }
        }
        if st.streak > st.best { st.best = st.streak; }
        st.last_day = Some(today);
        st.days.retain(|d, _| *d > today - 120);
    }

    pub fn grade(&mut self, sec: &str, word_id: &str, correct: bool, today: i64) {
        self.touch_day(sec, today);
        let st = self.section_mut(sec);
        let card = st.cards.entry(word_id.to_string()).or_default();
        if !correct {
            card.stage = 0;
            card.due = Some(today);
            card.mastered = false;
            card.last_day = Some(today);
            return;
        }
        let prev_last = card.last_day;
        card.correct += 1;
        card.last_day = Some(today);
        if card.stage >= 4 {
            card.mastered = true;
            card.due = None;
            return;
        }
        let interval = SRS_INTERVALS[card.stage as usize];
        card.due = Some(today + interval);
        card.stage += 1;
        // Mastered: correct on the 7/14-day step, or correct twice on separate days.
        if card.stage >= 3 || (card.correct >= 2 && prev_last.map(|d| d != today).unwrap_or(false)) {
            card.mastered = true;
        }
    }

    pub fn due_words<'a>(&self, data: &'a Data, sec: &str, today: i64) -> Vec<&'a Word> {
        let Some(st) = self.section(sec) else { return Vec::new() };
        data.section(sec).words.iter().filter(|w| {
            st.cards.get(&w.id).map(|c| !c.mastered && c.due.map(|d| d <= today).unwrap_or(false)).unwrap_or(false)
        }).collect()
    }

    pub fn to_json(&self) -> String {
        let mut out = String::from("{\"v\":3,\"lastSection\":");
        out.push_str(&self.last_section.as_deref().map(json::escape).unwrap_or_else(|| "null".into()));
        for key in ["a1", "b1", "b2"] {
            out.push_str(&format!(",\"{}\":", key));
            let empty = SectionStore::default();
            let st = self.section(key).unwrap_or(&empty);
            out.push_str(&format!("{{\"streak\":{},\"best\":{},\"lastDate\":{},\"cards\":{{",
                st.streak, st.best,
                st.last_day.map(|d| json::escape(&format_date(d))).unwrap_or_else(|| "null".into())));
            let mut first = true;
            let mut ids: Vec<&String> = st.cards.keys().collect();
            ids.sort();
            for id in ids {
                let c = &st.cards[id];
                if !first { out.push(','); }
                first = false;
                out.push_str(&format!("{}:{{\"s\":{},\"due\":{},\"c\":{},\"l\":{},\"m\":{}}}",
                    json::escape(id), c.stage,
                    c.due.map(|d| json::escape(&format_date(d))).unwrap_or_else(|| "null".into()),
                    c.correct,
                    c.last_day.map(|d| json::escape(&format_date(d))).unwrap_or_else(|| "null".into()),
                    if c.mastered { 1 } else { 0 }));
            }
            out.push_str("},\"days\":{");
            let mut days: Vec<&i64> = st.days.keys().collect();
            days.sort();
            let mut first = true;
            for d in days {
                if !first { out.push(','); }
                first = false;
                out.push_str(&format!("{}:{}", json::escape(&format_date(*d)), st.days[d]));
            }
            out.push_str("}}");
        }
        out.push('}');
        out
    }

    /// Parses both the Rust v3 store and the web app's v2 backup format.
    pub fn from_json(text: &str) -> Option<Store> {
        let root = json::parse(text).ok()?;
        let root = root.get("state").cloned().unwrap_or(root);
        let mut store = Store::default();
        store.last_section = root.get("lastSection").and_then(|v| if v.is_null() { None } else { Some(v.as_str().to_string()) });
        for key in ["a1", "b1", "b2"] {
            let Some(s) = root.get(key) else { continue };
            let mut st = SectionStore::default();
            st.streak = s.get("streak").map(|v| v.as_f64() as u32).unwrap_or(0);
            st.best = s.get("best").map(|v| v.as_f64() as u32).unwrap_or(0);
            st.last_day = s.get("lastDate").and_then(|v| if v.is_null() { None } else { parse_date(v.as_str()) });
            if let Some(Json::Obj(cards)) = s.get("cards") {
                for (id, c) in cards {
                    st.cards.insert(id.clone(), Card {
                        stage: c.get("s").map(|v| v.as_f64() as u8).unwrap_or(0),
                        due: c.get("due").and_then(|v| if v.is_null() { None } else { parse_date(v.as_str()) }),
                        correct: c.get("c").map(|v| v.as_f64() as u32).unwrap_or(0),
                        last_day: c.get("l").and_then(|v| if v.is_null() { None } else { parse_date(v.as_str()) }),
                        mastered: c.get("m").map(|v| v.as_f64() != 0.0).unwrap_or(false),
                    });
                }
            }
            if let Some(Json::Obj(days)) = s.get("days") {
                for (d, n) in days {
                    if let Some(day) = parse_date(d) { st.days.insert(day, n.as_f64() as u32); }
                }
            }
            store.sections.insert(key.to_string(), st);
        }
        Some(store)
    }
}

// ---------- Quiz ----------
pub struct Rng(u64);
impl Rng {
    pub fn new(seed: u64) -> Self { Rng(if seed == 0 { 0x9e3779b97f4a7c15 } else { seed }) }
    pub fn next(&mut self) -> u64 {
        let mut x = self.0;
        x ^= x << 13; x ^= x >> 7; x ^= x << 17;
        self.0 = x; x
    }
    pub fn below(&mut self, n: usize) -> usize { if n == 0 { 0 } else { (self.next() % n as u64) as usize } }
    pub fn shuffle<T>(&mut self, v: &mut [T]) {
        for i in (1..v.len()).rev() { let j = self.below(i + 1); v.swap(i, j); }
    }
}

#[derive(Clone, Copy, PartialEq, Debug)]
pub enum QuizKind { Meaning, Word, Article, Synonym }

#[derive(Clone, Debug)]
pub struct Question {
    pub kind: QuizKind,
    pub word_id: String,
    pub prompt: String,
    pub options: Vec<String>,
    pub correct_index: usize,
    pub ltr_options: bool,
}

pub fn article_of(w: &Word) -> Option<&'static str> {
    let t = w.word.trim();
    if t.contains("(Pl.)") || t.contains('/') || w.extra == "(nur Plural)" { return None; }
    if t.contains(',') { return None; }
    if let Some(rest) = t.strip_prefix("der ") { let _ = rest; Some("der") }
    else if t.starts_with("die ") { Some("die") }
    else if t.starts_with("das ") { Some("das") }
    else { None }
}

pub fn syn_list(w: &Word) -> Vec<String> {
    if w.syn.trim().is_empty() || w.syn.trim() == "–" { return Vec::new(); }
    w.syn.split([',', ';']).map(|s| s.trim().to_string()).filter(|s| !s.is_empty()).collect()
}

fn pick_distractors<'a>(pool: &'a [Word], w: &Word, count: usize, rng: &mut Rng, key: fn(&Word) -> &str) -> Vec<&'a Word> {
    let mut idx: Vec<usize> = (0..pool.len()).filter(|&i| pool[i].id != w.id && key(&pool[i]) != key(w)).collect();
    rng.shuffle(&mut idx);
    let mut out: Vec<&Word> = Vec::new();
    let mut used: Vec<String> = vec![key(w).to_string()];
    for i in idx {
        let cand = &pool[i];
        if used.iter().any(|u| u == key(cand)) { continue; }
        used.push(key(cand).to_string());
        out.push(cand);
        if out.len() >= count { break; }
    }
    out
}

pub fn build_question(w: &Word, kind: QuizKind, pool: &[Word], rng: &mut Rng) -> Option<Question> {
    match kind {
        QuizKind::Article => {
            let art = article_of(w)?;
            let base = w.word.trim().trim_start_matches("der ").trim_start_matches("die ").trim_start_matches("das ");
            let options = vec!["der".to_string(), "die".to_string(), "das".to_string()];
            let correct_index = options.iter().position(|o| o == art)?;
            Some(Question {
                kind, word_id: w.id.clone(),
                prompt: format!("آرتیکل درست واژه‌ی «{}» ({}) کدام است؟", base, w.meaning),
                options, correct_index, ltr_options: true,
            })
        }
        QuizKind::Synonym => {
            let syns = syn_list(w);
            if syns.is_empty() { return None; }
            let correct = syns[rng.below(syns.len())].clone();
            let mut opts = vec![correct.clone()];
            let mut idx: Vec<usize> = (0..pool.len()).filter(|&i| pool[i].id != w.id).collect();
            rng.shuffle(&mut idx);
            for i in idx {
                let cand = &pool[i];
                if opts.iter().any(|o| o == &cand.word) { continue; }
                if syns.iter().any(|s| s == &cand.word) { continue; }
                opts.push(cand.word.clone());
                if opts.len() >= 4 { break; }
            }
            if opts.len() < 2 { return None; }
            rng.shuffle(&mut opts);
            let correct_index = opts.iter().position(|o| o == &correct)?;
            Some(Question {
                kind, word_id: w.id.clone(),
                prompt: format!("مترادف «{}» کدام است؟", w.word),
                options: opts, correct_index, ltr_options: true,
            })
        }
        QuizKind::Meaning => {
            let ds = pick_distractors(pool, w, 3, rng, |x| &x.meaning);
            if ds.len() < 1 { return None; }
            let mut opts: Vec<String> = ds.iter().map(|d| d.meaning.clone()).collect();
            opts.push(w.meaning.clone());
            rng.shuffle(&mut opts);
            let correct_index = opts.iter().position(|o| o == &w.meaning)?;
            Some(Question {
                kind, word_id: w.id.clone(),
                prompt: format!("معنی واژه‌ی «{}» چیست؟", w.word),
                options: opts, correct_index, ltr_options: false,
            })
        }
        QuizKind::Word => {
            let ds = pick_distractors(pool, w, 3, rng, |x| &x.word);
            if ds.len() < 1 { return None; }
            let mut opts: Vec<String> = ds.iter().map(|d| d.word.clone()).collect();
            opts.push(w.word.clone());
            rng.shuffle(&mut opts);
            let correct_index = opts.iter().position(|o| o == &w.word)?;
            Some(Question {
                kind, word_id: w.id.clone(),
                prompt: format!("معادل آلمانی «{}» کدام است؟", w.meaning),
                options: opts, correct_index, ltr_options: true,
            })
        }
    }
}

pub fn build_quiz(words: &[Word], pool: &[Word], seed: u64, max_questions: usize) -> Vec<Question> {
    let mut rng = Rng::new(seed);
    let mut order: Vec<usize> = (0..words.len()).collect();
    rng.shuffle(&mut order);
    let kinds = [QuizKind::Meaning, QuizKind::Word, QuizKind::Article, QuizKind::Synonym];
    let mut out = Vec::new();
    for (n, i) in order.into_iter().enumerate() {
        if out.len() >= max_questions { break; }
        let w = &words[i];
        let mut kind = kinds[n % kinds.len()];
        let mut q = build_question(w, kind, pool, &mut rng);
        if q.is_none() { kind = QuizKind::Meaning; q = build_question(w, kind, pool, &mut rng); }
        if let Some(q) = q { out.push(q); }
    }
    out
}

pub fn search<'a>(sec: &'a Section, query: &str, limit: usize) -> Vec<&'a Word> {
    let q = query.trim().to_lowercase();
    if q.is_empty() { return Vec::new(); }
    sec.words.iter().filter(|w| w.word.to_lowercase().contains(&q) || w.meaning.contains(query.trim())).take(limit).collect()
}

#[derive(Default, Clone, Copy)]
pub struct Stats { pub total: usize, pub due: usize, pub learning: usize, pub mastered: usize }

pub fn section_stats(data: &Data, store: &Store, sec: &str, today: i64) -> Stats {
    let s = data.section(sec);
    let mut st = Stats { total: s.words.len(), ..Default::default() };
    if let Some(store_sec) = store.section(sec) {
        for w in &s.words {
            if let Some(c) = store_sec.cards.get(&w.id) {
                if c.mastered { st.mastered += 1; }
                else {
                    st.learning += 1;
                    if c.due.map(|d| d <= today).unwrap_or(false) { st.due += 1; }
                }
            }
        }
    }
    st
}

pub fn group_progress(data: &Data, store: &Store, sec: &str, group: &str) -> (usize, usize) {
    let s = data.section(sec);
    let words: Vec<&Word> = s.words.iter().filter(|w| w.group == group).collect();
    let done = store.section(sec).map(|st| words.iter().filter(|w| st.cards.get(&w.id).map(|c| c.mastered).unwrap_or(false)).count()).unwrap_or(0);
    (done, words.len())
}
