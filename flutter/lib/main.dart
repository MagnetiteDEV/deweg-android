// DEweg — native Flutter build. iOS-style glass UI with real
// BackdropFilter blur, exactly matching the approved preview. No
// Material, no Cupertino chrome, no ripple: WidgetsApp shell with
// fully custom components (see widgets.dart).
import 'dart:ui' as ui;

import 'package:flutter/services.dart';
import 'package:flutter/widgets.dart';

import 'icons.dart';
import 'platform.dart';
import 'screens.dart';
import 'state.dart';
import 'widgets.dart';

void main() {
  WidgetsFlutterBinding.ensureInitialized();
  // Safety net: a build/runtime failure must NEVER present as a silent
  // black screen in release. Show the error text on screen instead.
  ErrorWidget.builder = (FlutterErrorDetails details) {
    return Directionality(
      textDirection: TextDirection.ltr,
      child: ColoredBox(
        color: const Color(0xFF1A0505),
        child: Padding(
          padding: const EdgeInsets.all(24),
          child: Center(
            child: Text(
              'DEweg error:\n${details.exceptionAsString()}',
              style: const TextStyle(color: Color(0xFFFFB3B3), fontSize: 14),
            ),
          ),
        ),
      ),
    );
  };
  FlutterError.onError = (FlutterErrorDetails details) {
    FlutterError.presentError(details);
  };
  ui.PlatformDispatcher.instance.onError = (Object error, StackTrace stack) {
    // Swallow after logging: an uncaught async error must not kill the
    // first frame or leave a black window.
    // ignore: avoid_print
    print('DEweg uncaught: $error');
    return true;
  };
  SystemChrome.setSystemUIOverlayStyle(
    const SystemUiOverlayStyle(
      statusBarColor: Color(0x00000000),
      statusBarIconBrightness: Brightness.light,
      systemNavigationBarColor: Color(0xFF000000),
      systemNavigationBarIconBrightness: Brightness.light,
    ),
  );
  runApp(const DewegApp());
}

class DewegApp extends StatefulWidget {
  const DewegApp({super.key});

  @override
  State<DewegApp> createState() => _DewegAppState();
}

class _DewegAppState extends State<DewegApp> with WidgetsBindingObserver {
  final AppController _c = AppController();

  @override
  void initState() {
    super.initState();
    WidgetsBinding.instance.addObserver(this);
    _c.init();
  }

  @override
  void dispose() {
    WidgetsBinding.instance.removeObserver(this);
    _c.dispose();
    super.dispose();
  }

  @override
  void didChangeAppLifecycleState(AppLifecycleState state) {
    if (state == AppLifecycleState.resumed) _c.refreshToday();
  }

  @override
  Widget build(BuildContext context) {
    return WidgetsApp(
      title: 'DEweg',
      color: kBlack,
      debugShowCheckedModeBanner: false,
      // Required whenever `home` is set: tells the Navigator how to
      // build the first route.
      pageRouteBuilder: <T>(RouteSettings settings, WidgetBuilder builder) {
        return PageRouteBuilder<T>(
          settings: settings,
          pageBuilder: (BuildContext context, Animation<double> a,
                  Animation<double> b) =>
              builder(context),
        );
      },
      builder: (BuildContext context, Widget? child) {
        return Directionality(
          textDirection: TextDirection.rtl,
          child: child ?? const SizedBox.shrink(),
        );
      },
      home: AnimatedBuilder(
        animation: _c,
        builder: (BuildContext context, Widget? _) => _Shell(c: _c),
      ),
    );
  }
}

class _Shell extends StatelessWidget {
  const _Shell({required this.c});
  final AppController c;

  @override
  Widget build(BuildContext context) {
    final PlateColor accent = accentOf(c);
    return PopScope(
      canPop: c.nav.kind == ScreenKind.home && !c.drawerOpen && !c.sheetOpen,
      onPopInvokedWithResult: (bool didPop, Object? result) {
        if (didPop) return;
        if (c.drawerOpen) {
          c.setDrawer(false);
        } else if (c.sheetOpen) {
          c.setSheet(false);
        } else if (c.nav.kind != ScreenKind.home) {
          c.back();
        }
      },
      child: ColoredBox(
        color: kBlack,
        child: Stack(
          children: <Widget>[
            if (c.loading)
              Center(
                child: Column(
                  mainAxisSize: MainAxisSize.min,
                  children: <Widget>[
                    IosSpinner(accent: accent),
                    const SizedBox(height: 12),
                    Text('در حال بارگذاری…',
                        style: faStyle(color: kMuted)),
                  ],
                ),
              )
            else if (c.initError != null && c.data == null)
              Center(
                child: Padding(
                  padding: const EdgeInsets.all(24),
                  child: Column(
                    mainAxisSize: MainAxisSize.min,
                    children: <Widget>[
                      Text('بارگذاری انجام نشد',
                          style: faStyle(size: 18, weight: FontWeight.w700)),
                      const SizedBox(height: 8),
                      Directionality(
                        textDirection: TextDirection.ltr,
                        child: Text(
                          c.initError!,
                          textAlign: TextAlign.center,
                          style: latinStyle(size: 13, color: kMuted),
                        ),
                      ),
                      const SizedBox(height: 16),
                      PressScale(
                        onTap: c.retryInit,
                        child: GlassBox(
                          radius: 16,
                          padding: const EdgeInsets.symmetric(
                              horizontal: 24, vertical: 12),
                          child: Text('تلاش مجدد',
                              style:
                                  faStyle(size: 16, weight: FontWeight.w700)),
                        ),
                      ),
                    ],
                  ),
                ),
              )
            else
              Column(
                children: <Widget>[
                  _Header(c: c),
                  Expanded(child: _body()),
                ],
              ),
            if (!c.loading && !(c.initError != null && c.data == null))
              ...<Widget>[
              Positioned(
                left: 0,
                right: 0,
                bottom: 0,
                child: SafeArea(
                  top: false,
                  child: Padding(
                    padding: const EdgeInsets.only(bottom: 12),
                    child: Center(child: _Dock(c: c)),
                  ),
                ),
              ),
              if (c.toastMessage != null)
                Positioned(
                  left: 16,
                  right: 16,
                  bottom: 104,
                  child: SafeArea(
                    top: false,
                    child: _Toast(c: c),
                  ),
                ),
              _Sheet(c: c),
              _Drawer(c: c),
            ],
          ],
        ),
      ),
    );
  }

  Widget _body() {
    switch (c.nav.kind) {
      case ScreenKind.home:
        return HomeScreen(c: c);
      case ScreenKind.learn:
        return LearnScreen(c: c);
      case ScreenKind.practice:
        return PracticeScreen(c: c);
      case ScreenKind.progress:
        return ProgressScreen(c: c);
      case ScreenKind.groups:
        return GroupsScreen(c: c, secKey: c.nav.sectionKey ?? 'a1');
      case ScreenKind.words:
        return WordsScreen(
          c: c,
          secKey: c.nav.sectionKey ?? 'a1',
          groupId: c.nav.groupId ?? '',
        );
      case ScreenKind.cards:
        return CardsScreen(c: c);
      case ScreenKind.quiz:
        return QuizScreen(c: c);
      case ScreenKind.review:
        return ReviewScreen(c: c);
      case ScreenKind.quizTab:
        return QuizTabScreen(c: c);
    }
  }
}

class _Header extends StatelessWidget {
  const _Header({required this.c});
  final AppController c;

  @override
  Widget build(BuildContext context) {
    final bool isHome = c.nav.kind == ScreenKind.home;
    return Container(
      decoration: const BoxDecoration(
        gradient: LinearGradient(
          begin: Alignment.topCenter,
          end: Alignment.bottomCenter,
          stops: <double>[0, 0.78, 1],
          colors: <Color>[
            Color(0xFF000000),
            Color(0xFF000000),
            Color(0x00000000),
          ],
        ),
      ),
      child: SafeArea(
        bottom: false,
        child: Padding(
          padding: const EdgeInsets.symmetric(horizontal: 12, vertical: 8),
          child: Column(
            children: <Widget>[
              SizedBox(
                height: 52,
                child: Row(
                  children: <Widget>[
                    RoundGlassButton(
                      icon: isHome ? PwaIcons.menu : PwaIcons.arrowBack,
                      onTap: () {
                        if (isHome) {
                          c.setDrawer(true);
                        } else {
                          c.back();
                        }
                      },
                    ),
                    Expanded(
                      child: Center(
                        child: Directionality(
                          textDirection: TextDirection.ltr,
                          child: Text(
                            'DEweg',
                            style: latinStyle(
                              size: 18,
                              weight: FontWeight.w600,
                              letterSpacing: 0.18,
                            ),
                          ),
                        ),
                      ),
                    ),
                    RoundGlassButton(
                      icon: PwaIcons.gear,
                      onTap: () => c.setSheet(true),
                    ),
                  ],
                ),
              ),
              const SizedBox(height: 8),
              _StatsPill(c: c),
            ],
          ),
        ),
      ),
    );
  }
}

class _StatsPill extends StatelessWidget {
  const _StatsPill({required this.c});
  final AppController c;

  @override
  Widget build(BuildContext context) {
    final int pct =
        c.totalWords > 0 ? c.totalMastered * 100 ~/ c.totalWords : 0;
    Widget item(String icon, String text) {
      return Row(
        mainAxisSize: MainAxisSize.min,
        children: <Widget>[
          Text(text, style: latinStyle(size: 18, weight: FontWeight.w700)),
          const SizedBox(width: 6),
          PwaIcon(icon, size: 22),
        ],
      );
    }

    return GlassBox(
      radius: 28,
      color: kCharcoal.withValues(alpha: 0.65),
      blur: 24,
      padding: const EdgeInsets.symmetric(horizontal: 20, vertical: 13),
      child: Row(
        mainAxisAlignment: MainAxisAlignment.spaceBetween,
        children: <Widget>[
          item(PwaIcons.trophy, '$pct%'),
          item(PwaIcons.target, '${c.doneToday}/${c.dailyGoal}'),
          item(PwaIcons.gem, '${c.xp}'),
          item(PwaIcons.flame, '${c.streak}'),
        ],
      ),
    );
  }
}

class _Dock extends StatelessWidget {
  const _Dock({required this.c});
  final AppController c;

  @override
  Widget build(BuildContext context) {
    final PlateColor accent = accentOf(c);
    final List<(ScreenKind, String, String)> tabs =
        <(ScreenKind, String, String)>[
      (ScreenKind.home, PwaIcons.home, 'خانه'),
      (ScreenKind.learn, PwaIcons.layers, 'یادگیری'),
      (ScreenKind.practice, PwaIcons.folder, 'تمرین'),
      (ScreenKind.quizTab, PwaIcons.zap, 'آزمون'),
      (ScreenKind.progress, PwaIcons.user, 'پیشرفت'),
    ];
    final ScreenKind tab = c.nav.tab;
    return ConstrainedBox(
      constraints: const BoxConstraints(maxWidth: 576),
      child: Padding(
        padding: const EdgeInsets.symmetric(horizontal: 16),
        child: GlassBox(
          radius: 28,
          color: kCharcoal.withValues(alpha: 0.65),
          blur: 24,
          padding: const EdgeInsets.all(8),
          child: Row(
            mainAxisAlignment: MainAxisAlignment.spaceEvenly,
            children: <Widget>[
              for (final (ScreenKind, String, String) t in tabs)
                PressScale(
                  onTap: () => c.goTab(t.$1),
                  child: Container(
                    width: 56,
                    height: 56,
                    decoration: BoxDecoration(
                      gradient: tab == t.$1 ? accentDark(accent, 0.30) : null,
                      borderRadius: BorderRadius.circular(18),
                      boxShadow: tab == t.$1
                          ? <BoxShadow>[
                              BoxShadow(
                                color: kBlack.withValues(alpha: 0.5),
                                offset: const Offset(0, 8),
                                blurRadius: 20,
                              ),
                            ]
                          : null,
                    ),
                    child: tab == t.$1
                        ? DecoratedBox(
                            decoration: BoxDecoration(
                              gradient: cssGradient(
                                135,
                                <(double, Color)>[
                                  (
                                    0,
                                    const Color(0xFF0A0A0D)
                                        .withValues(alpha: 0.52)
                                  ),
                                  (
                                    1,
                                    const Color(0xFF0A0A0D)
                                        .withValues(alpha: 0.30)
                                  ),
                                ],
                              ),
                              borderRadius: BorderRadius.circular(18),
                            ),
                            child: Center(
                              child: PwaIcon(t.$2, size: 25),
                            ),
                          )
                        : Center(child: PwaIcon(t.$2, size: 25)),
                  ),
                ),
            ],
          ),
        ),
      ),
    );
  }
}

class _Toast extends StatelessWidget {
  const _Toast({required this.c});
  final AppController c;

  @override
  Widget build(BuildContext context) {
    final PlateColor accent = accentOf(c);
    return TweenAnimationBuilder<double>(
      tween: Tween<double>(begin: 0, end: 1),
      duration: const Duration(milliseconds: 300),
      curve: Curves.easeOutBack,
      builder: (BuildContext context, double t, Widget? child) {
        return Opacity(
          opacity: t.clamp(0.0, 1.0),
          child: Transform.translate(
            offset: Offset(0, (1 - t) * 16),
            child: child,
          ),
        );
      },
      child: GlassBox(
        radius: 999,
        blur: 24,
        padding: const EdgeInsets.symmetric(horizontal: 20, vertical: 12),
        child: Row(
          mainAxisSize: MainAxisSize.min,
          mainAxisAlignment: MainAxisAlignment.center,
          children: <Widget>[
            Flexible(
              child: Text(
                c.toastMessage ?? '',
                style: faStyle(size: 15, weight: FontWeight.w600),
                textAlign: TextAlign.center,
              ),
            ),
            if (c.toastActionLabel != null) ...<Widget>[
              const SizedBox(width: 16),
              PressScale(
                onTap: () {
                  final VoidCallback? action = c.toastAction;
                  c.dismissToast();
                  action?.call();
                },
                child: Text(
                  c.toastActionLabel!,
                  style: faStyle(
                    size: 15,
                    weight: FontWeight.w700,
                    color: accent.solid,
                  ),
                ),
              ),
            ],
          ],
        ),
      ),
    );
  }
}

class _Sheet extends StatelessWidget {
  const _Sheet({required this.c});
  final AppController c;

  @override
  Widget build(BuildContext context) {
    final PlateColor accent = accentOf(c);
    return AnimatedSwitcher(
      duration: const Duration(milliseconds: 320),
      switchInCurve: Curves.easeOutCubic,
      switchOutCurve: Curves.easeInCubic,
      transitionBuilder: (Widget child, Animation<double> anim) {
        return FadeTransition(
          opacity: anim,
          child: SlideTransition(
            position: Tween<Offset>(
              begin: const Offset(0, 0.25),
              end: Offset.zero,
            ).animate(anim),
            child: child,
          ),
        );
      },
      child: !c.sheetOpen
          ? const SizedBox.shrink(key: ValueKey<String>('sheet-closed'))
          : Stack(
              key: const ValueKey<String>('sheet-open'),
              children: <Widget>[
                Positioned.fill(
                  child: GestureDetector(
                    behavior: HitTestBehavior.opaque,
                    onTap: () => c.setSheet(false),
                    child: ColoredBox(
                      color: kBlack.withValues(alpha: 0.55),
                    ),
                  ),
                ),
                Positioned(
                  left: 0,
                  right: 0,
                  bottom: 0,
                  child: ClipRRect(
                    borderRadius: const BorderRadius.vertical(
                      top: Radius.circular(28),
                    ),
                    child: BackdropFilter(
                      filter: ui.ImageFilter.blur(sigmaX: 24, sigmaY: 24),
                      child: Container(
                        decoration: BoxDecoration(
                          color: const Color(0xFF111115)
                              .withValues(alpha: 0.92),
                          borderRadius: const BorderRadius.vertical(
                            top: Radius.circular(28),
                          ),
                          border: Border.all(
                            color: kWhite.withValues(alpha: 0.15),
                            width: 1,
                          ),
                        ),
                        child: SafeArea(
                          top: false,
                          child: Column(
                            mainAxisSize: MainAxisSize.min,
                            children: <Widget>[
                              GestureDetector(
                                behavior: HitTestBehavior.opaque,
                                onVerticalDragEnd: (DragEndDetails d) {
                                  if ((d.primaryVelocity ?? 0) > 120) {
                                    c.setSheet(false);
                                  }
                                },
                                child: SizedBox(
                                  height: 28,
                                  child: Center(
                                    child: Container(
                                      width: 40,
                                      height: 5,
                                      decoration: BoxDecoration(
                                        color:
                                            kWhite.withValues(alpha: 0.30),
                                        borderRadius:
                                            BorderRadius.circular(999),
                                      ),
                                    ),
                                  ),
                                ),
                              ),
                              Padding(
                                padding:
                                    const EdgeInsets.fromLTRB(20, 0, 20, 24),
                                child: Column(
                                  crossAxisAlignment:
                                      CrossAxisAlignment.start,
                                  children: <Widget>[
                                    Text(
                                      'تنظیمات',
                                      style: faStyle(
                                        size: 22,
                                        weight: FontWeight.w700,
                                      ),
                                    ),
                                    const SizedBox(height: 16),
                                    Row(
                                      mainAxisAlignment:
                                          MainAxisAlignment.spaceBetween,
                                      children: <Widget>[
                                        Text(
                                          'هدف روزانه',
                                          style: faStyle(
                                              weight: FontWeight.w700),
                                        ),
                                        Text(
                                          '${c.dailyGoal} واژه در روز',
                                          style: faStyle(
                                            weight: FontWeight.w600,
                                            color: accent.solid,
                                          ),
                                        ),
                                      ],
                                    ),
                                    GlassSlider(
                                      value: c.dailyGoal,
                                      accent: accent,
                                      onChanged: c.setDailyGoal,
                                    ),
                                    const SizedBox(height: 16),
                                    Row(
                                      children: <Widget>[
                                        Expanded(
                                          child: Column(
                                            crossAxisAlignment:
                                                CrossAxisAlignment.start,
                                            children: <Widget>[
                                              Text(
                                                'تلفظ خودکار',
                                                style: faStyle(
                                                    weight: FontWeight.w700),
                                              ),
                                              Text(
                                                'با باز شدن هر فلش‌کارت، تلفظ آلمانی پخش می‌شود',
                                                style: faStyle(
                                                  size: 13,
                                                  color: kMuted,
                                                ),
                                              ),
                                            ],
                                          ),
                                        ),
                                        IosSwitch(
                                          checked: c.autoSpeak,
                                          accent: accent,
                                          onChanged: c.setAutoSpeak,
                                        ),
                                      ],
                                    ),
                                    const SizedBox(height: 20),
                                    Align(
                                      alignment:
                                          AlignmentDirectional.centerEnd,
                                      child: SizedBox(
                                        width: 120,
                                        child: GlassWideButton(
                                          text: 'بستن',
                                          icon: PwaIcons.x,
                                          onTap: () => c.setSheet(false),
                                        ),
                                      ),
                                    ),
                                  ],
                                ),
                              ),
                            ],
                          ),
                        ),
                      ),
                    ),
                  ),
                ),
              ],
            ),
    );
  }
}

class _Drawer extends StatelessWidget {
  const _Drawer({required this.c});
  final AppController c;

  @override
  Widget build(BuildContext context) {
    final PlateColor accent = accentOf(c);
    void go(ScreenKind kind) {
      c.goTab(kind);
      c.setDrawer(false);
    }

    return AnimatedSwitcher(
      duration: const Duration(milliseconds: 320),
      switchInCurve: Curves.easeOutCubic,
      switchOutCurve: Curves.easeInCubic,
      transitionBuilder: (Widget child, Animation<double> anim) {
        return FadeTransition(opacity: anim, child: child);
      },
      child: !c.drawerOpen
          ? const SizedBox.shrink(key: ValueKey<String>('drawer-closed'))
          : Stack(
              key: const ValueKey<String>('drawer-open'),
              children: <Widget>[
                Positioned.fill(
                  child: GestureDetector(
                    behavior: HitTestBehavior.opaque,
                    onTap: () => c.setDrawer(false),
                    child: ColoredBox(
                      color: kBlack.withValues(alpha: 0.55),
                    ),
                  ),
                ),
                Positioned(
                  top: 0,
                  bottom: 0,
                  right: 0,
                  child: TweenAnimationBuilder<double>(
                    tween: Tween<double>(begin: 1, end: 0),
                    duration: const Duration(milliseconds: 340),
                    curve: Curves.easeOutCubic,
                    builder:
                        (BuildContext context, double t, Widget? child) {
                      return Transform.translate(
                        offset: Offset(300 * t, 0),
                        child: child,
                      );
                    },
                    child: GestureDetector(
                      onHorizontalDragEnd: (DragEndDetails d) {
                        if ((d.primaryVelocity ?? 0) > 160) {
                          c.setDrawer(false);
                        }
                      },
                      child: ClipRRect(
                        borderRadius: const BorderRadius.horizontal(
                          left: Radius.circular(28),
                        ),
                        child: BackdropFilter(
                          filter:
                              ui.ImageFilter.blur(sigmaX: 24, sigmaY: 24),
                          child: Container(
                            width: 300,
                            decoration: BoxDecoration(
                              color: const Color(0xFF111115)
                                  .withValues(alpha: 0.92),
                              borderRadius: const BorderRadius.horizontal(
                                left: Radius.circular(28),
                              ),
                              border: Border.all(
                                color: kWhite.withValues(alpha: 0.15),
                                width: 1,
                              ),
                            ),
                            child: SafeArea(
                              child: ListView(
                                padding: const EdgeInsets.all(12),
                                children: <Widget>[
                                  Padding(
                                    padding: const EdgeInsets.symmetric(
                                      horizontal: 12,
                                      vertical: 12,
                                    ),
                                    child: Directionality(
                                      textDirection: TextDirection.ltr,
                                      child: Align(
                                        alignment: Alignment.centerRight,
                                        child: Text(
                                          'DEweg',
                                          style: latinStyle(
                                            size: 24,
                                            weight: FontWeight.w700,
                                          ),
                                        ),
                                      ),
                                    ),
                                  ),
                                  DrawerRow(
                                    label: 'خانه',
                                    icon: PwaIcons.home,
                                    accent: accent,
                                    selected:
                                        c.nav.kind == ScreenKind.home,
                                    onTap: () => go(ScreenKind.home),
                                  ),
                                  DrawerRow(
                                    label: 'یادگیری',
                                    icon: PwaIcons.grad,
                                    accent: accent,
                                    selected:
                                        c.nav.kind == ScreenKind.learn,
                                    onTap: () => go(ScreenKind.learn),
                                  ),
                                  DrawerRow(
                                    label: 'تمرین',
                                    icon: PwaIcons.quiz,
                                    accent: accent,
                                    selected:
                                        c.nav.kind == ScreenKind.practice,
                                    onTap: () => go(ScreenKind.practice),
                                  ),
                                  DrawerRow(
                                    label: 'آزمون',
                                    icon: PwaIcons.zap,
                                    accent: accent,
                                    selected:
                                        c.nav.kind == ScreenKind.quizTab,
                                    onTap: () => go(ScreenKind.quizTab),
                                  ),
                                  DrawerRow(
                                    label: 'مرور امروز',
                                    icon: PwaIcons.rotate,
                                    accent: accent,
                                    selected:
                                        c.nav.kind == ScreenKind.review,
                                    trailing: c.totalDue > 0
                                        ? Container(
                                            padding:
                                                const EdgeInsets.symmetric(
                                              horizontal: 8,
                                              vertical: 2,
                                            ),
                                            decoration: BoxDecoration(
                                              gradient: accent.grad,
                                              borderRadius:
                                                  BorderRadius.circular(999),
                                            ),
                                            child: Text(
                                              '${c.totalDue}',
                                              style: latinStyle(
                                                size: 13,
                                                weight: FontWeight.w700,
                                              ),
                                            ),
                                          )
                                        : null,
                                    onTap: () => go(ScreenKind.review),
                                  ),
                                  DrawerRow(
                                    label: 'پیشرفت',
                                    icon: PwaIcons.barChart,
                                    accent: accent,
                                    selected:
                                        c.nav.kind == ScreenKind.progress,
                                    onTap: () => go(ScreenKind.progress),
                                  ),
                                  const GlassDivider(),
                                  DrawerRow(
                                    label: 'پشتیبان‌گیری پیشرفت',
                                    icon: PwaIcons.backup,
                                    accent: accent,
                                    onTap: () async {
                                      c.setDrawer(false);
                                      final String text =
                                          await c.exportText();
                                      if (text.trim().isNotEmpty) {
                                        await Clipboard.setData(
                                          ClipboardData(text: text),
                                        );
                                        c.showToast(
                                            'پیشرفت در حافظه کپی شد');
                                      } else {
                                        c.showToast(
                                            'هنوز پیشرفتی ذخیره نشده است');
                                      }
                                    },
                                  ),
                                  DrawerRow(
                                    label: 'تنظیمات',
                                    icon: PwaIcons.gear,
                                    accent: accent,
                                    onTap: () {
                                      c.setDrawer(false);
                                      c.setSheet(true);
                                    },
                                  ),
                                  DrawerRow(
                                    label: 'لرزش',
                                    icon: PwaIcons.vibrate,
                                    accent: accent,
                                    trailing: IosSwitch(
                                      checked: c.hapticEnabled,
                                      accent: accent,
                                      onChanged: c.setHapticEnabled,
                                    ),
                                    onTap: () => c.setHapticEnabled(
                                        !c.hapticEnabled),
                                  ),
                                  const GlassDivider(),
                                  Padding(
                                    padding: const EdgeInsets.symmetric(
                                      horizontal: 12,
                                      vertical: 4,
                                    ),
                                    child: Directionality(
                                      textDirection: TextDirection.ltr,
                                      child: Align(
                                        alignment: Alignment.centerRight,
                                        child: Text(
                                          'Developer',
                                          style: latinStyle(
                                            size: 14,
                                            weight: FontWeight.w700,
                                            color: kWhite.withValues(
                                                alpha: 0.7),
                                          ),
                                        ),
                                      ),
                                    ),
                                  ),
                                  DrawerRow(
                                    label:
                                        'github.com/MagnetiteDEV/deweg-android',
                                    icon: PwaIcons.share,
                                    accent: accent,
                                    labelSize: 13,
                                    labelLatin: true,
                                    labelUnderline: true,
                                    onTap: () {
                                      c.setDrawer(false);
                                      PlatformBridge.openUrl(
                                        'https://github.com/MagnetiteDEV/deweg-android',
                                      );
                                    },
                                  ),
                                ],
                              ),
                            ),
                          ),
                        ),
                      ),
                    ),
                  ),
                ),
              ],
            ),
    );
  }
}
