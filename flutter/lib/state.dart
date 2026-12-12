// App state + navigation. One controller owns the word-bank data, the
// progress store (progress.json in filesDir, schema-identical to the
// previous builds), legacy prefs (deweg_prefs) and the current screen.
import 'dart:async';
import 'dart:io';

import 'package:flutter/widgets.dart';

import 'core.dart';
import 'platform.dart';

const String kRepoCurrent = 'current';
const String kRepoStartenWir = 'starten-wir';
const double kPassRatio = 0.8;

enum ScreenKind {
  home,
  learn,
  practice,
  progress,
  groups,
  words,
  cards,
  quiz,
  review,
  quizTab,
}

class NavState {
  NavState(this.kind);
  ScreenKind kind;
  String? sectionKey;
  String? groupId;
  // Cards payload.
  String cardsTitle = '';
  String cardsSec = '';
  List<Word> cardsItems = <Word>[];
  ScreenKind cardsBack = ScreenKind.home;
  String? cardsSectionKey;
  String? cardsGroupId;
  // Quiz payload.
  String quizSec = '';
  String quizGroupId = '';
  ScreenKind quizBack = ScreenKind.home;

  ScreenKind get tab {
    switch (kind) {
      case ScreenKind.home:
        return ScreenKind.home;
      case ScreenKind.learn:
      case ScreenKind.groups:
      case ScreenKind.words:
        return ScreenKind.learn;
      case ScreenKind.practice:
      case ScreenKind.cards:
      case ScreenKind.quiz:
      case ScreenKind.review:
        return ScreenKind.practice;
      case ScreenKind.quizTab:
        return ScreenKind.quizTab;
      case ScreenKind.progress:
        return ScreenKind.progress;
    }
  }
}

class SecInfo {
  SecInfo(this.section, this.stats, this.streak);
  final Section section;
  final Stats stats;
  final int streak;
  String get key => section.key;
  String get title => section.title;
  int get wordCount => stats.total;
  int get groupCount => section.groups.length;
  int get due => stats.due;
  int get mastered => stats.mastered;
}

class GrpInfo {
  GrpInfo(this.group, this.mastered, this.total, this.completed);
  final Group group;
  final int mastered;
  final int total;
  final bool completed;
  String get id => group.id;
}

String groupTitle(Group g, String repo) {
  if (repo != kRepoStartenWir) return g.fa.isNotEmpty ? g.fa : g.de;
  final int? num = int.tryParse(g.id);
  if (num == null) return g.de;
  String name = g.de;
  if (name.startsWith(g.id)) name = name.substring(g.id.length).trim();
  return 'لکسیون $num: $name';
}

class AppController extends ChangeNotifier {
  bool loading = true;
  String? initError;
  RepoData? data;
  Store store = Store();
  String repo = kRepoCurrent;
  int dailyGoal = 20;
  bool autoSpeak = false;
  bool hapticEnabled = true;
  String themeId = 'blue';
  int today = epochDayOf(DateTime.now());
  NavState nav = NavState(ScreenKind.home);
  bool drawerOpen = false;
  bool sheetOpen = false;

  String? toastMessage;
  String? toastActionLabel;
  VoidCallback? toastAction;
  int _toastSeq = 0;
  Timer? _toastTimer;

  String _filesDir = '';
  Future<void> _saveChain = Future<void>.value();

  File get _storeFile => File('$_filesDir/progress.json');

  Future<void> init() async {
    // Never hang silently: a failure or a >10s stall surfaces a visible
    // error state with retry instead of an endless loading/black screen.
    loading = true;
    initError = null;
    notifyListeners();
    try {
      await _init().timeout(const Duration(seconds: 10));
      initError = null;
    } catch (e) {
      if (data == null) initError = '$e';
    } finally {
      if (loading) {
        loading = false;
        notifyListeners();
      }
    }
  }

  void retryInit() {
    init();
  }

  Future<void> _init() async {
    _filesDir = await PlatformBridge.filesDir();
    Map<String, dynamic> prefs;
    try {
      prefs = await PlatformBridge.prefs();
    } catch (_) {
      prefs = <String, dynamic>{};
    }
    // Type-tolerant reads: legacy prefs with unexpected value types
    // must not abort startup.
    final Object? repoPref = prefs['repository'];
    repo = repoPref is String ? repoPref : kRepoCurrent;
    if (repo != kRepoStartenWir) repo = kRepoCurrent;
    final Object? goalPref = prefs['daily_goal'];
    dailyGoal = goalPref is num ? goalPref.toInt() : 20;
    final Object? speakPref = prefs['auto_speak'];
    autoSpeak = speakPref is bool ? speakPref : false;
    final Object? hapticPref = prefs['haptic_enabled'];
    hapticEnabled = hapticPref is bool ? hapticPref : true;
    Haptics.enabled = hapticEnabled;
    final Object? themePref = prefs['theme'];
    themeId = themePref is String ? themePref : 'blue';

    // Progress: same file, same schema. A suspicious file is backed up
    // before any save can overwrite it; an unparseable store is kept
    // read-only in memory (empty display) but never overwritten until
    // the user grades/imports/clears explicitly.
    try {
      if (await _storeFile.exists()) {
        final String text = await _storeFile.readAsString();
        if (text.trim().isNotEmpty && !text.trimLeft().startsWith('{')) {
          await File('$_filesDir/progress.json.bak').writeAsString(text);
        }
        store = Store.tryParse(text) ?? Store();
      }
    } catch (_) {
      store = Store();
    }
    data = await loadRepo(repo);
    loading = false;
    notifyListeners();
  }

  void refreshToday() {
    final int t = epochDayOf(DateTime.now());
    if (t != today) {
      today = t;
      notifyListeners();
    }
  }

  // ---- derived data ----
  List<SecInfo> get sections {
    final RepoData? d = data;
    if (d == null) return <SecInfo>[];
    return d.sections
        .map(
          (Section s) => SecInfo(
            s,
            sectionStats(d, store, s.key, today),
            streakOf(store, s.key, today),
          ),
        )
        .toList();
  }

  SecInfo? secInfo(String key) {
    for (final SecInfo s in sections) {
      if (s.key == key) return s;
    }
    return null;
  }

  List<GrpInfo> groupsOf(String secKey) {
    final RepoData? d = data;
    if (d == null) return <GrpInfo>[];
    return d.section(secKey).groups.map((Group g) {
      final (int mastered, int total) = groupProgress(d, store, secKey, g.id);
      return GrpInfo(
        g,
        mastered,
        total,
        store.isGroupCompleted(secKey, repo, g.id),
      );
    }).toList();
  }

  GrpInfo? grpInfo(String secKey, String groupId) {
    for (final GrpInfo g in groupsOf(secKey)) {
      if (g.id == groupId) return g;
    }
    return null;
  }

  List<Word> wordsOf(String secKey, String groupId) {
    final RepoData? d = data;
    if (d == null) return <Word>[];
    return d
        .section(secKey)
        .words
        .where((Word w) => groupId.isEmpty || w.group == groupId)
        .toList();
  }

  int get totalDue =>
      sections.fold<int>(0, (int a, SecInfo s) => a + s.due);
  int get totalMastered =>
      sections.fold<int>(0, (int a, SecInfo s) => a + s.mastered);
  int get totalWords =>
      sections.fold<int>(0, (int a, SecInfo s) => a + s.wordCount);
  int get streak => sections.fold<int>(
        0,
        (int a, SecInfo s) => s.streak > a ? s.streak : a,
      );
  int get xp => totalMastered * 10;

  int get doneToday {
    int n = 0;
    for (final SectionStore st in store.sections.values) {
      n += st.days[today] ?? 0;
    }
    return n;
  }

  Set<String> learnedIds(String secKey) {
    final SectionStore? st = store.sections[secKey];
    if (st == null) return <String>{};
    final Set<String> ids = <String>{};
    st.cards.forEach((String id, CardState c) {
      if (c.correct > 0 || c.mastered) ids.add(id);
    });
    return ids;
  }

  // ---- persistence ----
  void _persist() {
    final String json = store.toJsonString();
    _saveChain = _saveChain.then((_) async {
      try {
        final File tmp = File('$_filesDir/progress.json.tmp');
        await tmp.writeAsString(json, flush: true);
        try {
          await tmp.rename(_storeFile.path);
        } catch (_) {
          await _storeFile.writeAsString(json, flush: true);
          if (await tmp.exists()) await tmp.delete();
        }
      } catch (_) {
        // Disk errors must never crash learning; next grade retries.
      }
    });
  }

  void grade(String sec, String wordId, bool correct) {
    store.grade(sec, wordId, correct, today);
    _persist();
    notifyListeners();
  }

  void completeGroup(String sec, String groupId) {
    if (groupId.isEmpty) return;
    store.completeGroup(sec, repo, groupId);
    _persist();
    notifyListeners();
  }

  // ---- prefs ----
  void setDailyGoal(int value) {
    dailyGoal = value;
    PlatformBridge.setPref('daily_goal', value);
    notifyListeners();
  }

  void setAutoSpeak(bool value) {
    autoSpeak = value;
    PlatformBridge.setPref('auto_speak', value);
    notifyListeners();
  }

  void setHapticEnabled(bool value) {
    hapticEnabled = value;
    Haptics.enabled = value;
    PlatformBridge.setPref('haptic_enabled', value);
    notifyListeners();
    if (value) Haptics.demo();
  }

  void setTheme(String id) {
    themeId = id;
    PlatformBridge.setPref('theme', id);
    notifyListeners();
  }

  Future<void> switchRepo(String next, {bool showUndo = true}) async {
    if (next == repo) return;
    final String prev = repo;
    repo = next;
    loading = true;
    nav = NavState(ScreenKind.home);
    notifyListeners();
    PlatformBridge.setPref('repository', next);
    data = await loadRepo(next);
    loading = false;
    notifyListeners();
    if (showUndo) {
      showToast(
        'مخزن عوض شد',
        actionLabel: 'بازگردانی',
        action: () => switchRepo(prev, showUndo: false),
      );
    }
  }

  // ---- backup ----
  Future<String> exportText() async {
    try {
      if (await _storeFile.exists()) return await _storeFile.readAsString();
    } catch (_) {}
    return '';
  }

  bool importText(String text) {
    final Store? parsed = Store.tryParse(text);
    if (parsed == null) return false;
    store = parsed;
    _persist();
    notifyListeners();
    return true;
  }

  void clearProgress() {
    store = Store();
    _persist();
    notifyListeners();
  }

  // ---- navigation / overlays ----
  void go(NavState next) {
    nav = next;
    notifyListeners();
  }

  void goTab(ScreenKind kind) => go(NavState(kind));

  void back() {
    final NavState n = nav;
    switch (n.kind) {
      case ScreenKind.groups:
        go(NavState(ScreenKind.learn));
        break;
      case ScreenKind.words:
        go(NavState(ScreenKind.groups)..sectionKey = n.sectionKey);
        break;
      case ScreenKind.cards:
        if (n.cardsBack == ScreenKind.words) {
          go(
            NavState(ScreenKind.words)
              ..sectionKey = n.cardsSectionKey
              ..groupId = n.cardsGroupId,
          );
        } else {
          go(NavState(n.cardsBack));
        }
        break;
      case ScreenKind.quiz:
        go(NavState(n.quizBack));
        break;
      case ScreenKind.review:
        go(NavState(ScreenKind.practice));
        break;
      case ScreenKind.learn:
      case ScreenKind.practice:
      case ScreenKind.progress:
      case ScreenKind.quizTab:
        go(NavState(ScreenKind.home));
        break;
      case ScreenKind.home:
        break;
    }
  }

  void setDrawer(bool open) {
    drawerOpen = open;
    notifyListeners();
  }

  void setSheet(bool open) {
    sheetOpen = open;
    notifyListeners();
  }

  void showToast(String message, {String? actionLabel, VoidCallback? action}) {
    _toastSeq++;
    final int seq = _toastSeq;
    toastMessage = message;
    toastActionLabel = actionLabel;
    toastAction = action;
    notifyListeners();
    _toastTimer?.cancel();
    _toastTimer = Timer(const Duration(seconds: 4), () {
      if (_toastSeq == seq) {
        toastMessage = null;
        toastActionLabel = null;
        toastAction = null;
        notifyListeners();
      }
    });
  }

  void dismissToast() {
    _toastTimer?.cancel();
    toastMessage = null;
    toastActionLabel = null;
    toastAction = null;
    notifyListeners();
  }

  void speak(String text) {
    PlatformBridge.speak(text).then((_) {}, onError: (Object _) {});
  }
}
