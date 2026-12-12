import 'package:deweg/main.dart';
import 'package:flutter/widgets.dart';
import 'package:flutter_test/flutter_test.dart';

void main() {
  testWidgets('app builds its first route', (WidgetTester tester) async {
    await tester.pumpWidget(const DewegApp());
    expect(tester.takeException(), isNull);
    expect(find.byType(Navigator), findsOneWidget);
    await tester.pump(const Duration(seconds: 11)); // flush init timeout
  });
}
