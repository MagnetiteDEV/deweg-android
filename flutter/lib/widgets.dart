// iOS-style glass design system: real BackdropFilter blur (the preview's
// backdrop-filter), custom components only — no Material, no Cupertino
// chrome, no ripple. Press feedback is a spring scale + gentle haptic.
import 'dart:math' as math;
import 'dart:ui' as ui;

import 'package:flutter/widgets.dart';

import 'icons.dart';
import 'platform.dart';

// ---------- palette (exact preview / PWA values) ----------
class PlateColor {
  const PlateColor(this.id, this.fa, this.solid, this.light, this.dark);
  final String id;
  final String fa;
  final Color solid;
  final Color light;
  final Color dark;

  LinearGradient get grad => cssGradient(135, <(double, Color)>[
        (0, light),
        (1, dark),
      ]);

  LinearGradient get mutedGrad => cssGradient(135, <(double, Color)>[
        (0, saturate(light, 0.88)),
        (1, saturate(dark, 0.88)),
      ]);
}

const List<PlateColor> kPalette = <PlateColor>[
  PlateColor('blue', 'آبی', Color(0xFF317AF6), Color(0xFF569DFB),
      Color(0xFF1949E6)),
  PlateColor('indigo', 'نیلی', Color(0xFF5E5CEB), Color(0xFF7780F8),
      Color(0xFF4E3FD5)),
  PlateColor('purple', 'بنفش', Color(0xFF9C54E8), Color(0xFFBF72F3),
      Color(0xFF6F34D5)),
  PlateColor('red', 'قرمز', Color(0xFFF33F63), Color(0xFFFB606F),
      Color(0xFFE7235D)),
  PlateColor('orange', 'نارنجی', Color(0xFFFB8B23), Color(0xFFFFB83D),
      Color(0xFFF8651B)),
  PlateColor('teal', 'سبزآبی', Color(0xFF16B9DA), Color(0xFF35DDE9),
      Color(0xFF108EBC)),
  PlateColor('pink', 'صورتی', Color(0xFFEE58BC), Color(0xFFFA80C5),
      Color(0xFFDC38B5)),
];

PlateColor plateById(String id) =>
    kPalette.firstWhere((PlateColor p) => p.id == id, orElse: () => kPalette[0]);

const Color kWhite = Color(0xFFFFFFFF);
const Color kBlack = Color(0xFF000000);
const Color kMuted = Color(0xD9FFFFFF); // white 85%
const Color kCharcoal = Color(0xFF16161C);

Color darken(Color c, double amount) => Color.fromARGB(
      (c.a * 255).round(),
      (c.r * 255 * (1 - amount)).round(),
      (c.g * 255 * (1 - amount)).round(),
      (c.b * 255 * (1 - amount)).round(),
    );

Color saturate(Color c, double s) {
  final double grey = 0.2126 * c.r + 0.7152 * c.g + 0.0722 * c.b;
  double ch(double v) => (grey + (v - grey) * s).clamp(0.0, 1.0);
  return Color.fromARGB(
    (c.a * 255).round(),
    (ch(c.r) * 255).round(),
    (ch(c.g) * 255).round(),
    (ch(c.b) * 255).round(),
  );
}

/// CSS linear-gradient(<angle>deg, stops…) as a Flutter gradient.
LinearGradient cssGradient(double angleDeg, List<(double, Color)> stops) {
  final double rad = angleDeg * math.pi / 180;
  final double dx = math.sin(rad);
  final double dy = -math.cos(rad);
  return LinearGradient(
    begin: Alignment(-dx, -dy),
    end: Alignment(dx, dy),
    stops: stops.map(((double, Color) s) => s.$1).toList(),
    colors: stops.map(((double, Color) s) => s.$2).toList(),
  );
}

LinearGradient get glassFill => cssGradient(135, <(double, Color)>[
      (0, const Color(0xFF24242A).withValues(alpha: 0.94)),
      (0.45, const Color(0xFF151519).withValues(alpha: 0.95)),
      (0.78, const Color(0xFF1E1E24).withValues(alpha: 0.94)),
      (1, const Color(0xFF111115).withValues(alpha: 0.95)),
    ]);

LinearGradient get glassSoftFill => cssGradient(135, <(double, Color)>[
      (0, const Color(0xFF222228).withValues(alpha: 0.92)),
      (1, const Color(0xFF141418).withValues(alpha: 0.93)),
    ]);

LinearGradient get tintOverlay => cssGradient(120, <(double, Color)>[
      (0, const Color(0xFF0E0E11).withValues(alpha: 0.74)),
      (1, const Color(0xFF0E0E11).withValues(alpha: 0.52)),
    ]);

LinearGradient get greyTint => cssGradient(135, <(double, Color)>[
      (0, const Color(0xFF716E7C)),
      (1, const Color(0xFF35343D)),
    ]);

LinearGradient tintedPlate(PlateColor plate) =>
    cssGradient(135, <(double, Color)>[
      (0, darken(plate.light, 0.38)),
      (1, darken(plate.dark, 0.38)),
    ]);

LinearGradient accentDark(PlateColor accent, [double amount = 0.38]) =>
    cssGradient(135, <(double, Color)>[
      (0, darken(accent.light, amount)),
      (1, darken(accent.dark, amount)),
    ]);

// ---------- text ----------
TextStyle faStyle({
  double size = 16,
  FontWeight weight = FontWeight.w400,
  Color color = const Color(0xFFFFFFFF),
  double? height,
}) =>
    TextStyle(
      fontFamily: 'Vazirmatn',
      fontSize: size,
      fontWeight: weight,
      color: color,
      height: height,
    );

TextStyle latinStyle({
  double size = 16,
  FontWeight weight = FontWeight.w400,
  Color color = const Color(0xFFFFFFFF),
  double? height,
  double? letterSpacing,
}) =>
    TextStyle(
      fontFamily: 'Inter',
      fontSize: size,
      fontWeight: weight,
      color: color,
      height: height,
      letterSpacing: letterSpacing,
    );

/// German word with article colour coding (der blue / die red / das green).
class ArticleText extends StatelessWidget {
  const ArticleText(
    this.word, {
    super.key,
    this.size = 18,
    this.weight = FontWeight.w700,
    this.align = TextAlign.start,
    this.height,
  });
  final String word;
  final double size;
  final FontWeight weight;
  final TextAlign align;
  final double? height;

  @override
  Widget build(BuildContext context) {
    const Map<String, Color> colours = <String, Color>{
      'der': Color(0xFF8FC7FF),
      'die': Color(0xFFFF9DB0),
      'das': Color(0xFF7FD1B9),
    };
    final TextStyle base =
        latinStyle(size: size, weight: weight, height: height);
    final List<TextSpan> spans = <TextSpan>[];
    if (word.startsWith('der/die ')) {
      spans.add(TextSpan(
          text: 'der', style: base.copyWith(color: colours['der'])));
      spans.add(TextSpan(text: '/', style: base));
      spans.add(TextSpan(
          text: 'die', style: base.copyWith(color: colours['die'])));
      spans.add(TextSpan(text: word.substring(7), style: base));
    } else {
      String? article;
      for (final String a in colours.keys) {
        if (word.startsWith('$a ')) article = a;
      }
      if (article != null) {
        spans.add(TextSpan(
            text: article, style: base.copyWith(color: colours[article])));
        spans.add(TextSpan(text: word.substring(article.length), style: base));
      } else {
        spans.add(TextSpan(text: word, style: base));
      }
    }
    return Directionality(
      textDirection: TextDirection.ltr,
      child: Text.rich(TextSpan(children: spans), textAlign: align),
    );
  }
}

// ---------- press scale (no ripple, ever) ----------
enum HapticKind { press, tick, none }

class PressScale extends StatefulWidget {
  const PressScale({
    super.key,
    required this.child,
    required this.onTap,
    this.pressedScale = 0.94,
    this.haptic = HapticKind.press,
    this.enabled = true,
  });
  final Widget child;
  final VoidCallback onTap;
  final double pressedScale;
  final HapticKind haptic;
  final bool enabled;

  @override
  State<PressScale> createState() => _PressScaleState();
}

class _PressScaleState extends State<PressScale> {
  bool _down = false;

  void _setDown(bool v) {
    if (_down != v) setState(() => _down = v);
  }

  @override
  Widget build(BuildContext context) {
    return GestureDetector(
      behavior: HitTestBehavior.opaque,
      onTapDown: widget.enabled
          ? (_) {
              _setDown(true);
              if (widget.haptic == HapticKind.press) Haptics.press();
              if (widget.haptic == HapticKind.tick) Haptics.tick();
            }
          : null,
      onTapUp: widget.enabled ? (_) => _setDown(false) : null,
      onTapCancel: widget.enabled ? () => _setDown(false) : null,
      onTap: widget.enabled ? widget.onTap : null,
      child: AnimatedScale(
        scale: _down ? widget.pressedScale : 1.0,
        duration: const Duration(milliseconds: 160),
        curve: Curves.easeOutBack,
        child: widget.child,
      ),
    );
  }
}

// ---------- glass surface with real backdrop blur ----------
class GlassBox extends StatelessWidget {
  const GlassBox({
    super.key,
    required this.child,
    this.radius = 28,
    this.gradient,
    this.color,
    this.overlay,
    this.blur = 18,
    this.borderAlpha = 0.15,
    this.shadow = true,
    this.padding,
  });
  final Widget child;
  final double radius;
  final Gradient? gradient;
  final Color? color;
  final Gradient? overlay;
  final double blur;
  final double borderAlpha;
  final bool shadow;
  final EdgeInsetsGeometry? padding;

  @override
  Widget build(BuildContext context) {
    final BorderRadius br = BorderRadius.circular(radius);
    final Widget inner = Stack(
      children: <Widget>[
        Positioned.fill(
          child: DecoratedBox(
            decoration: BoxDecoration(
              gradient: gradient ?? (color == null ? glassFill : null),
              color: color,
            ),
            child: overlay == null
                ? const SizedBox.expand()
                : DecoratedBox(decoration: BoxDecoration(gradient: overlay)),
          ),
        ),
        Positioned(
          top: 0,
          left: radius * 0.6,
          right: radius * 0.6,
          height: 1,
          child: DecoratedBox(
            decoration: BoxDecoration(
              gradient: LinearGradient(
                colors: <Color>[
                  kWhite.withValues(alpha: 0),
                  kWhite.withValues(alpha: 0.34),
                  kWhite.withValues(alpha: 0),
                ],
              ),
            ),
          ),
        ),
        if (padding != null) Padding(padding: padding!, child: child) else child,
      ],
    );
    Widget clipped = ClipRRect(
      borderRadius: br,
      child: blur > 0
          ? BackdropFilter(
              filter: ui.ImageFilter.blur(sigmaX: blur, sigmaY: blur),
              child: inner,
            )
          : inner,
    );
    return Container(
      decoration: BoxDecoration(
        borderRadius: br,
        border: Border.all(
          color: kWhite.withValues(alpha: borderAlpha),
          width: 1,
        ),
        boxShadow: shadow
            ? <BoxShadow>[
                BoxShadow(
                  color: kBlack.withValues(alpha: 0.55),
                  offset: const Offset(0, 18),
                  blurRadius: 40,
                ),
              ]
            : null,
      ),
      child: clipped,
    );
  }
}

// ---------- buttons ----------
class ChunkyButton extends StatelessWidget {
  const ChunkyButton({
    super.key,
    required this.text,
    required this.onTap,
    required this.accent,
    this.secondary = false,
  });
  final String text;
  final VoidCallback onTap;
  final PlateColor accent;
  final bool secondary;

  @override
  Widget build(BuildContext context) {
    return PressScale(
      onTap: onTap,
      child: GlassBox(
        radius: 20,
        gradient: secondary ? glassFill : accentDark(accent),
        overlay: secondary ? null : tintOverlay,
        child: SizedBox(
          height: 56,
          child: Center(
            child: Text(
              text,
              style: faStyle(size: 18, weight: FontWeight.w700),
            ),
          ),
        ),
      ),
    );
  }
}

class GlassPillButton extends StatelessWidget {
  const GlassPillButton({
    super.key,
    required this.text,
    required this.icon,
    required this.brush,
    required this.onTap,
  });
  final String text;
  final String icon;
  final Gradient brush;
  final VoidCallback onTap;

  @override
  Widget build(BuildContext context) {
    return PressScale(
      onTap: onTap,
      child: GlassBox(
        radius: 16,
        gradient: brush,
        overlay: tintOverlay,
        child: SizedBox(
          height: 48,
          child: Row(
            mainAxisAlignment: MainAxisAlignment.center,
            children: <Widget>[
              PwaIcon(icon, size: 21),
              const SizedBox(width: 8),
              Text(text, style: faStyle(size: 16, weight: FontWeight.w700)),
            ],
          ),
        ),
      ),
    );
  }
}

class GlassWideButton extends StatelessWidget {
  const GlassWideButton({
    super.key,
    required this.text,
    required this.icon,
    required this.onTap,
  });
  final String text;
  final String icon;
  final VoidCallback onTap;

  @override
  Widget build(BuildContext context) {
    return PressScale(
      onTap: onTap,
      child: GlassBox(
        radius: 18,
        child: SizedBox(
          height: 48,
          child: Row(
            mainAxisAlignment: MainAxisAlignment.center,
            children: <Widget>[
              PwaIcon(icon, size: 20),
              const SizedBox(width: 8),
              Text(text, style: faStyle(size: 16, weight: FontWeight.w700)),
            ],
          ),
        ),
      ),
    );
  }
}

class RoundGlassButton extends StatelessWidget {
  const RoundGlassButton({
    super.key,
    required this.icon,
    required this.onTap,
    this.activeBrush,
    this.iconColor = const Color(0xFFFFFFFF),
    this.size = 44,
  });
  final String icon;
  final VoidCallback onTap;
  final Gradient? activeBrush;
  final Color iconColor;
  final double size;

  @override
  Widget build(BuildContext context) {
    return PressScale(
      onTap: onTap,
      child: GlassBox(
        radius: size / 2,
        gradient: activeBrush ?? glassFill,
        overlay: activeBrush == null ? null : tintOverlay,
        child: SizedBox(
          width: size,
          height: size,
          child: Center(child: PwaIcon(icon, size: 20, color: iconColor)),
        ),
      ),
    );
  }
}

class FilterChip extends StatelessWidget {
  const FilterChip({
    super.key,
    required this.text,
    required this.selected,
    required this.accent,
    required this.onTap,
  });
  final String text;
  final bool selected;
  final PlateColor accent;
  final VoidCallback onTap;

  @override
  Widget build(BuildContext context) {
    return PressScale(
      onTap: onTap,
      child: GlassBox(
        radius: 999,
        gradient: selected ? accentDark(accent) : glassFill,
        overlay: selected ? tintOverlay : null,
        child: Padding(
          padding: const EdgeInsets.symmetric(horizontal: 16, vertical: 10),
          child: Text(
            text,
            style: faStyle(size: 16, weight: FontWeight.w700),
          ),
        ),
      ),
    );
  }
}

// ---------- progress ----------
class ThinProgress extends StatelessWidget {
  const ThinProgress({
    super.key,
    required this.progress,
    required this.accent,
  });
  final double progress;
  final PlateColor accent;

  @override
  Widget build(BuildContext context) {
    return LayoutBuilder(
      builder: (BuildContext context, BoxConstraints constraints) {
        final double w = constraints.maxWidth;
        return Container(
          height: 14,
          decoration: BoxDecoration(
            color: kWhite.withValues(alpha: 0.10),
            borderRadius: BorderRadius.circular(999),
            border: Border.all(
              color: kWhite.withValues(alpha: 0.14),
              width: 1,
            ),
          ),
          child: Align(
            alignment: AlignmentDirectional.centerStart,
            child: TweenAnimationBuilder<double>(
              tween: Tween<double>(
                begin: 0,
                end: progress.clamp(0.0, 1.0),
              ),
              duration: const Duration(milliseconds: 500),
              curve: Curves.easeOutBack,
              builder: (BuildContext context, double v, Widget? _) {
                return Container(
                  width: w * v,
                  height: 14,
                  decoration: BoxDecoration(
                    gradient: accent.grad,
                    borderRadius: BorderRadius.circular(999),
                  ),
                );
              },
            ),
          ),
        );
      },
    );
  }
}

class ProgressRing extends StatelessWidget {
  const ProgressRing({
    super.key,
    required this.progress,
    required this.accent,
    this.size = 115,
  });
  final double progress;
  final PlateColor accent;
  final double size;

  @override
  Widget build(BuildContext context) {
    return TweenAnimationBuilder<double>(
      tween: Tween<double>(begin: 0, end: progress.clamp(0.0, 1.0)),
      duration: const Duration(milliseconds: 700),
      curve: Curves.easeOutCubic,
      builder: (BuildContext context, double v, Widget? _) {
        return CustomPaint(
          size: Size(size, size),
          painter: _RingPainter(v, accent),
        );
      },
    );
  }
}

class _RingPainter extends CustomPainter {
  _RingPainter(this.progress, this.accent);
  final double progress;
  final PlateColor accent;

  @override
  void paint(Canvas canvas, Size size) {
    const double stroke = 11;
    final Rect rect = Offset.zero & size;
    final Paint track = Paint()
      ..style = PaintingStyle.stroke
      ..strokeWidth = stroke
      ..color = kWhite.withValues(alpha: 0.22);
    canvas.drawArc(
      rect.deflate(stroke / 2),
      0,
      math.pi * 2,
      false,
      track,
    );
    final Paint fill = Paint()
      ..style = PaintingStyle.stroke
      ..strokeWidth = stroke
      ..strokeCap = StrokeCap.round
      ..shader = accent.grad.createShader(rect);
    canvas.drawArc(
      rect.deflate(stroke / 2),
      -math.pi / 2,
      math.pi * 2 * progress,
      false,
      fill,
    );
  }

  @override
  bool shouldRepaint(_RingPainter old) =>
      old.progress != progress || old.accent != accent;
}

class IosSpinner extends StatefulWidget {
  const IosSpinner({super.key, required this.accent});
  final PlateColor accent;

  @override
  State<IosSpinner> createState() => _IosSpinnerState();
}

class _IosSpinnerState extends State<IosSpinner>
    with SingleTickerProviderStateMixin {
  late final AnimationController _c = AnimationController(
    vsync: this,
    duration: const Duration(milliseconds: 900),
  )..repeat();

  @override
  void dispose() {
    _c.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    return RotationTransition(
      turns: _c,
      child: CustomPaint(
        size: const Size(36, 36),
        painter: _SpinnerPainter(widget.accent),
      ),
    );
  }
}

class _SpinnerPainter extends CustomPainter {
  _SpinnerPainter(this.accent);
  final PlateColor accent;

  @override
  void paint(Canvas canvas, Size size) {
    final Rect rect = Offset.zero & size;
    final Paint track = Paint()
      ..style = PaintingStyle.stroke
      ..strokeWidth = 4
      ..color = kWhite.withValues(alpha: 0.18);
    canvas.drawArc(rect.deflate(2), 0, math.pi * 2, false, track);
    final Paint arc = Paint()
      ..style = PaintingStyle.stroke
      ..strokeWidth = 4
      ..strokeCap = StrokeCap.round
      ..color = accent.solid;
    canvas.drawArc(rect.deflate(2), -math.pi / 2, math.pi * 1.2, false, arc);
  }

  @override
  bool shouldRepaint(_SpinnerPainter old) => old.accent != accent;
}

// ---------- iOS switch ----------
class IosSwitch extends StatelessWidget {
  const IosSwitch({
    super.key,
    required this.checked,
    required this.accent,
    required this.onChanged,
  });
  final bool checked;
  final PlateColor accent;
  final ValueChanged<bool> onChanged;

  @override
  Widget build(BuildContext context) {
    return GestureDetector(
      behavior: HitTestBehavior.opaque,
      onTap: () {
        Haptics.tick();
        onChanged(!checked);
      },
      child: AnimatedContainer(
        duration: const Duration(milliseconds: 220),
        curve: Curves.easeOutCubic,
        width: 52,
        height: 32,
        decoration: BoxDecoration(
          borderRadius: BorderRadius.circular(999),
          color: checked
              ? accent.solid
              : kWhite.withValues(alpha: 0.20),
          border: Border.all(
            color: kWhite.withValues(alpha: 0.22),
            width: 1,
          ),
        ),
        child: AnimatedAlign(
          duration: const Duration(milliseconds: 220),
          curve: Curves.easeOutBack,
          // RTL: on = knob at the left (physical), like iOS in RTL.
          alignment: checked ? Alignment.centerLeft : Alignment.centerRight,
          child: Container(
            width: 28,
            height: 28,
            margin: const EdgeInsets.symmetric(horizontal: 1),
            decoration: BoxDecoration(
              color: kWhite,
              shape: BoxShape.circle,
              boxShadow: <BoxShadow>[
                BoxShadow(
                  color: kBlack.withValues(alpha: 0.35),
                  offset: const Offset(0, 2),
                  blurRadius: 6,
                ),
              ],
            ),
          ),
        ),
      ),
    );
  }
}

// ---------- glass slider (RTL fill from the right) ----------
class GlassSlider extends StatelessWidget {
  const GlassSlider({
    super.key,
    required this.value,
    required this.accent,
    required this.onChanged,
  });
  final int value;
  final PlateColor accent;
  final ValueChanged<int> onChanged;

  void _update(double dx, double width) {
    const double inset = 17;
    final double travel = math.max(1, width - 2 * inset);
    // RTL: min at the right end, max at the left.
    final double f = ((width - inset - dx) / travel).clamp(0.0, 1.0);
    final int next = 5 + (f * 9).round() * 5;
    if (next != value) {
      Haptics.tick();
      onChanged(next);
    }
  }

  @override
  Widget build(BuildContext context) {
    final double fraction = ((value - 5) / 45).clamp(0.0, 1.0);
    return Column(
      children: <Widget>[
        LayoutBuilder(
          builder: (BuildContext context, BoxConstraints constraints) {
            final double width = constraints.maxWidth;
            final double travel = math.max(0, width - 34);
            return GestureDetector(
              behavior: HitTestBehavior.opaque,
              onTapDown: (TapDownDetails d) =>
                  _update(d.localPosition.dx, width),
              onHorizontalDragStart: (DragStartDetails d) =>
                  _update(d.localPosition.dx, width),
              onHorizontalDragUpdate: (DragUpdateDetails d) =>
                  _update(d.localPosition.dx, width),
              child: SizedBox(
                height: 44,
                child: Stack(
                  alignment: Alignment.center,
                  children: <Widget>[
                    Positioned(
                      left: 17,
                      right: 17,
                      child: Container(
                        height: 18,
                        decoration: BoxDecoration(
                          color: kWhite.withValues(alpha: 0.20),
                          borderRadius: BorderRadius.circular(999),
                          border: Border.all(
                            color: kWhite.withValues(alpha: 0.22),
                            width: 1,
                          ),
                        ),
                      ),
                    ),
                    if (fraction > 0)
                      Positioned(
                        right: 17,
                        width: travel * fraction,
                        child: Container(
                          height: 18,
                          decoration: BoxDecoration(
                            gradient: accent.grad,
                            borderRadius: BorderRadius.circular(999),
                          ),
                        ),
                      ),
                    Positioned(
                      right: fraction * travel,
                      child: Container(
                        width: 34,
                        height: 34,
                        decoration: BoxDecoration(
                          gradient: accent.grad,
                          shape: BoxShape.circle,
                          border: Border.all(
                            color: kWhite.withValues(alpha: 0.9),
                            width: 2,
                          ),
                          boxShadow: <BoxShadow>[
                            BoxShadow(
                              color: kBlack.withValues(alpha: 0.55),
                              offset: const Offset(0, 6),
                              blurRadius: 16,
                            ),
                          ],
                        ),
                      ),
                    ),
                  ],
                ),
              ),
            );
          },
        ),
        const Padding(
          padding: EdgeInsets.symmetric(horizontal: 17),
          child: Row(
            mainAxisAlignment: MainAxisAlignment.spaceBetween,
            children: <Widget>[
              // RTL row: first child sits at the right = min.
              _SliderEndLabel('5'),
              _SliderEndLabel('50'),
            ],
          ),
        ),
      ],
    );
  }
}

class _SliderEndLabel extends StatelessWidget {
  const _SliderEndLabel(this.text);
  final String text;

  @override
  Widget build(BuildContext context) {
    return Text(
      text,
      style: latinStyle(size: 12, color: kMuted),
    );
  }
}

// ---------- node (path / lesson) ----------
LinearGradient nodeFaceGradient(int state) {
  const Color ink0 = Color(0xFF070709);
  const Color ink1 = Color(0xFF0A0A0D);
  const Color ink2 = Color(0xFF0C0C0F);
  switch (state) {
    case 0: // done
      return cssGradient(102, <(double, Color)>[
        (0, ink0.withValues(alpha: 0.97)),
        (0.34, ink1.withValues(alpha: 0.90)),
        (0.57, ink2.withValues(alpha: 0.38)),
        (0.84, kWhite.withValues(alpha: 0.14)),
      ]);
    case 2: // locked
      return cssGradient(102, <(double, Color)>[
        (0, ink0.withValues(alpha: 0.97)),
        (0.34, ink1.withValues(alpha: 0.95)),
        (0.57, ink2.withValues(alpha: 0.64)),
        (0.84, kWhite.withValues(alpha: 0.05)),
      ]);
    default: // current
      return cssGradient(102, <(double, Color)>[
        (0, ink0.withValues(alpha: 0.97)),
        (0.34, ink1.withValues(alpha: 0.93)),
        (0.57, ink2.withValues(alpha: 0.48)),
        (0.84, kWhite.withValues(alpha: 0.07)),
      ]);
  }
}

LinearGradient facePlateGradient(PlateColor plate, int state) {
  if (state == 2) {
    return cssGradient(135, <(double, Color)>[
      (0, darken(saturate(plate.light, 0.88), 0.62)),
      (1, darken(saturate(plate.dark, 0.88), 0.62)),
    ]);
  }
  return cssGradient(135, <(double, Color)>[
    (0, darken(plate.light, 0.55)),
    (1, darken(plate.dark, 0.55)),
  ]);
}

/// 82dp squircle node: rotated saturated plate behind, near-black glass
/// face with real backdrop blur over it, hollow outline icon.
class NodeFace extends StatelessWidget {
  const NodeFace({
    super.key,
    required this.plate,
    required this.state,
    required this.icon,
    this.iconSize = 36,
  });
  final PlateColor plate;
  final int state; // 0 done, 1 current, 2 locked
  final String icon;
  final double iconSize;

  @override
  Widget build(BuildContext context) {
    return SizedBox(
      width: 82,
      height: 82,
      child: Stack(
        clipBehavior: Clip.none,
        alignment: Alignment.center,
        children: <Widget>[
          // Rotated plate peeking top-right (physical, not mirrored).
          Positioned(
            right: -7,
            top: -7,
            child: Transform.rotate(
              angle: 24 * math.pi / 180,
              child: Opacity(
                opacity: state == 2 ? 0.82 : 0.98,
                child: Container(
                  width: 78,
                  height: 78,
                  decoration: BoxDecoration(
                    gradient: state == 2 ? plate.mutedGrad : plate.grad,
                    borderRadius: BorderRadius.circular(25),
                    boxShadow: <BoxShadow>[
                      BoxShadow(
                        color: kBlack.withValues(alpha: 0.6),
                        offset: const Offset(0, 18),
                        blurRadius: 34,
                      ),
                    ],
                  ),
                ),
              ),
            ),
          ),
          // Face: darkened plate underlay + 102deg dark overlay, blurred.
          ClipRRect(
            borderRadius: BorderRadius.circular(25),
            child: BackdropFilter(
              filter: ui.ImageFilter.blur(sigmaX: 13, sigmaY: 13),
              child: Container(
                width: 82,
                height: 82,
                decoration: BoxDecoration(
                  gradient: facePlateGradient(plate, state),
                  borderRadius: BorderRadius.circular(25),
                  border: Border.all(
                    color: kWhite.withValues(alpha: 0.38),
                    width: 1,
                  ),
                  boxShadow: <BoxShadow>[
                    BoxShadow(
                      color: kBlack.withValues(alpha: 0.55),
                      offset: const Offset(0, 16),
                      blurRadius: 32,
                    ),
                  ],
                ),
                child: DecoratedBox(
                  decoration: BoxDecoration(
                    gradient: nodeFaceGradient(state),
                    borderRadius: BorderRadius.circular(25),
                  ),
                  child: Center(child: PwaIcon(icon, size: iconSize)),
                ),
              ),
            ),
          ),
        ],
      ),
    );
  }
}

String lessonNodeIcon(int lessonNo) {
  switch (lessonNo) {
    case 1:
      return PwaIcons.message;
    case 2:
      return PwaIcons.user;
    case 3:
      return PwaIcons.coffee;
    case 4:
      return PwaIcons.star;
    case 5:
      return PwaIcons.home;
    case 6:
      return PwaIcons.sparkles;
    case 7:
      return PwaIcons.play;
    case 8:
      return PwaIcons.coffee;
    case 9:
      return PwaIcons.zap;
    case 10:
      return PwaIcons.crown;
    default:
      return PwaIcons.star;
  }
}

// ---------- drawer row / divider ----------
class GlassDivider extends StatelessWidget {
  const GlassDivider({super.key});

  @override
  Widget build(BuildContext context) {
    return Container(
      height: 1,
      margin: const EdgeInsets.symmetric(vertical: 8),
      color: kWhite.withValues(alpha: 0.12),
    );
  }
}

class DrawerRow extends StatelessWidget {
  const DrawerRow({
    super.key,
    required this.label,
    required this.icon,
    required this.accent,
    required this.onTap,
    this.selected = false,
    this.trailing,
    this.labelSize = 16,
    this.labelLatin = false,
    this.labelUnderline = false,
  });
  final String label;
  final String icon;
  final PlateColor accent;
  final VoidCallback onTap;
  final bool selected;
  final Widget? trailing;
  final double labelSize;
  final bool labelLatin;
  final bool labelUnderline;

  @override
  Widget build(BuildContext context) {
    final TextStyle style = labelLatin
        ? latinStyle(size: labelSize, weight: FontWeight.w600).copyWith(
            decoration:
                labelUnderline ? TextDecoration.underline : TextDecoration.none,
          )
        : faStyle(size: labelSize, weight: FontWeight.w600);
    return PressScale(
      onTap: onTap,
      child: Container(
        height: 56,
        padding: const EdgeInsets.symmetric(horizontal: 12),
        decoration: BoxDecoration(
          color: selected
              ? accent.solid.withValues(alpha: 0.30)
              : const Color(0x00000000),
          borderRadius: BorderRadius.circular(16),
        ),
        child: Row(
          children: <Widget>[
            PwaIcon(icon, size: 22),
            const SizedBox(width: 12),
            Expanded(
              child: labelLatin
                  ? Directionality(
                      textDirection: TextDirection.ltr,
                      child: Text(
                        label,
                        style: style,
                        maxLines: 1,
                        overflow: TextOverflow.ellipsis,
                      ),
                    )
                  : Text(label, style: style),
            ),
            if (trailing != null) trailing!,
          ],
        ),
      ),
    );
  }
}
