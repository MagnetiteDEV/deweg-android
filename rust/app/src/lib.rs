mod tts;

use deweg_core::*;
use slint::{ModelRc, VecModel};
use std::cell::RefCell;
use std::path::PathBuf;
use std::rc::Rc;
use std::time::{SystemTime, UNIX_EPOCH};

slint::include_modules!();

struct FcSession {
    ids: Vec<String>,
    index: usize,
    flipped: bool,
    is_review: bool,
}

struct QuizSession {
    questions: Vec<Question>,
    index: usize,
    score: usize,
    answered: bool,
    selected: Option<usize>,
    wrong: Vec<String>,
}

struct State {
    data: Data,
    store: Store,
    store_path: PathBuf,
    section: String,
    group: String,
    fc: Option<FcSession>,
    quiz: Option<QuizSession>,
    seed: u64,
}

fn today() -> i64 {
    let secs = SystemTime::now().duration_since(UNIX_EPOCH).map(|d| d.as_secs()).unwrap_or(0);
    (secs / 86400) as i64
}

fn article_class(w: &Word) -> i32 {
    match article_of(w) { Some("der") => 1, Some("die") => 2, Some("das") => 3, _ => 0 }
}

fn word_status(store: &Store, sec: &str, id: &str, today: i64) -> String {
    match store.section(sec).and_then(|s| s.cards.get(id)) {
        Some(c) if c.mastered => "تسلط".into(),
        Some(c) if c.due.map(|d| d <= today).unwrap_or(false) => "موعد مرور".into(),
        Some(_) => "در حال یادگیری".into(),
        None => "جدید".into(),
    }
}

impl State {
    fn save(&self) {
        let _ = std::fs::write(&self.store_path, self.store.to_json());
    }

    fn refresh_sections(&self, ui: &MainWindow) {
        let t = today();
        let items: Vec<SectionItem> = self.data.sections.iter().map(|s| {
            let st = section_stats(&self.data, &self.store, &s.key, t);
            SectionItem {
                key: s.key.to_uppercase().into(),
                title: s.title.clone().into(),
                source: s.source.clone().into(),
                total: st.total as i32,
                mastered: st.mastered as i32,
                due: st.due as i32,
                streak: self.store.section(&s.key).map(|x| x.streak).unwrap_or(0) as i32,
            }
        }).collect();
        ui.set_sections(ModelRc::new(VecModel::from(items)));
        let due = section_stats(&self.data, &self.store, &self.section, t).due;
        ui.set_review_due(due as i32);
    }

    fn refresh_home(&self, ui: &MainWindow) {
        let t = today();
        let sec = self.data.section(&self.section);
        ui.set_home_title(sec.title.clone().into());
        ui.set_home_subtitle(sec.source.clone().into());
        let st = section_stats(&self.data, &self.store, &self.section, t);
        let streak = self.store.section(&self.section).map(|x| x.streak).unwrap_or(0);
        ui.set_stats_line(format!("استریک {} روز · تسلط {} از {} · موعد مرور امروز {} · در حال یادگیری {}",
            streak, st.mastered, st.total, st.due, st.learning).into());
        ui.set_mastery(if st.total > 0 { st.mastered as f32 / st.total as f32 } else { 0.0 });
        ui.set_review_due(st.due as i32);
        let groups: Vec<GroupItem> = sec.groups.iter().map(|g| {
            let (done, total) = group_progress(&self.data, &self.store, &self.section, &g.id);
            let due = sec.words.iter().filter(|w| w.group == g.id && word_status(&self.store, &self.section, &w.id, t) == "موعد مرور").count();
            GroupItem { id: g.id.clone().into(), de: g.de.clone().into(), fa: g.fa.clone().into(), emoji: g.emoji.clone().into(), total: total as i32, done: done as i32, due: due as i32 }
        }).collect();
        ui.set_groups(ModelRc::new(VecModel::from(groups)));
        ui.set_words(ModelRc::new(VecModel::from(Vec::<WordItem>::new())));
    }

    fn word_items(&self, words: &[&Word]) -> Vec<WordItem> {
        let t = today();
        words.iter().map(|w| WordItem {
            id: w.id.clone().into(),
            word: w.word.clone().into(),
            meaning: w.meaning.clone().into(),
            extra: if w.extra_label.is_empty() { String::new() } else { format!("{}: {}", w.extra_label, w.extra) }.into(),
            beispiel: w.beispiel.clone().into(),
            tarjomeh: w.tarjomeh.clone().into(),
            status: word_status(&self.store, &self.section, &w.id, t).into(),
            article_class: article_class(w),
        }).collect()
    }

    fn refresh_group(&self, ui: &MainWindow) {
        let sec = self.data.section(&self.section);
        if let Some(g) = sec.groups.iter().find(|g| g.id == self.group) {
            ui.set_group_title(g.de.clone().into());
            ui.set_group_subtitle(g.fa.clone().into());
        }
        let words: Vec<&Word> = sec.words.iter().filter(|w| w.group == self.group).collect();
        ui.set_words(ModelRc::new(VecModel::from(self.word_items(&words))));
    }

    fn start_flashcards(&mut self, ui: &MainWindow, ids: Vec<String>, is_review: bool) {
        self.fc = Some(FcSession { ids, index: 0, flipped: false, is_review });
        self.show_card(ui);
    }

    fn show_card(&self, ui: &MainWindow) {
        let Some(fc) = &self.fc else { return };
        if fc.ids.is_empty() {
            ui.set_fc_meta("واژه‌ای برای مرور نیست.".into());
            ui.set_fc_word("".into());
            ui.set_fc_meaning("".into());
            ui.set_fc_extra("".into());
            ui.set_fc_beispiel("".into());
            ui.set_fc_tarjom("".into());
            return;
        }
        let idx = fc.index.min(fc.ids.len() - 1);
        if let Some(w) = self.data.word_by_id(&fc.ids[idx]) {
            ui.set_fc_meta(format!("کارت {} از {} · {}", idx + 1, fc.ids.len(), w.meta).into());
            ui.set_fc_word(w.word.clone().into());
            ui.set_fc_meaning(w.meaning.clone().into());
            ui.set_fc_extra(if w.extra_label.is_empty() { String::new() } else { format!("{}: {}", w.extra_label, w.extra) }.into());
            ui.set_fc_beispiel(w.beispiel.clone().into());
            ui.set_fc_tarjom(w.tarjomeh.clone().into());
            ui.set_fc_article_class(article_class(w));
        }
        ui.set_fc_flipped(fc.flipped);
    }

    fn start_quiz(&mut self, ui: &MainWindow) {
        let sec = self.data.section(&self.section);
        let words: Vec<Word> = sec.words.iter().filter(|w| w.group == self.group).cloned().collect();
        self.seed = self.seed.wrapping_add(1);
        let questions = build_quiz(&words, &sec.words, self.seed ^ (today() as u64), 12);
        self.quiz = Some(QuizSession { questions, index: 0, score: 0, answered: false, selected: None, wrong: Vec::new() });
        self.show_question(ui);
    }

    fn show_question(&self, ui: &MainWindow) {
        let Some(qz) = &self.quiz else { return };
        if qz.index >= qz.questions.len() {
            ui.set_quiz_done(true);
            ui.set_quiz_result(format!("امتیاز: {} از {} · {} واژه‌ی اشتباه به مرور امروز اضافه شد.",
                qz.score, qz.questions.len(), qz.wrong.len()).into());
            return;
        }
        ui.set_quiz_done(false);
        let q = &qz.questions[qz.index];
        ui.set_q_prompt(q.prompt.clone().into());
        ui.set_q_progress(format!("سؤال {} از {}", qz.index + 1, qz.questions.len()).into());
        ui.set_q_ltr(q.ltr_options);
        ui.set_q_answered(qz.answered);
        let opts: Vec<OptionItem> = q.options.iter().enumerate().map(|(i, o)| {
            let state = if qz.answered {
                if i == q.correct_index { 1 } else if qz.selected == Some(i) { 2 } else { 0 }
            } else { 0 };
            OptionItem { text: o.clone().into(), state }
        }).collect();
        ui.set_options(ModelRc::new(VecModel::from(opts)));
        if qz.answered {
            let w = self.data.word_by_id(&q.word_id);
            let (word, meaning) = w.map(|w| (w.word.clone(), w.meaning.clone())).unwrap_or_default();
            let ok = qz.selected == Some(q.correct_index);
            ui.set_q_feedback(if ok {
                format!("درست است. {} یعنی {}.", word, meaning)
            } else {
                format!("نادرست. پاسخ درست: {} یعنی {}.", word, meaning)
            }.into());
        } else {
            ui.set_q_feedback("".into());
        }
    }
}

pub fn run(store_path: PathBuf) -> Result<(), slint::PlatformError> {
    let data = load_data();
    let store = std::fs::read_to_string(&store_path).ok()
        .and_then(|t| Store::from_json(&t)).unwrap_or_default();
    let section = store.last_section.clone().unwrap_or_else(|| "a1".into());
    let state = Rc::new(RefCell::new(State {
        data, store, store_path, section, group: String::new(), fc: None, quiz: None, seed: 0x1234_5678,
    }));
    let ui = MainWindow::new()?;
    {
        let st = state.borrow();
        st.refresh_sections(&ui);
        st.refresh_home(&ui);
    }

    let s = state.clone(); let u = ui.as_weak();
    ui.on_open_section(move |i| {
        let ui = u.unwrap();
        let mut st = s.borrow_mut();
        let key = st.data.sections[i as usize].key.clone();
        st.section = key.clone();
        st.store.last_section = Some(key);
        st.save();
        st.refresh_home(&ui);
        st.refresh_sections(&ui);
        ui.set_screen(1);
    });

    let s = state.clone(); let u = ui.as_weak();
    ui.on_open_group(move |gid| {
        let ui = u.unwrap();
        let mut st = s.borrow_mut();
        st.group = gid.to_string();
        let ids: Vec<String> = st.data.section(&st.section).words.iter().filter(|w| w.group == st.group).map(|w| w.id.clone()).collect();
        st.refresh_group(&ui);
        st.start_flashcards(&ui, ids, false);
        ui.set_tab(0);
        ui.set_screen(2);
    });

    let s = state.clone(); let u = ui.as_weak();
    ui.on_nav(move |n| {
        let ui = u.unwrap();
        let mut st = s.borrow_mut();
        match n {
            0 => { st.refresh_sections(&ui); ui.set_screen(0); }
            1 => { st.refresh_home(&ui); ui.set_screen(1); }
            _ => {
                let ids: Vec<String> = st.store.due_words(&st.data, &st.section.clone(), today()).iter().map(|w| w.id.clone()).collect();
                st.start_flashcards(&ui, ids, true);
                ui.set_screen(3);
            }
        }
    });

    let s = state.clone(); let u = ui.as_weak();
    ui.on_set_tab(move |t| {
        let ui = u.unwrap();
        ui.set_tab(t);
        if t == 1 {
            let mut st = s.borrow_mut();
            st.start_quiz(&ui);
        }
    });

    let s = state.clone(); let u = ui.as_weak();
    ui.on_flip(move || {
        let ui = u.unwrap();
        let mut st = s.borrow_mut();
        if let Some(fc) = &mut st.fc { fc.flipped = !fc.flipped; }
        st.show_card(&ui);
    });

    let s = state.clone(); let u = ui.as_weak();
    ui.on_grade(move |correct| {
        let ui = u.unwrap();
        let mut st = s.borrow_mut();
        let (id, is_review, last) = match &st.fc {
            Some(fc) if !fc.ids.is_empty() => (fc.ids[fc.index.min(fc.ids.len() - 1)].clone(), fc.is_review, fc.index + 1 >= fc.ids.len()),
            _ => return,
        };
        let sec = st.section.clone();
        st.store.grade(&sec, &id, correct, today());
        st.save();
        if last {
            if is_review {
                let ids: Vec<String> = st.store.due_words(&st.data, &sec, today()).iter().map(|w| w.id.clone()).collect();
                st.start_flashcards(&ui, ids, true);
            } else {
                st.refresh_home(&ui);
                ui.set_screen(1);
            }
        } else if let Some(fc) = &mut st.fc {
            fc.index += 1;
            fc.flipped = false;
            st.show_card(&ui);
        }
        st.refresh_sections(&ui);
    });

    let s = state.clone();
    ui.on_speak(move |kind| {
        let st = s.borrow();
        if let Some(fc) = &st.fc {
            if let Some(id) = fc.ids.get(fc.index.min(fc.ids.len().saturating_sub(1))) {
                if let Some(w) = st.data.word_by_id(id) {
                    let text = if kind == 1 { w.beispiel.clone() } else { w.word.clone() };
                    let clean: String = text.chars().filter(|c| *c != '(' && *c != ')').collect();
                    tts::speak(&clean);
                }
            }
        }
    });

    let s = state.clone(); let u = ui.as_weak();
    ui.on_quiz_answer(move |i| {
        let ui = u.unwrap();
        let mut st = s.borrow_mut();
        let (word_id, ok) = match &mut st.quiz {
            Some(qz) if !qz.answered && qz.index < qz.questions.len() => {
                qz.answered = true;
                qz.selected = Some(i as usize);
                let q = &qz.questions[qz.index];
                let ok = i as usize == q.correct_index;
                if ok { qz.score += 1; } else { qz.wrong.push(q.word_id.clone()); }
                (q.word_id.clone(), ok)
            }
            _ => return,
        };
        let sec = st.section.clone();
        st.store.grade(&sec, &word_id, ok, today());
        st.save();
        st.show_question(&ui);
    });

    let s = state.clone(); let u = ui.as_weak();
    ui.on_quiz_next(move || {
        let ui = u.unwrap();
        let mut st = s.borrow_mut();
        if let Some(qz) = &mut st.quiz { qz.index += 1; qz.answered = false; qz.selected = None; }
        st.show_question(&ui);
        st.refresh_sections(&ui);
    });

    let s = state.clone(); let u = ui.as_weak();
    ui.on_quiz_restart(move || {
        let ui = u.unwrap();
        let mut st = s.borrow_mut();
        st.start_quiz(&ui);
    });

    let s = state.clone(); let u = ui.as_weak();
    ui.on_review_start(move || {
        let ui = u.unwrap();
        let mut st = s.borrow_mut();
        let sec = st.section.clone();
        let ids: Vec<String> = st.store.due_words(&st.data, &sec, today()).iter().map(|w| w.id.clone()).collect();
        st.start_flashcards(&ui, ids, true);
        ui.set_screen(3);
    });

    let s = state.clone(); let u = ui.as_weak();
    ui.on_back(move || {
        let ui = u.unwrap();
        let mut st = s.borrow_mut();
        match ui.get_screen() {
            2 | 3 => { st.refresh_home(&ui); ui.set_screen(1); }
            1 => { st.refresh_sections(&ui); ui.set_screen(0); }
            _ => {}
        }
    });

    let s = state.clone(); let u = ui.as_weak();
    ui.on_search(move |q| {
        let ui = u.unwrap();
        let st = s.borrow();
        let sec = st.data.section(&st.section);
        let results = search(sec, &q, 40);
        if q.trim().is_empty() {
            st.refresh_home(&ui);
        } else {
            ui.set_words(ModelRc::new(VecModel::from(st.word_items(&results))));
            ui.set_groups(ModelRc::new(VecModel::from(Vec::<GroupItem>::new())));
        }
    });

    let u = ui.as_weak();
    ui.on_toggle_dark(move || {
        let ui = u.unwrap();
        let theme = ui.global::<Theme>();
        theme.set_dark(!theme.get_dark());
    });

    ui.run()
}

#[cfg(target_os = "android")]
#[no_mangle]
fn android_main(app: slint::android::AndroidApp) {
    slint::android::init(app.clone()).expect("slint android init");
    tts::init(&app);
    let dir = app.internal_data_path().unwrap_or_else(|| PathBuf::from("/data/local/tmp"));
    let _ = run(dir.join("progress.json"));
}

#[cfg(not(target_os = "android"))]
pub fn desktop_main() {
    let _ = run(PathBuf::from("deweg-progress.json"));
}
