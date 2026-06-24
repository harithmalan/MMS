import 'package:flutter/material.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:provider/provider.dart';

import 'package:mycotech/main.dart';
import 'package:mycotech/models/farm_state.dart';

void main() {
  testWidgets('renders dashboard shell', (WidgetTester tester) async {
    await tester.pumpWidget(
      ChangeNotifierProvider(create: (_) => FarmState(), child: const MyApp()),
    );

    expect(find.text('Dashboard'), findsWidgets);
    expect(find.byIcon(Icons.menu_rounded), findsOneWidget);
  });
}
