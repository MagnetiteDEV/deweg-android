use deweg_core::*;

#[test]
fn data_loads_with_expanded_b1() {
    let data = load_data();
    assert_eq!(data.section("a1").words.len(), 778);
    assert_eq!(data.section("b1").words.len(), 760);
    assert_eq!(data.section("b2").words.len(), 987);
    assert_eq!(data.total_words(), 2525);
    let mut ids = std::collections::HashSet::new();
    for s in &data.sections { for w in &s.words { assert!(ids.insert(w.id.clone()), "dup id {}", w.id); } }
    assert!(data.section("b1").words.iter().all(|w| !w.word.is_empty() && !w.meaning.is_empty() && !w.beispiel.is_empty()));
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
}

#[test]
fn store_roundtrip_and_web_import() {
    let mut store = Store::default();
    let today = days_from_civil(2026, 12, 5);
    store.grade("b1", "b1-T03-001", true, today);
    let text = store.to_json();
    let back = Store::from_json(&text).unwrap();
    assert_eq!(back.section("b1").unwrap().cards["b1-T03-001"].stage, 1);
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
