// All screens, mirroring the approved preview / v4.3.0 Compose layout:
// Home (lesson card + zigzag path + repo switcher + topics + sections),
// Learn, Practice, Progress, Groups, Words (search/chips/cards/dialog),
// Flashcards (3D flip), Quiz tab (works at zero progress), group Quiz,
// Review (fixed SRS queue).
import 'dart:math' as math;

import 'package:flutter/services.dart';
import 'package:flutter/widgets.dart';

import 'core.dart';
import 'icons.dart';
import 'platform.dart';
import 'state.dart';
import 'widgets.dart';

PlateColor accentOf(AppController c) => plateById(c.themeId);

Widget _title(String text, String sub) {
  return Column(
    crossAxisAlignment: CrossAxisAlignment.start,
    children: <Widget>[
      Text(text, style: faStyle(size: 22, weight: FontWeight.w700)),
      const SizedBox(height: 4),
      Text(sub, style: faStyle(color: kMuted)),
      const SizedBox(height: 8),
    ],
  );
}

// ---------------- Home ----------------
class HomeScreen extends StatelessWidget {
  const HomeScreen({super.key, required this.c});
  final AppController c;

  @override
  Widget build(BuildContext context) {
    final PlateColor accent = accentOf(c);
    final List<SecInfo> list = c.sections;
    SecInfo? hero;
    for (final SecInfo s in list) {
      if (s.mastered < s.wordCount) {
        hero = s;
        break;
      }
    }
    hero ??= list.isEmpty ? null : list.first;
    final List<GrpInfo> path =
        hero == null ? <GrpInfo>[] : c.groupsOf(hero.key);
    int current = path.indexWhere((GrpInfo g) => !g.completed);
    if (current < 0) current = path.isEmpty ? 0 : path.length - 1;
    final int accentIdx = kPalette.indexOf(accent);
    PlateColor plateFor(int index) {
      final int n = kPalette.length;
      return kPalette[((accentIdx + (index - current)) % n + n) % n];
    }

    const List<double> offsets = <double>[0, -58, -88, -58, 0, 58, 88, 58];
    return ListView(
      padding: const EdgeInsets.fromLTRB(16, 4, 16, 150),
      children: <Widget>[
        if (hero != null && path.isNotEmpty) ...<Widget>[
          _LessonCard(
            c: c,
            hero: hero,
            group: path[current],
            lessonNo: current + 1,
            plate: plateFor(current),
            nextPlate: plateFor(current + 1),
          ),
          const SizedBox(height: 12),
          for (int i = 0; i < path.length; i++) ...<Widget>[
            _PathNode(
              group: path[i],
              state: path[i].completed ? 0 : (i == current ? 1 : 2),
              offset: offsets[i % offsets.length],
              plate: plateFor(i),
              accent: accent,
              onTap: () => c.go(
                NavState(ScreenKind.words)
                  ..sectionKey = hero!.key
                  ..groupId = path[i].id,
              ),
            ),
            const SizedBox(height: 12),
          ],
        ],
        RepoSwitcher(c: c),
        if (c.repo == kRepoCurrent) ...<Widget>[
          const SizedBox(height: 12),
          Text('موضوعات کاربردی',
              style: faStyle(size: 18, weight: FontWeight.w700)),
          const SizedBox(height: 8),
          SingleChildScrollView(
            scrollDirection: Axis.horizontal,
            child: Row(
              children: <Widget>[
                for (final (String, String, String, String) t in _topics)
                  Padding(
                    padding: const EdgeInsetsDirectional.only(end: 10),
                    child: PressScale(
                      onTap: () => c.go(
                        NavState(ScreenKind.words)
                          ..sectionKey = t.$3
                          ..groupId = t.$4,
                      ),
                      child: GlassBox(
                        radius: 16,
                        padding: const EdgeInsets.symmetric(
                            horizontal: 16, vertical: 12),
                        child: Column(
                          children: <Widget>[
                            PwaIcon(t.$1, size: 26),
                            const SizedBox(height: 4),
                            Text(t.$2,
                                style: faStyle(weight: FontWeight.w600)),
                          ],
                        ),
                      ),
                    ),
                  ),
              ],
            ),
          ),
        ],
        const SizedBox(height: 12),
        for (final SecInfo sec in list) ...<Widget>[
          SectionCard(
            c: c,
            sec: sec,
            onTap: () =>
                c.go(NavState(ScreenKind.groups)..sectionKey = sec.key),
          ),
          const SizedBox(height: 12),
        ],
      ],
    );
  }
}

const List<(String, String, String, String)> _topics =
    <(String, String, String, String)>[
  (PwaIcons.cart, 'خرید', 'a1', '16'),
  (PwaIcons.cross, 'دکتر', 'a1', '17'),
  (PwaIcons.compass, 'سفر', 'a2', '16'),
  (PwaIcons.briefcase, 'کار', 'b1', '17'),
  (PwaIcons.landmark, 'اداره', 'a2', '18'),
  (PwaIcons.message, 'گفت‌وگو', 'b1', '21'),
];

class _LessonCard extends StatelessWidget {
  const _LessonCard({
    required this.c,
    required this.hero,
    required this.group,
    required this.lessonNo,
    required this.plate,
    required this.nextPlate,
  });
  final AppController c;
  final SecInfo hero;
  final GrpInfo group;
  final int lessonNo;
  final PlateColor plate;
  final PlateColor nextPlate;

  @override
  Widget build(BuildContext context) {
    final Group g = group.group;
    String deTitle = g.de;
    if (g.id.isNotEmpty && deTitle.startsWith(g.id)) {
      deTitle = deTitle.substring(g.id.length).trim();
    }
    final double pct =
        group.total > 0 ? group.mastered / group.total : 0;
    return GlassBox(
      radius: 28,
      padding: const EdgeInsets.all(16),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: <Widget>[
          Row(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: <Widget>[
              Expanded(
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: <Widget>[
                    Text(
                      'درس $lessonNo',
                      style: faStyle(
                        size: 14,
                        weight: FontWeight.w600,
                        color: kWhite.withValues(alpha: 0.85),
                      ),
                    ),
                    Directionality(
                      textDirection: TextDirection.ltr,
                      child: Text(
                        deTitle,
                        style: latinStyle(
                          size: 30,
                          weight: FontWeight.w700,
                          height: 40 / 30,
                        ),
                      ),
                    ),
                    if (g.fa.isNotEmpty)
                      Text(
                        g.fa,
                        style: faStyle(size: 24, weight: FontWeight.w700),
                      ),
                  ],
                ),
              ),
              const SizedBox(width: 12),
              NodeFace(
                plate: plate,
                state: 1,
                icon: lessonNodeIcon(lessonNo),
              ),
            ],
          ),
          const SizedBox(height: 12),
          Row(
            children: <Widget>[
              Expanded(child: ThinProgress(progress: pct, accent: plate)),
              const SizedBox(width: 12),
              Text(
                '${(pct * 100).round()}%',
                style: latinStyle(size: 18, weight: FontWeight.w700),
              ),
            ],
          ),
          const SizedBox(height: 4),
          Text(
            '${group.mastered} از ${group.total} لغت یاد گرفته شده',
            style: faStyle(
              size: 14,
              color: kWhite.withValues(alpha: 0.85),
            ),
          ),
          const SizedBox(height: 12),
          Row(
            children: <Widget>[
              Expanded(
                child: GlassPillButton(
                  text: 'فلش‌کارت',
                  icon: PwaIcons.copy,
                  brush: tintedPlate(plate),
                  onTap: () => c.go(
                    NavState(ScreenKind.cards)
                      ..cardsTitle =
                          'فلش‌کارت ${groupTitle(g, c.repo)}'
                      ..cardsSec = hero.key
                      ..cardsItems = c.wordsOf(hero.key, g.id)
                      ..cardsBack = ScreenKind.home
                      ..cardsSectionKey = hero.key
                      ..cardsGroupId = g.id,
                  ),
                ),
              ),
              const SizedBox(width: 8),
              Expanded(
                child: GlassPillButton(
                  text: 'فهرست لغات',
                  icon: PwaIcons.book,
                  brush: tintedPlate(nextPlate),
                  onTap: () => c.go(
                    NavState(ScreenKind.words)
                      ..sectionKey = hero.key
                      ..groupId = g.id,
                  ),
                ),
              ),
            ],
          ),
        ],
      ),
    );
  }
}

class _PathNode extends StatelessWidget {
  const _PathNode({
    required this.group,
    required this.state,
    required this.offset,
    required this.plate,
    required this.accent,
    required this.onTap,
  });
  final GrpInfo group;
  final int state;
  final double offset;
  final PlateColor plate;
  final PlateColor accent;
  final VoidCallback onTap;

  @override
  Widget build(BuildContext context) {
    final String icon = state == 0
        ? PwaIcons.check
        : state == 1
            ? PwaIcons.star
            : PwaIcons.lock;
    return Transform.translate(
      offset: Offset(offset, 0),
      child: Column(
        children: <Widget>[
          if (state == 1) ...<Widget>[
            GlassBox(
              radius: 999,
              gradient: accentDark(accent),
              overlay: tintOverlay,
              padding:
                  const EdgeInsets.symmetric(horizontal: 12, vertical: 4),
              child: Text(
                'شروع کن',
                style: faStyle(size: 13, weight: FontWeight.w700),
              ),
            ),
            const SizedBox(height: 8),
          ] else
            const SizedBox(height: 32),
          PressScale(
            pressedScale: 0.92,
            onTap: onTap,
            child: NodeFace(plate: plate, state: state, icon: icon),
          ),
          const SizedBox(height: 8),
          Text(
            '${group.mastered}/${group.total}',
            style: latinStyle(size: 15, weight: FontWeight.w600, color: kMuted),
          ),
        ],
      ),
    );
  }
}

// ---------------- repo switcher / section card ----------------
class RepoSwitcher extends StatelessWidget {
  const RepoSwitcher({super.key, required this.c});
  final AppController c;

  @override
  Widget build(BuildContext context) {
    final PlateColor accent = accentOf(c);
    final int total = c.totalWords;
    Widget option(String title, String subtitle, bool selected, String repo) {
      return Expanded(
        child: PressScale(
          onTap: () => c.switchRepo(repo),
          child: GlassBox(
            radius: 20,
            gradient: selected ? accentDark(accent) : glassFill,
            overlay: selected ? tintOverlay : null,
            padding: const EdgeInsets.symmetric(horizontal: 12, vertical: 12),
            child: Column(
              children: <Widget>[
                Text(title,
                    style: faStyle(size: 16, weight: FontWeight.w700),
                    textAlign: TextAlign.center),
                Text(
                  subtitle,
                  style: faStyle(
                    size: 13,
                    color: kWhite.withValues(alpha: 0.85),
                  ),
                  textAlign: TextAlign.center,
                ),
              ],
            ),
          ),
        ),
      );
    }

    return Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: <Widget>[
        Text('مخزن واژه‌ها',
            style: faStyle(size: 18, weight: FontWeight.w700)),
        const SizedBox(height: 8),
        Row(
          children: <Widget>[
            option(
              'مخزن فعلی',
              c.repo == kRepoCurrent ? '$total واژه' : 'A1 تا B2',
              c.repo == kRepoCurrent,
              kRepoCurrent,
            ),
            const SizedBox(width: 8),
            option(
              'Starten wir!',
              c.repo == kRepoStartenWir
                  ? '$total واژه · لکسیون'
                  : 'A1–B1 لکسیون + B2 Goethe',
              c.repo == kRepoStartenWir,
              kRepoStartenWir,
            ),
          ],
        ),
        if (c.repo == kRepoStartenWir) ...<Widget>[
          const SizedBox(height: 6),
          Text(
            'سطح B2 از مخزن فعلی است؛ Starten wir! جلد B2 ندارد.',
            style: faStyle(size: 13, color: kMuted),
          ),
        ],
      ],
    );
  }
}

class SectionCard extends StatelessWidget {
  const SectionCard({
    super.key,
    required this.c,
    required this.sec,
    required this.onTap,
  });
  final AppController c;
  final SecInfo sec;
  final VoidCallback onTap;

  @override
  Widget build(BuildContext context) {
    final PlateColor accent = accentOf(c);
    final PlateColor tag = switch (sec.key) {
      'a1' => kPalette[0],
      'a2' => kPalette[1],
      'b1' => kPalette[2],
      _ => kPalette[6],
    };
    return PressScale(
      pressedScale: 0.97,
      onTap: onTap,
      child: GlassBox(
        radius: 28,
        padding: const EdgeInsets.all(16),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: <Widget>[
            Row(
              mainAxisAlignment: MainAxisAlignment.spaceBetween,
              children: <Widget>[
                GlassBox(
                  radius: 14,
                  gradient: tag.grad,
                  overlay: tintOverlay,
                  padding:
                      const EdgeInsets.symmetric(horizontal: 14, vertical: 5),
                  child: Directionality(
                    textDirection: TextDirection.ltr,
                    child: Text(
                      sec.key.toUpperCase(),
                      style: latinStyle(size: 21, weight: FontWeight.w700),
                    ),
                  ),
                ),
                if (sec.due > 0)
                  Text(
                    '${sec.due} مرور',
                    style: faStyle(
                      weight: FontWeight.w600,
                      color: accent.solid,
                    ),
                  ),
              ],
            ),
            const SizedBox(height: 8),
            Text(sec.title,
                style: faStyle(size: 20, weight: FontWeight.w700)),
            const SizedBox(height: 6),
            Text(
              '${sec.wordCount} واژه در ${sec.groupCount} گروه',
              style: faStyle(color: kMuted),
            ),
            const SizedBox(height: 10),
            ThinProgress(
              progress: sec.wordCount > 0 ? sec.mastered / sec.wordCount : 0,
              accent: accent,
            ),
            const SizedBox(height: 6),
            Text(
              'یادگرفته‌شده: ${sec.mastered} از ${sec.wordCount}',
              style: faStyle(size: 13, color: kMuted),
            ),
          ],
        ),
      ),
    );
  }
}

// ---------------- Learn / Practice ----------------
class LearnScreen extends StatefulWidget {
  const LearnScreen({super.key, required this.c});
  final AppController c;

  @override
  State<LearnScreen> createState() => _LearnScreenState();
}

class _LearnScreenState extends State<LearnScreen> {
  String? _filter;

  @override
  Widget build(BuildContext context) {
    final AppController c = widget.c;
    final PlateColor accent = accentOf(c);
    final List<SecInfo> shown = _filter == null
        ? c.sections
        : c.sections.where((SecInfo s) => s.key == _filter).toList();
    return ListView(
      padding: const EdgeInsets.fromLTRB(16, 16, 16, 150),
      children: <Widget>[
        _title('یادگیری', 'سطح را انتخاب کن، بعد گروه و واژه‌ها.'),
        RepoSwitcher(c: c),
        const SizedBox(height: 12),
        SingleChildScrollView(
          scrollDirection: Axis.horizontal,
          child: Row(
            children: <Widget>[
              FilterChip(
                text: 'همه',
                selected: _filter == null,
                accent: accent,
                onTap: () => setState(() => _filter = null),
              ),
              for (final String key in <String>['a1', 'a2', 'b1', 'b2']) ...<Widget>[
                const SizedBox(width: 8),
                FilterChip(
                  text: key.toUpperCase(),
                  selected: _filter == key,
                  accent: accent,
                  onTap: () => setState(
                      () => _filter = _filter == key ? null : key),
                ),
              ],
            ],
          ),
        ),
        const SizedBox(height: 12),
        for (final SecInfo sec in shown) ...<Widget>[
          SectionCard(
            c: c,
            sec: sec,
            onTap: () =>
                c.go(NavState(ScreenKind.groups)..sectionKey = sec.key),
          ),
          const SizedBox(height: 12),
        ],
      ],
    );
  }
}

class PracticeScreen extends StatelessWidget {
  const PracticeScreen({super.key, required this.c});
  final AppController c;

  @override
  Widget build(BuildContext context) {
    final PlateColor accent = accentOf(c);
    return ListView(
      padding: const EdgeInsets.fromLTRB(16, 16, 16, 150),
      children: <Widget>[
        _title('تمرین', 'برای هر سطح فلش‌کارت بزن یا آزمون بده.'),
        GlassWideButton(
          text: 'مرور امروز',
          icon: PwaIcons.rotate,
          onTap: () => c.goTab(ScreenKind.review),
        ),
        const SizedBox(height: 12),
        for (final SecInfo sec in c.sections) ...<Widget>[
          GlassBox(
            radius: 28,
            padding: const EdgeInsets.all(16),
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: <Widget>[
                Text(sec.title,
                    style: faStyle(size: 18, weight: FontWeight.w700)),
                const SizedBox(height: 4),
                Text('${sec.wordCount} واژه',
                    style: faStyle(color: kMuted)),
                const SizedBox(height: 12),
                Row(
                  children: <Widget>[
                    Expanded(
                      child: ChunkyButton(
                        text: 'فلش‌کارت',
                        accent: accent,
                        onTap: () => c.go(
                          NavState(ScreenKind.cards)
                            ..cardsTitle = 'فلش‌کارت ${sec.title}'
                            ..cardsSec = sec.key
                            ..cardsItems = c.wordsOf(sec.key, '')
                            ..cardsBack = ScreenKind.practice,
                        ),
                      ),
                    ),
                    const SizedBox(width: 10),
                    Expanded(
                      child: ChunkyButton(
                        text: 'آزمون',
                        accent: accent,
                        secondary: true,
                        onTap: () => c.go(
                          NavState(ScreenKind.quiz)
                            ..quizSec = sec.key
                            ..quizGroupId = ''
                            ..quizBack = ScreenKind.practice,
                        ),
                      ),
                    ),
                  ],
                ),
              ],
            ),
          ),
          const SizedBox(height: 12),
        ],
      ],
    );
  }
}

// ---------------- Progress ----------------
class ProgressScreen extends StatelessWidget {
  const ProgressScreen({super.key, required this.c});
  final AppController c;

  @override
  Widget build(BuildContext context) {
    final PlateColor accent = accentOf(c);
    final int total = c.totalWords;
    final int mastered = c.totalMastered;
    final int pct = total > 0 ? mastered * 100 ~/ total : 0;
    Widget card(Widget child) => GlassBox(
          radius: 28,
          padding: const EdgeInsets.all(16),
          child: child,
        );
    return ListView(
      padding: const EdgeInsets.fromLTRB(16, 16, 16, 150),
      children: <Widget>[
        card(
          Column(
            children: <Widget>[
              const SizedBox(height: 8),
              SizedBox(
                width: 128,
                height: 128,
                child: Stack(
                  alignment: Alignment.center,
                  children: <Widget>[
                    ProgressRing(
                      progress: total > 0 ? mastered / total : 0,
                      accent: accent,
                    ),
                    Text(
                      '$pct%',
                      style: latinStyle(size: 30, weight: FontWeight.w700),
                    ),
                  ],
                ),
              ),
              const SizedBox(height: 12),
              Text(
                '$mastered از $total لغت را یاد گرفتی',
                style: faStyle(size: 18),
              ),
              const SizedBox(height: 8),
              Wrap(
                alignment: WrapAlignment.center,
                spacing: 12,
                children: <Widget>[
                  _ringMeta(PwaIcons.flame, '${c.streak} روز پیاپی'),
                  Text('·', style: faStyle(size: 18, color: kMuted)),
                  _ringMeta(PwaIcons.gem, '${c.xp} امتیاز'),
                  Text('·', style: faStyle(size: 18, color: kMuted)),
                  _ringMeta(PwaIcons.heart, '${c.totalDue} برای مرور'),
                ],
              ),
              const SizedBox(height: 8),
            ],
          ),
        ),
        const SizedBox(height: 12),
        card(
          Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: <Widget>[
              Text('رنگ تم',
                  style: faStyle(size: 18, weight: FontWeight.w700)),
              const SizedBox(height: 4),
              Text(
                'رنگ گره فعلی، نوار پیشرفت و دکمه‌ها را عوض می‌کند.',
                style: faStyle(size: 18, color: kMuted),
              ),
              const SizedBox(height: 12),
              Row(
                mainAxisAlignment: MainAxisAlignment.spaceBetween,
                children: <Widget>[
                  for (final PlateColor plate in kPalette)
                    _themeDot(plate, plate.id == c.themeId),
                ],
              ),
            ],
          ),
        ),
        const SizedBox(height: 12),
        card(
          Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: <Widget>[
              Row(
                mainAxisAlignment: MainAxisAlignment.spaceBetween,
                children: <Widget>[
                  Text('هدف روزانه',
                      style: faStyle(size: 18, weight: FontWeight.w700)),
                  Text(
                    '${c.dailyGoal}',
                    style: latinStyle(size: 18, weight: FontWeight.w700),
                  ),
                ],
              ),
              GlassSlider(
                value: c.dailyGoal,
                accent: accent,
                onChanged: c.setDailyGoal,
              ),
              const SizedBox(height: 8),
              Text(
                'امروز ${c.doneToday} تمرین انجام داده‌ای.',
                style: faStyle(size: 15, color: kMuted),
              ),
              const SizedBox(height: 8),
              ThinProgress(
                progress:
                    c.dailyGoal > 0 ? c.doneToday / c.dailyGoal : 0,
                accent: accent,
              ),
            ],
          ),
        ),
        const SizedBox(height: 12),
        card(
          Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: <Widget>[
              Text('پیشرفت درس‌ها',
                  style: faStyle(size: 18, weight: FontWeight.w700)),
              const SizedBox(height: 12),
              for (int i = 0; i < c.sections.length; i++) ...<Widget>[
                _lessonRow(c.sections[i], i, accent),
                if (i < c.sections.length - 1) const SizedBox(height: 12),
              ],
            ],
          ),
        ),
        const SizedBox(height: 12),
        card(
          Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: <Widget>[
              Text('صدای تلفظ',
                  style: faStyle(size: 18, weight: FontWeight.w700)),
              const SizedBox(height: 4),
              Text(
                'صدای آلمانی، واضح و با سرعت انسانی.',
                style: faStyle(size: 18, color: kMuted),
              ),
              const SizedBox(height: 12),
              GlassWideButton(
                text: 'آزمایش صدا',
                icon: PwaIcons.volume,
                onTap: () => c.speak('Guten Tag, wie geht es dir?'),
              ),
            ],
          ),
        ),
        const SizedBox(height: 12),
        card(
          Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: <Widget>[
              Text('پشتیبان پیشرفت',
                  style: faStyle(size: 18, weight: FontWeight.w700)),
              const SizedBox(height: 4),
              Text(
                'پیشرفت روی همین دستگاه ذخیره می‌شود. برای نگه‌داشتنش فایل پشتیبان بگیر.',
                style: faStyle(size: 18, color: kMuted),
              ),
              const SizedBox(height: 12),
              Row(
                children: <Widget>[
                  Expanded(
                    child: GlassWideButton(
                      text: 'خروجی پشتیبان',
                      icon: PwaIcons.download,
                      onTap: () async {
                        final String text = await c.exportText();
                        if (text.trim().isNotEmpty) {
                          await Clipboard.setData(ClipboardData(text: text));
                          c.showToast('پیشرفت در حافظه کپی شد');
                        } else {
                          c.showToast('هنوز پیشرفتی ذخیره نشده است');
                        }
                      },
                    ),
                  ),
                  const SizedBox(width: 8),
                  Expanded(
                    child: GlassWideButton(
                      text: 'وارد کردن',
                      icon: PwaIcons.upload,
                      onTap: () async {
                        final ClipboardData? data =
                            await Clipboard.getData(Clipboard.kTextPlain);
                        final String text = data?.text ?? '';
                        if (text.trim().isEmpty) {
                          c.showToast('چیزی در حافظه نیست');
                        } else if (!text.trimLeft().startsWith('{') ||
                            !c.importText(text)) {
                          c.showToast('فایل پشتیبان معتبر نیست');
                        } else {
                          c.showToast('پیشرفت بازیابی شد');
                        }
                      },
                    ),
                  ),
                ],
              ),
            ],
          ),
        ),
        const SizedBox(height: 12),
        PressScale(
          onTap: () =>
              PlatformBridge.openUrl('https://github.com/MagnetiteDEV/deweg-android'),
          child: card(
            const Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: <Widget>[
                Directionality(
                  textDirection: TextDirection.ltr,
                  child: Text(
                    'Developer',
                    style: TextStyle(
                      fontFamily: 'Inter',
                      fontSize: 18,
                      fontWeight: FontWeight.w700,
                      color: kWhite,
                    ),
                  ),
                ),
                SizedBox(height: 4),
                Directionality(
                  textDirection: TextDirection.ltr,
                  child: Text(
                    'github.com/MagnetiteDEV/deweg-android',
                    style: TextStyle(
                      fontFamily: 'Inter',
                      fontSize: 16,
                      color: Color(0xE6FFFFFF),
                      decoration: TextDecoration.underline,
                    ),
                  ),
                ),
              ],
            ),
          ),
        ),
        const SizedBox(height: 12),
        PressScale(
          onTap: () => _confirmClear(context),
          child: SizedBox(
            height: 48,
            child: Row(
              mainAxisAlignment: MainAxisAlignment.center,
              children: <Widget>[
                PwaIcon(
                  PwaIcons.trash,
                  size: 17,
                  color: kWhite.withValues(alpha: 0.8),
                ),
                const SizedBox(width: 6),
                Text(
                  'پاک کردن پیشرفت',
                  style: faStyle(
                    size: 16,
                    weight: FontWeight.w600,
                    color: kWhite.withValues(alpha: 0.8),
                  ),
                ),
              ],
            ),
          ),
        ),
      ],
    );
  }

  Widget _ringMeta(String icon, String text) {
    return Row(
      mainAxisSize: MainAxisSize.min,
      children: <Widget>[
        PwaIcon(icon, size: 18, color: kMuted),
        const SizedBox(width: 4),
        Text(text, style: faStyle(size: 18, color: kMuted)),
      ],
    );
  }

  Widget _themeDot(PlateColor plate, bool selected) {
    return PressScale(
      haptic: HapticKind.tick,
      onTap: () => c.setTheme(plate.id),
      child: Container(
        width: 44,
        height: 44,
        decoration: BoxDecoration(
          shape: BoxShape.circle,
          border: selected
              ? Border.all(color: kWhite, width: 4.5)
              : Border.all(color: const Color(0x00000000), width: 4.5),
        ),
        child: Container(
          margin: const EdgeInsets.all(0.5),
          decoration: BoxDecoration(
            shape: BoxShape.circle,
            border: Border.all(color: kBlack, width: selected ? 2 : 0),
          ),
          child: Center(
            child: Container(
              width: 34,
              height: 34,
              decoration: BoxDecoration(
                gradient: plate.grad,
                shape: BoxShape.circle,
                border: Border.all(
                  color: kWhite.withValues(alpha: 0.35),
                  width: 1,
                ),
                boxShadow: <BoxShadow>[
                  BoxShadow(
                    color: kBlack.withValues(alpha: 0.5),
                    offset: const Offset(0, 8),
                    blurRadius: 18,
                  ),
                ],
              ),
              child: selected
                  ? const Center(child: PwaIcon(PwaIcons.check, size: 18))
                  : null,
            ),
          ),
        ),
      ),
    );
  }

  Widget _lessonRow(SecInfo sec, int index, PlateColor accent) {
    final double pct = sec.wordCount > 0 ? sec.mastered / sec.wordCount : 0;
    return Row(
      children: <Widget>[
        Container(
          width: 40,
          height: 40,
          decoration: BoxDecoration(
            gradient: kPalette[index % kPalette.length].grad,
            borderRadius: BorderRadius.circular(14),
          ),
          child: Center(
            child: Text(
              '${index + 1}',
              style: latinStyle(size: 15, weight: FontWeight.w700),
            ),
          ),
        ),
        const SizedBox(width: 10),
        Expanded(
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: <Widget>[
              Directionality(
                textDirection: TextDirection.ltr,
                child: Text(
                  sec.key.toUpperCase(),
                  style: latinStyle(size: 16, weight: FontWeight.w600),
                ),
              ),
              const SizedBox(height: 5),
              ThinProgress(progress: pct, accent: accent),
            ],
          ),
        ),
        const SizedBox(width: 10),
        SizedBox(
          width: 48,
          child: Text(
            '${(pct * 100).round()}%',
            style: latinStyle(size: 16, weight: FontWeight.w600),
            textAlign: TextAlign.end,
          ),
        ),
      ],
    );
  }

  void _confirmClear(BuildContext context) {
    showGlassDialog(
      context,
      Column(
        mainAxisSize: MainAxisSize.min,
        children: <Widget>[
          const PwaIcon(PwaIcons.trash, size: 28),
          const SizedBox(height: 12),
          Text(
            'همهٔ پیشرفت پاک شود؟',
            style: faStyle(size: 18, weight: FontWeight.w700),
            textAlign: TextAlign.center,
          ),
          const SizedBox(height: 8),
          Text(
            'همه واژه‌های یادگرفته‌شده و زنجیره روزها پاک می‌شود.',
            style: faStyle(size: 15, color: kMuted),
            textAlign: TextAlign.center,
          ),
          const SizedBox(height: 20),
          Row(
            children: <Widget>[
              Expanded(
                child: GlassWideButton(
                  text: 'نه',
                  icon: PwaIcons.x,
                  onTap: () => Navigator.of(context).pop(),
                ),
              ),
              const SizedBox(width: 8),
              Expanded(
                child: GlassPillButton(
                  text: 'بله، پاک کن',
                  icon: PwaIcons.trash,
                  brush: greyTint,
                  onTap: () {
                    Navigator.of(context).pop();
                    c.clearProgress();
                    c.showToast('پیشرفت پاک شد');
                  },
                ),
              ),
            ],
          ),
        ],
      ),
    );
  }
}

/// Centred glass dialog with real blur scrim (no Material dialog).
Future<void> showGlassDialog(BuildContext context, Widget child) {
  return showGeneralDialog<void>(
    context: context,
    barrierDismissible: true,
    barrierLabel: 'بستن',
    barrierColor: kBlack.withValues(alpha: 0.55),
    transitionDuration: const Duration(milliseconds: 240),
    pageBuilder: (BuildContext context, Animation<double> a,
        Animation<double> b) {
      return Center(
        child: Padding(
          padding: const EdgeInsets.symmetric(horizontal: 24),
          child: GlassBox(
            radius: 28,
            blur: 24,
            padding: const EdgeInsets.all(24),
            child: child,
          ),
        ),
      );
    },
    transitionBuilder: (BuildContext context, Animation<double> anim,
        Animation<double> _, Widget child) {
      final Animation<double> curved =
          CurvedAnimation(parent: anim, curve: Curves.easeOutBack);
      return FadeTransition(
        opacity: anim,
        child: ScaleTransition(scale: curved, child: child),
      );
    },
  );
}

// ---------------- Groups ----------------
class GroupsScreen extends StatelessWidget {
  const GroupsScreen({super.key, required this.c, required this.secKey});
  final AppController c;
  final String secKey;

  @override
  Widget build(BuildContext context) {
    final List<GrpInfo> list = c.groupsOf(secKey);
    return ListView(
      padding: const EdgeInsets.fromLTRB(16, 16, 16, 120),
      children: <Widget>[
        for (final GrpInfo g in list) ...<Widget>[
          PressScale(
            onTap: () => c.go(
              NavState(ScreenKind.words)
                ..sectionKey = secKey
                ..groupId = g.id,
            ),
            child: GlassBox(
              radius: 16,
              padding:
                  const EdgeInsets.symmetric(horizontal: 16, vertical: 12),
              child: Row(
                children: <Widget>[
                  if (g.group.emoji.isNotEmpty)
                    Text(g.group.emoji, style: faStyle(size: 24))
                  else
                    const PwaIcon(PwaIcons.target, size: 24),
                  const SizedBox(width: 16),
                  Expanded(
                    child: Column(
                      crossAxisAlignment: CrossAxisAlignment.start,
                      children: <Widget>[
                        Text(
                          groupTitle(g.group, c.repo),
                          style: faStyle(
                              size: 16, weight: FontWeight.w600),
                        ),
                        if (c.repo == kRepoStartenWir &&
                            g.group.fa.isNotEmpty)
                          Text(
                            g.group.fa,
                            style: faStyle(size: 13, color: kMuted),
                          )
                        else if (c.repo != kRepoStartenWir)
                          Directionality(
                            textDirection: TextDirection.ltr,
                            child: Text(
                              g.group.de,
                              style: latinStyle(size: 13, color: kMuted),
                            ),
                          ),
                      ],
                    ),
                  ),
                  const SizedBox(width: 12),
                  Text(
                    '${g.mastered}/${g.total}',
                    style: latinStyle(size: 13, color: kMuted),
                  ),
                ],
              ),
            ),
          ),
          const SizedBox(height: 10),
        ],
      ],
    );
  }
}

// ---------------- Words ----------------
class WordsScreen extends StatefulWidget {
  const WordsScreen({
    super.key,
    required this.c,
    required this.secKey,
    required this.groupId,
  });
  final AppController c;
  final String secKey;
  final String groupId;

  @override
  State<WordsScreen> createState() => _WordsScreenState();
}

class _WordsScreenState extends State<WordsScreen> {
  String _query = '';
  String? _selectedGroupId;
  final TextEditingController _searchController = TextEditingController();
  final FocusNode _searchFocus = FocusNode();

  @override
  void initState() {
    super.initState();
    _selectedGroupId = widget.groupId;
  }

  @override
  void dispose() {
    _searchController.dispose();
    _searchFocus.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    final AppController c = widget.c;
    final PlateColor accent = accentOf(c);
    final List<GrpInfo> groups = c.groupsOf(widget.secKey);
    final GrpInfo? current = c.grpInfo(widget.secKey, widget.groupId);
    final String title =
        current == null ? '' : groupTitle(current.group, c.repo);
    final List<Word> base = c.wordsOf(widget.secKey, _selectedGroupId ?? '');
    final List<Word> list = _query.trim().isEmpty
        ? base
        : base
            .where(
              (Word w) =>
                  w.word.toLowerCase().contains(_query.trim().toLowerCase()) ||
                  w.meaning.contains(_query.trim()),
            )
            .toList();
    final Set<String> learned = c.learnedIds(widget.secKey);

    return ListView(
      padding: const EdgeInsets.fromLTRB(16, 8, 16, 120),
      children: <Widget>[
        Text(title, style: faStyle(size: 26, weight: FontWeight.w700)),
        const SizedBox(height: 12),
        GlassBox(
          radius: 28,
          padding: const EdgeInsets.symmetric(horizontal: 16),
          child: SizedBox(
            height: 56,
            child: Row(
              children: <Widget>[
                const PwaIcon(PwaIcons.search, size: 21),
                const SizedBox(width: 10),
                Expanded(
                  child: Stack(
                    alignment: AlignmentDirectional.centerStart,
                    children: <Widget>[
                      if (_query.isEmpty)
                        Text(
                          'جست‌وجو: واژه یا معنی…',
                          style: faStyle(
                            size: 18,
                            color: kWhite.withValues(alpha: 0.55),
                          ),
                        ),
                      EditableText(
                        controller: _searchController,
                        focusNode: _searchFocus,
                        style: faStyle(size: 18),
                        cursorColor: kWhite,
                        backgroundCursorColor: kWhite.withValues(alpha: 0.4),
                        selectionColor: accent.solid.withValues(alpha: 0.4),
                        onChanged: (String v) =>
                            setState(() => _query = v),
                      ),
                    ],
                  ),
                ),
                if (_query.isNotEmpty)
                  PressScale(
                    onTap: () {
                      _searchController.clear();
                      setState(() => _query = '');
                    },
                    child: PwaIcon(
                      PwaIcons.x,
                      size: 20,
                      color: kWhite.withValues(alpha: 0.7),
                    ),
                  ),
              ],
            ),
          ),
        ),
        const SizedBox(height: 12),
        SingleChildScrollView(
          scrollDirection: Axis.horizontal,
          child: Row(
            children: <Widget>[
              FilterChip(
                text: 'همه',
                selected: _selectedGroupId == null,
                accent: accent,
                onTap: () => setState(() => _selectedGroupId = null),
              ),
              for (int i = 0; i < groups.length; i++) ...<Widget>[
                const SizedBox(width: 8),
                FilterChip(
                  text: 'درس ${i + 1}',
                  selected: _selectedGroupId == groups[i].id,
                  accent: accent,
                  onTap: () =>
                      setState(() => _selectedGroupId = groups[i].id),
                ),
              ],
            ],
          ),
        ),
        const SizedBox(height: 12),
        Text(
          _query.trim().isEmpty
              ? '${list.length} لغت'
              : '${list.length} نتیجه',
          style: faStyle(size: 15, color: kWhite.withValues(alpha: 0.8)),
        ),
        const SizedBox(height: 12),
        GlassPillButton(
          text: 'تمرین تصادفی 15 لغت',
          icon: PwaIcons.shuffle,
          brush: accentDark(accent),
          onTap: () {
            final List<Word> items = List<Word>.of(list)..shuffle();
            final List<Word> take = items.take(15).toList();
            if (take.isEmpty) return;
            c.go(
              NavState(ScreenKind.cards)
                ..cardsTitle = 'تمرین تصادفی'
                ..cardsSec = widget.secKey
                ..cardsItems = take
                ..cardsBack = ScreenKind.words
                ..cardsSectionKey = widget.secKey
                ..cardsGroupId = widget.groupId,
            );
          },
        ),
        const SizedBox(height: 12),
        if (list.isEmpty)
          Padding(
            padding: const EdgeInsets.symmetric(vertical: 32),
            child: Column(
              children: <Widget>[
                Text('نتیجه‌ای پیدا نشد.',
                    style: faStyle(weight: FontWeight.w600)),
                const SizedBox(height: 6),
                Text(
                  'جست‌وجو فقط داخل همین بخش است.',
                  style: faStyle(size: 13, color: kMuted),
                ),
              ],
            ),
          ),
        for (final Word w in list) ...<Widget>[
          _WordCard(
            c: c,
            w: w,
            lessonNo: () {
              final int i =
                  groups.indexWhere((GrpInfo g) => g.id == w.group);
              return i >= 0 ? i + 1 : 1;
            }(),
            learned: learned.contains(w.id),
            onToggle: () =>
                c.grade(widget.secKey, w.id, !learned.contains(w.id)),
            onSelect: () => _wordDialog(context, w),
          ),
          const SizedBox(height: 12),
        ],
      ],
    );
  }

  void _wordDialog(BuildContext context, Word w) {
    final AppController c = widget.c;
    final PlateColor accent = accentOf(c);
    showGlassDialog(
      context,
      Column(
        mainAxisSize: MainAxisSize.min,
        crossAxisAlignment: CrossAxisAlignment.start,
        children: <Widget>[
          ArticleText(w.word, size: 22),
          const SizedBox(height: 12),
          Text(w.meaning, style: faStyle(size: 17)),
          if (w.displayExtra.isNotEmpty) ...<Widget>[
            const SizedBox(height: 6),
            Text(w.displayExtra, style: faStyle(color: kMuted)),
          ],
          if (w.syn.isNotEmpty) ...<Widget>[
            const SizedBox(height: 6),
            Text('مترادف: ${w.syn}', style: faStyle(color: kMuted)),
          ],
          if (w.beispiel.isNotEmpty) ...<Widget>[
            const SizedBox(height: 6),
            Directionality(
              textDirection: TextDirection.ltr,
              child: Text(w.beispiel, style: latinStyle(size: 16)),
            ),
          ],
          if (w.tarjomeh.isNotEmpty) ...<Widget>[
            const SizedBox(height: 6),
            Text(w.tarjomeh, style: faStyle(color: kMuted)),
          ],
          const SizedBox(height: 20),
          Row(
            children: <Widget>[
              Expanded(
                child: GlassWideButton(
                  text: 'بستن',
                  icon: PwaIcons.x,
                  onTap: () => Navigator.of(context).pop(),
                ),
              ),
              const SizedBox(width: 8),
              Expanded(
                child: GlassPillButton(
                  text: 'تلفظ',
                  icon: PwaIcons.volume,
                  brush: accentDark(accent),
                  onTap: () => c.speak(w.speech),
                ),
              ),
            ],
          ),
        ],
      ),
    );
  }
}

class _WordCard extends StatelessWidget {
  const _WordCard({
    required this.c,
    required this.w,
    required this.lessonNo,
    required this.learned,
    required this.onToggle,
    required this.onSelect,
  });
  final AppController c;
  final Word w;
  final int lessonNo;
  final bool learned;
  final VoidCallback onToggle;
  final VoidCallback onSelect;

  @override
  Widget build(BuildContext context) {
    final PlateColor accent = accentOf(c);
    final String extra = w.displayExtra;
    final String meta =
        extra.isNotEmpty ? '$extra · درس $lessonNo' : 'درس $lessonNo';
    return PressScale(
      pressedScale: 0.98,
      onTap: onSelect,
      child: GlassBox(
        radius: 24,
        gradient: glassSoftFill,
        borderAlpha: 0.12,
        blur: 12,
        padding: const EdgeInsets.all(16),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: <Widget>[
            Row(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: <Widget>[
                Expanded(
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    children: <Widget>[
                      ArticleText(w.word, size: 18, align: TextAlign.end),
                      const SizedBox(height: 4),
                      Text(w.meaning, style: faStyle(size: 18)),
                      const SizedBox(height: 4),
                      Text(
                        meta,
                        style: faStyle(size: 14, color: kMuted),
                        maxLines: 1,
                        overflow: TextOverflow.ellipsis,
                      ),
                    ],
                  ),
                ),
                const SizedBox(width: 8),
                RoundGlassButton(
                  icon: PwaIcons.volume,
                  onTap: () => c.speak(w.speech),
                ),
                const SizedBox(width: 8),
                RoundGlassButton(
                  icon: PwaIcons.check,
                  activeBrush: learned ? accentDark(accent) : null,
                  onTap: onToggle,
                ),
              ],
            ),
            if (w.beispiel.isNotEmpty) ...<Widget>[
              const SizedBox(height: 10),
              Directionality(
                textDirection: TextDirection.ltr,
                child: Align(
                  alignment: Alignment.centerRight,
                  child: Text(
                    w.beispiel,
                    style: latinStyle(size: 18),
                    textAlign: TextAlign.end,
                  ),
                ),
              ),
            ],
            if (w.tarjomeh.isNotEmpty) ...<Widget>[
              const SizedBox(height: 4),
              Text(
                w.tarjomeh,
                style: faStyle(
                  size: 18,
                  color: kWhite.withValues(alpha: 0.9),
                ),
              ),
            ],
          ],
        ),
      ),
    );
  }
}

// ---------------- Flashcards ----------------
class CardsScreen extends StatefulWidget {
  const CardsScreen({super.key, required this.c});
  final AppController c;

  @override
  State<CardsScreen> createState() => _CardsScreenState();
}

class _CardsScreenState extends State<CardsScreen> {
  int _index = 0;
  bool _flipped = false;
  String? _lastSpoken;
  String _deckKey = '';

  @override
  Widget build(BuildContext context) {
    final AppController c = widget.c;
    final NavState nav = c.nav;
    final List<Word> items = nav.cardsItems;
    final String key =
        '${nav.cardsSec}:${items.length}:${items.isEmpty ? '' : items.first.id}:${items.isEmpty ? '' : items.last.id}';
    if (key != _deckKey) {
      _deckKey = key;
      _index = 0;
      _flipped = false;
    }
    if (items.isEmpty) {
      return Center(child: Text('واژه‌ای برای تمرین نیست.', style: faStyle()));
    }
    if (_index >= items.length) {
      return Center(
        child: Padding(
          padding: const EdgeInsets.all(20),
          child: Column(
            mainAxisSize: MainAxisSize.min,
            children: <Widget>[
              Text('تمرین تمام شد.',
                  style: faStyle(size: 20, weight: FontWeight.w700)),
              const SizedBox(height: 8),
              Text('پیشرفتت ذخیره شد.', style: faStyle(color: kMuted)),
              if (nav.cardsSectionKey != null &&
                  nav.cardsGroupId != null) ...<Widget>[
                const SizedBox(height: 20),
                ChunkyButton(
                  text: 'برو به آزمون',
                  accent: accentOf(c),
                  onTap: () => c.go(
                    NavState(ScreenKind.quiz)
                      ..quizSec = nav.cardsSectionKey!
                      ..quizGroupId = nav.cardsGroupId!
                      ..quizBack = ScreenKind.words,
                  ),
                ),
              ],
            ],
          ),
        ),
      );
    }
    final Word w = items[_index];
    if (c.autoSpeak && _lastSpoken != w.id) {
      _lastSpoken = w.id;
      WidgetsBinding.instance.addPostFrameCallback((_) {
        if (mounted && _index < items.length && items[_index].id == w.id) {
          c.speak(w.speech);
        }
      });
    }
    return _FlashDeck(
      c: c,
      word: w,
      level: nav.cardsSec.toUpperCase(),
      index: _index,
      total: items.length,
      flipped: _flipped,
      onFlip: () => setState(() => _flipped = !_flipped),
      onGrade: (bool correct) {
        c.grade(nav.cardsSec, w.id, correct);
        setState(() {
          _index++;
          _flipped = false;
        });
      },
    );
  }
}

class ReviewScreen extends StatefulWidget {
  const ReviewScreen({super.key, required this.c});
  final AppController c;

  @override
  State<ReviewScreen> createState() => _ReviewScreenState();
}

class _ReviewScreenState extends State<ReviewScreen> {
  List<(String, Word)>? _queue;
  int _index = 0;
  bool _flipped = false;
  String? _lastSpoken;
  int _session = 0;

  List<(String, Word)> _buildQueue(AppController c) {
    final RepoData? d = c.data;
    if (d == null) return <(String, Word)>[];
    final List<(String, Word)> out = <(String, Word)>[];
    for (final String sec in <String>['a1', 'a2', 'b1', 'b2']) {
      for (final Word w in c.store.dueWords(d, sec, c.today)) {
        out.add((sec, w));
      }
    }
    return out;
  }

  @override
  Widget build(BuildContext context) {
    final AppController c = widget.c;
    _queue ??= _buildQueue(c);
    final List<(String, Word)> due = _queue!;
    if (due.isEmpty || _index >= due.length) {
      return Center(
        child: Padding(
          padding: const EdgeInsets.all(20),
          child: Column(
            mainAxisSize: MainAxisSize.min,
            children: <Widget>[
              Text(
                due.isEmpty ? 'مروری برای امروز نداری.' : 'مرور امروز تمام شد.',
                style: faStyle(size: 20, weight: FontWeight.w700),
              ),
              const SizedBox(height: 6),
              Text(
                due.isEmpty
                    ? 'از صفحه خانه یک سطح را تمرین کن.'
                    : 'پیشرفتت ذخیره شد.',
                style: faStyle(color: kMuted),
              ),
              const SizedBox(height: 20),
              ChunkyButton(
                text: 'شروع مرور تازه',
                accent: accentOf(c),
                secondary: true,
                onTap: () => setState(() {
                  _session++;
                  _queue = _buildQueue(c);
                  _index = 0;
                  _flipped = false;
                }),
              ),
            ],
          ),
        ),
      );
    }
    final (String sec, Word w) = due[_index];
    if (c.autoSpeak && _lastSpoken != w.id) {
      _lastSpoken = w.id;
      WidgetsBinding.instance.addPostFrameCallback((_) {
        if (mounted && _index < due.length && due[_index].$2.id == w.id) {
          c.speak(w.speech);
        }
      });
    }
    return _FlashDeck(
      c: c,
      word: w,
      level: sec.toUpperCase(),
      index: _index,
      total: due.length,
      flipped: _flipped,
      onFlip: () => setState(() => _flipped = !_flipped),
      onGrade: (bool correct) {
        c.grade(sec, w.id, correct);
        setState(() {
          _index++;
          _flipped = false;
        });
      },
    );
  }
}

class _FlashDeck extends StatelessWidget {
  const _FlashDeck({
    required this.c,
    required this.word,
    required this.level,
    required this.index,
    required this.total,
    required this.flipped,
    required this.onFlip,
    required this.onGrade,
  });
  final AppController c;
  final Word word;
  final String level;
  final int index;
  final int total;
  final bool flipped;
  final VoidCallback onFlip;
  final ValueChanged<bool> onGrade;

  @override
  Widget build(BuildContext context) {
    return Padding(
      padding: const EdgeInsets.fromLTRB(20, 20, 20, 116),
      child: Column(
        children: <Widget>[
          Row(
            children: <Widget>[
              Expanded(
                child: ThinProgress(
                  progress: total > 0 ? index / total : 0,
                  accent: accentOf(c),
                ),
              ),
              const SizedBox(width: 12),
              Text(
                '${index + 1}/$total',
                style: latinStyle(size: 18, weight: FontWeight.w700),
              ),
            ],
          ),
          const SizedBox(height: 16),
          _Flashcard(
            c: c,
            w: word,
            level: level,
            flipped: flipped,
            onFlip: onFlip,
          ),
          const SizedBox(height: 20),
          _FlashActions(
            c: c,
            onNo: () => onGrade(false),
            onSpeak: () => c.speak(word.speech),
            onYes: () => onGrade(true),
          ),
        ],
      ),
    );
  }
}

class _Flashcard extends StatelessWidget {
  const _Flashcard({
    required this.c,
    required this.w,
    required this.level,
    required this.flipped,
    required this.onFlip,
  });
  final AppController c;
  final Word w;
  final String level;
  final bool flipped;
  final VoidCallback onFlip;

  @override
  Widget build(BuildContext context) {
    final PlateColor accent = accentOf(c);
    return TweenAnimationBuilder<double>(
      tween: Tween<double>(begin: 0, end: flipped ? 1 : 0),
      duration: const Duration(milliseconds: 550),
      curve: Curves.easeOutBack,
      builder: (BuildContext context, double t, Widget? _) {
        final bool front = t < 0.5;
        final Matrix4 m = Matrix4.identity()
          ..setEntry(3, 2, 1 / 1200)
          ..rotateY(t * math.pi);
        return GestureDetector(
          behavior: HitTestBehavior.opaque,
          onTap: onFlip,
          child: Transform(
            transform: m,
            alignment: Alignment.center,
            child: GlassBox(
              radius: 34,
              blur: 18,
              child: SizedBox(
                height: 380,
                child: Stack(
                  children: <Widget>[
                    Positioned.fill(
                      child: Padding(
                        padding: const EdgeInsets.fromLTRB(20, 72, 20, 20),
                        child: front
                            ? _front(accent)
                            : Transform(
                                transform: Matrix4.identity()
                                  ..rotateY(math.pi),
                                alignment: Alignment.center,
                                child: _back(accent),
                              ),
                      ),
                    ),
                    // Physical corners: badge right, speak left.
                    Positioned(
                      top: 18,
                      right: 20,
                      child: front
                          ? _levelBadge()
                          : Transform(
                              transform: Matrix4.identity()
                                ..rotateY(math.pi),
                              alignment: Alignment.center,
                              child: _levelBadge(),
                            ),
                    ),
                    if (front)
                      Positioned(
                        top: 14,
                        left: 16,
                        child: PressScale(
                          onTap: () => c.speak(w.speech),
                          child: GlassBox(
                            radius: 999,
                            child: SizedBox(
                              width: 48,
                              height: 48,
                              child: Center(
                                child: PwaIcon(
                                  PwaIcons.volume,
                                  size: 21,
                                  color: accent.solid,
                                ),
                              ),
                            ),
                          ),
                        ),
                      ),
                  ],
                ),
              ),
            ),
          ),
        );
      },
    );
  }

  Widget _levelBadge() {
    return GlassBox(
      radius: 999,
      gradient: glassSoftFill,
      borderAlpha: 0.12,
      padding: const EdgeInsets.symmetric(horizontal: 12, vertical: 4),
      child: Directionality(
        textDirection: TextDirection.ltr,
        child: Text(level, style: latinStyle(size: 14)),
      ),
    );
  }

  Widget _front(PlateColor accent) {
    return Column(
      children: <Widget>[
        const Spacer(),
        ArticleText(w.word, size: 34, align: TextAlign.center, height: 42 / 34),
        if (w.displayExtra.isNotEmpty) ...<Widget>[
          const SizedBox(height: 8),
          Text(
            w.displayExtra,
            style: faStyle(
              size: 14,
              weight: FontWeight.w700,
              color: accent.solid,
            ),
            textAlign: TextAlign.center,
          ),
        ],
        const SizedBox(height: 16),
        Container(
          padding: const EdgeInsets.symmetric(horizontal: 20, vertical: 5),
          decoration: BoxDecoration(
            color: kWhite.withValues(alpha: 0.09),
            borderRadius: BorderRadius.circular(999),
            border: Border.all(
              color: kWhite.withValues(alpha: 0.14),
              width: 1,
            ),
          ),
          child: Text(
            w.meaning,
            style: faStyle(size: 20, weight: FontWeight.w700),
            textAlign: TextAlign.center,
          ),
        ),
        if (w.beispiel.isNotEmpty) ...<Widget>[
          const SizedBox(height: 12),
          Directionality(
            textDirection: TextDirection.ltr,
            child: Text(
              w.beispiel,
              style: latinStyle(size: 15, color: kMuted, height: 26 / 15),
              textAlign: TextAlign.center,
            ),
          ),
        ],
        const Spacer(),
        Text('برای ترجمه‌ی مثال بزن',
            style: faStyle(size: 12, color: kMuted)),
      ],
    );
  }

  Widget _back(PlateColor accent) {
    return Column(
      children: <Widget>[
        const Spacer(),
        Text(
          w.meaning,
          style: faStyle(size: 28, weight: FontWeight.w700, height: 44 / 28),
          textAlign: TextAlign.center,
        ),
        if (w.tarjomeh.isNotEmpty) ...<Widget>[
          const SizedBox(height: 10),
          Text(
            w.tarjomeh,
            style: faStyle(size: 15, color: kMuted, height: 2),
            textAlign: TextAlign.center,
          ),
        ],
        if (w.displayExtra.isNotEmpty) ...<Widget>[
          const SizedBox(height: 10),
          Text(
            w.displayExtra,
            style: faStyle(
              size: 14,
              weight: FontWeight.w700,
              color: accent.solid,
            ),
            textAlign: TextAlign.center,
          ),
        ],
        const Spacer(),
        Text('برگرد به لغت', style: faStyle(size: 12, color: kMuted)),
      ],
    );
  }
}

class _FlashActions extends StatelessWidget {
  const _FlashActions({
    required this.c,
    required this.onNo,
    required this.onSpeak,
    required this.onYes,
  });
  final AppController c;
  final VoidCallback onNo;
  final VoidCallback onSpeak;
  final VoidCallback onYes;

  @override
  Widget build(BuildContext context) {
    final PlateColor accent = accentOf(c);
    Widget box({
      required Gradient brush,
      required Widget child,
      required VoidCallback onTap,
      double? width,
    }) {
      return PressScale(
        onTap: onTap,
        child: GlassBox(
          radius: 22,
          gradient: brush,
          overlay: tintOverlay,
          child: SizedBox(height: 64, width: width, child: Center(child: child)),
        ),
      );
    }

    return Row(
      children: <Widget>[
        Expanded(
          child: box(
            brush: greyTint,
            onTap: onNo,
            child: Text('هنوز نه',
                style: faStyle(size: 18, weight: FontWeight.w700)),
          ),
        ),
        const SizedBox(width: 12),
        PressScale(
          onTap: onSpeak,
          child: const GlassBox(
            radius: 22,
            child: SizedBox(
              width: 64,
              height: 64,
              child: Center(child: PwaIcon(PwaIcons.volume, size: 27)),
            ),
          ),
        ),
        const SizedBox(width: 12),
        Expanded(
          child: box(
            brush: accentDark(accent),
            onTap: onYes,
            child: Row(
              mainAxisAlignment: MainAxisAlignment.center,
              children: <Widget>[
                const PwaIcon(PwaIcons.check, size: 23),
                const SizedBox(width: 8),
                Text('بلدم',
                    style: faStyle(size: 18, weight: FontWeight.w700)),
              ],
            ),
          ),
        ),
      ],
    );
  }
}

// ---------------- Quiz ----------------
class QuizTabScreen extends StatefulWidget {
  const QuizTabScreen({super.key, required this.c});
  final AppController c;

  @override
  State<QuizTabScreen> createState() => _QuizTabScreenState();
}

class _QuizTabScreenState extends State<QuizTabScreen> {
  String? _sectionKey;
  String? _lessonGroupId;
  int _seed = DateTime.now().millisecondsSinceEpoch;
  int _index = 0;
  int? _picked;
  int _score = 0;

  void _restart() {
    setState(() {
      _seed = DateTime.now().millisecondsSinceEpoch;
      _index = 0;
      _picked = null;
      _score = 0;
    });
  }

  @override
  Widget build(BuildContext context) {
    final AppController c = widget.c;
    final PlateColor accent = accentOf(c);
    final List<SecInfo> sections = c.sections;
    SecInfo? hero;
    for (final SecInfo s in sections) {
      if (s.mastered < s.wordCount) {
        hero = s;
        break;
      }
    }
    _sectionKey ??= hero?.key ?? 'a1';
    final String secKey = _sectionKey!;
    final List<GrpInfo> groups = c.groupsOf(secKey);
    final RepoData? data = c.data;
    final List<Question> questions = data == null
        ? <Question>[]
        : buildQuiz(
            c.wordsOf(secKey, _lessonGroupId ?? ''),
            data.section(secKey).words,
            _seed,
            10,
          );
    final Question? q =
        _index < questions.length ? questions[_index] : null;
    final Word? target = q == null ? null : data?.wordById(q.wordId);
    final bool asksGerman = q?.prompt.startsWith('معادل آلمانی') ?? false;

    return ListView(
      padding: const EdgeInsets.fromLTRB(16, 8, 16, 120),
      children: <Widget>[
        Text('آزمون لغت', style: faStyle(size: 26, weight: FontWeight.w700)),
        const SizedBox(height: 12),
        SingleChildScrollView(
          scrollDirection: Axis.horizontal,
          child: Row(
            children: <Widget>[
              for (final SecInfo sec in sections) ...<Widget>[
                FilterChip(
                  text: sec.key.toUpperCase(),
                  selected: secKey == sec.key,
                  accent: accent,
                  onTap: () {
                    _sectionKey = sec.key;
                    _lessonGroupId = null;
                    _restart();
                  },
                ),
                const SizedBox(width: 8),
              ],
            ],
          ),
        ),
        const SizedBox(height: 12),
        SingleChildScrollView(
          scrollDirection: Axis.horizontal,
          child: Row(
            children: <Widget>[
              FilterChip(
                text: 'همه',
                selected: _lessonGroupId == null,
                accent: accent,
                onTap: () {
                  _lessonGroupId = null;
                  _restart();
                },
              ),
              for (int i = 0; i < groups.length; i++) ...<Widget>[
                const SizedBox(width: 8),
                FilterChip(
                  text: 'درس ${i + 1}',
                  selected: _lessonGroupId == groups[i].id,
                  accent: accent,
                  onTap: () {
                    _lessonGroupId = groups[i].id;
                    _restart();
                  },
                ),
              ],
            ],
          ),
        ),
        const SizedBox(height: 12),
        if (questions.isEmpty)
          Padding(
            padding: const EdgeInsets.symmetric(vertical: 32),
            child: Center(
              child: Text('برای این درس آزمون ساخته نشد.',
                  style: faStyle(weight: FontWeight.w600)),
            ),
          )
        else if (q == null)
          GlassBox(
            radius: 32,
            padding: const EdgeInsets.all(24),
            child: Column(
              children: <Widget>[
                const PwaIcon(PwaIcons.trophy, size: 44),
                const SizedBox(height: 12),
                Text(
                  'نتیجه: $_score از ${questions.length}',
                  style: faStyle(size: 26, weight: FontWeight.w700),
                ),
                const SizedBox(height: 20),
                ChunkyButton(
                  text: 'آزمون تازه',
                  accent: accent,
                  onTap: _restart,
                ),
              ],
            ),
          )
        else ...<Widget>[
          Row(
            children: <Widget>[
              Expanded(
                child: ThinProgress(
                  progress: _index / questions.length,
                  accent: accent,
                ),
              ),
              const SizedBox(width: 12),
              Text(
                '${_index + 1}/${questions.length}',
                style: latinStyle(size: 18, weight: FontWeight.w700),
              ),
            ],
          ),
          const SizedBox(height: 12),
          GlassBox(
            radius: 32,
            padding: const EdgeInsets.all(24),
            child: Column(
              children: <Widget>[
                Text(
                  asksGerman ? 'معادل آلمانی کدام است؟' : 'معنی فارسی کدام است؟',
                  style: faStyle(
                    size: 18,
                    color: kWhite.withValues(alpha: 0.85),
                  ),
                  textAlign: TextAlign.center,
                ),
                const SizedBox(height: 12),
                Directionality(
                  textDirection: TextDirection.ltr,
                  child: Text(
                    asksGerman
                        ? (target?.meaning ?? q.prompt)
                        : (target?.word ?? q.prompt),
                    style: latinStyle(size: 32, weight: FontWeight.w700),
                    textAlign: TextAlign.center,
                  ),
                ),
                if (!asksGerman && target != null) ...<Widget>[
                  const SizedBox(height: 16),
                  PressScale(
                    onTap: () => c.speak(target.speech),
                    child: GlassBox(
                      radius: 999,
                      padding: const EdgeInsets.symmetric(horizontal: 20),
                      child: SizedBox(
                        height: 48,
                        child: Row(
                          mainAxisSize: MainAxisSize.min,
                          children: <Widget>[
                            const PwaIcon(PwaIcons.volume, size: 21),
                            const SizedBox(width: 8),
                            Text('تلفظ',
                                style: faStyle(
                                    size: 16, weight: FontWeight.w700)),
                          ],
                        ),
                      ),
                    ),
                  ),
                ],
              ],
            ),
          ),
          const SizedBox(height: 12),
          _QuizOptions(
            c: c,
            q: q,
            picked: _picked,
            onPick: (int i) {
              final bool ok = i == q.correctIndex;
              setState(() {
                _picked = i;
                if (ok) _score++;
              });
              if (ok) {
                Haptics.correct();
              } else {
                Haptics.wrong();
              }
              c.grade(secKey, q.wordId, ok);
            },
          ),
          if (_picked != null) ...<Widget>[
            const SizedBox(height: 12),
            GlassBox(
              radius: 24,
              gradient: glassSoftFill,
              borderAlpha: 0.12,
              padding: const EdgeInsets.all(16),
              child: Column(
                children: <Widget>[
                  Text(
                    _picked == q.correctIndex
                        ? 'درست است! آفرین'
                        : 'پاسخ درست: ${q.options[q.correctIndex]}',
                    style: faStyle(size: 18, weight: FontWeight.w700),
                    textAlign: TextAlign.center,
                  ),
                  if (target != null && target.beispiel.isNotEmpty) ...<Widget>[
                    const SizedBox(height: 8),
                    Directionality(
                      textDirection: TextDirection.ltr,
                      child: Text(
                        target.beispiel,
                        style: latinStyle(size: 18),
                        textAlign: TextAlign.center,
                      ),
                    ),
                    if (target.tarjomeh.isNotEmpty) ...<Widget>[
                      const SizedBox(height: 4),
                      Text(
                        target.tarjomeh,
                        style: faStyle(
                          size: 18,
                          color: kWhite.withValues(alpha: 0.9),
                        ),
                        textAlign: TextAlign.center,
                      ),
                    ],
                  ],
                  const SizedBox(height: 16),
                  PressScale(
                    onTap: () => setState(() {
                      _index++;
                      _picked = null;
                    }),
                    child: GlassBox(
                      radius: 18,
                      gradient: accentDark(accent),
                      overlay: tintOverlay,
                      child: SizedBox(
                        height: 48,
                        child: Center(
                          child: Text(
                            'سؤال بعدی',
                            style: faStyle(
                                size: 17, weight: FontWeight.w700),
                          ),
                        ),
                      ),
                    ),
                  ),
                ],
              ),
            ),
          ],
        ],
      ],
    );
  }
}

class _QuizOptions extends StatelessWidget {
  const _QuizOptions({
    required this.c,
    required this.q,
    required this.picked,
    required this.onPick,
  });
  final AppController c;
  final Question q;
  final int? picked;
  final ValueChanged<int> onPick;

  @override
  Widget build(BuildContext context) {
    final PlateColor accent = accentOf(c);
    return Column(
      children: <Widget>[
        for (int i = 0; i < q.options.length; i++) ...<Widget>[
          PressScale(
            enabled: picked == null,
            haptic: HapticKind.none,
            onTap: () => onPick(i),
            child: GlassBox(
              radius: 22,
              gradient: picked != null && i == q.correctIndex
                  ? accentDark(accent, 0.25)
                  : picked != null && picked == i
                      ? greyTint
                      : glassFill,
              overlay:
                  picked != null && (i == q.correctIndex || picked == i)
                      ? tintOverlay
                      : null,
              padding: const EdgeInsets.all(16),
              child: Align(
                alignment: AlignmentDirectional.centerStart,
                child: q.ltrOptions
                    ? Directionality(
                        textDirection: TextDirection.ltr,
                        child: Text(
                          q.options[i],
                          style: latinStyle(
                              size: 18, weight: FontWeight.w600),
                        ),
                      )
                    : Text(
                        q.options[i],
                        style: faStyle(size: 18, weight: FontWeight.w600),
                      ),
              ),
            ),
          ),
          const SizedBox(height: 10),
        ],
      ],
    );
  }
}

class QuizScreen extends StatefulWidget {
  const QuizScreen({super.key, required this.c});
  final AppController c;

  @override
  State<QuizScreen> createState() => _QuizScreenState();
}

class _QuizScreenState extends State<QuizScreen> {
  int _seed = DateTime.now().millisecondsSinceEpoch;
  int _index = 0;
  int? _picked;
  int _score = 0;
  bool _finished = false;

  @override
  Widget build(BuildContext context) {
    final AppController c = widget.c;
    final PlateColor accent = accentOf(c);
    final String secKey = c.nav.quizSec;
    final String groupId = c.nav.quizGroupId;
    final RepoData? data = c.data;
    final List<Word> target = c.wordsOf(secKey, groupId);
    final int maxQ = groupId.isEmpty ? 20 : math.max(1, target.length);
    final List<Question> questions = data == null
        ? <Question>[]
        : buildQuiz(target, data.section(secKey).words, _seed, maxQ);

    if (questions.isEmpty) {
      return Center(
        child: Text('برای این گروه آزمون ساخته نشد.', style: faStyle()),
      );
    }
    if (_index >= questions.length) {
      final bool passed = _score >= questions.length * kPassRatio;
      if (!_finished) {
        _finished = true;
        WidgetsBinding.instance.addPostFrameCallback((_) {
          if (passed) c.completeGroup(secKey, groupId);
        });
      }
      return Center(
        child: Padding(
          padding: const EdgeInsets.all(20),
          child: Column(
            mainAxisSize: MainAxisSize.min,
            children: <Widget>[
              const PwaIcon(PwaIcons.trophy, size: 44),
              const SizedBox(height: 12),
              Text(
                passed ? 'درس کامل شد!' : 'کمی دیگر تمرین کن',
                style: faStyle(size: 22, weight: FontWeight.w700),
              ),
              const SizedBox(height: 8),
              Text(
                'نتیجه: $_score از ${questions.length}',
                style: faStyle(color: kMuted),
              ),
              const SizedBox(height: 20),
              if (passed) ...<Widget>[
                ChunkyButton(
                  text: 'درس بعدی',
                  accent: accent,
                  onTap: () {
                    GrpInfo? next;
                    for (final GrpInfo g in c.groupsOf(secKey)) {
                      if (!g.completed) {
                        next = g;
                        break;
                      }
                    }
                    if (next != null) {
                      c.go(
                        NavState(ScreenKind.words)
                          ..sectionKey = secKey
                          ..groupId = next.id,
                      );
                    } else {
                      c.goTab(ScreenKind.home);
                    }
                  },
                ),
                const SizedBox(height: 10),
              ],
              ChunkyButton(
                text: 'آزمون دوباره',
                accent: accent,
                secondary: true,
                onTap: () => setState(() {
                  _seed = DateTime.now().millisecondsSinceEpoch;
                  _index = 0;
                  _picked = null;
                  _score = 0;
                  _finished = false;
                }),
              ),
            ],
          ),
        ),
      );
    }
    final Question q = questions[_index];
    return Padding(
      padding: const EdgeInsets.fromLTRB(20, 20, 20, 116),
      child: ListView(
        children: <Widget>[
          Row(
            children: <Widget>[
              Expanded(
                child: ThinProgress(
                  progress: _index / questions.length,
                  accent: accent,
                ),
              ),
              const SizedBox(width: 12),
              Text(
                '${_index + 1}/${questions.length}',
                style: latinStyle(size: 18, weight: FontWeight.w700),
              ),
            ],
          ),
          const SizedBox(height: 16),
          GlassBox(
            radius: 32,
            padding: const EdgeInsets.all(24),
            child: Text(
              q.prompt,
              style: faStyle(size: 20, weight: FontWeight.w600),
              textAlign: TextAlign.center,
            ),
          ),
          const SizedBox(height: 16),
          _QuizOptions(
            c: c,
            q: q,
            picked: _picked,
            onPick: (int i) {
              final bool ok = i == q.correctIndex;
              setState(() {
                _picked = i;
                if (ok) _score++;
              });
              if (ok) {
                Haptics.correct();
              } else {
                Haptics.wrong();
              }
              c.grade(secKey, q.wordId, ok);
            },
          ),
          if (_picked != null) ...<Widget>[
            const SizedBox(height: 6),
            ChunkyButton(
              text: 'پرسش بعدی',
              accent: accent,
              onTap: () => setState(() {
                _index++;
                _picked = null;
              }),
            ),
          ],
        ],
      ),
    );
  }
}
