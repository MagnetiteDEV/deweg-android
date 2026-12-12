// Stroke icons converted from PwaIcons.kt (Compose ImageVector).
// Path data is copied exactly: viewBox 24x24, stroke 1.9, round
// caps/joins, fill none. Do not hand-edit the path data;
// regenerate from the Kotlin source instead.

import 'package:flutter/widgets.dart';

/// Names of the available stroke icons, for use with [PwaIcon].
class PwaIcons {
  static const String add = 'add';
  static const String arrowBack = 'arrowBack';
  static const String backup = 'backup';
  static const String barChart = 'barChart';
  static const String book = 'book';
  static const String briefcase = 'briefcase';
  static const String cart = 'cart';
  static const String check = 'check';
  static const String chevL = 'chevL';
  static const String chevR = 'chevR';
  static const String coffee = 'coffee';
  static const String compass = 'compass';
  static const String copy = 'copy';
  static const String cross = 'cross';
  static const String crown = 'crown';
  static const String download = 'download';
  static const String eye = 'eye';
  static const String flame = 'flame';
  static const String folder = 'folder';
  static const String gear = 'gear';
  static const String gem = 'gem';
  static const String grad = 'grad';
  static const String headphones = 'headphones';
  static const String heart = 'heart';
  static const String home = 'home';
  static const String landmark = 'landmark';
  static const String layers = 'layers';
  static const String lock = 'lock';
  static const String menu = 'menu';
  static const String message = 'message';
  static const String play = 'play';
  static const String plusSq = 'plusSq';
  static const String quiz = 'quiz';
  static const String rotate = 'rotate';
  static const String search = 'search';
  static const String share = 'share';
  static const String shuffle = 'shuffle';
  static const String sparkles = 'sparkles';
  static const String star = 'star';
  static const String target = 'target';
  static const String trash = 'trash';
  static const String trophy = 'trophy';
  static const String upload = 'upload';
  static const String user = 'user';
  static const String volume = 'volume';
  static const String vibrate = 'vibrate';
  static const String x = 'x';
  static const String zap = 'zap';
}

/// A 24x24 stroke icon drawn at [size] logical pixels.
///
/// [name] should be one of the [PwaIcons] constants; an unknown
/// name draws nothing. [strokeWidth] is in 24x24 viewBox units
/// and scales proportionally with [size].
class PwaIcon extends StatelessWidget {
  const PwaIcon(
    this.name, {
    super.key,
    this.size = 24,
    this.color = const Color(0xFFFFFFFF),
    this.strokeWidth = 1.9,
  });

  final String name;
  final double size;
  final Color color;
  final double strokeWidth;

  @override
  Widget build(BuildContext context) {
    return CustomPaint(
      size: Size(size, size),
      painter: _PwaIconPainter(
        name: name,
        color: color,
        strokeWidth: strokeWidth,
      ),
    );
  }
}

class _PwaIconPainter extends CustomPainter {
  const _PwaIconPainter({
    required this.name,
    required this.color,
    required this.strokeWidth,
  });

  final String name;
  final Color color;
  final double strokeWidth;

  @override
  void paint(Canvas canvas, Size size) {
    if (size.width <= 0 || size.height <= 0) {
      return;
    }
    final paint = Paint()
      ..color = color
      ..style = PaintingStyle.stroke
      // The canvas is scaled from the 24x24 viewBox to [size]
      // below, so the effective on-screen stroke width is
      // strokeWidth * size / 24.
      ..strokeWidth = strokeWidth
      ..strokeCap = StrokeCap.round
      ..strokeJoin = StrokeJoin.round;
    canvas.save();
    canvas.scale(size.width / 24, size.height / 24);
    canvas.drawPath(_pwaIconPath(name), paint);
    canvas.restore();
  }

  @override
  bool shouldRepaint(covariant _PwaIconPainter oldDelegate) {
    return name != oldDelegate.name ||
        color != oldDelegate.color ||
        strokeWidth != oldDelegate.strokeWidth;
  }
}

/// Builds the 24x24 viewBox path for the icon called [name].
Path _pwaIconPath(String name) {
  final path = Path();
  switch (name) {
    case PwaIcons.add:
      path.moveTo(12.0, 5.0);
      path.lineTo(12.0, 19.0);
      path.moveTo(5.0, 12.0);
      path.lineTo(19.0, 12.0);
      break;
    case PwaIcons.arrowBack:
      path.moveTo(19.0, 12.0);
      path.lineTo(5.0, 12.0);
      path.moveTo(12.0, 19.0);
      path.lineTo(5.0, 12.0);
      path.lineTo(12.0, 5.0);
      break;
    case PwaIcons.backup:
      path.moveTo(4.0, 14.9);
      path.arcToPoint(
        Offset(15.7, 8.0),
        radius: Radius.elliptical(7.0, 7.0),
        rotation: 0.0,
        largeArc: true,
        clockwise: true,
      );
      path.lineTo(17.5, 8.0);
      path.arcToPoint(
        Offset(20.0, 16.2),
        radius: Radius.elliptical(4.5, 4.5),
        rotation: 0.0,
        largeArc: false,
        clockwise: true,
      );
      path.moveTo(12.0, 21.0);
      path.lineTo(12.0, 13.0);
      path.moveTo(8.0, 17.0);
      path.lineTo(12.0, 13.0);
      path.lineTo(16.0, 17.0);
      break;
    case PwaIcons.barChart:
      path.moveTo(3.0, 3.0);
      path.lineTo(3.0, 19.0);
      path.arcToPoint(
        Offset(5.0, 21.0),
        radius: Radius.elliptical(2.0, 2.0),
        rotation: 0.0,
        largeArc: false,
        clockwise: false,
      );
      path.lineTo(21.0, 21.0);
      path.moveTo(18.0, 17.0);
      path.lineTo(18.0, 9.0);
      path.moveTo(13.0, 17.0);
      path.lineTo(13.0, 5.0);
      path.moveTo(8.0, 17.0);
      path.lineTo(8.0, 14.0);
      break;
    case PwaIcons.book:
      path.moveTo(12.0, 7.0);
      path.lineTo(12.0, 21.0);
      path.moveTo(3.0, 18.0);
      path.arcToPoint(
        Offset(2.0, 17.0),
        radius: Radius.elliptical(1.0, 1.0),
        rotation: 0.0,
        largeArc: false,
        clockwise: true,
      );
      path.lineTo(2.0, 4.0);
      path.arcToPoint(
        Offset(3.0, 3.0),
        radius: Radius.elliptical(1.0, 1.0),
        rotation: 0.0,
        largeArc: false,
        clockwise: true,
      );
      path.lineTo(8.0, 3.0);
      path.arcToPoint(
        Offset(12.0, 7.0),
        radius: Radius.elliptical(4.0, 4.0),
        rotation: 0.0,
        largeArc: false,
        clockwise: true,
      );
      path.arcToPoint(
        Offset(16.0, 3.0),
        radius: Radius.elliptical(4.0, 4.0),
        rotation: 0.0,
        largeArc: false,
        clockwise: true,
      );
      path.lineTo(21.0, 3.0);
      path.arcToPoint(
        Offset(22.0, 4.0),
        radius: Radius.elliptical(1.0, 1.0),
        rotation: 0.0,
        largeArc: false,
        clockwise: true,
      );
      path.lineTo(22.0, 17.0);
      path.arcToPoint(
        Offset(21.0, 18.0),
        radius: Radius.elliptical(1.0, 1.0),
        rotation: 0.0,
        largeArc: false,
        clockwise: true,
      );
      path.lineTo(15.0, 18.0);
      path.arcToPoint(
        Offset(12.0, 21.0),
        radius: Radius.elliptical(3.0, 3.0),
        rotation: 0.0,
        largeArc: false,
        clockwise: false,
      );
      path.arcToPoint(
        Offset(9.0, 18.0),
        radius: Radius.elliptical(3.0, 3.0),
        rotation: 0.0,
        largeArc: false,
        clockwise: false,
      );
      path.close();
      break;
    case PwaIcons.briefcase:
      path.moveTo(4.0, 7.0);
      path.lineTo(20.0, 7.0);
      path.arcToPoint(
        Offset(22.0, 9.0),
        radius: Radius.elliptical(2.0, 2.0),
        rotation: 0.0,
        largeArc: false,
        clockwise: true,
      );
      path.lineTo(22.0, 19.0);
      path.arcToPoint(
        Offset(20.0, 21.0),
        radius: Radius.elliptical(2.0, 2.0),
        rotation: 0.0,
        largeArc: false,
        clockwise: true,
      );
      path.lineTo(4.0, 21.0);
      path.arcToPoint(
        Offset(2.0, 19.0),
        radius: Radius.elliptical(2.0, 2.0),
        rotation: 0.0,
        largeArc: false,
        clockwise: true,
      );
      path.lineTo(2.0, 9.0);
      path.arcToPoint(
        Offset(4.0, 7.0),
        radius: Radius.elliptical(2.0, 2.0),
        rotation: 0.0,
        largeArc: false,
        clockwise: true,
      );
      path.close();
      path.moveTo(16.0, 21.0);
      path.lineTo(16.0, 5.0);
      path.arcToPoint(
        Offset(14.0, 3.0),
        radius: Radius.elliptical(2.0, 2.0),
        rotation: 0.0,
        largeArc: false,
        clockwise: false,
      );
      path.lineTo(10.0, 3.0);
      path.arcToPoint(
        Offset(8.0, 5.0),
        radius: Radius.elliptical(2.0, 2.0),
        rotation: 0.0,
        largeArc: false,
        clockwise: false,
      );
      path.lineTo(8.0, 21.0);
      break;
    case PwaIcons.cart:
      path.moveTo(7.0, 21.0);
      path.arcToPoint(
        Offset(9.0, 21.0),
        radius: Radius.elliptical(1.0, 1.0),
        rotation: 0.0,
        largeArc: true,
        clockwise: false,
      );
      path.arcToPoint(
        Offset(7.0, 21.0),
        radius: Radius.elliptical(1.0, 1.0),
        rotation: 0.0,
        largeArc: true,
        clockwise: false,
      );
      path.moveTo(18.0, 21.0);
      path.arcToPoint(
        Offset(20.0, 21.0),
        radius: Radius.elliptical(1.0, 1.0),
        rotation: 0.0,
        largeArc: true,
        clockwise: false,
      );
      path.arcToPoint(
        Offset(18.0, 21.0),
        radius: Radius.elliptical(1.0, 1.0),
        rotation: 0.0,
        largeArc: true,
        clockwise: false,
      );
      path.moveTo(1.0, 1.0);
      path.lineTo(5.0, 1.0);
      path.lineTo(7.68, 14.39);
      path.arcToPoint(
        Offset(9.68, 16.0),
        radius: Radius.elliptical(2.0, 2.0),
        rotation: 0.0,
        largeArc: false,
        clockwise: false,
      );
      path.lineTo(19.4, 16.0);
      path.arcToPoint(
        Offset(21.4, 14.39),
        radius: Radius.elliptical(2.0, 2.0),
        rotation: 0.0,
        largeArc: false,
        clockwise: false,
      );
      path.lineTo(23.0, 6.0);
      path.lineTo(6.0, 6.0);
      break;
    case PwaIcons.check:
      path.moveTo(20.0, 6.0);
      path.lineTo(9.0, 17.0);
      path.lineTo(4.0, 12.0);
      break;
    case PwaIcons.chevL:
      path.moveTo(15.0, 18.0);
      path.lineTo(9.0, 12.0);
      path.lineTo(15.0, 6.0);
      break;
    case PwaIcons.chevR:
      path.moveTo(9.0, 18.0);
      path.lineTo(15.0, 12.0);
      path.lineTo(9.0, 6.0);
      break;
    case PwaIcons.coffee:
      path.moveTo(17.0, 8.0);
      path.lineTo(18.0, 8.0);
      path.arcToPoint(
        Offset(18.0, 16.0),
        radius: Radius.elliptical(4.0, 4.0),
        rotation: 0.0,
        largeArc: true,
        clockwise: true,
      );
      path.lineTo(17.0, 16.0);
      path.moveTo(3.0, 8.0);
      path.lineTo(17.0, 8.0);
      path.lineTo(17.0, 17.0);
      path.arcToPoint(
        Offset(13.0, 21.0),
        radius: Radius.elliptical(4.0, 4.0),
        rotation: 0.0,
        largeArc: false,
        clockwise: true,
      );
      path.lineTo(7.0, 21.0);
      path.arcToPoint(
        Offset(3.0, 17.0),
        radius: Radius.elliptical(4.0, 4.0),
        rotation: 0.0,
        largeArc: false,
        clockwise: true,
      );
      path.close();
      path.moveTo(6.0, 2.0);
      path.lineTo(6.0, 4.0);
      path.moveTo(10.0, 2.0);
      path.lineTo(10.0, 4.0);
      path.moveTo(14.0, 2.0);
      path.lineTo(14.0, 4.0);
      break;
    case PwaIcons.compass:
      path.moveTo(2.0, 12.0);
      path.arcToPoint(
        Offset(22.0, 12.0),
        radius: Radius.elliptical(10.0, 10.0),
        rotation: 0.0,
        largeArc: true,
        clockwise: false,
      );
      path.arcToPoint(
        Offset(2.0, 12.0),
        radius: Radius.elliptical(10.0, 10.0),
        rotation: 0.0,
        largeArc: true,
        clockwise: false,
      );
      path.moveTo(16.24, 7.76);
      path.lineTo(14.12, 14.12);
      path.lineTo(7.76, 16.24);
      path.lineTo(9.88, 9.88);
      path.lineTo(16.24, 7.76);
      path.close();
      break;
    case PwaIcons.copy:
      path.moveTo(11.0, 9.0);
      path.lineTo(20.0, 9.0);
      path.arcToPoint(
        Offset(22.0, 11.0),
        radius: Radius.elliptical(2.0, 2.0),
        rotation: 0.0,
        largeArc: false,
        clockwise: true,
      );
      path.lineTo(22.0, 20.0);
      path.arcToPoint(
        Offset(20.0, 22.0),
        radius: Radius.elliptical(2.0, 2.0),
        rotation: 0.0,
        largeArc: false,
        clockwise: true,
      );
      path.lineTo(11.0, 22.0);
      path.arcToPoint(
        Offset(9.0, 20.0),
        radius: Radius.elliptical(2.0, 2.0),
        rotation: 0.0,
        largeArc: false,
        clockwise: true,
      );
      path.lineTo(9.0, 11.0);
      path.arcToPoint(
        Offset(11.0, 9.0),
        radius: Radius.elliptical(2.0, 2.0),
        rotation: 0.0,
        largeArc: false,
        clockwise: true,
      );
      path.close();
      path.moveTo(5.0, 15.0);
      path.lineTo(4.0, 15.0);
      path.arcToPoint(
        Offset(2.0, 13.0),
        radius: Radius.elliptical(2.0, 2.0),
        rotation: 0.0,
        largeArc: false,
        clockwise: true,
      );
      path.lineTo(2.0, 4.0);
      path.arcToPoint(
        Offset(4.0, 2.0),
        radius: Radius.elliptical(2.0, 2.0),
        rotation: 0.0,
        largeArc: false,
        clockwise: true,
      );
      path.lineTo(13.0, 2.0);
      path.arcToPoint(
        Offset(15.0, 4.0),
        radius: Radius.elliptical(2.0, 2.0),
        rotation: 0.0,
        largeArc: false,
        clockwise: true,
      );
      path.lineTo(15.0, 5.0);
      break;
    case PwaIcons.cross:
      path.moveTo(11.0, 2.0);
      path.arcToPoint(
        Offset(9.0, 4.0),
        radius: Radius.elliptical(2.0, 2.0),
        rotation: 0.0,
        largeArc: false,
        clockwise: false,
      );
      path.lineTo(9.0, 9.0);
      path.lineTo(4.0, 9.0);
      path.arcToPoint(
        Offset(2.0, 11.0),
        radius: Radius.elliptical(2.0, 2.0),
        rotation: 0.0,
        largeArc: false,
        clockwise: false,
      );
      path.lineTo(2.0, 13.0);
      path.arcToPoint(
        Offset(4.0, 15.0),
        radius: Radius.elliptical(2.0, 2.0),
        rotation: 0.0,
        largeArc: false,
        clockwise: false,
      );
      path.lineTo(9.0, 15.0);
      path.lineTo(9.0, 20.0);
      path.arcToPoint(
        Offset(11.0, 22.0),
        radius: Radius.elliptical(2.0, 2.0),
        rotation: 0.0,
        largeArc: false,
        clockwise: false,
      );
      path.lineTo(13.0, 22.0);
      path.arcToPoint(
        Offset(15.0, 20.0),
        radius: Radius.elliptical(2.0, 2.0),
        rotation: 0.0,
        largeArc: false,
        clockwise: false,
      );
      path.lineTo(15.0, 15.0);
      path.lineTo(20.0, 15.0);
      path.arcToPoint(
        Offset(22.0, 13.0),
        radius: Radius.elliptical(2.0, 2.0),
        rotation: 0.0,
        largeArc: false,
        clockwise: false,
      );
      path.lineTo(22.0, 11.0);
      path.arcToPoint(
        Offset(20.0, 9.0),
        radius: Radius.elliptical(2.0, 2.0),
        rotation: 0.0,
        largeArc: false,
        clockwise: false,
      );
      path.lineTo(15.0, 9.0);
      path.lineTo(15.0, 4.0);
      path.arcToPoint(
        Offset(13.0, 2.0),
        radius: Radius.elliptical(2.0, 2.0),
        rotation: 0.0,
        largeArc: false,
        clockwise: false,
      );
      path.lineTo(11.0, 2.0);
      path.close();
      break;
    case PwaIcons.crown:
      path.moveTo(11.56, 3.27);
      path.arcToPoint(
        Offset(12.44, 3.27),
        radius: Radius.elliptical(0.5, 0.5),
        rotation: 0.0,
        largeArc: false,
        clockwise: true,
      );
      path.lineTo(15.39, 8.87);
      path.arcToPoint(
        Offset(16.91, 9.16),
        radius: Radius.elliptical(1.0, 1.0),
        rotation: 0.0,
        largeArc: false,
        clockwise: false,
      );
      path.lineTo(21.18, 5.5);
      path.arcToPoint(
        Offset(21.98, 6.02),
        radius: Radius.elliptical(0.5, 0.5),
        rotation: 0.0,
        largeArc: false,
        clockwise: true,
      );
      path.lineTo(19.15, 16.26);
      path.arcToPoint(
        Offset(18.19, 17.0),
        radius: Radius.elliptical(1.0, 1.0),
        rotation: 0.0,
        largeArc: false,
        clockwise: true,
      );
      path.lineTo(5.81, 17.0);
      path.arcToPoint(
        Offset(4.85, 16.26),
        radius: Radius.elliptical(1.0, 1.0),
        rotation: 0.0,
        largeArc: false,
        clockwise: true,
      );
      path.lineTo(2.02, 6.02);
      path.arcToPoint(
        Offset(2.82, 5.5),
        radius: Radius.elliptical(0.5, 0.5),
        rotation: 0.0,
        largeArc: false,
        clockwise: true,
      );
      path.lineTo(7.09, 9.16);
      path.arcToPoint(
        Offset(8.61, 8.87),
        radius: Radius.elliptical(1.0, 1.0),
        rotation: 0.0,
        largeArc: false,
        clockwise: false,
      );
      path.close();
      path.moveTo(5.0, 21.0);
      path.lineTo(19.0, 21.0);
      break;
    case PwaIcons.download:
      path.moveTo(21.0, 15.0);
      path.lineTo(21.0, 19.0);
      path.arcToPoint(
        Offset(19.0, 21.0),
        radius: Radius.elliptical(2.0, 2.0),
        rotation: 0.0,
        largeArc: false,
        clockwise: true,
      );
      path.lineTo(5.0, 21.0);
      path.arcToPoint(
        Offset(3.0, 19.0),
        radius: Radius.elliptical(2.0, 2.0),
        rotation: 0.0,
        largeArc: false,
        clockwise: true,
      );
      path.lineTo(3.0, 15.0);
      path.moveTo(7.0, 10.0);
      path.lineTo(12.0, 15.0);
      path.lineTo(17.0, 10.0);
      path.moveTo(12.0, 15.0);
      path.lineTo(12.0, 3.0);
      break;
    case PwaIcons.eye:
      path.moveTo(2.06, 12.35);
      path.arcToPoint(
        Offset(2.06, 11.65),
        radius: Radius.elliptical(1.0, 1.0),
        rotation: 0.0,
        largeArc: false,
        clockwise: true,
      );
      path.arcToPoint(
        Offset(21.94, 11.65),
        radius: Radius.elliptical(10.75, 10.75),
        rotation: 0.0,
        largeArc: false,
        clockwise: true,
      );
      path.arcToPoint(
        Offset(21.94, 12.35),
        radius: Radius.elliptical(1.0, 1.0),
        rotation: 0.0,
        largeArc: false,
        clockwise: true,
      );
      path.arcToPoint(
        Offset(2.06, 12.35),
        radius: Radius.elliptical(10.75, 10.75),
        rotation: 0.0,
        largeArc: false,
        clockwise: true,
      );
      path.moveTo(9.0, 12.0);
      path.arcToPoint(
        Offset(15.0, 12.0),
        radius: Radius.elliptical(3.0, 3.0),
        rotation: 0.0,
        largeArc: true,
        clockwise: false,
      );
      path.arcToPoint(
        Offset(9.0, 12.0),
        radius: Radius.elliptical(3.0, 3.0),
        rotation: 0.0,
        largeArc: true,
        clockwise: false,
      );
      path.close();
      break;
    case PwaIcons.flame:
      path.moveTo(8.5, 14.5);
      path.arcToPoint(
        Offset(11.0, 12.0),
        radius: Radius.elliptical(2.5, 2.5),
        rotation: 0.0,
        largeArc: false,
        clockwise: false,
      );
      path.cubicTo(11.0, 10.62, 10.5, 10.0, 10.0, 9.0);
      path.cubicTo(8.93, 6.86, 9.78, 4.95, 12.0, 3.0);
      path.cubicTo(12.5, 5.5, 14.0, 7.9, 16.0, 9.5);
      path.cubicTo(18.0, 11.1, 19.0, 13.0, 19.0, 15.0);
      path.arcToPoint(
        Offset(5.0, 15.0),
        radius: Radius.elliptical(7.0, 7.0),
        rotation: 0.0,
        largeArc: true,
        clockwise: true,
      );
      path.cubicTo(5.0, 13.85, 5.43, 12.71, 6.0, 12.0);
      path.arcToPoint(
        Offset(8.5, 14.5),
        radius: Radius.elliptical(2.5, 2.5),
        rotation: 0.0,
        largeArc: false,
        clockwise: false,
      );
      path.close();
      break;
    case PwaIcons.folder:
      path.moveTo(6.0, 14.0);
      path.lineTo(7.5, 11.1);
      path.arcToPoint(
        Offset(9.24, 10.0),
        radius: Radius.elliptical(2.0, 2.0),
        rotation: 0.0,
        largeArc: false,
        clockwise: true,
      );
      path.lineTo(20.0, 10.0);
      path.arcToPoint(
        Offset(21.94, 12.5),
        radius: Radius.elliptical(2.0, 2.0),
        rotation: 0.0,
        largeArc: false,
        clockwise: true,
      );
      path.lineTo(20.4, 18.5);
      path.arcToPoint(
        Offset(18.45, 20.0),
        radius: Radius.elliptical(2.0, 2.0),
        rotation: 0.0,
        largeArc: false,
        clockwise: true,
      );
      path.lineTo(4.0, 20.0);
      path.arcToPoint(
        Offset(2.0, 18.0),
        radius: Radius.elliptical(2.0, 2.0),
        rotation: 0.0,
        largeArc: false,
        clockwise: true,
      );
      path.lineTo(2.0, 5.0);
      path.arcToPoint(
        Offset(4.0, 3.0),
        radius: Radius.elliptical(2.0, 2.0),
        rotation: 0.0,
        largeArc: false,
        clockwise: true,
      );
      path.lineTo(7.9, 3.0);
      path.arcToPoint(
        Offset(9.59, 3.9),
        radius: Radius.elliptical(2.0, 2.0),
        rotation: 0.0,
        largeArc: false,
        clockwise: true,
      );
      path.lineTo(10.4, 5.1);
      path.arcToPoint(
        Offset(12.07, 6.0),
        radius: Radius.elliptical(2.0, 2.0),
        rotation: 0.0,
        largeArc: false,
        clockwise: false,
      );
      path.lineTo(18.0, 6.0);
      path.arcToPoint(
        Offset(20.0, 8.0),
        radius: Radius.elliptical(2.0, 2.0),
        rotation: 0.0,
        largeArc: false,
        clockwise: true,
      );
      path.lineTo(20.0, 10.0);
      break;
    case PwaIcons.gear:
      path.moveTo(8.8, 12.0);
      path.arcToPoint(
        Offset(15.2, 12.0),
        radius: Radius.elliptical(3.2, 3.2),
        rotation: 0.0,
        largeArc: true,
        clockwise: false,
      );
      path.arcToPoint(
        Offset(8.8, 12.0),
        radius: Radius.elliptical(3.2, 3.2),
        rotation: 0.0,
        largeArc: true,
        clockwise: false,
      );
      path.moveTo(12.0, 2.8);
      path.lineTo(12.0, 5.2);
      path.moveTo(12.0, 18.8);
      path.lineTo(12.0, 21.2);
      path.moveTo(2.8, 12.0);
      path.lineTo(5.2, 12.0);
      path.moveTo(18.8, 12.0);
      path.lineTo(21.2, 12.0);
      path.moveTo(16.81, 7.19);
      path.lineTo(18.51, 5.49);
      path.moveTo(5.49, 18.51);
      path.lineTo(7.19, 16.81);
      path.moveTo(7.19, 7.19);
      path.lineTo(5.49, 5.49);
      path.moveTo(18.51, 16.81);
      path.lineTo(16.81, 18.51);
      break;
    case PwaIcons.gem:
      path.moveTo(6.0, 3.0);
      path.lineTo(18.0, 3.0);
      path.lineTo(22.0, 9.0);
      path.lineTo(12.0, 21.0);
      path.lineTo(2.0, 9.0);
      path.close();
      path.moveTo(11.0, 3.0);
      path.lineTo(8.0, 9.0);
      path.lineTo(12.0, 21.0);
      path.lineTo(16.0, 9.0);
      path.lineTo(13.0, 3.0);
      path.moveTo(2.0, 9.0);
      path.lineTo(22.0, 9.0);
      break;
    case PwaIcons.grad:
      path.moveTo(21.42, 10.92);
      path.arcToPoint(
        Offset(21.4, 9.08),
        radius: Radius.elliptical(1.0, 1.0),
        rotation: 0.0,
        largeArc: false,
        clockwise: false,
      );
      path.lineTo(12.83, 5.18);
      path.arcToPoint(
        Offset(11.17, 5.18),
        radius: Radius.elliptical(2.0, 2.0),
        rotation: 0.0,
        largeArc: false,
        clockwise: false,
      );
      path.lineTo(2.6, 9.08);
      path.arcToPoint(
        Offset(2.6, 10.91),
        radius: Radius.elliptical(1.0, 1.0),
        rotation: 0.0,
        largeArc: false,
        clockwise: false,
      );
      path.lineTo(11.17, 14.82);
      path.arcToPoint(
        Offset(12.83, 14.82),
        radius: Radius.elliptical(2.0, 2.0),
        rotation: 0.0,
        largeArc: false,
        clockwise: false,
      );
      path.close();
      path.moveTo(22.0, 10.0);
      path.lineTo(22.0, 16.0);
      path.moveTo(6.0, 12.5);
      path.lineTo(6.0, 16.0);
      path.arcToPoint(
        Offset(18.0, 16.0),
        radius: Radius.elliptical(6.0, 3.0),
        rotation: 0.0,
        largeArc: false,
        clockwise: false,
      );
      path.lineTo(18.0, 12.5);
      break;
    case PwaIcons.headphones:
      path.moveTo(3.0, 14.0);
      path.lineTo(6.0, 14.0);
      path.arcToPoint(
        Offset(8.0, 16.0),
        radius: Radius.elliptical(2.0, 2.0),
        rotation: 0.0,
        largeArc: false,
        clockwise: true,
      );
      path.lineTo(8.0, 19.0);
      path.arcToPoint(
        Offset(6.0, 21.0),
        radius: Radius.elliptical(2.0, 2.0),
        rotation: 0.0,
        largeArc: false,
        clockwise: true,
      );
      path.lineTo(5.0, 21.0);
      path.arcToPoint(
        Offset(3.0, 19.0),
        radius: Radius.elliptical(2.0, 2.0),
        rotation: 0.0,
        largeArc: false,
        clockwise: true,
      );
      path.close();
      path.moveTo(21.0, 14.0);
      path.lineTo(18.0, 14.0);
      path.arcToPoint(
        Offset(16.0, 16.0),
        radius: Radius.elliptical(2.0, 2.0),
        rotation: 0.0,
        largeArc: false,
        clockwise: false,
      );
      path.lineTo(16.0, 19.0);
      path.arcToPoint(
        Offset(18.0, 21.0),
        radius: Radius.elliptical(2.0, 2.0),
        rotation: 0.0,
        largeArc: false,
        clockwise: false,
      );
      path.lineTo(19.0, 21.0);
      path.arcToPoint(
        Offset(21.0, 19.0),
        radius: Radius.elliptical(2.0, 2.0),
        rotation: 0.0,
        largeArc: false,
        clockwise: false,
      );
      path.close();
      path.moveTo(3.0, 14.0);
      path.lineTo(3.0, 12.0);
      path.arcToPoint(
        Offset(21.0, 12.0),
        radius: Radius.elliptical(9.0, 9.0),
        rotation: 0.0,
        largeArc: false,
        clockwise: true,
      );
      path.lineTo(21.0, 14.0);
      break;
    case PwaIcons.heart:
      path.moveTo(19.0, 14.0);
      path.cubicTo(20.49, 12.54, 22.0, 10.79, 22.0, 8.5);
      path.arcToPoint(
        Offset(16.5, 3.0),
        radius: Radius.elliptical(5.5, 5.5),
        rotation: 0.0,
        largeArc: false,
        clockwise: false,
      );
      path.cubicTo(14.74, 3.0, 13.5, 3.5, 12.0, 5.0);
      path.cubicTo(10.5, 3.5, 9.26, 3.0, 7.5, 3.0);
      path.arcToPoint(
        Offset(2.0, 8.5),
        radius: Radius.elliptical(5.5, 5.5),
        rotation: 0.0,
        largeArc: false,
        clockwise: false,
      );
      path.cubicTo(2.0, 10.8, 3.5, 12.55, 5.0, 14.0);
      path.lineTo(12.0, 21.0);
      path.close();
      break;
    case PwaIcons.home:
      path.moveTo(3.0, 9.0);
      path.lineTo(12.0, 2.0);
      path.lineTo(21.0, 9.0);
      path.lineTo(21.0, 20.0);
      path.arcToPoint(
        Offset(19.0, 22.0),
        radius: Radius.elliptical(2.0, 2.0),
        rotation: 0.0,
        largeArc: false,
        clockwise: true,
      );
      path.lineTo(5.0, 22.0);
      path.arcToPoint(
        Offset(3.0, 20.0),
        radius: Radius.elliptical(2.0, 2.0),
        rotation: 0.0,
        largeArc: false,
        clockwise: true,
      );
      path.close();
      path.moveTo(9.0, 22.0);
      path.lineTo(9.0, 12.0);
      path.lineTo(15.0, 12.0);
      path.lineTo(15.0, 22.0);
      break;
    case PwaIcons.landmark:
      path.moveTo(3.0, 22.0);
      path.lineTo(21.0, 22.0);
      path.moveTo(6.0, 18.0);
      path.lineTo(6.0, 11.0);
      path.moveTo(10.0, 18.0);
      path.lineTo(10.0, 11.0);
      path.moveTo(14.0, 18.0);
      path.lineTo(14.0, 11.0);
      path.moveTo(18.0, 18.0);
      path.lineTo(18.0, 11.0);
      path.moveTo(12.0, 2.0);
      path.lineTo(21.0, 7.0);
      path.lineTo(3.0, 7.0);
      path.lineTo(12.0, 2.0);
      path.close();
      break;
    case PwaIcons.layers:
      path.moveTo(12.83, 2.18);
      path.arcToPoint(
        Offset(11.17, 2.18),
        radius: Radius.elliptical(2.0, 2.0),
        rotation: 0.0,
        largeArc: false,
        clockwise: false,
      );
      path.lineTo(2.6, 6.08);
      path.arcToPoint(
        Offset(2.6, 7.91),
        radius: Radius.elliptical(1.0, 1.0),
        rotation: 0.0,
        largeArc: false,
        clockwise: false,
      );
      path.lineTo(11.18, 11.82);
      path.arcToPoint(
        Offset(12.84, 11.82),
        radius: Radius.elliptical(2.0, 2.0),
        rotation: 0.0,
        largeArc: false,
        clockwise: false,
      );
      path.lineTo(21.42, 7.92);
      path.arcToPoint(
        Offset(21.42, 6.09),
        radius: Radius.elliptical(1.0, 1.0),
        rotation: 0.0,
        largeArc: false,
        clockwise: false,
      );
      path.close();
      path.moveTo(22.0, 17.65);
      path.lineTo(12.83, 21.81);
      path.arcToPoint(
        Offset(11.17, 21.81),
        radius: Radius.elliptical(2.0, 2.0),
        rotation: 0.0,
        largeArc: false,
        clockwise: true,
      );
      path.lineTo(2.0, 17.65);
      path.moveTo(22.0, 12.65);
      path.lineTo(12.83, 16.81);
      path.arcToPoint(
        Offset(11.17, 16.81),
        radius: Radius.elliptical(2.0, 2.0),
        rotation: 0.0,
        largeArc: false,
        clockwise: true,
      );
      path.lineTo(2.0, 12.65);
      break;
    case PwaIcons.lock:
      path.moveTo(5.0, 11.0);
      path.lineTo(19.0, 11.0);
      path.arcToPoint(
        Offset(21.0, 13.0),
        radius: Radius.elliptical(2.0, 2.0),
        rotation: 0.0,
        largeArc: false,
        clockwise: true,
      );
      path.lineTo(21.0, 20.0);
      path.arcToPoint(
        Offset(19.0, 22.0),
        radius: Radius.elliptical(2.0, 2.0),
        rotation: 0.0,
        largeArc: false,
        clockwise: true,
      );
      path.lineTo(5.0, 22.0);
      path.arcToPoint(
        Offset(3.0, 20.0),
        radius: Radius.elliptical(2.0, 2.0),
        rotation: 0.0,
        largeArc: false,
        clockwise: true,
      );
      path.lineTo(3.0, 13.0);
      path.arcToPoint(
        Offset(5.0, 11.0),
        radius: Radius.elliptical(2.0, 2.0),
        rotation: 0.0,
        largeArc: false,
        clockwise: true,
      );
      path.close();
      path.moveTo(7.0, 11.0);
      path.lineTo(7.0, 7.0);
      path.arcToPoint(
        Offset(17.0, 7.0),
        radius: Radius.elliptical(5.0, 5.0),
        rotation: 0.0,
        largeArc: false,
        clockwise: true,
      );
      path.lineTo(17.0, 11.0);
      break;
    case PwaIcons.menu:
      path.moveTo(4.0, 6.0);
      path.lineTo(20.0, 6.0);
      path.moveTo(4.0, 12.0);
      path.lineTo(20.0, 12.0);
      path.moveTo(4.0, 18.0);
      path.lineTo(20.0, 18.0);
      break;
    case PwaIcons.message:
      path.moveTo(7.9, 20.0);
      path.arcToPoint(
        Offset(4.0, 16.1),
        radius: Radius.elliptical(9.0, 9.0),
        rotation: 0.0,
        largeArc: true,
        clockwise: false,
      );
      path.lineTo(2.0, 22.0);
      path.close();
      break;
    case PwaIcons.play:
      path.moveTo(6.0, 3.0);
      path.lineTo(20.0, 12.0);
      path.lineTo(6.0, 21.0);
      path.lineTo(6.0, 3.0);
      path.close();
      break;
    case PwaIcons.plusSq:
      path.moveTo(5.0, 3.0);
      path.lineTo(19.0, 3.0);
      path.arcToPoint(
        Offset(21.0, 5.0),
        radius: Radius.elliptical(2.0, 2.0),
        rotation: 0.0,
        largeArc: false,
        clockwise: true,
      );
      path.lineTo(21.0, 19.0);
      path.arcToPoint(
        Offset(19.0, 21.0),
        radius: Radius.elliptical(2.0, 2.0),
        rotation: 0.0,
        largeArc: false,
        clockwise: true,
      );
      path.lineTo(5.0, 21.0);
      path.arcToPoint(
        Offset(3.0, 19.0),
        radius: Radius.elliptical(2.0, 2.0),
        rotation: 0.0,
        largeArc: false,
        clockwise: true,
      );
      path.lineTo(3.0, 5.0);
      path.arcToPoint(
        Offset(5.0, 3.0),
        radius: Radius.elliptical(2.0, 2.0),
        rotation: 0.0,
        largeArc: false,
        clockwise: true,
      );
      path.close();
      path.moveTo(12.0, 8.0);
      path.lineTo(12.0, 16.0);
      path.moveTo(8.0, 12.0);
      path.lineTo(16.0, 12.0);
      break;
    case PwaIcons.quiz:
      path.moveTo(5.0, 3.0);
      path.lineTo(19.0, 3.0);
      path.arcToPoint(
        Offset(21.0, 5.0),
        radius: Radius.elliptical(2.0, 2.0),
        rotation: 0.0,
        largeArc: false,
        clockwise: true,
      );
      path.lineTo(21.0, 19.0);
      path.arcToPoint(
        Offset(19.0, 21.0),
        radius: Radius.elliptical(2.0, 2.0),
        rotation: 0.0,
        largeArc: false,
        clockwise: true,
      );
      path.lineTo(5.0, 21.0);
      path.arcToPoint(
        Offset(3.0, 19.0),
        radius: Radius.elliptical(2.0, 2.0),
        rotation: 0.0,
        largeArc: false,
        clockwise: true,
      );
      path.lineTo(3.0, 5.0);
      path.arcToPoint(
        Offset(5.0, 3.0),
        radius: Radius.elliptical(2.0, 2.0),
        rotation: 0.0,
        largeArc: false,
        clockwise: true,
      );
      path.close();
      path.moveTo(9.3, 9.2);
      path.arcToPoint(
        Offset(13.2, 11.6),
        radius: Radius.elliptical(2.7, 2.7),
        rotation: 0.0,
        largeArc: true,
        clockwise: true,
      );
      path.cubicTo(12.4, 12.05, 12.0, 12.6, 12.0, 13.5);
      path.moveTo(12.0, 17.2);
      path.lineTo(12.01, 17.2);
      break;
    case PwaIcons.rotate:
      path.moveTo(3.0, 12.0);
      path.arcToPoint(
        Offset(12.0, 3.0),
        radius: Radius.elliptical(9.0, 9.0),
        rotation: 0.0,
        largeArc: true,
        clockwise: false,
      );
      path.arcToPoint(
        Offset(5.26, 5.74),
        radius: Radius.elliptical(9.75, 9.75),
        rotation: 0.0,
        largeArc: false,
        clockwise: false,
      );
      path.lineTo(3.0, 8.0);
      path.moveTo(3.0, 3.0);
      path.lineTo(3.0, 8.0);
      path.lineTo(8.0, 8.0);
      break;
    case PwaIcons.search:
      path.moveTo(3.0, 11.0);
      path.arcToPoint(
        Offset(19.0, 11.0),
        radius: Radius.elliptical(8.0, 8.0),
        rotation: 0.0,
        largeArc: true,
        clockwise: false,
      );
      path.arcToPoint(
        Offset(3.0, 11.0),
        radius: Radius.elliptical(8.0, 8.0),
        rotation: 0.0,
        largeArc: true,
        clockwise: false,
      );
      path.close();
      path.moveTo(21.0, 21.0);
      path.lineTo(16.7, 16.7);
      break;
    case PwaIcons.share:
      path.moveTo(4.0, 12.0);
      path.lineTo(4.0, 20.0);
      path.arcToPoint(
        Offset(6.0, 22.0),
        radius: Radius.elliptical(2.0, 2.0),
        rotation: 0.0,
        largeArc: false,
        clockwise: false,
      );
      path.lineTo(18.0, 22.0);
      path.arcToPoint(
        Offset(20.0, 20.0),
        radius: Radius.elliptical(2.0, 2.0),
        rotation: 0.0,
        largeArc: false,
        clockwise: false,
      );
      path.lineTo(20.0, 12.0);
      path.moveTo(16.0, 6.0);
      path.lineTo(12.0, 2.0);
      path.lineTo(8.0, 6.0);
      path.moveTo(12.0, 2.0);
      path.lineTo(12.0, 15.0);
      break;
    case PwaIcons.shuffle:
      path.moveTo(2.0, 18.0);
      path.lineTo(6.0, 18.0);
      path.lineTo(15.5, 8.5);
      path.moveTo(2.0, 6.0);
      path.lineTo(6.0, 6.0);
      path.lineTo(8.5, 8.5);
      path.moveTo(13.5, 15.5);
      path.lineTo(16.0, 18.0);
      path.lineTo(22.0, 18.0);
      path.moveTo(18.0, 14.0);
      path.lineTo(22.0, 18.0);
      path.lineTo(18.0, 22.0);
      path.moveTo(18.0, 2.0);
      path.lineTo(22.0, 6.0);
      path.lineTo(18.0, 10.0);
      path.moveTo(15.5, 8.5);
      path.lineTo(16.0, 8.0);
      path.lineTo(22.0, 8.0);
      break;
    case PwaIcons.sparkles:
      path.moveTo(12.0, 3.0);
      path.lineTo(13.9, 8.1);
      path.lineTo(19.0, 10.0);
      path.lineTo(13.9, 11.9);
      path.lineTo(12.0, 17.0);
      path.lineTo(10.1, 11.9);
      path.lineTo(5.0, 10.0);
      path.lineTo(10.1, 8.1);
      path.lineTo(12.0, 3.0);
      path.close();
      path.moveTo(19.0, 15.0);
      path.lineTo(19.9, 17.1);
      path.lineTo(22.0, 18.0);
      path.lineTo(19.9, 18.9);
      path.lineTo(19.0, 21.0);
      path.lineTo(18.1, 18.9);
      path.lineTo(16.0, 18.0);
      path.lineTo(18.1, 17.1);
      path.lineTo(19.0, 15.0);
      path.close();
      break;
    case PwaIcons.star:
      path.moveTo(12.0, 2.0);
      path.lineTo(15.09, 8.26);
      path.lineTo(22.0, 9.27);
      path.lineTo(17.0, 14.14);
      path.lineTo(18.18, 21.02);
      path.lineTo(12.0, 17.77);
      path.lineTo(5.82, 21.02);
      path.lineTo(7.0, 14.14);
      path.lineTo(2.0, 9.27);
      path.lineTo(8.91, 8.26);
      path.lineTo(12.0, 2.0);
      path.close();
      break;
    case PwaIcons.target:
      path.moveTo(2.0, 12.0);
      path.arcToPoint(
        Offset(22.0, 12.0),
        radius: Radius.elliptical(10.0, 10.0),
        rotation: 0.0,
        largeArc: true,
        clockwise: false,
      );
      path.arcToPoint(
        Offset(2.0, 12.0),
        radius: Radius.elliptical(10.0, 10.0),
        rotation: 0.0,
        largeArc: true,
        clockwise: false,
      );
      path.close();
      path.moveTo(6.0, 12.0);
      path.arcToPoint(
        Offset(18.0, 12.0),
        radius: Radius.elliptical(6.0, 6.0),
        rotation: 0.0,
        largeArc: true,
        clockwise: false,
      );
      path.arcToPoint(
        Offset(6.0, 12.0),
        radius: Radius.elliptical(6.0, 6.0),
        rotation: 0.0,
        largeArc: true,
        clockwise: false,
      );
      path.close();
      path.moveTo(10.0, 12.0);
      path.arcToPoint(
        Offset(14.0, 12.0),
        radius: Radius.elliptical(2.0, 2.0),
        rotation: 0.0,
        largeArc: true,
        clockwise: false,
      );
      path.arcToPoint(
        Offset(10.0, 12.0),
        radius: Radius.elliptical(2.0, 2.0),
        rotation: 0.0,
        largeArc: true,
        clockwise: false,
      );
      path.close();
      break;
    case PwaIcons.trash:
      path.moveTo(3.0, 6.0);
      path.lineTo(21.0, 6.0);
      path.moveTo(19.0, 6.0);
      path.lineTo(19.0, 20.0);
      path.arcToPoint(
        Offset(17.0, 22.0),
        radius: Radius.elliptical(2.0, 2.0),
        rotation: 0.0,
        largeArc: false,
        clockwise: true,
      );
      path.lineTo(7.0, 22.0);
      path.arcToPoint(
        Offset(5.0, 20.0),
        radius: Radius.elliptical(2.0, 2.0),
        rotation: 0.0,
        largeArc: false,
        clockwise: true,
      );
      path.lineTo(5.0, 6.0);
      path.moveTo(8.0, 6.0);
      path.lineTo(8.0, 4.0);
      path.arcToPoint(
        Offset(10.0, 2.0),
        radius: Radius.elliptical(2.0, 2.0),
        rotation: 0.0,
        largeArc: false,
        clockwise: true,
      );
      path.lineTo(14.0, 2.0);
      path.arcToPoint(
        Offset(16.0, 4.0),
        radius: Radius.elliptical(2.0, 2.0),
        rotation: 0.0,
        largeArc: false,
        clockwise: true,
      );
      path.lineTo(16.0, 6.0);
      path.moveTo(10.0, 11.0);
      path.lineTo(10.0, 17.0);
      path.moveTo(14.0, 11.0);
      path.lineTo(14.0, 17.0);
      break;
    case PwaIcons.trophy:
      path.moveTo(6.0, 9.0);
      path.lineTo(4.5, 9.0);
      path.arcToPoint(
        Offset(4.5, 4.0),
        radius: Radius.elliptical(2.5, 2.5),
        rotation: 0.0,
        largeArc: false,
        clockwise: true,
      );
      path.lineTo(6.0, 4.0);
      path.moveTo(18.0, 9.0);
      path.lineTo(19.5, 9.0);
      path.arcToPoint(
        Offset(19.5, 4.0),
        radius: Radius.elliptical(2.5, 2.5),
        rotation: 0.0,
        largeArc: false,
        clockwise: false,
      );
      path.lineTo(18.0, 4.0);
      path.moveTo(4.0, 22.0);
      path.lineTo(20.0, 22.0);
      path.moveTo(10.0, 14.66);
      path.lineTo(10.0, 17.0);
      path.cubicTo(10.0, 17.55, 9.53, 17.98, 9.03, 18.21);
      path.cubicTo(7.85, 18.75, 7.0, 20.24, 7.0, 22.0);
      path.moveTo(14.0, 14.66);
      path.lineTo(14.0, 17.0);
      path.cubicTo(14.0, 17.55, 14.47, 17.98, 14.97, 18.21);
      path.cubicTo(16.15, 18.75, 17.0, 20.24, 17.0, 22.0);
      path.moveTo(18.0, 2.0);
      path.lineTo(6.0, 2.0);
      path.lineTo(6.0, 9.0);
      path.arcToPoint(
        Offset(18.0, 9.0),
        radius: Radius.elliptical(6.0, 6.0),
        rotation: 0.0,
        largeArc: false,
        clockwise: false,
      );
      path.lineTo(18.0, 2.0);
      path.close();
      break;
    case PwaIcons.upload:
      path.moveTo(21.0, 15.0);
      path.lineTo(21.0, 19.0);
      path.arcToPoint(
        Offset(19.0, 21.0),
        radius: Radius.elliptical(2.0, 2.0),
        rotation: 0.0,
        largeArc: false,
        clockwise: true,
      );
      path.lineTo(5.0, 21.0);
      path.arcToPoint(
        Offset(3.0, 19.0),
        radius: Radius.elliptical(2.0, 2.0),
        rotation: 0.0,
        largeArc: false,
        clockwise: true,
      );
      path.lineTo(3.0, 15.0);
      path.moveTo(17.0, 8.0);
      path.lineTo(12.0, 3.0);
      path.lineTo(7.0, 8.0);
      path.moveTo(12.0, 3.0);
      path.lineTo(12.0, 15.0);
      break;
    case PwaIcons.user:
      path.moveTo(19.0, 21.0);
      path.lineTo(19.0, 19.0);
      path.arcToPoint(
        Offset(15.0, 15.0),
        radius: Radius.elliptical(4.0, 4.0),
        rotation: 0.0,
        largeArc: false,
        clockwise: false,
      );
      path.lineTo(9.0, 15.0);
      path.arcToPoint(
        Offset(5.0, 19.0),
        radius: Radius.elliptical(4.0, 4.0),
        rotation: 0.0,
        largeArc: false,
        clockwise: false,
      );
      path.lineTo(5.0, 21.0);
      path.moveTo(8.0, 7.0);
      path.arcToPoint(
        Offset(16.0, 7.0),
        radius: Radius.elliptical(4.0, 4.0),
        rotation: 0.0,
        largeArc: true,
        clockwise: false,
      );
      path.arcToPoint(
        Offset(8.0, 7.0),
        radius: Radius.elliptical(4.0, 4.0),
        rotation: 0.0,
        largeArc: true,
        clockwise: false,
      );
      path.close();
      break;
    case PwaIcons.volume:
      path.moveTo(11.0, 4.7);
      path.arcToPoint(
        Offset(9.8, 4.2),
        radius: Radius.elliptical(0.7, 0.7),
        rotation: 0.0,
        largeArc: false,
        clockwise: false,
      );
      path.lineTo(6.4, 7.59);
      path.arcToPoint(
        Offset(5.42, 8.0),
        radius: Radius.elliptical(1.4, 1.4),
        rotation: 0.0,
        largeArc: false,
        clockwise: true,
      );
      path.lineTo(3.0, 8.0);
      path.arcToPoint(
        Offset(2.0, 9.0),
        radius: Radius.elliptical(1.0, 1.0),
        rotation: 0.0,
        largeArc: false,
        clockwise: false,
      );
      path.lineTo(2.0, 15.0);
      path.arcToPoint(
        Offset(3.0, 16.0),
        radius: Radius.elliptical(1.0, 1.0),
        rotation: 0.0,
        largeArc: false,
        clockwise: false,
      );
      path.lineTo(5.42, 16.0);
      path.arcToPoint(
        Offset(6.41, 16.41),
        radius: Radius.elliptical(1.4, 1.4),
        rotation: 0.0,
        largeArc: false,
        clockwise: true,
      );
      path.lineTo(9.8, 19.8);
      path.arcToPoint(
        Offset(11.0, 19.3),
        radius: Radius.elliptical(0.7, 0.7),
        rotation: 0.0,
        largeArc: false,
        clockwise: false,
      );
      path.close();
      path.moveTo(16.0, 9.0);
      path.arcToPoint(
        Offset(16.0, 15.0),
        radius: Radius.elliptical(5.0, 5.0),
        rotation: 0.0,
        largeArc: false,
        clockwise: true,
      );
      path.moveTo(19.36, 18.36);
      path.arcToPoint(
        Offset(19.36, 5.64),
        radius: Radius.elliptical(9.0, 9.0),
        rotation: 0.0,
        largeArc: false,
        clockwise: false,
      );
      break;
    case PwaIcons.vibrate:
      path.moveTo(10.0, 3.0);
      path.lineTo(14.0, 3.0);
      path.arcToPoint(
        Offset(16.0, 5.0),
        radius: Radius.elliptical(2.0, 2.0),
        rotation: 0.0,
        largeArc: false,
        clockwise: true,
      );
      path.lineTo(16.0, 19.0);
      path.arcToPoint(
        Offset(14.0, 21.0),
        radius: Radius.elliptical(2.0, 2.0),
        rotation: 0.0,
        largeArc: false,
        clockwise: true,
      );
      path.lineTo(10.0, 21.0);
      path.arcToPoint(
        Offset(8.0, 19.0),
        radius: Radius.elliptical(2.0, 2.0),
        rotation: 0.0,
        largeArc: false,
        clockwise: true,
      );
      path.lineTo(8.0, 5.0);
      path.arcToPoint(
        Offset(10.0, 3.0),
        radius: Radius.elliptical(2.0, 2.0),
        rotation: 0.0,
        largeArc: false,
        clockwise: true,
      );
      path.close();
      path.moveTo(5.0, 7.0);
      path.lineTo(5.0, 17.0);
      path.moveTo(19.0, 7.0);
      path.lineTo(19.0, 17.0);
      path.moveTo(2.0, 9.5);
      path.lineTo(2.0, 14.5);
      path.moveTo(22.0, 9.5);
      path.lineTo(22.0, 14.5);
      break;
    case PwaIcons.x:
      path.moveTo(18.0, 6.0);
      path.lineTo(6.0, 18.0);
      path.moveTo(6.0, 6.0);
      path.lineTo(18.0, 18.0);
      break;
    case PwaIcons.zap:
      path.moveTo(13.0, 2.0);
      path.lineTo(3.0, 14.0);
      path.lineTo(12.0, 14.0);
      path.lineTo(11.0, 22.0);
      path.lineTo(21.0, 10.0);
      path.lineTo(12.0, 10.0);
      path.lineTo(13.0, 2.0);
      path.close();
      break;
    default:
      break;
  }
  return path;
}
