"use strict";
/* DEweg WebView app. Design: the approved Flutter preview, verbatim
   (index.html stylesheet) + additions.css. Behaviour: port of the
   Flutter app (core.dart / state.dart / screens.dart), same
   progress.json v3 schema in filesDir, same deweg_prefs keys. */
(function () {

/* ================= bridge =================
   Android: window.DewegBridge (Kotlin @JavascriptInterface, synchronous).
   Word banks are read through readAsset() instead of fetch(): no
   allowUniversalAccessFromFileURLs needed, works fully offline, and
   cannot be blocked by file-origin CORS rules in the WebView. */
var B = (typeof window !== "undefined" && window.DewegBridge) || null;
var Bridge = {
  readProgress: function () {
    if (B) { try { return B.readProgress() || ""; } catch (e) { return ""; } }
    return localStorage.getItem("deweg_progress") || "";
  },
  writeProgress: function (text) {
    if (B) { try { B.writeProgress(text); return; } catch (e) {} }
    try { localStorage.setItem("deweg_progress", text); } catch (e) {}
  },
  getPref: function (key) {
    if (B) { try { var v = B.getPref(key); return v ? JSON.parse(v) : null; } catch (e) { return null; } }
    try { var s = localStorage.getItem("deweg_pref_" + key); return s ? JSON.parse(s) : null; } catch (e) { return null; }
  },
  setPref: function (key, value) {
    if (B) { try { B.setPref(key, JSON.stringify(value)); return; } catch (e) {} }
    try { localStorage.setItem("deweg_pref_" + key, JSON.stringify(value)); } catch (e) {}
  },
  vibrate: function (kind) {
    if (B) { try { B.vibrate(kind); return; } catch (e) {} }
    if (navigator.vibrate) {
      var p = { press: 40, tick: 15, correct: [30, 60, 40], wrong: [60, 70, 90] }[kind];
      if (p) { try { navigator.vibrate(p); } catch (e) {} }
    }
  },
  speak: function (text) {
    if (B) { try { B.speak(text); return; } catch (e) {} }
    if ("speechSynthesis" in window) {
      try {
        var u = new SpeechSynthesisUtterance(text);
        u.lang = "de-DE"; u.rate = 0.9;
        speechSynthesis.cancel(); speechSynthesis.speak(u);
      } catch (e) {}
    }
  },
  openUrl: function (url) {
    if (B) { try { B.openUrl(url); return; } catch (e) {} }
    window.open(url, "_blank");
  },
  readAsset: function (path) {
    if (B) { try { return B.readAsset(path) || ""; } catch (e) { return ""; } }
    return "";
  },
  copy: function (text) {
    if (B) { try { B.copyToClipboard(text); return true; } catch (e) { return false; } }
    if (navigator.clipboard) { navigator.clipboard.writeText(text); return true; }
    return false;
  },
  clipboard: function () {
    if (B) { try { return B.readClipboard() || ""; } catch (e) { return ""; } }
    return "";
  }
};

/* ================= core (port of core.dart) ================= */
var SECTION_KEYS = ["a1", "a2", "b1", "b2"];
var SRS_INTERVALS = [1, 3, 7, 14];
var PASS_RATIO = 0.8;

function jstr(v) { return typeof v === "string" ? v : ""; }
function jlist(v) { return Array.isArray(v) ? v : []; }
function jget(v, k) { return (v && typeof v === "object") ? v[k] : null; }
function asU32(v) { if (typeof v !== "number" || !(v > 0)) return 0; return Math.min(4294967295, Math.floor(v)); }
function asU8(v) { if (typeof v !== "number" || !(v > 0)) return 0; return Math.min(255, Math.floor(v)); }

function groupIdOf(explicit, de, index, twoDigit) {
  if (explicit) return explicit;
  if (twoDigit) {
    var digits = "";
    for (var i = 0; i < de.length; i++) {
      var c = de.charCodeAt(i);
      if (c >= 48 && c <= 57) digits += de[i]; else break;
    }
    if (digits.length === 2) return digits;
    return String(index + 1).padStart(2, "0");
  }
  return String(index + 1);
}
function parseWord(w) {
  var theme = jget(w, "theme");
  return {
    id: jstr(jget(w, "id")), sec: jstr(jget(w, "sec")), group: jstr(jget(w, "group")),
    theme: theme == null ? null : jstr(theme), word: jstr(jget(w, "word")),
    meaning: jstr(jget(w, "meaning")), extraLabel: jstr(jget(w, "extraLabel")),
    extra: jstr(jget(w, "extra")), syn: jstr(jget(w, "syn")),
    beispiel: jstr(jget(w, "beispiel")), tarjomeh: jstr(jget(w, "tarjomeh")),
    meta: jstr(jget(w, "meta"))
  };
}
function parseGroup(g, index, twoDigit) {
  var themes = jlist(jget(g, "themes")).map(function (t) {
    var k = jstr(jget(t, "key"));
    return { id: k || jstr(jget(t, "id")), title: jstr(jget(t, "title")) };
  });
  var de = jstr(jget(g, "de"));
  return { id: groupIdOf(jstr(jget(g, "id")), de, index, twoDigit), de: de,
           fa: jstr(jget(g, "fa")), emoji: jstr(jget(g, "emoji")), themes: themes };
}
function parseSection(key, s, twoDigit) {
  return {
    key: key, title: jstr(jget(s, "title")), source: jstr(jget(s, "source")),
    groups: jlist(jget(s, "groups")).map(function (g, i) { return parseGroup(g, i, twoDigit); }),
    words: jlist(jget(s, "words")).map(parseWord)
  };
}
function loadAssetJson(name, errors) {
  try {
    var text = Bridge.readAsset("data/" + name);
    if (!text) throw new Error("empty asset");
    return JSON.parse(text);
  } catch (e) { errors.push(name + ": " + e.message); return null; }
}
function appendB1Extension(sec, errors) {
  var ext = loadAssetJson("b1-extension.json", errors);
  if (!ext) return;
  var next = {};
  sec.words.forEach(function (w) { next[w.group] = (next[w.group] || 0) + 1; });
  jlist(ext).forEach(function (row) {
    var r = jlist(row);
    if (r.length < 8) return;
    var group = jstr(r[0]);
    var pos = (next[group] || 0) + 1;
    next[group] = pos;
    sec.words.push({
      id: "b1-T" + group + "-" + String(pos).padStart(3, "0"), sec: "b1", group: group,
      theme: null, word: jstr(r[1]), meaning: jstr(r[2]), extraLabel: jstr(r[3]),
      extra: jstr(r[4]), syn: jstr(r[5]), beispiel: jstr(r[6]), tarjomeh: jstr(r[7]),
      meta: "B1 · Thema " + group
    });
  });
}
function appendPractical(sec, packName, errors) {
  var pack = loadAssetJson(packName, errors);
  if (!pack) return;
  var twoDigit = sec.key !== "b2";
  jlist(jget(pack, "groups")).forEach(function (g) {
    sec.groups.push(parseGroup(g, sec.groups.length, twoDigit));
  });
  var ws = jget(pack, "words");
  if (Array.isArray(ws)) {
    var ids = {}, norms = {};
    sec.words.forEach(function (x) { ids[x.id] = 1; norms[x.word.trim().toLowerCase()] = 1; });
    ws.forEach(function (w) {
      var word = parseWord(w);
      if (!word.id || !word.word) return;
      if (ids[word.id]) { errors.push(packName + ": duplicate id " + word.id); return; }
      var norm = word.word.trim().toLowerCase();
      if (norms[norm]) { errors.push(packName + ": duplicate word " + word.word); return; }
      ids[word.id] = 1; norms[norm] = 1;
      sec.words.push(word);
    });
  }
}
function loadCurrent() {
  var errors = [];
  var root = loadAssetJson("words.json", errors);
  var a2 = loadAssetJson("a2.json", errors);
  var sections = SECTION_KEYS.map(function (key) {
    var src = key === "a2" ? a2 : jget(root, key);
    var sec = parseSection(key, src, key !== "b2");
    if (!sec.title) sec.title = "واژه‌آموز آلمانی " + key.toUpperCase();
    if (key === "b1") appendB1Extension(sec, errors);
    appendPractical(sec, "practical-" + key + ".json", errors);
    return sec;
  });
  return { sections: sections, errors: errors };
}
function loadStartenWir() {
  var errors = [], sections = [];
  ["a1", "a2", "b1"].forEach(function (key) {
    var name = "starten-wir-" + key + ".json";
    var sec = parseSection(key, loadAssetJson(name, errors), true);
    if (!sec.title) sec.title = "Starten wir! " + key.toUpperCase();
    var seenIds = {}, seenWords = {}, kept = [];
    sec.words.forEach(function (w) {
      var idOk = !seenIds[w.id]; seenIds[w.id] = 1;
      var norm = w.word.trim().toLowerCase();
      var wordOk = !seenWords[norm]; seenWords[norm] = 1;
      if (!idOk) errors.push(name + ": duplicate id " + w.id);
      if (!wordOk) errors.push(name + ": duplicate word " + w.word);
      if (idOk && wordOk) kept.push(w);
    });
    sec.words = kept;
    sections.push(sec);
  });
  var b2 = sectionOf(loadCurrent(), "b2");
  b2.title = "B2 (Goethe)";
  b2.source = "B2 (Goethe) — از مخزن فعلی؛ Starten wir! جلد B2 ندارد";
  sections.push(b2);
  return { sections: sections, errors: errors };
}
function loadRepo(repo) { return repo === "starten-wir" ? loadStartenWir() : loadCurrent(); }
function sectionOf(data, key) {
  for (var i = 0; i < data.sections.length; i++)
    if (data.sections[i].key === key) return data.sections[i];
  return data.sections[0];
}
function wordById(data, id) {
  for (var i = 0; i < data.sections.length; i++) {
    var ws = data.sections[i].words;
    for (var j = 0; j < ws.length; j++) if (ws[j].id === id) return ws[j];
  }
  return null;
}

/* dates: epoch days, YYYY-MM-DD (core.dart civil algorithms) */
function daysFromCivil(y, m, d) {
  var yy = m <= 2 ? y - 1 : y;
  var era = Math.floor((yy >= 0 ? yy : yy - 399) / 400);
  var yoe = yy - era * 400;
  var mp = (m + 9) % 12;
  var doy = Math.floor((153 * mp + 2) / 5) + d - 1;
  var doe = yoe * 365 + Math.floor(yoe / 4) - Math.floor(yoe / 100) + doy;
  return era * 146097 + doe - 719468;
}
function civilFromDays(zIn) {
  var z = zIn + 719468;
  var era = Math.floor((z >= 0 ? z : z - 146096) / 146097);
  var doe = z - era * 146097;
  var yoe = Math.floor((doe - Math.floor(doe / 1460) + Math.floor(doe / 36524) - Math.floor(doe / 146096)) / 365);
  var y = yoe + era * 400;
  var doy = doe - (365 * yoe + Math.floor(yoe / 4) - Math.floor(yoe / 100));
  var mp = Math.floor((5 * doy + 2) / 153);
  var d = doy - Math.floor((153 * mp + 2) / 5) + 1;
  var m = mp < 10 ? mp + 3 : mp - 9;
  return [m <= 2 ? y + 1 : y, m, d];
}
function todayEpoch() {
  var n = new Date();
  return daysFromCivil(n.getFullYear(), n.getMonth() + 1, n.getDate());
}
function formatDay(days) {
  var p = civilFromDays(days);
  return String(p[0]).padStart(4, "0") + "-" + String(p[1]).padStart(2, "0") + "-" + String(p[2]).padStart(2, "0");
}
function parseDay(s) {
  if (typeof s !== "string") return null;
  var parts = s.split("-");
  if (parts.length !== 3) return null;
  var y = parseInt(parts[0], 10), m = parseInt(parts[1], 10), d = parseInt(parts[2], 10);
  if (isNaN(y) || isNaN(m) || isNaN(d) || m < 0 || d < 0) return null;
  return daysFromCivil(y, m, d);
}

/* progress store: schema-identical v3 */
function emptySectionStore() {
  return { cards: {}, streak: 0, best: 0, lastDay: null, days: {}, completedGroups: {} };
}
function emptyStore() { return { lastSection: null, sections: {} }; }
function sectionMut(store, key) {
  if (!store.sections[key]) store.sections[key] = emptySectionStore();
  return store.sections[key];
}
function touchDay(store, sec, today) {
  var st = sectionMut(store, sec);
  st.days[today] = (st.days[today] || 0) + 1;
  if (st.lastDay === today) { /* streak unchanged */ }
  else if (st.lastDay === today - 1) st.streak += 1;
  else st.streak = 1;
  if (st.streak > st.best) st.best = st.streak;
  st.lastDay = today;
  Object.keys(st.days).forEach(function (day) {
    if (Number(day) <= today - 120) delete st.days[day];
  });
}
/* SRS grading, exactly as core.dart: correct at stage s (0..3) schedules
   1/3/7/14 days and advances; mastered ONLY on correct at stage>=4;
   wrong drops one stage, due today; same-day repeat correct only counts. */
function grade(store, sec, wordId, correct, today) {
  touchDay(store, sec, today);
  var st = sectionMut(store, sec);
  var card = st.cards[wordId] || (st.cards[wordId] =
    { stage: 0, due: null, correct: 0, lastDay: null, mastered: false, first: today });
  if (!correct) {
    card.stage = card.stage > 0 ? card.stage - 1 : 0;
    card.due = today; card.mastered = false; card.lastDay = today;
    return;
  }
  if (card.lastDay === today && card.correct > 0) { card.correct += 1; return; }
  card.correct += 1;
  card.lastDay = today;
  if (card.stage >= 4) { card.mastered = true; card.due = null; return; }
  card.due = today + SRS_INTERVALS[card.stage];
  card.stage += 1;
  card.mastered = false;
}
function completeGroup(store, sec, repo, group) {
  if (!group) return;
  sectionMut(store, sec).completedGroups[repo + ":" + group] = 1;
}
function isGroupCompleted(store, sec, repo, group) {
  var st = store.sections[sec];
  return !!(st && st.completedGroups[repo + ":" + group]);
}
function isKnown(c) { return !!c && (c.mastered || c.stage > 0); }
/* manual tick: on -> learned (review tomorrow); off -> back to learning
   WITHOUT deleting history: stage/mastered reset, due today (re-enters
   review), correct count and first-seen date are kept. */
function toggleKnown(store, sec, wordId, today) {
  var st = sectionMut(store, sec);
  var card = st.cards[wordId];
  if (isKnown(card)) {
    card.stage = 0; card.mastered = false; card.due = today;
  } else if (card) {
    grade(store, sec, wordId, true, today);
  } else {
    grade(store, sec, wordId, true, today);
  }
}
/* search folding: umlauts, sharp s, Arabic yeh/kaf, half-space */
function fold(t) {
  return String(t).toLowerCase().normalize("NFD").replace(/[\u0300-\u036f]/g, "")
    .replace(/\u00df/g, "ss").replace(/[\u064a\u0649]/g, "\u06cc")
    .replace(/\u0643/g, "\u06a9").replace(/\u200c/g, "");
}
function dueWords(data, store, sec, today) {
  var st = store.sections[sec];
  if (!st) return [];
  return sectionOf(data, sec).words.filter(function (w) {
    var c = st.cards[w.id];
    return c && !c.mastered && c.due != null && c.due <= today;
  });
}
function escapeJson(s) {
  var out = '"';
  for (var i = 0; i < s.length; i++) {
    var c = s.charCodeAt(i);
    if (c === 0x22) out += '\\"';
    else if (c === 0x5c) out += "\\\\";
    else if (c === 0x0a) out += "\\n";
    else if (c === 0x0d) out += "\\r";
    else if (c === 0x09) out += "\\t";
    else if (c < 0x20) out += "\\u" + c.toString(16).padStart(4, "0");
    else out += s[i];
  }
  return out + '"';
}
function storeToJson(store) {
  var out = '{"v":3,"lastSection":' +
    (store.lastSection == null ? "null" : escapeJson(store.lastSection));
  SECTION_KEYS.forEach(function (key) {
    var st = store.sections[key] || emptySectionStore();
    out += ',"' + key + '":{"streak":' + st.streak + ',"best":' + st.best + ',"lastDate":' +
      (st.lastDay == null ? "null" : escapeJson(formatDay(st.lastDay))) + ',"cards":{';
    out += Object.keys(st.cards).sort().map(function (id) {
      var c = st.cards[id];
      return escapeJson(id) + ':{"s":' + c.stage + ',"due":' +
        (c.due == null ? "null" : escapeJson(formatDay(c.due))) +
        ',"c":' + c.correct + ',"l":' +
        (c.lastDay == null ? "null" : escapeJson(formatDay(c.lastDay))) +
        ',"m":' + (c.mastered ? 1 : 0) +
        (c.first == null ? "" : ',"f":' + escapeJson(formatDay(c.first))) + "}";
    }).join(",");
    out += '},"days":{';
    out += Object.keys(st.days).map(Number).sort(function (a, b) { return a - b; })
      .map(function (d) { return escapeJson(formatDay(d)) + ":" + st.days[d]; }).join(",");
    out += '},"completedGroups":[' +
      Object.keys(st.completedGroups).sort().map(escapeJson).join(",") + "]}";
  });
  return out + "}";
}
/* Parses v3 and web v2 (root wrapped in "state"). null on parse error:
   callers that write must keep the original text, never overwrite. */
function storeTryParse(text) {
  if (!text || !text.trim()) return emptyStore();
  var root;
  try { root = JSON.parse(text); } catch (e) { return null; }
  if (root && typeof root === "object" && "state" in root) root = root.state;
  var store = emptyStore();
  var ls = jget(root, "lastSection");
  store.lastSection = ls == null ? null : jstr(ls);
  SECTION_KEYS.forEach(function (key) {
    var s = jget(root, key);
    if (s == null && !(root && typeof root === "object" && key in root)) return;
    var st = emptySectionStore();
    st.streak = asU32(jget(s, "streak"));
    st.best = asU32(jget(s, "best"));
    var lastDate = jget(s, "lastDate");
    st.lastDay = lastDate == null ? null : parseDay(jstr(lastDate));
    var cards = jget(s, "cards");
    if (cards && typeof cards === "object") {
      Object.keys(cards).forEach(function (id) {
        var c = cards[id], due = jget(c, "due"), l = jget(c, "l");
        st.cards[id] = {
          stage: asU8(jget(c, "s")),
          due: due == null ? null : parseDay(jstr(due)),
          correct: asU32(jget(c, "c")),
          lastDay: l == null ? null : parseDay(jstr(l)),
          mastered: (typeof jget(c, "m") === "number" ? jget(c, "m") : 0) !== 0,
          first: parseDay(jget(c, "f"))
        };
      });
    }
    var days = jget(s, "days");
    if (days && typeof days === "object") {
      Object.keys(days).forEach(function (k) {
        var day = parseDay(k);
        if (day != null) st.days[day] = asU32(days[k]);
      });
    }
    jlist(jget(s, "completedGroups")).forEach(function (g) {
      var id = jstr(g);
      if (id) st.completedGroups[id] = 1;
    });
    store.sections[key] = st;
  });
  return store;
}
function sectionStats(data, store, sec, today) {
  var s = sectionOf(data, sec);
  var st = { total: s.words.length, due: 0, learning: 0, familiar: 0, mastered: 0, known: 0, xp: 0 };
  var storeSec = store.sections[sec];
  if (storeSec) s.words.forEach(function (w) {
    var c = storeSec.cards[w.id];
    if (c) {
      st.xp += c.correct * 2;
      if (isKnown(c)) st.known += 1;
      if (c.mastered) st.mastered += 1;
      else {
        if (c.stage >= 2) st.familiar += 1; else st.learning += 1;
        if (c.due != null && c.due <= today) st.due += 1;
      }
    }
  });
  return st;
}
function streakOf(store, sec, today) {
  var st = store.sections[sec];
  if (!st || st.lastDay == null || st.lastDay < today - 1) return 0;
  return st.streak;
}
function groupProgress(data, store, sec, group) {
  var s = sectionOf(data, sec), st = store.sections[sec], total = 0, done = 0;
  s.words.forEach(function (w) {
    if (w.group !== group) return;
    total += 1;
    var c = st ? st.cards[w.id] : null;
    if (isKnown(c)) done += 1;
  });
  return { done: done, total: total };
}
function isNoun(w) {
  var t = w.word.trim();
  return t.indexOf("der ") === 0 || t.indexOf("die ") === 0 || t.indexOf("das ") === 0;
}
function stripAll(s, prefix) {
  while (s.indexOf(prefix) === 0) s = s.substring(prefix.length);
  return s;
}
function displayExtraOf(w) {
  if (!w.extraLabel || !w.extra.trim()) return "";
  if (w.extraLabel === "Plural" && !isNoun(w)) return stripAll(w.extra.trim(), "–").trim();
  return w.extraLabel + ": " + w.extra;
}
function speechText(s) {
  var out = "", depth = 0;
  for (var i = 0; i < s.length; i++) {
    var c = s[i];
    if (c === "(") depth += 1;
    else if (c === ")") { if (depth > 0) depth -= 1; }
    else if (depth === 0) out += c;
  }
  return out.split(/\s+/).filter(Boolean).join(" ");
}

/* quiz (core.dart buildQuiz): kinds rotate Meaning/Word/Article/Synonym
   by shuffled position; unfit kind falls back to Meaning. */
function shuffle(a) {
  for (var i = a.length - 1; i > 0; i--) {
    var j = Math.floor(Math.random() * (i + 1));
    var t = a[i]; a[i] = a[j]; a[j] = t;
  }
  return a;
}
function articleOf(w) {
  var t = w.word.trim();
  if (t.indexOf("(Pl.)") >= 0 || t.indexOf("/") >= 0 || w.extra === "(nur Plural)") return null;
  if (t.indexOf(",") >= 0) return null;
  if (t.indexOf("der ") === 0) return "der";
  if (t.indexOf("die ") === 0) return "die";
  if (t.indexOf("das ") === 0) return "das";
  return null;
}
function synList(w) {
  var t = w.syn.trim();
  if (!t || t === "–") return [];
  return w.syn.split(/[,;]/).map(function (p) { return p.trim(); }).filter(Boolean);
}
function pickDistractors(pool, w, count, key) {
  var idx = [];
  pool.forEach(function (cand, i) { if (cand.id !== w.id && key(cand) !== key(w)) idx.push(i); });
  shuffle(idx);
  var out = [], used = [key(w)];
  for (var n = 0; n < idx.length && out.length < count; n++) {
    var cand = pool[idx[n]];
    if (used.indexOf(key(cand)) >= 0) continue;
    used.push(key(cand)); out.push(cand);
  }
  return out;
}
function buildQuestion(w, kind, pool) {
  if (kind === "article") {
    var art = articleOf(w);
    if (!art) return null;
    var base = stripAll(stripAll(stripAll(w.word.trim(), "der "), "die "), "das ");
    var options = ["der", "die", "das"];
    return { wordId: w.id, prompt: "آرتیکل درست واژه‌ی «" + base + "» (" + w.meaning + ") کدام است؟",
             options: options, correctIndex: options.indexOf(art), ltrOptions: true };
  }
  if (kind === "synonym") {
    var syns = synList(w);
    if (!syns.length) return null;
    var correct = syns[Math.floor(Math.random() * syns.length)];
    var opts = [correct];
    var idx = [];
    pool.forEach(function (cand, i) { if (cand.id !== w.id) idx.push(i); });
    shuffle(idx);
    for (var n = 0; n < idx.length && opts.length < 4; n++) {
      var cand = pool[idx[n]];
      if (opts.indexOf(cand.word) >= 0 || syns.indexOf(cand.word) >= 0) continue;
      opts.push(cand.word);
    }
    if (opts.length < 2) return null;
    shuffle(opts);
    return { wordId: w.id, prompt: "مترادف «" + w.word + "» کدام است؟",
             options: opts, correctIndex: opts.indexOf(correct), ltrOptions: true };
  }
  if (kind === "meaning") {
    var ds = pickDistractors(pool, w, 3, function (x) { return x.meaning; });
    if (!ds.length) return null;
    var mopts = ds.map(function (d) { return d.meaning; });
    mopts.push(w.meaning); shuffle(mopts);
    return { wordId: w.id, prompt: "معنی واژه‌ی «" + w.word + "» چیست؟",
             options: mopts, correctIndex: mopts.indexOf(w.meaning), ltrOptions: false };
  }
  var wds = pickDistractors(pool, w, 3, function (x) { return x.word; });
  if (!wds.length) return null;
  var wopts = wds.map(function (d) { return d.word; });
  wopts.push(w.word); shuffle(wopts);
  return { wordId: w.id, prompt: "معادل آلمانی «" + w.meaning + "» کدام است؟",
           options: wopts, correctIndex: wopts.indexOf(w.word), ltrOptions: true };
}
function buildQuiz(words, pool, maxQuestions) {
  var order = shuffle(words.map(function (_, i) { return i; }));
  var kinds = ["meaning", "word", "article", "synonym"];
  var out = [];
  for (var n = 0; n < order.length && out.length < maxQuestions; n++) {
    var w = words[order[n]];
    var q = buildQuestion(w, kinds[n % kinds.length], pool) ||
            buildQuestion(w, "meaning", pool);
    if (q) out.push(q);
  }
  return out;
}

/* ================= app state (port of state.dart) ================= */
var PALETTE = [
  { id: "blue", fa: "آبی", solid: "#317af6", light: "#569dfb", dark: "#1949e6" },
  { id: "indigo", fa: "نیلی", solid: "#5e5ceb", light: "#7780f8", dark: "#4e3fd5" },
  { id: "purple", fa: "بنفش", solid: "#9c54e8", light: "#bf72f3", dark: "#6f34d5" },
  { id: "red", fa: "قرمز", solid: "#f33f63", light: "#fb606f", dark: "#e7235d" },
  { id: "orange", fa: "نارنجی", solid: "#fb8b23", light: "#ffb83d", dark: "#f8651b" },
  { id: "teal", fa: "سبزآبی", solid: "#16b9da", light: "#35dde9", dark: "#108ebc" },
  { id: "pink", fa: "صورتی", solid: "#ee58bc", light: "#fa80c5", dark: "#dc38b5" }
];
function plateById(id) {
  for (var i = 0; i < PALETTE.length; i++) if (PALETTE[i].id === id) return PALETTE[i];
  return PALETTE[0];
}
var NODE_COLORS = ["c-blue", "c-violet", "c-purple", "c-red"];
var TOPICS = [
  ["i-msg", "خرید", "a1", "16"], ["i-heart", "دکتر", "a1", "17"],
  ["i-compass", "سفر", "a2", "16"], ["i-briefcase", "کار", "b1", "17"],
  ["i-landmark", "اداره", "a2", "18"], ["i-msg", "گفت‌وگو", "b1", "21"]
];

var S = {
  data: null, store: emptyStore(), storeParseOk: true,
  repo: "current", dailyGoal: 20, autoSpeak: false, haptic: true,
  themeId: "blue", light: false, today: todayEpoch(),
  nav: { kind: "home" }, learnFilter: null,
  quizTab: null, deck: null, groupQuiz: null, review: null,
  words: null
};

function persist() { Bridge.writeProgress(storeToJson(S.store)); }
function gradeAndSave(sec, wordId, correct) {
  grade(S.store, sec, wordId, correct, S.today);
  persist();
}
function sectionsInfo() {
  return S.data.sections.map(function (sec) {
    var stats = sectionStats(S.data, S.store, sec.key, S.today);
    return { section: sec, key: sec.key, title: sec.title, stats: stats,
             wordCount: stats.total, groupCount: sec.groups.length,
             due: stats.due, mastered: stats.mastered, known: stats.known,
             streak: streakOf(S.store, sec.key, S.today) };
  });
}
function groupsOf(secKey) {
  return sectionOf(S.data, secKey).groups.map(function (g) {
    var p = groupProgress(S.data, S.store, secKey, g.id);
    return { group: g, id: g.id, mastered: p.done, total: p.total,
             completed: isGroupCompleted(S.store, secKey, S.repo, g.id) };
  });
}
function wordsOf(secKey, groupId) {
  return sectionOf(S.data, secKey).words.filter(function (w) {
    return !groupId || w.group === groupId;
  });
}
function totalWords() { return S.data.sections.reduce(function (a, s) { return a + s.words.length; }, 0); }
function totalMastered() {
  return sectionsInfo().reduce(function (a, s) { return a + s.mastered; }, 0);
}
function totalDue() { return sectionsInfo().reduce(function (a, s) { return a + s.due; }, 0); }
function appStreak() {
  return sectionsInfo().reduce(function (a, s) { return Math.max(a, s.streak); }, 0);
}
function newToday() {
  var n = 0;
  Object.keys(S.store.sections).forEach(function (k) {
    var cards = S.store.sections[k].cards;
    Object.keys(cards).forEach(function (id) { if (cards[id].first === S.today) n += 1; });
  });
  return n;
}
function totalStat(key) {
  return sectionsInfo().reduce(function (a, s) { return a + s.stats[key]; }, 0);
}
function pctText(n, total) {
  if (!total || !n) return "0%";
  var p = n * 100 / total;
  return (p < 10 ? p.toFixed(1) : Math.round(p)) + "%";
}
function learnedIds(secKey) {
  var st = S.store.sections[secKey], ids = {};
  if (st) Object.keys(st.cards).forEach(function (id) {
    var c = st.cards[id];
    if (isKnown(c)) ids[id] = 1;
  });
  return ids;
}
function groupTitle(g) {
  if (S.repo !== "starten-wir") return g.fa || g.de;
  var num = parseInt(g.id, 10);
  if (isNaN(num)) return g.de;
  var name = g.de;
  if (name.indexOf(g.id) === 0) name = name.substring(g.id.length).trim();
  return "لکسیون " + num + ": " + name;
}
function heroSection() {
  var list = sectionsInfo();
  for (var i = 0; i < list.length; i++)
    if (list[i].mastered < list[i].wordCount) return list[i];
  return list[0] || null;
}

/* ================= dom helpers ================= */
function $(id) { return document.getElementById(id); }
function esc(s) {
  return String(s == null ? "" : s)
    .replace(/&/g, "&amp;").replace(/</g, "&lt;").replace(/>/g, "&gt;")
    .replace(/"/g, "&quot;");
}
function icon(name) { return '<svg class="ic"><use href="#' + name + '"/></svg>'; }
function num(n) { return '<span class="num">' + n + "</span>"; }
function articleHtml(word) {
  var arts = ["der", "die", "das"];
  for (var i = 0; i < 3; i++) {
    if (word.indexOf(arts[i] + " ") === 0)
      return '<span class="art-' + arts[i] + '">' + arts[i] + "</span>" + esc(word.substring(3));
  }
  return esc(word);
}
function buzz(kind) { if (S.haptic) Bridge.vibrate(kind); }
var toastTimer = null;
function toast(msg) {
  var el = $("toast");
  el.textContent = msg;
  el.classList.add("show");
  clearTimeout(toastTimer);
  toastTimer = setTimeout(function () { el.classList.remove("show"); }, 2600);
}
function speakWord(w) { Bridge.speak(speechText(w.word)); }

function renderStats() {
  $("statPct").textContent = pctText(totalStat("known"), totalWords());
  $("statGoal").textContent = newToday() + "/" + S.dailyGoal;
  $("statXp").textContent = String(totalStat("xp"));
  $("statStreak").textContent = String(appStreak());
}
function applyTheme() {
  var p = plateById(S.themeId), phone = $("phone");
  phone.style.setProperty("--accent1", p.light);
  phone.style.setProperty("--accent2", p.solid);
  phone.style.setProperty("--accent-solid", p.solid);
  phone.style.setProperty("--accent-light", p.light);
  phone.style.setProperty("--accent-dark", p.dark);
  phone.classList.toggle("light", S.light);
  var ts = $("themeSwitch");
  if (ts) ts.setAttribute("aria-checked", S.light ? "true" : "false");
}
function syncHapticSwitches() {
  Array.prototype.forEach.call(document.querySelectorAll(".haptic-switch"), function (s) {
    s.setAttribute("aria-checked", S.haptic ? "true" : "false");
  });
}

/* ================= navigation ================= */
var TAB_OF = { home: "home", learn: "learn", groups: "learn", words: "learn",
               practice: "practice", cards: "practice", quiz: "practice",
               review: "practice", quiztab: "quiz", progress: "progress" };
var PAGE_OF = { home: "page-home", learn: "page-learn", practice: "page-practice",
                quiztab: "page-quiz", progress: "page-progress", groups: "page-groups",
                words: "page-words", cards: "page-cards", quiz: "page-groupquiz",
                review: "page-review" };
function go(nav) {
  S.nav = nav;
  S.today = todayEpoch();
  Object.keys(PAGE_OF).forEach(function (k) {
    var el = $(PAGE_OF[k]);
    if (el) el.classList.toggle("active", k === nav.kind);
  });
  var tab = TAB_OF[nav.kind];
  Array.prototype.forEach.call(document.querySelectorAll(".dock-btn"), function (b) {
    var on = b.getAttribute("data-tab") === tab;
    b.classList.toggle("selected", on);
    b.setAttribute("aria-selected", on ? "true" : "false");
  });
  Array.prototype.forEach.call(document.querySelectorAll("[data-menu-tab]"), function (b) {
    b.classList.toggle("active",
      b.getAttribute("data-menu-tab") === tab && b.textContent.trim() !== "مرور امروز");
  });
  renderStats();
  RENDER[nav.kind]();
  $("scroll").scrollTop = 0;
}
function goTab(tab) {
  go({ kind: tab === "quiz" ? "quiztab" : tab });
}
function back() {
  var n = S.nav;
  switch (n.kind) {
    case "groups": go({ kind: "learn" }); return true;
    case "words": go({ kind: "groups", sectionKey: n.sectionKey }); return true;
    case "cards":
      if (n.cardsBack === "words")
        go({ kind: "words", sectionKey: n.cardsSectionKey, groupId: n.cardsGroupId });
      else go({ kind: n.cardsBack || "home" });
      return true;
    case "quiz": go(n.quizBackNav || { kind: "practice" }); return true;
    case "review": go({ kind: S.review && S.review.daily ? "home" : "practice" }); return true;
    case "learn": case "practice": case "progress": case "quiztab":
      go({ kind: "home" }); return true;
    default: return false;
  }
}

/* drawer + sheet */
function openDrawer() {
  $("drawer").classList.add("open"); $("scrim").classList.add("open");
  $("drawer").setAttribute("aria-hidden", "false");
}
function closeDrawer() {
  $("drawer").classList.remove("open"); $("scrim").classList.remove("open");
  $("drawer").setAttribute("aria-hidden", "true");
}
function drawerOpen() { return $("drawer").classList.contains("open"); }
function openSheet(kind, payload) {
  ["sheetWords", "sheetSettings", "sheetBackup", "sheetDetail"].forEach(function (id) {
    var el = $(id); if (el) el.style.display = "none";
  });
  if (kind === "settings") { $("sheetTitle").textContent = "تنظیمات"; renderSettings(); $("sheetSettings").style.display = "block"; }
  else if (kind === "backup") { $("sheetTitle").textContent = "پشتیبان‌گیری پیشرفت"; renderBackup(); $("sheetBackup").style.display = "block"; }
  else if (kind === "detail") { $("sheetTitle").textContent = "جزئیات واژه"; renderDetail(payload); $("sheetDetail").style.display = "block"; }
  else { $("sheetTitle").textContent = "فهرست لغات"; $("sheetWords").style.display = "block"; }
  $("sheet").classList.add("open"); $("sheetScrim").classList.add("open");
  $("sheet").setAttribute("aria-hidden", "false");
}
function closeSheet() {
  $("sheet").classList.remove("open"); $("sheetScrim").classList.remove("open");
  $("sheet").setAttribute("aria-hidden", "true");
}
function sheetOpen() { return $("sheet").classList.contains("open"); }
if (typeof window !== "undefined") window.__dewegBack = function () {
  if (sheetOpen()) { closeSheet(); return true; }
  if (drawerOpen()) { closeDrawer(); return true; }
  return back();
};

/* ================= shared components ================= */
function repoSwitcherHtml() {
  var total = totalWords();
  function opt(title, sub, selected, repo) {
    return '<button class="repo-opt' + (selected ? " selected" : "") +
      '" data-repo="' + repo + '"><div class="t">' + title + '</div><div class="s">' +
      sub + "</div></button>";
  }
  return '<h3 class="section-head">مخزن واژه‌ها</h3><div class="repo-row">' +
    opt("مخزن فعلی", S.repo === "current" ? num(total) + " واژه" : "A1 تا B2",
        S.repo === "current", "current") +
    opt('<span class="latin">Starten wir!</span>',
        S.repo === "starten-wir" ? num(total) + " واژه · لکسیون" : "A1–B1 لکسیون + B2 Goethe",
        S.repo === "starten-wir", "starten-wir") +
    "</div>" +
    (S.repo === "starten-wir"
      ? '<p class="muted-note">سطح B2 از مخزن فعلی است؛ Starten wir! جلد B2 ندارد.</p>' : "");
}
function bindRepoSwitcher(root) {
  Array.prototype.forEach.call(root.querySelectorAll("[data-repo]"), function (b) {
    b.addEventListener("click", function () { switchRepo(b.getAttribute("data-repo")); });
  });
}
function switchRepo(next) {
  if (next === S.repo) return;
  buzz("press");
  S.repo = next;
  Bridge.setPref("repository", next);
  S.data = loadRepo(next);
  S.quizTab = null; S.deck = null; S.groupQuiz = null; S.review = null; S.words = null;
  go({ kind: "home" });
  toast("مخزن عوض شد");
}
function sectionCardHtml(sec, idx) {
  var pct = sec.wordCount ? Math.round(sec.known * 100 / sec.wordCount) : 0;
  var tag = PALETTE[[0, 1, 2, 6][idx] || 0];
  return '<button class="card row-card" data-section="' + sec.key + '">' +
    '<span class="grow"><span class="sec-tag" style="background:linear-gradient(145deg,' +
      tag.light + "," + tag.dark + ')">' + sec.key.toUpperCase() + "</span>" +
    (sec.due > 0 ? ' <span style="color:var(--accent-light);font-weight:800">' +
      num(sec.due) + " مرور</span>" : "") +
    '<span class="row-title" style="display:block;margin-top:9px">' + esc(sec.title) + "</span>" +
    '<span class="row-sub" style="display:block">' + num(sec.wordCount) + " واژه در " +
      num(sec.groupCount) + " گروه</span>" +
    '<span class="mini-bar"><i style="width:' + pct + '%"></i></span>' +
    '<span class="row-sub" style="display:block;margin-top:5px">یادگرفته‌شده: ' +
      num(sec.known) + " از " + num(sec.wordCount) + "</span></span>" +
    '<span class="row-chev">' + icon("i-chev") + "</span></button>";
}
function bindSectionCards(root) {
  Array.prototype.forEach.call(root.querySelectorAll("[data-section]"), function (b) {
    b.addEventListener("click", function () {
      buzz("press");
      go({ kind: "groups", sectionKey: b.getAttribute("data-section") });
    });
  });
}

/* ================= daily lesson ================= */
var DAILY_DUE_MAX = 20, DAILY_NEW_MAX = 10;
function dailyPlan() {
  var due = [], fresh = [];
  SECTION_KEYS.forEach(function (sec) {
    dueWords(S.data, S.store, sec, S.today).forEach(function (w) { due.push({ sec: sec, word: w }); });
  });
  var left = S.dailyGoal - newToday();
  var want = left > 0 ? Math.min(left, DAILY_NEW_MAX) : 0;
  var hero = heroSection();
  if (hero && want) {
    var st = S.store.sections[hero.key], groups = sectionOf(S.data, hero.key).groups;
    for (var i = 0; i < groups.length && fresh.length < want; i++) {
      var ws = wordsOf(hero.key, groups[i].id);
      for (var j = 0; j < ws.length && fresh.length < want; j++)
        if (!st || !st.cards[ws[j].id]) fresh.push({ sec: hero.key, word: ws[j] });
    }
  }
  return { due: due.slice(0, DAILY_DUE_MAX), fresh: fresh };
}
function dailyHtml() {
  var p = dailyPlan(), n = p.due.length + p.fresh.length;
  return '<div class="card big-card" style="margin-bottom:14px"><h3>درس امروز</h3><p>' +
    (n ? num(p.due.length) + " مرور و " + num(p.fresh.length) + " واژه‌ی تازه"
       : "هدف امروز کامل شد و مروری نمانده.") + "</p>" +
    (n ? '<button class="primary-btn" id="dailyBtn">' + icon("i-zap") + "شروع</button>" : "") + "</div>";
}
function startDaily() {
  var p = dailyPlan();
  S.review = { queue: p.due.concat(p.fresh), index: 0, flipped: false, lastSpoken: null,
               daily: true, again: {} };
  go({ kind: "review" });
}
/* a missed word comes back once at the end of the same session */
function requeue(holder, list, item, id) {
  holder.again = holder.again || {};
  if (!holder.again[id]) { holder.again[id] = 1; list.push(item); }
}

/* ================= home ================= */
function renderHome() {
  var el = $("page-home");
  var hero = heroSection();
  var html = dailyHtml();
  if (hero) {
    var path = groupsOf(hero.key);
    var current = path.findIndex(function (g) { return !g.completed; });
    if (current < 0) current = path.length ? path.length - 1 : 0;
    var g = path[current];
    if (g) {
      var deTitle = g.group.de;
      if (g.id && deTitle.indexOf(g.id) === 0) deTitle = deTitle.substring(g.id.length).trim();
      var pct = g.total ? Math.round(g.mastered * 100 / g.total) : 0;
      html += '<article class="card lesson-card"><div class="lesson-top">' +
        '<div class="lesson-text"><div class="lesson-kicker">درس ' + num(current + 1) +
        " · " + hero.key.toUpperCase() + '</div>' +
        '<h1 class="lesson-name">' + esc(deTitle) + "</h1>" +
        '<div class="lesson-sub">' + esc(g.group.fa) + "</div></div>" +
        '<div class="node node-lg ' + NODE_COLORS[current % 4] + '" aria-hidden="true">' +
        '<span class="plane"></span><span class="face">' + icon("i-msg") + "</span></div></div>" +
        '<div class="progress-row"><div class="progress-track">' +
        '<div class="progress-fill" style="width:' + pct + '%"></div></div>' +
        '<div class="progress-pct num">' + pct + "%</div></div>" +
        '<div class="progress-caption">' + num(g.mastered) + " از " + num(g.total) +
        " لغت یاد گرفته شده</div>" +
        '<div class="lesson-actions">' +
        '<button class="glass-btn" id="heroFlash">' + icon("i-cards") + "فلش‌کارت</button>" +
        '<button class="glass-btn" id="heroWords">' + icon("i-book") + "فهرست لغات</button>" +
        "</div></article>";
      var offsets = [0, 58, 92, 58, 0, -58, -92, -58];
      html += '<div class="path" aria-label="مسیر درس‌ها">';
      path.forEach(function (grp, i) {
        var state = grp.completed ? 0 : (i === current ? 1 : 2);
        var ic = state === 0 ? "i-check" : state === 1 ? "i-star" : "i-lock";
        html += '<div class="path-step path-offset" style="transform:translateX(' +
          offsets[i % offsets.length] + 'px)">' +
          (state === 1 ? '<span class="start-pill">شروع کن</span>' : "") +
          '<button class="node-btn" data-path-group="' + esc(grp.id) +
          '" aria-label="' + esc(groupTitle(grp.group)) + '">' +
          '<span class="node node-md ' + NODE_COLORS[i % 4] + '" style="display:block">' +
          '<span class="plane"></span><span class="face">' + icon(ic) + "</span></span></button>" +
          '<div class="node-count num">' + grp.mastered + "/" + grp.total + "</div></div>";
      });
      html += "</div>";
    }
  }
  html += repoSwitcherHtml();
  if (S.repo === "current") {
    html += '<h3 class="section-head">موضوعات کاربردی</h3><div class="topics">' +
      TOPICS.map(function (t) {
        return '<button class="topic" data-topic-sec="' + t[2] + '" data-topic-group="' +
          t[3] + '">' + icon(t[0]) + esc(t[1]) + "</button>";
      }).join("") + "</div>";
  }
  html += '<h3 class="section-head">سطح‌ها</h3><div class="stack">' +
    sectionsInfo().map(sectionCardHtml).join("") + "</div>";
  if (S.data.errors.length)
    html += '<p class="muted-note">' + esc(S.data.errors.join(" · ")) + "</p>";
  el.innerHTML = html;
  bindRepoSwitcher(el); bindSectionCards(el);
  if ($("dailyBtn")) $("dailyBtn").addEventListener("click", function () {
    buzz("press"); startDaily();
  });
  var heroKey = hero ? hero.key : "a1";
  var path2 = hero ? groupsOf(hero.key) : [];
  var cur2 = path2.findIndex(function (x) { return !x.completed; });
  if (cur2 < 0) cur2 = path2.length ? path2.length - 1 : 0;
  var curGroup = path2[cur2];
  if ($("heroFlash")) $("heroFlash").addEventListener("click", function () {
    buzz("press");
    startCards({ title: "فلش‌کارت " + groupTitle(curGroup.group), sec: heroKey,
      items: wordsOf(heroKey, curGroup.id), back: "home",
      sectionKey: heroKey, groupId: curGroup.id });
  });
  if ($("heroWords")) $("heroWords").addEventListener("click", function () {
    buzz("press");
    go({ kind: "words", sectionKey: heroKey, groupId: curGroup.id });
  });
  Array.prototype.forEach.call(el.querySelectorAll("[data-path-group]"), function (b) {
    b.addEventListener("click", function () {
      buzz("press");
      go({ kind: "words", sectionKey: heroKey, groupId: b.getAttribute("data-path-group") });
    });
  });
  Array.prototype.forEach.call(el.querySelectorAll("[data-topic-sec]"), function (b) {
    b.addEventListener("click", function () {
      buzz("press");
      go({ kind: "words", sectionKey: b.getAttribute("data-topic-sec"),
           groupId: b.getAttribute("data-topic-group") });
    });
  });
}

/* ================= learn / groups ================= */
function renderLearn() {
  var el = $("page-learn");
  var shown = sectionsInfo().filter(function (s) {
    return !S.learnFilter || s.key === S.learnFilter;
  });
  el.innerHTML = '<h2 class="page-title">یادگیری</h2>' +
    '<p class="page-sub">سطح را انتخاب کن، بعد گروه و واژه‌ها.</p>' +
    repoSwitcherHtml() +
    '<div class="chips" style="margin-top:16px">' +
    '<button class="chip' + (!S.learnFilter ? " selected" : "") + '" data-filter="">همه</button>' +
    SECTION_KEYS.map(function (k) {
      return '<button class="chip' + (S.learnFilter === k ? " selected" : "") +
        '" data-filter="' + k + '"><span class="latin">' + k.toUpperCase() + "</span></button>";
    }).join("") + "</div>" +
    '<div class="stack">' + shown.map(function (sec) {
      return sectionCardHtml(sec, SECTION_KEYS.indexOf(sec.key));
    }).join("") + "</div>";
  bindRepoSwitcher(el); bindSectionCards(el);
  Array.prototype.forEach.call(el.querySelectorAll("[data-filter]"), function (b) {
    b.addEventListener("click", function () {
      buzz("tick");
      var f = b.getAttribute("data-filter") || null;
      S.learnFilter = S.learnFilter === f ? null : f;
      renderLearn();
    });
  });
}
function renderGroups() {
  var secKey = S.nav.sectionKey || "a1";
  var sec = sectionOf(S.data, secKey);
  var el = $("page-groups");
  el.innerHTML = '<h2 class="page-title">' + esc(sec.title) + "</h2>" +
    '<p class="page-sub">گروه را انتخاب کن تا واژه‌هایش را ببینی.</p>' +
    '<div class="stack">' + groupsOf(secKey).map(function (g) {
      var sub = S.repo === "starten-wir"
        ? (g.group.fa ? esc(g.group.fa) : "")
        : '<span class="latin">' + esc(g.group.de) + "</span>";
      return '<button class="card row-card" data-group="' + esc(g.id) + '">' +
        (g.group.emoji ? '<span class="emoji">' + esc(g.group.emoji) + "</span>"
                       : '<span class="row-chev">' + icon("i-target") + "</span>") +
        '<span class="grow"><span class="row-title">' + esc(groupTitle(g.group)) + "</span>" +
        (sub ? '<span class="row-sub" style="display:block">' + sub + "</span>" : "") +
        "</span>" +
        (g.completed ? '<span style="color:#30d158">' + icon("i-check") + "</span>" : "") +
        '<span class="row-sub num">' + g.mastered + "/" + g.total + "</span>" +
        '<span class="row-chev">' + icon("i-chev") + "</span></button>";
    }).join("") + "</div>";
  Array.prototype.forEach.call(el.querySelectorAll("[data-group]"), function (b) {
    b.addEventListener("click", function () {
      buzz("press");
      go({ kind: "words", sectionKey: secKey, groupId: b.getAttribute("data-group") });
    });
  });
}

/* ================= words (search + lazy rendering) ================= */
function renderWords() {
  var secKey = S.nav.sectionKey || "a1";
  var groupId = S.nav.groupId || "";
  if (!S.words || S.words.secKey !== secKey || S.words.groupId !== groupId)
    S.words = { secKey: secKey, groupId: groupId, selected: groupId || null, query: "", shown: 40 };
  var W = S.words;
  var groups = groupsOf(secKey);
  var current = groups.filter(function (g) { return g.id === groupId; })[0];
  var el = $("page-words");
  el.innerHTML = '<h2 class="page-title">' +
      esc(current ? groupTitle(current.group) : sectionOf(S.data, secKey).title) + "</h2>" +
    '<div class="search-box">' + icon("i-search") +
    '<input id="wordSearch" type="search" placeholder="جست‌وجو: واژه یا معنی…" value="' +
      esc(W.query) + '" autocomplete="off">' +
    (W.query ? '<button class="drawer-close" id="wordSearchClear" aria-label="پاک کردن جست‌وجو">' +
      icon("i-x") + "</button>" : "") + "</div>" +
    '<div class="chips" style="margin-top:12px">' +
    '<button class="chip' + (!W.selected ? " selected" : "") + '" data-wgroup="">همه</button>' +
    groups.map(function (g, i) {
      return '<button class="chip' + (W.selected === g.id ? " selected" : "") +
        '" data-wgroup="' + esc(g.id) + '">درس ' + num(i + 1) + "</button>";
    }).join("") + "</div>" +
    '<p class="page-sub" id="wordCount" style="margin-bottom:10px"></p>' +
    '<button class="primary-btn" id="random15" style="margin:0 0 14px">' +
      icon("i-shuffle") + "تمرین تصادفی " + num(15) + " لغت</button>" +
    '<div class="stack" id="wordList"></div><div id="wordSentinel"></div>';
  var input = $("wordSearch");
  input.addEventListener("input", function () {
    W.query = input.value; W.shown = 40;
    renderWordList();
    var clear = $("wordSearchClear");
    if ((!clear && W.query) || (clear && !W.query)) renderWordsKeepFocus();
  });
  if ($("wordSearchClear")) $("wordSearchClear").addEventListener("click", function () {
    buzz("tick"); W.query = ""; W.shown = 40; renderWords();
  });
  Array.prototype.forEach.call(el.querySelectorAll("[data-wgroup]"), function (b) {
    b.addEventListener("click", function () {
      buzz("tick");
      W.selected = b.getAttribute("data-wgroup") || null;
      W.shown = 40;
      renderWords();
    });
  });
  $("random15").addEventListener("click", function () {
    buzz("press");
    var items = shuffle(filteredWords().slice()).slice(0, 15);
    if (!items.length) return;
    startCards({ title: "تمرین تصادفی", sec: secKey, items: items, back: "words",
      sectionKey: secKey, groupId: groupId });
  });
  renderWordList();
}
function renderWordsKeepFocus() {
  var pos = $("wordSearch").selectionStart;
  renderWords();
  var input = $("wordSearch");
  input.focus();
  try { input.setSelectionRange(pos, pos); } catch (e) {}
}
function filteredWords() {
  var W = S.words;
  var base = wordsOf(W.secKey, W.selected || "");
  var q = W.query.trim();
  if (!q) return base;
  var key = fold(q);
  return base.filter(function (w) {
    return fold(w.word).indexOf(key) >= 0 || fold(w.meaning).indexOf(key) >= 0;
  });
}
function renderWordList() {
  var W = S.words, list = filteredWords();
  var learned = learnedIds(W.secKey);
  var groups = groupsOf(W.secKey);
  $("wordCount").innerHTML = W.query.trim()
    ? num(list.length) + " نتیجه" : num(list.length) + " لغت";
  var box = $("wordList");
  if (!list.length) {
    box.innerHTML = '<div class="card empty-box"><h3>نتیجه‌ای پیدا نشد.</h3>' +
      "<p>جست‌وجو فقط داخل همین بخش است.</p></div>";
    return;
  }
  box.innerHTML = list.slice(0, W.shown).map(function (w) {
    var gi = groups.findIndex(function (g) { return g.id === w.group; });
    var extra = displayExtraOf(w);
    var meta = (extra ? esc(extra) + " · " : "") + "درس " + (gi >= 0 ? gi + 1 : 1);
    var on = !!learned[w.id];
    return '<div class="card word-card" data-word="' + esc(w.id) + '" role="button" tabindex="0">' +
      '<div class="wc-top"><div class="wc-main">' +
      '<div class="wc-de">' + articleHtml(w.word) + "</div>" +
      '<div class="wc-fa">' + esc(w.meaning) + "</div>" +
      '<div class="wc-meta">' + meta + "</div></div>" +
      '<button class="speak-btn" data-speak="' + esc(w.id) + '" aria-label="تلفظ">' +
        icon("i-speaker") + "</button>" +
      '<button class="speak-btn learned-btn' + (on ? " on" : "") + '" data-learn="' +
        esc(w.id) + '" aria-label="یاد گرفته‌ام">' + icon("i-check") + "</button></div>" +
      (w.beispiel ? '<div class="wc-ex">' + esc(w.beispiel) + "</div>" : "") +
      (w.tarjomeh ? '<div class="wc-tr">' + esc(w.tarjomeh) + "</div>" : "") +
      "</div>";
  }).join("");
  Array.prototype.forEach.call(box.querySelectorAll("[data-speak]"), function (b) {
    b.addEventListener("click", function (ev) {
      ev.stopPropagation(); buzz("tick");
      speakWord(wordById(S.data, b.getAttribute("data-speak")));
    });
  });
  Array.prototype.forEach.call(box.querySelectorAll("[data-learn]"), function (b) {
    b.addEventListener("click", function (ev) {
      ev.stopPropagation(); buzz("press");
      var id = b.getAttribute("data-learn");
      toggleKnown(S.store, W.secKey, id, S.today);
      persist();
      renderStats(); renderWordList();
    });
  });
  Array.prototype.forEach.call(box.querySelectorAll("[data-word]"), function (card) {
    card.addEventListener("click", function () {
      buzz("tick");
      openSheet("detail", wordById(S.data, card.getAttribute("data-word")));
    });
  });
  var sentinel = $("wordSentinel");
  if (W.shown < list.length && "IntersectionObserver" in window) {
    var io = new IntersectionObserver(function (entries) {
      if (entries[0].isIntersecting) {
        io.disconnect();
        W.shown += 40;
        renderWordList();
      }
    }, { root: $("scroll") });
    io.observe(sentinel);
  }
}
function renderDetail(w) {
  if (!w) return;
  var extra = displayExtraOf(w);
  $("sheetDetail").innerHTML =
    '<div class="detail-de">' + articleHtml(w.word) + "</div>" +
    '<div class="detail-fa">' + esc(w.meaning) + "</div>" +
    (extra ? '<div class="detail-line">' + esc(extra) + "</div>" : "") +
    (w.syn ? '<div class="detail-line">مترادف: <span dir="ltr">' + esc(w.syn) + "</span></div>" : "") +
    (w.beispiel ? '<div class="detail-ex">' + esc(w.beispiel) + "</div>" : "") +
    (w.tarjomeh ? '<div class="detail-line">' + esc(w.tarjomeh) + "</div>" : "") +
    '<div class="lesson-actions"><button class="glass-btn" id="detailClose">' +
      icon("i-x") + "بستن</button>" +
    '<button class="primary-btn" id="detailSpeak" style="flex:1;margin:0">' +
      icon("i-speaker") + "تلفظ</button></div>";
  $("detailClose").addEventListener("click", function () { buzz("tick"); closeSheet(); });
  $("detailSpeak").addEventListener("click", function () { buzz("tick"); speakWord(w); });
}

/* ================= practice hub ================= */
function renderPractice() {
  var el = $("page-practice");
  var due = totalDue();
  el.innerHTML = '<h2 class="page-title">تمرین</h2>' +
    '<p class="page-sub">برای هر سطح فلش‌کارت بزن یا آزمون بده.</p>' +
    '<div class="card big-card" style="margin-bottom:14px"><h3>مرور امروز</h3><p>' +
    (due > 0 ? num(due) + " لغت برای مرور داری."
             : "امروز لغتی برای مرور نداری. اول چند لغت یاد بگیر تا مرور روزانه‌ات شروع شود.") +
    '</p><button class="primary-btn" id="reviewBtn">' + icon("i-refresh") +
    "مرور امروز</button></div>" +
    '<div class="stack">' + sectionsInfo().map(function (sec) {
      return '<div class="card big-card"><h3>' + esc(sec.title) + "</h3><p>" +
        num(sec.wordCount) + " واژه</p>" +
        '<div class="lesson-actions">' +
        '<button class="glass-btn" data-pflash="' + sec.key + '">' + icon("i-cards") + "فلش‌کارت</button>" +
        '<button class="glass-btn" data-pquiz="' + sec.key + '">' + icon("i-zap") + "آزمون</button>" +
        "</div></div>";
    }).join("") + "</div>";
  $("reviewBtn").addEventListener("click", function () {
    buzz("press"); S.review = null; go({ kind: "review" });
  });
  Array.prototype.forEach.call(el.querySelectorAll("[data-pflash]"), function (b) {
    b.addEventListener("click", function () {
      buzz("press");
      var sec = b.getAttribute("data-pflash");
      startCards({ title: "فلش‌کارت " + sectionOf(S.data, sec).title, sec: sec,
        items: wordsOf(sec, ""), back: "practice" });
    });
  });
  Array.prototype.forEach.call(el.querySelectorAll("[data-pquiz]"), function (b) {
    b.addEventListener("click", function () {
      buzz("press");
      startGroupQuiz(b.getAttribute("data-pquiz"), "", { kind: "practice" });
    });
  });
}

/* ================= flashcards + review ================= */
function startCards(opts) {
  S.deck = { title: opts.title, sec: opts.sec, items: opts.items,
             index: 0, flipped: false, lastSpoken: null };
  go({ kind: "cards", cardsBack: opts.back || "home",
       cardsSectionKey: opts.sectionKey, cardsGroupId: opts.groupId });
}
function flashDeckHtml(w, level, index, total, flipped) {
  var extra = displayExtraOf(w);
  return '<div class="quiz-meta" style="margin:0 4px 10px"><span>' +
    num(index + 1) + "/" + num(total) + '</span></div>' +
    '<div class="mini-bar" style="margin-bottom:14px"><i style="width:' +
      (total ? index * 100 / total : 0) + '%"></i></div>' +
    '<div class="flash-wrap"><button class="flash flash-tall' + (flipped ? " flipped" : "") +
    '" id="flashCard" aria-label="فلش‌کارت، برای برگرداندن بزن">' +
    '<span class="flash-face front"><span class="flash-badge">' + level + "</span>" +
    '<span class="flash-word">' + articleHtml(w.word) + "</span>" +
    (extra ? '<span class="flash-extra">' + esc(extra) + "</span>" : "") +
    '<span class="flash-meaning" style="font-size:21px">' + esc(w.meaning) + "</span>" +
    (w.beispiel ? '<span class="flash-ex">' + esc(w.beispiel) + "</span>" : "") +
    '<span class="flash-hint">برای ترجمه‌ی مثال بزن</span></span>' +
    '<span class="flash-face back"><span class="flash-badge">' + level + "</span>" +
    '<span class="flash-meaning">' + esc(w.meaning) + "</span>" +
    (w.tarjomeh ? '<span class="flash-tr">' + esc(w.tarjomeh) + "</span>" : "") +
    (extra ? '<span class="flash-extra">' + esc(extra) + "</span>" : "") +
    '<span class="flash-hint">برگرد به لغت</span></span></button>' +
    '<button class="speak-btn flash-speak" id="flashSpeak" aria-label="تلفظ" ' +
    'style="width:48px;height:48px">' + icon("i-speaker") + "</button></div>" +
    '<div class="flash-actions">' +
    '<button class="glass-btn dunno" id="flashDunno">' + icon("i-refresh") + "هنوز نه</button>" +
    '<button class="glass-btn" id="flashSpeak2" style="flex:0 0 64px" aria-label="تلفظ">' +
      icon("i-speaker") + "</button>" +
    '<button class="glass-btn know" id="flashKnow">' + icon("i-check") + "بلدم</button></div>";
}
function bindFlashDeck(w, onGrade, onFlip) {
  $("flashCard").addEventListener("click", function () { buzz("tick"); onFlip(); });
  function speak(ev) { ev.stopPropagation(); buzz("tick"); speakWord(w); }
  $("flashSpeak").addEventListener("click", speak);
  $("flashSpeak2").addEventListener("click", speak);
  $("flashKnow").addEventListener("click", function () { buzz("correct"); onGrade(true); });
  $("flashDunno").addEventListener("click", function () { buzz("wrong"); onGrade(false); });
}
function maybeAutoSpeak(deck, w) {
  if (S.autoSpeak && deck.lastSpoken !== w.id) {
    deck.lastSpoken = w.id;
    setTimeout(function () { speakWord(w); }, 60);
  }
}
function renderCards() {
  var el = $("page-cards"), deck = S.deck;
  if (!deck || !deck.items.length) {
    el.innerHTML = '<div class="card empty-box"><h3>واژه‌ای برای تمرین نیست.</h3></div>';
    return;
  }
  if (deck.index >= deck.items.length) {
    var nav = S.nav;
    el.innerHTML = '<div class="card empty-box">' + icon("i-trophy") +
      "<h3>تمرین تمام شد.</h3><p>پیشرفتت ذخیره شد.</p>" +
      (nav.cardsSectionKey && nav.cardsGroupId
        ? '<button class="primary-btn" id="cardsToQuiz">برو به آزمون</button>' : "") +
      '<button class="primary-btn" id="cardsAgain">' + icon("i-refresh") +
      "تمرین دوباره</button></div>";
    if ($("cardsToQuiz")) $("cardsToQuiz").addEventListener("click", function () {
      buzz("press");
      startGroupQuiz(nav.cardsSectionKey, nav.cardsGroupId,
        { kind: "words", sectionKey: nav.cardsSectionKey, groupId: nav.cardsGroupId });
    });
    $("cardsAgain").addEventListener("click", function () {
      buzz("press"); deck.index = 0; deck.flipped = false; deck.lastSpoken = null;
      deck.items = deck.items.filter(function (x, i, a) { return a.indexOf(x) === i; });
      deck.again = {};
      renderCards();
    });
    return;
  }
  var w = deck.items[deck.index];
  el.innerHTML = '<h2 class="page-title">' + esc(deck.title) + "</h2>" +
    flashDeckHtml(w, deck.sec.toUpperCase(), deck.index, deck.items.length, deck.flipped);
  maybeAutoSpeak(deck, w);
  bindFlashDeck(w, function (correct) {
    gradeAndSave(deck.sec, w.id, correct);
    if (!correct) requeue(deck, deck.items, w, w.id);
    deck.index += 1; deck.flipped = false;
    renderStats(); renderCards();
  }, function () {
    deck.flipped = !deck.flipped;
    $("flashCard").classList.toggle("flipped", deck.flipped);
  });
}
function renderReview() {
  var el = $("page-review");
  if (!S.review) {
    var queue = [];
    SECTION_KEYS.forEach(function (sec) {
      dueWords(S.data, S.store, sec, S.today).forEach(function (w) {
        queue.push({ sec: sec, word: w });
      });
    });
    S.review = { queue: queue, index: 0, flipped: false, lastSpoken: null };
  }
  var R = S.review;
  if (!R.queue.length || R.index >= R.queue.length) {
    el.innerHTML = '<div class="card empty-box">' + icon("i-cal") + "<h3>" +
      (R.daily ? "درس امروز تمام شد." : R.queue.length ? "مرور امروز تمام شد." : "مروری برای امروز نداری.") + "</h3><p>" +
      (R.queue.length ? "پیشرفتت ذخیره شد." : "از صفحه خانه یک سطح را تمرین کن.") + "</p>" +
      '<button class="primary-btn" id="reviewAgain">' + icon("i-refresh") +
      "شروع مرور تازه</button></div>";
    $("reviewAgain").addEventListener("click", function () {
      buzz("press"); S.review = null; renderReview();
    });
    return;
  }
  var item = R.queue[R.index], w = item.word;
  el.innerHTML = '<h2 class="page-title">' + (R.daily ? "درس امروز" : "مرور امروز") + '</h2>' +
    flashDeckHtml(w, item.sec.toUpperCase(), R.index, R.queue.length, R.flipped);
  maybeAutoSpeak(R, w);
  bindFlashDeck(w, function (correct) {
    gradeAndSave(item.sec, w.id, correct);
    if (!correct) requeue(R, R.queue, item, w.id);
    R.index += 1; R.flipped = false;
    renderStats(); renderReview();
  }, function () {
    R.flipped = !R.flipped;
    $("flashCard").classList.toggle("flipped", R.flipped);
  });
}

/* ================= quizzes ================= */
function quizOptionsHtml(q, picked) {
  return '<div class="options">' + q.options.map(function (opt, i) {
    var cls = "option";
    if (picked != null && i === q.correctIndex) cls += " correct";
    else if (picked === i) cls += " wrong";
    return '<button class="' + cls + '" data-opt="' + i + '"' +
      (picked != null ? " disabled" : "") + ">" +
      (q.ltrOptions ? '<span class="latin">' + articleHtml(opt) + "</span>"
                    : "<span>" + esc(opt) + "</span>") + "</button>";
  }).join("") + "</div>";
}
function bindQuizOptions(root, onPick) {
  Array.prototype.forEach.call(root.querySelectorAll("[data-opt]"), function (b) {
    b.addEventListener("click", function () { onPick(Number(b.getAttribute("data-opt"))); });
  });
}
/* quiz tab: section + lesson chips, cap 10, works at zero progress */
function renderQuizTab() {
  var el = $("page-quiz");
  if (!S.quizTab) {
    var hero = heroSection();
    S.quizTab = { secKey: hero ? hero.key : "a1", groupId: null,
                  questions: null, index: 0, picked: null, score: 0 };
  }
  var Q = S.quizTab;
  if (!Q.questions)
    Q.questions = buildQuiz(wordsOf(Q.secKey, Q.groupId || ""),
      sectionOf(S.data, Q.secKey).words, 10);
  var groups = groupsOf(Q.secKey);
  var html = '<h2 class="page-title">آزمون لغت</h2>' +
    '<div class="chips">' + sectionsInfo().map(function (sec) {
      return '<button class="chip' + (Q.secKey === sec.key ? " selected" : "") +
        '" data-qsec="' + sec.key + '"><span class="latin">' +
        sec.key.toUpperCase() + "</span></button>";
    }).join("") + "</div>" +
    '<div class="chips"><button class="chip' + (!Q.groupId ? " selected" : "") +
    '" data-qgroup="">همه</button>' + groups.map(function (g, i) {
      return '<button class="chip' + (Q.groupId === g.id ? " selected" : "") +
        '" data-qgroup="' + esc(g.id) + '">درس ' + num(i + 1) + "</button>";
    }).join("") + "</div>";
  var q = Q.questions[Q.index];
  if (!Q.questions.length) {
    html += '<div class="card empty-box"><h3>برای این درس آزمون ساخته نشد.</h3></div>';
  } else if (!q) {
    html += '<div class="card empty-box">' + icon("i-trophy") +
      "<h3>نتیجه: " + num(Q.score) + " از " + num(Q.questions.length) + "</h3>" +
      '<button class="primary-btn" id="quizTabAgain">' + icon("i-refresh") +
      "آزمون تازه</button></div>";
  } else {
    var target = wordById(S.data, q.wordId);
    var asksGerman = q.prompt.indexOf("معادل آلمانی") === 0;
    html += '<div class="quiz-meta"><span>سؤال ' + num(Q.index + 1) + "/" +
      num(Q.questions.length) + "</span><span>امتیاز " + num(Q.score) + "</span></div>" +
      '<div class="mini-bar" style="margin:10px 0 14px"><i style="width:' +
      (Q.index * 100 / Q.questions.length) + '%"></i></div>' +
      '<div class="card big-card"><p class="quiz-q" style="text-align:center">' +
      esc(q.prompt) + "</p>" +
      (!asksGerman && target
        ? '<div style="text-align:center"><button class="glass-btn" id="quizSpeak" ' +
          'style="flex:none;padding:0 22px;display:inline-flex">' + icon("i-speaker") +
          "تلفظ</button></div>" : "") +
      quizOptionsHtml(q, Q.picked) +
      (Q.picked != null
        ? '<div class="quiz-feedback" aria-live="polite">' +
          (Q.picked === q.correctIndex ? "درست است! آفرین"
            : "پاسخ درست: " + esc(q.options[q.correctIndex])) +
          (target && target.beispiel
            ? '<div class="detail-ex">' + esc(target.beispiel) + "</div>" +
              (target.tarjomeh ? '<div class="detail-line">' + esc(target.tarjomeh) + "</div>" : "")
            : "") + "</div>" +
          '<button class="primary-btn" id="quizTabNext">سؤال بعدی</button>'
        : "") + "</div>";
  }
  el.innerHTML = html;
  Array.prototype.forEach.call(el.querySelectorAll("[data-qsec]"), function (b) {
    b.addEventListener("click", function () {
      buzz("tick");
      Q.secKey = b.getAttribute("data-qsec"); Q.groupId = null;
      Q.questions = null; Q.index = 0; Q.picked = null; Q.score = 0;
      renderQuizTab();
    });
  });
  Array.prototype.forEach.call(el.querySelectorAll("[data-qgroup]"), function (b) {
    b.addEventListener("click", function () {
      buzz("tick");
      Q.groupId = b.getAttribute("data-qgroup") || null;
      Q.questions = null; Q.index = 0; Q.picked = null; Q.score = 0;
      renderQuizTab();
    });
  });
  if ($("quizSpeak")) $("quizSpeak").addEventListener("click", function () {
    buzz("tick");
    var t = wordById(S.data, Q.questions[Q.index].wordId);
    if (t) speakWord(t);
  });
  if ($("quizTabAgain")) $("quizTabAgain").addEventListener("click", function () {
    buzz("press");
    Q.questions = null; Q.index = 0; Q.picked = null; Q.score = 0;
    renderQuizTab();
  });
  if ($("quizTabNext")) $("quizTabNext").addEventListener("click", function () {
    buzz("tick"); Q.index += 1; Q.picked = null; renderQuizTab();
  });
  bindQuizOptions(el, function (i) {
    if (Q.picked != null) return;
    var ok = i === q.correctIndex;
    Q.picked = i;
    if (ok) Q.score += 1;
    buzz(ok ? "correct" : "wrong");
    gradeAndSave(Q.secKey, q.wordId, ok);
    renderStats(); renderQuizTab();
  });
}
/* group/section quiz: full group, section cap 20, pass 80% completes group */
function startGroupQuiz(secKey, groupId, backNav) {
  var target = wordsOf(secKey, groupId);
  var maxQ = groupId ? Math.max(1, target.length) : 20;
  S.groupQuiz = { secKey: secKey, groupId: groupId,
    questions: buildQuiz(target, sectionOf(S.data, secKey).words, maxQ),
    index: 0, picked: null, score: 0, finished: false };
  go({ kind: "quiz", quizBackNav: backNav || { kind: "practice" } });
}
function renderGroupQuiz() {
  var el = $("page-groupquiz"), Q = S.groupQuiz;
  if (!Q || !Q.questions.length) {
    el.innerHTML = '<div class="card empty-box"><h3>برای این گروه آزمون ساخته نشد.</h3></div>';
    return;
  }
  var q = Q.questions[Q.index];
  if (!q) {
    var passed = Q.score >= Q.questions.length * PASS_RATIO;
    if (!Q.finished) {
      Q.finished = true;
      if (passed && Q.groupId) {
        completeGroup(S.store, Q.secKey, S.repo, Q.groupId);
        persist();
      }
    }
    el.innerHTML = '<div class="card empty-box">' + icon("i-trophy") + "<h3>" +
      (passed ? "درس کامل شد!" : "کمی دیگر تمرین کن") + "</h3><p>نتیجه: " +
      num(Q.score) + " از " + num(Q.questions.length) + "</p>" +
      (passed ? '<button class="primary-btn" id="gqNext">درس بعدی</button>' : "") +
      '<button class="primary-btn" id="gqAgain">' + icon("i-refresh") +
      "آزمون دوباره</button></div>";
    if ($("gqNext")) $("gqNext").addEventListener("click", function () {
      buzz("press");
      var next = groupsOf(Q.secKey).filter(function (g) { return !g.completed; })[0];
      if (next) go({ kind: "words", sectionKey: Q.secKey, groupId: next.id });
      else go({ kind: "home" });
    });
    $("gqAgain").addEventListener("click", function () {
      buzz("press");
      startGroupQuiz(Q.secKey, Q.groupId, S.nav.quizBackNav);
    });
    return;
  }
  el.innerHTML = '<h2 class="page-title">آزمون</h2>' +
    '<div class="quiz-meta"><span>سؤال ' + num(Q.index + 1) + "/" +
    num(Q.questions.length) + "</span><span>امتیاز " + num(Q.score) + "</span></div>" +
    '<div class="mini-bar" style="margin:10px 0 14px"><i style="width:' +
    (Q.index * 100 / Q.questions.length) + '%"></i></div>' +
    '<div class="card big-card"><p class="quiz-q" style="text-align:center">' +
    esc(q.prompt) + "</p>" + quizOptionsHtml(q, Q.picked) +
    (Q.picked != null
      ? '<div class="quiz-feedback">' +
        (Q.picked === q.correctIndex ? "درست است! آفرین"
          : "پاسخ درست: " + esc(q.options[q.correctIndex])) + "</div>" +
        '<button class="primary-btn" id="gqNextQ">پرسش بعدی</button>'
      : "") + "</div>";
  if ($("gqNextQ")) $("gqNextQ").addEventListener("click", function () {
    buzz("tick"); Q.index += 1; Q.picked = null; renderGroupQuiz();
  });
  bindQuizOptions(el, function (i) {
    if (Q.picked != null) return;
    var ok = i === q.correctIndex;
    Q.picked = i;
    if (ok) Q.score += 1;
    buzz(ok ? "correct" : "wrong");
    gradeAndSave(Q.secKey, q.wordId, ok);
    renderStats(); renderGroupQuiz();
  });
}

/* ================= progress ================= */
function goalSliderHtml(id) {
  return '<div class="slider-box"><input type="range" class="goal-slider" id="' + id +
    '" min="5" max="50" step="1" value="' + S.dailyGoal +
    '" aria-label="هدف روزانه، لغت در روز">' +
    '<div class="slider-labels"><span class="num">5</span><span class="num">50</span></div></div>';
}
function bindGoalSlider(id, onChange) {
  var slider = $(id);
  if (!slider) return;
  function paint() {
    slider.style.setProperty("--p", (Number(slider.value) - 5) / 45 * 100 + "%");
  }
  paint();
  var last = S.dailyGoal;
  slider.addEventListener("input", function () {
    paint();
    var v = Number(slider.value);
    if (v !== last) { last = v; buzz("tick"); }
    S.dailyGoal = v;
    Bridge.setPref("daily_goal", v);
    renderStats();
    if (onChange) onChange(v);
  });
  slider.addEventListener("change", function () {
    toast("هدف روزانه: " + slider.value + " لغت");
  });
}
function renderProgress() {
  var el = $("page-progress");
  var total = totalWords(), mastered = totalMastered(), known = totalStat("known");
  var learning = totalStat("learning"), familiar = totalStat("familiar");
  var pct = total ? known * 100 / total : 0;
  var dayNames = ["شنبه", "یکشنبه", "دوشنبه", "سه‌شنبه", "چهارشنبه", "پنجشنبه", "جمعه"];
  var week = [];
  for (var i = 6; i >= 0; i--) {
    var day = S.today - i, n = 0;
    Object.keys(S.store.sections).forEach(function (k) {
      n += S.store.sections[k].days[day] || 0;
    });
    var jsDay = new Date(civilFromDays(day)[0], civilFromDays(day)[1] - 1,
      civilFromDays(day)[2]).getDay(); /* 0=Sun..6=Sat */
    week.push({ n: n, label: i === 0 ? "امروز" : dayNames[(jsDay + 1) % 7], today: i === 0 });
  }
  var maxWeek = Math.max.apply(null, week.map(function (d) { return d.n; }).concat([1]));
  el.innerHTML = '<h2 class="page-title">پیشرفت</h2>' +
    '<p class="page-sub">هدف روزانه‌ات را تنظیم کن و روند هفته را ببین.</p>' +
    '<div class="stack">' +
    '<div class="card big-card"><div class="goal-value"><span class="num">' +
    pctText(known, total) + "</span></div><p>" +
    num(known) + " از " + num(total) + " لغت را یاد گرفتی</p>" +
    '<div class="progress-row"><div class="progress-track"><div class="progress-fill" ' +
    'style="width:' + pct + '%"></div></div></div>' +
    '<p style="margin-top:10px">' + num(appStreak()) + " روز پیاپی · " +
    num(totalStat("xp")) + " امتیاز · " + num(totalDue()) + " برای مرور</p>" +
    "<p>جدید " + num(total - learning - familiar - mastered) + " · در حال یادگیری " + num(learning) +
    " · آشنا " + num(familiar) + " · مسلط " + num(mastered) + "</p></div>" +
    '<div class="card big-card"><h3>رنگ تم</h3>' +
    "<p>رنگ گره فعلی، نوار پیشرفت و دکمه‌ها را عوض می‌کند.</p>" +
    '<div class="theme-dots">' + PALETTE.map(function (p) {
      return '<button class="theme-dot' + (p.id === S.themeId ? " selected" : "") +
        '" data-theme="' + p.id + '" aria-label="' + p.fa +
        '" style="background:linear-gradient(145deg,' + p.light + "," + p.dark + ')">' +
        (p.id === S.themeId ? icon("i-check") : "") + "</button>";
    }).join("") + "</div></div>" +
    '<div class="card big-card"><h3>هدف روزانه</h3><p>هر روز چند لغت تازه یاد می‌گیری؟</p>' +
    '<div class="goal-value"><span class="num" id="goalValue">' + S.dailyGoal +
    "</span><span>لغت در روز</span></div>" + goalSliderHtml("goalSlider") +
    '<p style="margin-top:8px">امروز ' + num(newToday()) + " واژه‌ی تازه شروع کرده‌ای.</p>" +
    '<div class="mini-bar"><i style="width:' +
    (S.dailyGoal ? Math.min(100, newToday() * 100 / S.dailyGoal) : 0) + '%"></i></div></div>' +
    '<div class="grid-2">' +
    '<div class="card mini-stat">' + icon("i-flame") + '<div class="v num">' +
      appStreak() + '</div><div class="l">روز پیاپی</div></div>' +
    '<div class="card mini-stat">' + icon("i-gem") + '<div class="v num">' +
      totalStat("xp") + '</div><div class="l">امتیاز</div></div>' +
    '<div class="card mini-stat">' + icon("i-book") + '<div class="v num">' +
      known + "/" + total + '</div><div class="l">لغت یادگرفته‌شده</div></div>' +
    '<div class="card mini-stat">' + icon("i-target") + '<div class="v num">' +
      newToday() + "/" + S.dailyGoal + '</div><div class="l">هدف امروز</div></div></div>' +
    '<div class="card big-card"><h3>این هفته</h3><div class="week">' +
    week.map(function (d) {
      return '<div class="day' + (d.today ? " today" : "") + '"><i style="height:' +
        Math.max(7, Math.round(d.n * 72 / maxWeek)) + 'px"></i><span>' + d.label +
        "</span></div>";
    }).join("") + "</div></div>" +
    '<div class="card big-card"><h3>پیشرفت درس‌ها</h3>' +
    sectionsInfo().map(function (sec, i) {
      var p = sec.wordCount ? Math.round(sec.known * 100 / sec.wordCount) : 0;
      return '<div style="display:flex;align-items:center;gap:12px;margin-top:12px">' +
        '<span class="sec-tag" style="background:linear-gradient(145deg,' +
        PALETTE[i % PALETTE.length].light + "," + PALETTE[i % PALETTE.length].dark +
        ');font-size:15px;padding:4px 11px">' + sec.key.toUpperCase() + "</span>" +
        '<span class="mini-bar" style="flex:1;margin:0"><i style="width:' + p + '%"></i></span>' +
        '<span class="num" style="font-weight:800;min-width:42px;text-align:left">' +
        p + "%</span></div>";
    }).join("") + "</div>" +
    '<div class="card big-card"><h3>صدای تلفظ</h3><p>صدای آلمانی، واضح و با سرعت انسانی.</p>' +
    '<button class="primary-btn" id="testVoice">' + icon("i-speaker") +
    "آزمایش صدا</button></div>" +
    '<div class="card big-card"><h3>پشتیبان پیشرفت</h3>' +
    "<p>پیشرفت روی همین دستگاه ذخیره می‌شود. برای نگه‌داشتنش فایل پشتیبان بگیر.</p>" +
    '<div class="lesson-actions">' +
    '<button class="glass-btn" id="exportBtn">' + icon("i-download") + "خروجی پشتیبان</button>" +
    '<button class="glass-btn" id="importBtn">' + icon("i-upload") + "وارد کردن</button>" +
    "</div></div>" +
    '<button class="card row-card" id="devCard"><span class="grow">' +
    '<span class="row-title"><span class="latin">Developer</span></span>' +
    '<span class="row-sub" style="display:block"><span class="latin">' +
    "github.com/MagnetiteDEV/deweg-android</span></span></span>" +
    '<span class="row-chev">' + icon("i-chev") + "</span></button>" +
    '<button class="glass-btn danger-btn" id="clearBtn" style="width:100%">' +
    icon("i-trash") + "پاک کردن پیشرفت</button></div>";
  bindGoalSlider("goalSlider", function (v) { $("goalValue").textContent = String(v); });
  Array.prototype.forEach.call(el.querySelectorAll("[data-theme]"), function (b) {
    b.addEventListener("click", function () {
      buzz("tick");
      S.themeId = b.getAttribute("data-theme");
      Bridge.setPref("theme", S.themeId);
      applyTheme(); renderProgress();
    });
  });
  $("testVoice").addEventListener("click", function () {
    buzz("tick"); Bridge.speak("Guten Tag, wie geht es dir?");
  });
  $("exportBtn").addEventListener("click", exportBackup);
  $("importBtn").addEventListener("click", function () { buzz("press"); openSheet("backup"); });
  $("devCard").addEventListener("click", function () {
    buzz("press"); Bridge.openUrl("https://github.com/MagnetiteDEV/deweg-android");
  });
  $("clearBtn").addEventListener("click", function () {
    if ($("clearBtn").getAttribute("data-confirm") === "1") {
      buzz("wrong");
      S.store = emptyStore();
      persist();
      S.quizTab = null; S.review = null;
      renderStats(); renderProgress();
      toast("پیشرفت پاک شد");
    } else {
      buzz("press");
      $("clearBtn").setAttribute("data-confirm", "1");
      $("clearBtn").innerHTML = icon("i-trash") + "همهٔ پیشرفت پاک شود؟ دوباره بزن";
      setTimeout(function () { if ($("clearBtn")) renderProgress(); }, 4000);
    }
  });
}

/* ================= settings + backup sheets ================= */
function switchRowHtml(iconName, label, id, checked) {
  return '<div class="switch-row" style="padding-inline:2px">' + icon(iconName) +
    "<span>" + label + '</span><span class="spacer"></span>' +
    '<button class="ios-switch" id="' + id + '" role="switch" aria-checked="' +
    (checked ? "true" : "false") + '" aria-label="' + label + '"></button></div>';
}
function renderSettings() {
  $("sheetSettings").innerHTML =
    '<div style="display:flex;justify-content:space-between;align-items:center;padding:4px 2px">' +
    '<span style="font-weight:800;font-size:16.5px">هدف روزانه</span>' +
    '<span style="color:var(--accent-light);font-weight:800"><span class="num" ' +
    'id="settingsGoalValue">' + S.dailyGoal + "</span> واژه در روز</span></div>" +
    goalSliderHtml("settingsGoalSlider") +
    switchRowHtml("i-speaker", "تلفظ خودکار", "autoSpeakSwitch", S.autoSpeak) +
    '<p class="muted-note">با باز شدن هر فلش‌کارت، تلفظ آلمانی پخش می‌شود.</p>' +
    '<div class="switch-row" style="padding-inline:2px">' + icon("i-vibrate") +
    '<span>لرزش</span><span class="spacer"></span>' +
    '<button class="ios-switch haptic-switch" role="switch" aria-checked="' +
    (S.haptic ? "true" : "false") + '" aria-label="لرزش"></button></div>' +
    switchRowHtml("i-sun", "تم روشن", "themeSwitch", S.light) +
    repoSwitcherHtml() +
    '<button class="primary-btn" id="settingsBackup">' + icon("i-download") +
    "پشتیبان‌گیری پیشرفت</button>";
  bindGoalSlider("settingsGoalSlider", function (v) {
    $("settingsGoalValue").textContent = String(v);
  });
  $("autoSpeakSwitch").addEventListener("click", function () {
    S.autoSpeak = !S.autoSpeak;
    Bridge.setPref("auto_speak", S.autoSpeak);
    this.setAttribute("aria-checked", S.autoSpeak ? "true" : "false");
    buzz("tick");
    toast(S.autoSpeak ? "تلفظ خودکار روشن شد" : "تلفظ خودکار خاموش شد");
  });
  $("themeSwitch").addEventListener("click", function () {
    buzz("tick");
    S.light = !S.light;
    Bridge.setPref("light_mode", S.light);
    applyTheme();
  });
  bindHapticSwitches($("sheetSettings"));
  bindRepoSwitcher($("sheetSettings"));
  $("settingsBackup").addEventListener("click", function () {
    buzz("press"); openSheet("backup");
  });
}
function exportBackup() {
  buzz("press");
  var text = Bridge.readProgress();
  if (!text || !text.trim()) text = storeToJson(S.store);
  if (Bridge.copy(text)) toast("پیشرفت در حافظه کپی شد");
  else toast("کپی نشد؛ از کادر پشتیبان‌گیری استفاده کن");
  return text;
}
function importBackupText(text) {
  if (!text || !text.trim()) { toast("چیزی در حافظه نیست"); return false; }
  if (text.trim().charAt(0) !== "{") { toast("فایل پشتیبان معتبر نیست"); return false; }
  var parsed = storeTryParse(text);
  if (!parsed) { toast("فایل پشتیبان معتبر نیست"); return false; }
  S.store = parsed;
  S.storeParseOk = true;
  persist();
  S.quizTab = null; S.review = null;
  renderStats();
  toast("پیشرفت بازیابی شد");
  return true;
}
function renderBackup() {
  $("sheetBackup").innerHTML =
    '<p class="muted-note" style="margin:0 2px 12px">خروجی، پیشرفت را در حافظه کپی ' +
    "می‌کند. برای وارد کردن، متن پشتیبان را بچسبان یا از حافظه بخوان.</p>" +
    '<textarea class="backup-area" id="backupText" dir="ltr" ' +
    'placeholder="{\"v\":3,...}"></textarea>' +
    '<div class="lesson-actions">' +
    '<button class="glass-btn" id="backupExport">' + icon("i-download") + "خروجی پشتیبان</button>" +
    '<button class="glass-btn" id="backupImport">' + icon("i-upload") + "وارد کردن</button></div>" +
    '<button class="primary-btn" id="backupFromClipboard">خواندن از حافظه و وارد کردن</button>';
  $("backupExport").addEventListener("click", function () {
    $("backupText").value = exportBackup();
  });
  $("backupImport").addEventListener("click", function () {
    buzz("press");
    if (importBackupText($("backupText").value)) { closeSheet(); go({ kind: S.nav.kind, sectionKey: S.nav.sectionKey, groupId: S.nav.groupId }); }
  });
  $("backupFromClipboard").addEventListener("click", function () {
    buzz("press");
    var text = Bridge.clipboard();
    $("backupText").value = text;
    if (importBackupText(text)) { closeSheet(); go({ kind: "progress" }); }
  });
}
function bindHapticSwitches(root) {
  Array.prototype.forEach.call(root.querySelectorAll(".haptic-switch"), function (s) {
    if (s.getAttribute("data-bound")) return;
    s.setAttribute("data-bound", "1");
    s.addEventListener("click", function () {
      S.haptic = !S.haptic;
      Bridge.setPref("haptic_enabled", S.haptic);
      syncHapticSwitches();
      if (S.haptic) buzz("press");
      toast(S.haptic ? "لرزش روشن شد" : "لرزش خاموش شد");
    });
  });
}

var RENDER = {
  home: renderHome, learn: renderLearn, practice: renderPractice,
  quiztab: renderQuizTab, progress: renderProgress, groups: renderGroups,
  words: renderWords, cards: renderCards, quiz: renderGroupQuiz, review: renderReview
};

/* ================= init ================= */
function init() {
  /* index.html still carries the preview's demo markup. Its duplicate ids
     (flashCard, flashKnow, ...) stole the event bindings of real cards. */
  Object.keys(PAGE_OF).forEach(function (k) { var el = $(PAGE_OF[k]); if (el) el.innerHTML = ""; });
  var repoPref = Bridge.getPref("repository");
  S.repo = repoPref === "starten-wir" ? "starten-wir" : "current";
  var goalPref = Bridge.getPref("daily_goal");
  S.dailyGoal = typeof goalPref === "number" ? Math.round(goalPref) : 20;
  S.autoSpeak = Bridge.getPref("auto_speak") === true;
  var hapticPref = Bridge.getPref("haptic_enabled");
  S.haptic = typeof hapticPref === "boolean" ? hapticPref : true;
  var themePref = Bridge.getPref("theme");
  S.themeId = typeof themePref === "string" ? themePref : "blue";
  S.light = Bridge.getPref("light_mode") === true;

  var progressText = Bridge.readProgress();
  var parsed = storeTryParse(progressText);
  if (parsed) { S.store = parsed; S.storeParseOk = true; }
  else {
    /* Unparseable file: show empty, but never overwrite it until the
       user explicitly grades / imports / clears (Flutter behaviour). */
    S.store = emptyStore(); S.storeParseOk = false;
  }
  S.data = loadRepo(S.repo);

  applyTheme();
  syncHapticSwitches();
  bindHapticSwitches(document);

  Array.prototype.forEach.call(document.querySelectorAll(".dock-btn"), function (b) {
    b.addEventListener("click", function () {
      buzz("press"); goTab(b.getAttribute("data-tab"));
    });
  });
  $("menuBtn").addEventListener("click", function () { buzz("press"); openDrawer(); });
  $("drawerClose").addEventListener("click", function () { buzz("tick"); closeDrawer(); });
  $("scrim").addEventListener("click", closeDrawer);
  Array.prototype.forEach.call(document.querySelectorAll("[data-menu-tab]"), function (b) {
    b.addEventListener("click", function () {
      buzz("press");
      closeDrawer();
      if (b.textContent.trim() === "مرور امروز") { S.review = null; go({ kind: "review" }); }
      else goTab(b.getAttribute("data-menu-tab"));
    });
  });
  $("themeBtn").addEventListener("click", function () {
    buzz("tick");
    S.light = !S.light;
    Bridge.setPref("light_mode", S.light);
    applyTheme();
  });
  $("sheetClose").addEventListener("click", function () { buzz("tick"); closeSheet(); });
  $("sheetScrim").addEventListener("click", closeSheet);
  if ($("backupBtn")) $("backupBtn").addEventListener("click", function () {
    buzz("press"); closeDrawer(); openSheet("backup");
  });
  if ($("settingsBtn")) $("settingsBtn").addEventListener("click", function () {
    buzz("press"); closeDrawer(); openSheet("settings");
  });
  var dev = document.querySelector(".dev-link");
  if (dev) dev.addEventListener("click", function (ev) {
    ev.preventDefault(); buzz("press");
    Bridge.openUrl("https://github.com/MagnetiteDEV/deweg-android");
  });

  go({ kind: "home" });
  if (!S.storeParseOk) toast("فایل پیشرفت خوانا نیست؛ تا وقتی تمرین نکنی دست نمی‌خورد");
}
if (typeof document === "undefined") { /* node logic tests */ }
else if (document.readyState === "loading")
  document.addEventListener("DOMContentLoaded", init);
else init();

/* exposed for local logic tests (node) */
if (typeof module !== "undefined" && module.exports) {
  module.exports = { grade: grade, storeToJson: storeToJson, storeTryParse: storeTryParse,
    emptyStore: emptyStore, buildQuiz: buildQuiz, formatDay: formatDay, parseDay: parseDay,
    completeGroup: completeGroup, isGroupCompleted: isGroupCompleted, dueWords: dueWords,
    displayExtraOf: displayExtraOf, speechText: speechText,
    toggleKnown: toggleKnown, isKnown: isKnown, fold: fold };
}
})();
