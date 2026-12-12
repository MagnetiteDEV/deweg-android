// DEweg core: vocabulary data, spaced repetition, quizzes and progress
// store. Dart port of the Rust core (deweg-core) and its FFI surface
// (deweg-ffi); semantics match the Rust original exactly, including the
// persisted progress JSON schema (v3, shared with the web app).
import 'dart:convert';
import 'dart:math';

import 'package:flutter/services.dart' show rootBundle;

/// Section order shown in the app and stored in the progress file.
const List<String> sectionKeys = <String>['a1', 'a2', 'b1', 'b2'];

const List<int> _srsIntervals = <int>[1, 3, 7, 14];

// ---------- Vocabulary data ----------

class Word {
  String id;
  String sec;
  String group;
  String? theme;
  String word;
  String meaning;
  String extraLabel;
  String extra;
  String syn;
  String beispiel;
  String tarjomeh;
  String meta;

  Word({
    required this.id,
    required this.sec,
    required this.group,
    this.theme,
    required this.word,
    required this.meaning,
    required this.extraLabel,
    required this.extra,
    required this.syn,
    required this.beispiel,
    required this.tarjomeh,
    required this.meta,
  });

  /// Text sent to text-to-speech (parenthesised hints removed).
  String get speech => speechText(word);

  /// Extra line shown under the word (see [displayExtraOf]).
  String get displayExtra => displayExtraOf(this);
}

class Group {
  String id;
  String de;
  String fa;
  String emoji;

  /// (theme id, title) pairs, used by the B2 Lektionen.
  List<(String, String)> themes;

  Group({
    required this.id,
    required this.de,
    required this.fa,
    required this.emoji,
    required this.themes,
  });
}

class Section {
  String key;
  String title;
  String source;
  List<Group> groups;
  List<Word> words;

  Section({
    required this.key,
    required this.title,
    required this.source,
    required this.groups,
    required this.words,
  });
}

class RepoData {
  List<Section> sections;

  /// Problems found while loading bundled data (never fatal; shown in app).
  List<String> errors;

  RepoData({required this.sections, required this.errors});

  /// Section by key; falls back to the first section for unknown keys.
  Section section(String key) {
    for (final s in sections) {
      if (s.key == key) return s;
    }
    return sections[0];
  }

  Word? wordById(String id) {
    for (final s in sections) {
      for (final w in s.words) {
        if (w.id == id) return w;
      }
    }
    return null;
  }

  int get totalWords {
    var n = 0;
    for (final s in sections) {
      n += s.words.length;
    }
    return n;
  }
}

// ---------- JSON helpers (Rust json.rs semantics) ----------

/// `as_str`: the string itself, or '' for any non-string / missing value.
String _jstr(dynamic v) => v is String ? v : '';

/// `as_arr`: the list itself, or empty for any non-list / missing value.
List<dynamic> _jlist(dynamic v) => v is List<dynamic> ? v : const <dynamic>[];

/// `get`: map lookup, null for non-maps and missing keys.
dynamic _get(dynamic v, String key) => v is Map<dynamic, dynamic> ? v[key] : null;

/// `as_f64`: numeric value, or 0 for non-numbers.
double _asF64(dynamic v) => v is num ? v.toDouble() : 0.0;

/// Rust `f64 as u32` (saturating, truncating).
int _asU32(dynamic v) {
  if (v is! num) return 0;
  if (v <= 0) return 0;
  if (v > 4294967295) return 4294967295;
  return v.toInt();
}

/// Rust `f64 as u8` (saturating, truncating).
int _asU8(dynamic v) {
  if (v is! num) return 0;
  if (v <= 0) return 0;
  if (v > 255) return 255;
  return v.toInt();
}

/// Rust `json::escape`: quoted string; only `"`, `\`, \n, \r, \t and
/// other control chars (< 0x20, as \u00xx) are escaped.
String _escapeJson(String s) {
  final out = StringBuffer('"');
  for (final c in s.codeUnits) {
    if (c == 0x22) {
      out.write('\\"');
    } else if (c == 0x5C) {
      out.write('\\\\');
    } else if (c == 0x0A) {
      out.write('\\n');
    } else if (c == 0x0D) {
      out.write('\\r');
    } else if (c == 0x09) {
      out.write('\\t');
    } else if (c < 0x20) {
      out.write('\\u${c.toRadixString(16).padLeft(4, '0')}');
    } else {
      out.writeCharCode(c);
    }
  }
  out.write('"');
  return out.toString();
}

// ---------- Data parsing ----------

/// The web data has no explicit group ids: A1/B1 words use "01".."15",
/// B2 words use "1".."6". Use an explicit id if present, otherwise derive
/// it from the leading digits of the German title or from the position.
String _groupId(String explicit, String de, int index, bool twoDigit) {
  if (explicit.isNotEmpty) return explicit;
  if (twoDigit) {
    final digits = StringBuffer();
    for (final c in de.codeUnits) {
      if (c >= 0x30 && c <= 0x39) {
        digits.writeCharCode(c);
      } else {
        break;
      }
    }
    if (digits.length == 2) return digits.toString();
    return (index + 1).toString().padLeft(2, '0');
  }
  return (index + 1).toString();
}

Word _parseWord(dynamic w) {
  final dynamic theme = _get(w, 'theme');
  return Word(
    id: _jstr(_get(w, 'id')),
    sec: _jstr(_get(w, 'sec')),
    group: _jstr(_get(w, 'group')),
    theme: theme == null ? null : _jstr(theme),
    word: _jstr(_get(w, 'word')),
    meaning: _jstr(_get(w, 'meaning')),
    extraLabel: _jstr(_get(w, 'extraLabel')),
    extra: _jstr(_get(w, 'extra')),
    syn: _jstr(_get(w, 'syn')),
    beispiel: _jstr(_get(w, 'beispiel')),
    tarjomeh: _jstr(_get(w, 'tarjomeh')),
    meta: _jstr(_get(w, 'meta')),
  );
}

Group _parseGroup(dynamic g, int index, bool twoDigit) {
  final themes = <(String, String)>[];
  for (final t in _jlist(_get(g, 'themes'))) {
    final String k = _jstr(_get(t, 'key'));
    final String id = k.isEmpty ? _jstr(_get(t, 'id')) : k;
    themes.add((id, _jstr(_get(t, 'title'))));
  }
  final String de = _jstr(_get(g, 'de'));
  return Group(
    id: _groupId(_jstr(_get(g, 'id')), de, index, twoDigit),
    de: de,
    fa: _jstr(_get(g, 'fa')),
    emoji: _jstr(_get(g, 'emoji')),
    themes: themes,
  );
}

Section _parseSection(String key, dynamic s, bool twoDigit) {
  final groups = <Group>[];
  final List<dynamic> rawGroups = _jlist(_get(s, 'groups'));
  for (var i = 0; i < rawGroups.length; i++) {
    groups.add(_parseGroup(rawGroups[i], i, twoDigit));
  }
  final words = <Word>[];
  for (final w in _jlist(_get(s, 'words'))) {
    words.add(_parseWord(w));
  }
  return Section(
    key: key,
    title: _jstr(_get(s, 'title')),
    source: _jstr(_get(s, 'source')),
    groups: groups,
    words: words,
  );
}

/// Loads one bundled JSON asset. Never throws: a missing or broken file
/// records an entry in [errors] and yields null (empty section), exactly
/// like a parse failure of the embedded Rust data.
Future<dynamic> _loadAssetJson(String name, List<String> errors) async {
  try {
    final String text = await rootBundle.loadString('assets/data/$name');
    return jsonDecode(text);
  } catch (e) {
    errors.add('$name: $e');
    return null;
  }
}

Future<void> _appendB1Extension(Section sec, List<String> errors) async {
  final dynamic ext = await _loadAssetJson('b1-extension.json', errors);
  if (ext == null) return;
  final next = <String, int>{};
  for (final w in sec.words) {
    next[w.group] = (next[w.group] ?? 0) + 1;
  }
  for (final row in _jlist(ext)) {
    final List<dynamic> r = _jlist(row);
    if (r.length < 8) continue;
    final String group = _jstr(r[0]);
    final int pos = (next[group] ?? 0) + 1;
    next[group] = pos;
    sec.words.add(Word(
      id: 'b1-T$group-${pos.toString().padLeft(3, '0')}',
      sec: 'b1',
      group: group,
      theme: null,
      word: _jstr(r[1]),
      meaning: _jstr(r[2]),
      extraLabel: _jstr(r[3]),
      extra: _jstr(r[4]),
      syn: _jstr(r[5]),
      beispiel: _jstr(r[6]),
      tarjomeh: _jstr(r[7]),
      meta: 'B1 · Thema $group',
    ));
  }
}

/// Appends the practical everyday-life pack for one section. The pack
/// file has {"groups": [...], "words": [...]} in the same shape as the
/// base data. Entries with a duplicate id or a duplicate normalized
/// German word (against the section or the packs appended so far) are
/// skipped and reported in [errors] instead of silently doubling a card.
Future<void> _appendPractical(
    Section sec, String packName, List<String> errors) async {
  final dynamic pack = await _loadAssetJson(packName, errors);
  if (pack == null) return;
  final bool twoDigit = sec.key != 'b2';
  for (final g in _jlist(_get(pack, 'groups'))) {
    // Index is the live group count, as in Rust (sec.groups.len()).
    sec.groups.add(_parseGroup(g, sec.groups.length, twoDigit));
  }
  final dynamic ws = _get(pack, 'words');
  if (ws is List<dynamic>) {
    final ids = <String>{};
    final norms = <String>{};
    for (final x in sec.words) {
      ids.add(x.id);
      norms.add(x.word.trim().toLowerCase());
    }
    for (final w in ws) {
      final Word word = _parseWord(w);
      if (word.id.isEmpty || word.word.isEmpty) continue;
      if (ids.contains(word.id)) {
        errors.add('$packName: duplicate id ${word.id}');
        continue;
      }
      final String norm = word.word.trim().toLowerCase();
      if (norms.contains(norm)) {
        errors.add('$packName: duplicate word ${word.word}');
        continue;
      }
      ids.add(word.id);
      norms.add(norm);
      sec.words.add(word);
    }
  }
}

/// The current repository: words.json (a1/b1/b2) + a2.json, B1 extension
/// rows, and the practical pack of every section.
Future<RepoData> _loadCurrent() async {
  final errors = <String>[];
  final dynamic root = await _loadAssetJson('words.json', errors);
  final dynamic a2 = await _loadAssetJson('a2.json', errors);
  final sections = <Section>[];
  for (final key in sectionKeys) {
    final dynamic src = key == 'a2' ? a2 : _get(root, key);
    final Section sec = _parseSection(key, src, key != 'b2');
    if (sec.title.isEmpty) {
      sec.title = 'واژه‌آموز آلمانی ${key.toUpperCase()}';
    }
    if (key == 'b1') await _appendB1Extension(sec, errors);
    await _appendPractical(sec, 'practical-$key.json', errors);
    sections.add(sec);
  }
  return RepoData(sections: sections, errors: errors);
}

/// The Starten wir! repository: A1/A2/B1 from the Hueber Lektion files
/// (12 Lektionen each), plus a B2 section that REUSES the current
/// repository's B2 section verbatim, because Starten wir! has no B2
/// volume. The B2 title/source say so explicitly; the UI must label it
/// "B2 (Goethe)" and never imply it is Starten wir!.
///
/// Dedup runs within this repository only: overlaps with the current
/// repository are expected (same words under different ids) and kept.
Future<RepoData> _loadStartenWir() async {
  final errors = <String>[];
  final sections = <Section>[];
  for (final key in <String>['a1', 'a2', 'b1']) {
    final String name = 'starten-wir-$key.json';
    final dynamic parsed = await _loadAssetJson(name, errors);
    final Section sec = _parseSection(key, parsed, true);
    if (sec.title.isEmpty) {
      sec.title = 'Starten wir! ${key.toUpperCase()}';
    }
    // Dedup within this repository only (duplicate id or duplicate
    // normalized German word); record skips in errors. Both seen-sets
    // are updated for every word, kept or skipped, as in Rust.
    final seenIds = <String>{};
    final seenWords = <String>{};
    final kept = <Word>[];
    for (final w in sec.words) {
      final bool idOk = seenIds.add(w.id);
      final bool wordOk = seenWords.add(w.word.trim().toLowerCase());
      if (!idOk) errors.add('$name: duplicate id ${w.id}');
      if (!wordOk) errors.add('$name: duplicate word ${w.word}');
      if (idOk && wordOk) kept.add(w);
    }
    sec.words = kept;
    sections.add(sec);
  }
  // B2: reuse the current repository's B2 section verbatim. Its load
  // errors belong to the current repository and are not reported here.
  final RepoData current = await _loadCurrent();
  final Section b2 = current.section('b2');
  b2.title = 'B2 (Goethe)';
  b2.source = 'B2 (Goethe) — از مخزن فعلی؛ Starten wir! جلد B2 ندارد';
  sections.add(b2);
  return RepoData(sections: sections, errors: errors);
}

/// Loads a vocabulary repository: 'starten-wir' for Starten wir!, any
/// other value (including 'current') for the current repository.
/// Never throws; broken data yields empty sections plus [RepoData.errors].
Future<RepoData> loadRepo(String repo) {
  if (repo == 'starten-wir') return _loadStartenWir();
  return _loadCurrent();
}

// ---------- Dates (days since 1970-01-01) ----------

int _daysFromCivil(int y, int m, int d) {
  final int yy = m <= 2 ? y - 1 : y;
  final int era = (yy >= 0 ? yy : yy - 399) ~/ 400;
  final int yoe = yy - era * 400;
  final int mp = (m + 9) % 12;
  final int doy = (153 * mp + 2) ~/ 5 + d - 1;
  final int doe = yoe * 365 + yoe ~/ 4 - yoe ~/ 100 + doy;
  return era * 146097 + doe - 719468;
}

(int, int, int) _civilFromDays(int zIn) {
  final int z = zIn + 719468;
  final int era = (z >= 0 ? z : z - 146096) ~/ 146097;
  final int doe = z - era * 146097;
  final int yoe = (doe - doe ~/ 1460 + doe ~/ 36524 - doe ~/ 146096) ~/ 365;
  final int y = yoe + era * 400;
  final int doy = doe - (365 * yoe + yoe ~/ 4 - yoe ~/ 100);
  final int mp = (5 * doy + 2) ~/ 153;
  final int d = doy - (153 * mp + 2) ~/ 5 + 1;
  final int m = mp < 10 ? mp + 3 : mp - 9;
  return (m <= 2 ? y + 1 : y, m, d);
}

/// Epoch day (days since 1970-01-01) of [local]'s civil date.
int epochDayOf(DateTime local) =>
    _daysFromCivil(local.year, local.month, local.day);

/// 'YYYY-MM-DD' for an epoch day.
String formatDay(int days) {
  final (int y, int m, int d) = _civilFromDays(days);
  return '${y.toString().padLeft(4, '0')}-'
      '${m.toString().padLeft(2, '0')}-'
      '${d.toString().padLeft(2, '0')}';
}

/// Epoch day for 'YYYY-MM-DD', or null if unparsable.
int? parseDay(String s) {
  final List<String> parts = s.split('-');
  if (parts.length != 3) return null;
  final int? y = int.tryParse(parts[0]);
  final int? m = int.tryParse(parts[1]);
  final int? d = int.tryParse(parts[2]);
  if (y == null || m == null || d == null) return null;
  if (m < 0 || d < 0) return null; // Rust parses month/day as u32.
  return _daysFromCivil(y, m, d);
}

// ---------- Progress store ----------

class CardState {
  int stage; // 0..=4 (SRS step), 4 = graduated step pending
  int? due; // epoch day
  int correct;
  int? lastDay; // epoch day
  bool mastered;

  CardState({
    this.stage = 0,
    this.due,
    this.correct = 0,
    this.lastDay,
    this.mastered = false,
  });
}

class SectionStore {
  Map<String, CardState> cards;
  int streak;
  int best;
  int? lastDay; // epoch day
  Map<int, int> days; // epoch day -> answers that day

  /// Lessons passed at least once (path progression), kept separate
  /// from SRS mastery so the path advances in one session. Entries are
  /// namespaced by repository: 'current:01', 'starten-wir:01', ...
  Set<String> completedGroups;

  SectionStore({
    Map<String, CardState>? cards,
    this.streak = 0,
    this.best = 0,
    this.lastDay,
    Map<int, int>? days,
    Set<String>? completedGroups,
  })  : cards = cards ?? <String, CardState>{},
        days = days ?? <int, int>{},
        completedGroups = completedGroups ?? <String>{};
}

class Store {
  String? lastSection;
  Map<String, SectionStore> sections;

  Store({this.lastSection, Map<String, SectionStore>? sections})
      : sections = sections ?? <String, SectionStore>{};

  SectionStore _sectionMut(String key) =>
      sections.putIfAbsent(key, () => SectionStore());

  void _touchDay(String sec, int today) {
    final SectionStore st = _sectionMut(sec);
    st.days[today] = (st.days[today] ?? 0) + 1;
    final int? d = st.lastDay;
    if (d == today) {
      // Same day: streak unchanged.
    } else if (d == today - 1) {
      st.streak += 1;
    } else {
      st.streak = 1;
    }
    if (st.streak > st.best) st.best = st.streak;
    st.lastDay = today;
    st.days.removeWhere((int day, int n) => day <= today - 120);
  }

  /// SRS grading. Stage semantics: `stage` counts completed intervals.
  /// A correct answer at stage s (0..=3) schedules the next review
  /// 1/3/7/14 days out and advances to s+1. `mastered` is set ONLY by a
  /// correct answer at stage 4 — after the final 14-day interval has
  /// actually elapsed and been answered — never merely when that
  /// interval is scheduled. A wrong answer drops one stage (saturating
  /// at 0), clears mastered, and makes the card due today. Same-day
  /// repeat correct answers only count the practice: no stage advance,
  /// no reschedule, no early mastery.
  void grade(String sec, String wordId, bool correct, int today) {
    _touchDay(sec, today);
    final SectionStore st = _sectionMut(sec);
    final CardState card = st.cards.putIfAbsent(wordId, () => CardState());
    if (!correct) {
      card.stage = card.stage > 0 ? card.stage - 1 : 0;
      card.due = today;
      card.mastered = false;
      card.lastDay = today;
      return;
    }
    if (card.lastDay == today && card.correct > 0) {
      card.correct += 1;
      return;
    }
    card.correct += 1;
    card.lastDay = today;
    if (card.stage >= 4) {
      card.mastered = true;
      card.due = null;
      return;
    }
    card.due = today + _srsIntervals[card.stage];
    card.stage += 1;
    card.mastered = false;
  }

  /// Marks a lesson passed. Group ids repeat across repositories ("01"
  /// exists in both) while the progress file is shared, so the stored
  /// key is namespaced: '$repo:$group'. Empty group is a no-op.
  void completeGroup(String sec, String repo, String group) {
    if (group.isEmpty) return;
    _sectionMut(sec).completedGroups.add('$repo:$group');
  }

  bool isGroupCompleted(String sec, String repo, String group) {
    final SectionStore? st = sections[sec];
    if (st == null) return false;
    return st.completedGroups.contains('$repo:$group');
  }

  /// Words of [sec] whose card is due on or before [today] and not
  /// mastered, in section order.
  List<Word> dueWords(RepoData data, String sec, int today) {
    final SectionStore? st = sections[sec];
    if (st == null) return <Word>[];
    final out = <Word>[];
    for (final w in data.section(sec).words) {
      final CardState? c = st.cards[w.id];
      if (c != null && !c.mastered && c.due != null && c.due! <= today) {
        out.add(w);
      }
    }
    return out;
  }

  /// Exact persisted schema (v3), byte-compatible with the Rust store:
  /// {"v":3,"lastSection":...,"a1":{"streak":n,"best":n,
  /// "lastDate":"YYYY-MM-DD"|null,"cards":{id:{"s":stage,"due":date|null,
  /// "c":correct,"l":date|null,"m":0|1}},"days":{"YYYY-MM-DD":n},
  /// "completedGroups":[...]},"a2":...,"b1":...,"b2":...}
  /// All four sections always present; card ids, days and completed
  /// groups sorted.
  String toJsonString() {
    final out = StringBuffer('{"v":3,"lastSection":');
    out.write(lastSection == null ? 'null' : _escapeJson(lastSection!));
    for (final key in sectionKeys) {
      out.write(',"$key":');
      final SectionStore st = sections[key] ?? SectionStore();
      out.write('{"streak":${st.streak},"best":${st.best},"lastDate":');
      out.write(st.lastDay == null
          ? 'null'
          : _escapeJson(formatDay(st.lastDay!)));
      out.write(',"cards":{');
      final List<String> ids = st.cards.keys.toList()..sort();
      var first = true;
      for (final id in ids) {
        final CardState c = st.cards[id]!;
        if (!first) out.write(',');
        first = false;
        out.write('${_escapeJson(id)}:{"s":${c.stage},"due":');
        out.write(c.due == null ? 'null' : _escapeJson(formatDay(c.due!)));
        out.write(',"c":${c.correct},"l":');
        out.write(
            c.lastDay == null ? 'null' : _escapeJson(formatDay(c.lastDay!)));
        out.write(',"m":${c.mastered ? 1 : 0}}');
      }
      out.write('},"days":{');
      final List<int> days = st.days.keys.toList()..sort();
      first = true;
      for (final d in days) {
        if (!first) out.write(',');
        first = false;
        out.write('${_escapeJson(formatDay(d))}:${st.days[d]}');
      }
      out.write('},"completedGroups":[');
      final List<String> gids = st.completedGroups.toList()..sort();
      out.write(gids.map(_escapeJson).join(','));
      out.write(']}');
    }
    out.write('}');
    return out.toString();
  }

  /// Parses both the Rust v3 store and the web app's v2 backup format
  /// (root wrapped in a "state" object). Empty/whitespace text is the
  /// legitimate "no progress yet" state and yields an empty store.
  /// Returns null on parse error: callers that WRITE must then keep the
  /// original text unchanged, never overwrite a possibly-good file with
  /// an empty store.
  static Store? tryParse(String text) {
    if (text.trim().isEmpty) return Store();
    dynamic root;
    try {
      root = jsonDecode(text);
    } catch (_) {
      return null;
    }
    if (root is Map<dynamic, dynamic> && root.containsKey('state')) {
      root = root['state'];
    }
    final store = Store();
    final dynamic lastSection = _get(root, 'lastSection');
    store.lastSection = lastSection == null ? null : _jstr(lastSection);
    for (final key in sectionKeys) {
      final dynamic s = _get(root, key);
      if (s == null && !(root is Map<dynamic, dynamic> && root.containsKey(key))) continue;
      final st = SectionStore();
      st.streak = _asU32(_get(s, 'streak'));
      st.best = _asU32(_get(s, 'best'));
      final dynamic lastDate = _get(s, 'lastDate');
      st.lastDay = lastDate == null ? null : parseDay(_jstr(lastDate));
      final dynamic cards = _get(s, 'cards');
      if (cards is Map<dynamic, dynamic>) {
        for (final entry in cards.entries) {
          final dynamic c = entry.value;
          final dynamic due = _get(c, 'due');
          final dynamic l = _get(c, 'l');
          st.cards[entry.key.toString()] = CardState(
            stage: _asU8(_get(c, 's')),
            due: due == null ? null : parseDay(_jstr(due)),
            correct: _asU32(_get(c, 'c')),
            lastDay: l == null ? null : parseDay(_jstr(l)),
            mastered: _asF64(_get(c, 'm')) != 0.0,
          );
        }
      }
      final dynamic days = _get(s, 'days');
      if (days is Map<dynamic, dynamic>) {
        for (final entry in days.entries) {
          final int? day = parseDay(entry.key.toString());
          if (day != null) st.days[day] = _asU32(entry.value);
        }
      }
      for (final g in _jlist(_get(s, 'completedGroups'))) {
        final String id = _jstr(g);
        if (id.isNotEmpty) st.completedGroups.add(id);
      }
      store.sections[key] = st;
    }
    return store;
  }
}

// ---------- Stats ----------

class Stats {
  int total;
  int due;
  int learning;
  int mastered;

  Stats({this.total = 0, this.due = 0, this.learning = 0, this.mastered = 0});
}

Stats sectionStats(RepoData data, Store store, String sec, int today) {
  final Section s = data.section(sec);
  final st = Stats(total: s.words.length);
  final SectionStore? storeSec = store.sections[sec];
  if (storeSec != null) {
    for (final w in s.words) {
      final CardState? c = storeSec.cards[w.id];
      if (c != null) {
        if (c.mastered) {
          st.mastered += 1;
        } else {
          st.learning += 1;
          if (c.due != null && c.due! <= today) st.due += 1;
        }
      }
    }
  }
  return st;
}

/// Current streak for [sec]; 0 when stale (no answer today or yesterday).
int streakOf(Store store, String sec, int today) {
  final SectionStore? st = store.sections[sec];
  if (st == null) return 0;
  final int? d = st.lastDay;
  if (d == null || d < today - 1) return 0;
  return st.streak;
}

/// (mastered, total) word counts for one group.
(int, int) groupProgress(
    RepoData data, Store store, String sec, String group) {
  final Section s = data.section(sec);
  final SectionStore? st = store.sections[sec];
  var total = 0;
  var done = 0;
  for (final w in s.words) {
    if (w.group != group) continue;
    total += 1;
    final CardState? c = st == null ? null : st.cards[w.id];
    if (c != null && c.mastered) done += 1;
  }
  return (done, total);
}

// ---------- Display helpers ----------

bool isNoun(Word w) {
  final String t = w.word.trim();
  return t.startsWith('der ') || t.startsWith('die ') || t.startsWith('das ');
}

/// Removes every consecutive occurrence of [prefix] (Rust
/// `trim_start_matches` semantics).
String _stripAll(String s, String prefix) {
  var out = s;
  while (out.startsWith(prefix)) {
    out = out.substring(prefix.length);
  }
  return out;
}

/// Extra line shown under a word. The A1 data labels every entry
/// "Plural", even verbs and adjectives; for those only the emoji/hint
/// is shown.
String displayExtraOf(Word w) {
  if (w.extraLabel.isEmpty || w.extra.trim().isEmpty) return '';
  if (w.extraLabel == 'Plural' && !isNoun(w)) {
    return _stripAll(w.extra.trim(), '–').trim();
  }
  return '${w.extraLabel}: ${w.extra}';
}

/// Text sent to text-to-speech: no parenthesised hints such as
/// "(nur Plural)"; whitespace collapsed to single spaces.
String speechText(String s) {
  final out = StringBuffer();
  var depth = 0;
  for (final c in s.codeUnits) {
    if (c == 0x28) {
      depth += 1;
    } else if (c == 0x29) {
      if (depth > 0) depth -= 1;
    } else if (depth == 0) {
      out.writeCharCode(c);
    }
  }
  return out
      .toString()
      .split(RegExp(r'\s+'))
      .where((String p) => p.isNotEmpty)
      .join(' ');
}

// ---------- Quiz ----------

enum _QuizKind { meaning, word, article, synonym }

class Question {
  String wordId;
  String prompt;
  List<String> options;
  int correctIndex;
  bool ltrOptions;

  Question({
    required this.wordId,
    required this.prompt,
    required this.options,
    required this.correctIndex,
    required this.ltrOptions,
  });
}

String? _articleOf(Word w) {
  final String t = w.word.trim();
  if (t.contains('(Pl.)') || t.contains('/') || w.extra == '(nur Plural)') {
    return null;
  }
  if (t.contains(',')) return null;
  if (t.startsWith('der ')) return 'der';
  if (t.startsWith('die ')) return 'die';
  if (t.startsWith('das ')) return 'das';
  return null;
}

List<String> _synList(Word w) {
  final String t = w.syn.trim();
  if (t.isEmpty || t == '–') return <String>[];
  final out = <String>[];
  for (final p in w.syn.split(RegExp(r'[,;]'))) {
    final String s = p.trim();
    if (s.isNotEmpty) out.add(s);
  }
  return out;
}

List<Word> _pickDistractors(List<Word> pool, Word w, int count, Random rng,
    String Function(Word) key) {
  final idx = <int>[];
  for (var i = 0; i < pool.length; i++) {
    if (pool[i].id != w.id && key(pool[i]) != key(w)) idx.add(i);
  }
  idx.shuffle(rng);
  final out = <Word>[];
  final used = <String>[key(w)];
  for (final i in idx) {
    final Word cand = pool[i];
    if (used.contains(key(cand))) continue;
    used.add(key(cand));
    out.add(cand);
    if (out.length >= count) break;
  }
  return out;
}

Question? _buildQuestion(
    Word w, _QuizKind kind, List<Word> pool, Random rng) {
  if (kind == _QuizKind.article) {
    final String? art = _articleOf(w);
    if (art == null) return null;
    String base = w.word.trim();
    base = _stripAll(base, 'der ');
    base = _stripAll(base, 'die ');
    base = _stripAll(base, 'das ');
    final options = <String>['der', 'die', 'das'];
    return Question(
      wordId: w.id,
      prompt: 'آرتیکل درست واژه‌ی «$base» (${w.meaning}) کدام است؟',
      options: options,
      correctIndex: options.indexOf(art),
      ltrOptions: true,
    );
  }
  if (kind == _QuizKind.synonym) {
    final List<String> syns = _synList(w);
    if (syns.isEmpty) return null;
    final String correct = syns[rng.nextInt(syns.length)];
    final opts = <String>[correct];
    final idx = <int>[];
    for (var i = 0; i < pool.length; i++) {
      if (pool[i].id != w.id) idx.add(i);
    }
    idx.shuffle(rng);
    for (final i in idx) {
      final Word cand = pool[i];
      if (opts.contains(cand.word)) continue;
      if (syns.contains(cand.word)) continue;
      opts.add(cand.word);
      if (opts.length >= 4) break;
    }
    if (opts.length < 2) return null;
    opts.shuffle(rng);
    return Question(
      wordId: w.id,
      prompt: 'مترادف «${w.word}» کدام است؟',
      options: opts,
      correctIndex: opts.indexOf(correct),
      ltrOptions: true,
    );
  }
  if (kind == _QuizKind.meaning) {
    final List<Word> ds =
        _pickDistractors(pool, w, 3, rng, (Word x) => x.meaning);
    if (ds.isEmpty) return null;
    final opts = <String>[];
    for (final d in ds) {
      opts.add(d.meaning);
    }
    opts.add(w.meaning);
    opts.shuffle(rng);
    return Question(
      wordId: w.id,
      prompt: 'معنی واژه‌ی «${w.word}» چیست؟',
      options: opts,
      correctIndex: opts.indexOf(w.meaning),
      ltrOptions: false,
    );
  }
  // _QuizKind.word
  final List<Word> ds = _pickDistractors(pool, w, 3, rng, (Word x) => x.word);
  if (ds.isEmpty) return null;
  final opts = <String>[];
  for (final d in ds) {
    opts.add(d.word);
  }
  opts.add(w.word);
  opts.shuffle(rng);
  return Question(
    wordId: w.id,
    prompt: 'معادل آلمانی «${w.meaning}» کدام است؟',
    options: opts,
    correctIndex: opts.indexOf(w.word),
    ltrOptions: true,
  );
}

/// Builds up to [maxQuestions] questions over [words] (shuffled with
/// [seed]), drawing distractors from [pool]. Question kinds rotate
/// Meaning / Word / Article / Synonym by position in the shuffled
/// order; a kind that does not fit a word falls back to Meaning, and a
/// word that cannot form even a Meaning question is skipped.
List<Question> buildQuiz(
    List<Word> words, List<Word> pool, int seed, int maxQuestions) {
  final rng = Random(seed);
  final order = <int>[];
  for (var i = 0; i < words.length; i++) {
    order.add(i);
  }
  order.shuffle(rng);
  const kinds = <_QuizKind>[
    _QuizKind.meaning,
    _QuizKind.word,
    _QuizKind.article,
    _QuizKind.synonym,
  ];
  final out = <Question>[];
  for (var n = 0; n < order.length; n++) {
    if (out.length >= maxQuestions) break;
    final Word w = words[order[n]];
    Question? q = _buildQuestion(w, kinds[n % kinds.length], pool, rng);
    q ??= _buildQuestion(w, _QuizKind.meaning, pool, rng);
    if (q != null) out.add(q);
  }
  return out;
}

/// Search within a section, optionally restricted to one group (empty
/// [group] = whole section). Matches German word (case-insensitive) or
/// Persian meaning.
List<Word> searchWords(Section sec, String group, String query,
    {int limit = 200}) {
  final String q = query.trim().toLowerCase();
  if (q.isEmpty) return <Word>[];
  final String raw = query.trim();
  final out = <Word>[];
  for (final w in sec.words) {
    if (group.isNotEmpty && w.group != group) continue;
    if (w.word.toLowerCase().contains(q) || w.meaning.contains(raw)) {
      out.add(w);
      if (out.length >= limit) break;
    }
  }
  return out;
}
