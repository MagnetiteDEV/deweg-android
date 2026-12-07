use deweg_core::*;

#[test]
fn data_loads_without_errors() {
    let data = load_data();
    assert!(data.errors.is_empty(), "load errors: {:?}", data.errors);
    assert_eq!(data.section("a1").words.len(), 1128);
    assert_eq!(data.section("a2").words.len(), 710);
    assert_eq!(data.section("b1").words.len(), 1360);
    assert_eq!(data.section("b2").words.len(), 1587);
    assert_eq!(data.total_words(), 4785);
    let mut ids = std::collections::HashSet::new();
    for s in &data.sections { for w in &s.words { assert!(ids.insert(w.id.clone()), "dup id {}", w.id); } }
    for s in &data.sections {
        assert!(s.words.iter().all(|w| !w.word.is_empty() && !w.meaning.is_empty() && !w.beispiel.is_empty()), "empty field in {}", s.key);
    }
}

// Regression: groups used to load with an empty id, so every group was empty.
#[test]
fn every_group_has_id_and_words() {
    let data = load_data();
    for s in &data.sections {
        let mut seen = std::collections::HashSet::new();
        for g in &s.groups {
            assert!(!g.id.is_empty(), "{}: group '{}' has no id", s.key, g.de);
            assert!(seen.insert(g.id.clone()), "{}: duplicate group id {}", s.key, g.id);
            assert!(s.words.iter().any(|w| w.group == g.id), "{}: group {} has no words", s.key, g.id);
        }
        for w in &s.words {
            assert!(s.groups.iter().any(|g| g.id == w.group), "{}: word {} has unknown group {}", s.key, w.id, w.group);
        }
    }
}

#[test]
fn display_helpers() {
    let data = load_data();
    let a1 = data.section("a1");
    let verb = a1.words.iter().find(|w| w.word.starts_with("erlauben")).unwrap();
    assert!(!display_extra(verb).contains("Plural"));
    let noun = a1.words.iter().find(|w| w.word == "die Birne").unwrap();
    assert!(display_extra(noun).starts_with("Plural:"));
    assert_eq!(speech_text("die Möbel (nur Plural)"), "die Möbel");
}

#[test]
fn srs_grading_and_due() {
    let mut store = Store::default();
    let today = days_from_civil(2026, 12, 5);
    store.grade("b1", "b1-T01-001", true, today);
    let c = &store.section("b1").unwrap().cards["b1-T01-001"];
    assert_eq!(c.stage, 1);
    assert_eq!(c.due, Some(today + 1));
    store.grade("b1", "b1-T01-001", false, today + 1);
    let c = &store.section("b1").unwrap().cards["b1-T01-001"];
    assert_eq!(c.stage, 0);
    assert_eq!(c.due, Some(today + 1));
    assert_eq!(store.section("b1").unwrap().streak, 2);
}

#[test]
fn quiz_rules() {
    let data = load_data();
    let pool = &data.section("b1").words;
    let mut rng = Rng::new(42);
    let nachrichten = pool.iter().find(|w| w.word == "die Nachrichten").unwrap();
    assert!(build_question(nachrichten, QuizKind::Article, pool, &mut rng).is_none());
    let bez = pool.iter().find(|w| w.word == "die Beziehung").unwrap();
    let q = build_question(bez, QuizKind::Article, pool, &mut rng).unwrap();
    assert_eq!(q.options[q.correct_index], "die");
    let quiz = build_quiz(&pool[..40], pool, 7, 12);
    assert_eq!(quiz.len(), 12);
    for q in &quiz { assert!(q.correct_index < q.options.len()); }
    // every group of every section can produce a quiz
    for s in &data.sections {
        for g in &s.groups {
            let words: Vec<Word> = s.words.iter().filter(|w| w.group == g.id).cloned().collect();
            assert!(!build_quiz(&words, &s.words, 1, 12).is_empty(), "{} {}", s.key, g.id);
        }
    }
}

#[test]
fn store_roundtrip_and_web_import() {
    let mut store = Store::default();
    let today = days_from_civil(2026, 12, 5);
    store.grade("b1", "b1-T03-001", true, today);
    store.grade("a2", "a2-T01-001", true, today);
    let text = store.to_json();
    let back = Store::from_json(&text).unwrap();
    assert_eq!(back.section("b1").unwrap().cards["b1-T03-001"].stage, 1);
    assert_eq!(back.section("a2").unwrap().cards["a2-T01-001"].stage, 1);
    let web = r#"{"v":2,"lastSection":"b1","b1":{"cards":{"b1-T01-001":{"s":2,"due":"2026-12-06","c":1,"l":"2026-12-05","m":0}},"streak":3,"best":5,"lastDate":"2026-12-05","days":{"2026-12-05":4}}}"#;
    let imported = Store::from_json(web).unwrap();
    assert_eq!(imported.section("b1").unwrap().streak, 3);
    assert_eq!(imported.section("b1").unwrap().cards["b1-T01-001"].due, Some(days_from_civil(2026, 12, 6)));
}

#[test]
fn dates_roundtrip() {
    for (y, m, d) in [(2026, 12, 5), (2024, 2, 29), (1970, 1, 1), (2030, 1, 31)] {
        assert_eq!(civil_from_days(days_from_civil(y, m, d)), (y, m, d));
    }
    assert_eq!(format_date(days_from_civil(2026, 12, 5)), "2026-12-05");
}

// v3.3.0: the Starten wir! repository (A1–B1 by Lektion + B2 reused).
#[test]
fn starten_wir_repo_counts() {
    let data = load_starten_wir();
    assert!(data.errors.is_empty(), "load errors: {:?}", data.errors);
    assert_eq!(data.section("a1").words.len(), 672);
    assert_eq!(data.section("a2").words.len(), 684);
    assert_eq!(data.section("b1").words.len(), 684);
    assert_eq!(data.section("b2").words.len(), 1587);
    assert_eq!(data.total_words(), 3627);
    // No duplicate ids within the new repository (overlaps with the old
    // repository are expected and fine — different ids).
    let mut ids = std::collections::HashSet::new();
    for s in &data.sections { for w in &s.words { assert!(ids.insert(w.id.clone()), "dup id {}", w.id); } }
    for s in &data.sections {
        assert!(s.words.iter().all(|w| !w.word.is_empty() && !w.meaning.is_empty() && !w.beispiel.is_empty()), "empty field in {}", s.key);
    }
    // B2 is the current repository's B2 reused verbatim, relabelled.
    let old = load_data();
    assert_eq!(data.section("b2").words.len(), old.section("b2").words.len());
    assert_eq!(data.section("b2").title, "B2 (Goethe)");
    assert!(data.section("b2").words.iter().all(|w| old.section("b2").words.iter().any(|o| o.id == w.id)));
    // A1/A2/B1 are 12 Lektionen each, every group has words, and the
    // lesson titles come from the files.
    for key in ["a1", "a2", "b1"] {
        let s = data.section(key);
        assert_eq!(s.groups.len(), 12, "{} groups", key);
        for g in &s.groups {
            assert!(s.words.iter().any(|w| w.group == g.id), "{}: group {} has no words", key, g.id);
        }
    }
    assert_eq!(data.section("a1").groups[0].de, "01 Super!");
    assert_eq!(data.section("a2").groups[0].de, "01 Deutsch global");
    assert_eq!(data.section("b1").groups[0].de, "01 Fremde Sprachen");
    // The new "Formen" extra label (verb forms) renders generically.
    let verb = data.section("a2").words.iter().find(|w| w.extra_label == "Formen").unwrap();
    assert!(display_extra(verb).starts_with("Formen:"));
}
