import 'package:flutter/material.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:provider/provider.dart';
import 'package:shared_preferences_platform_interface/in_memory_shared_preferences_async.dart';
import 'package:shared_preferences_platform_interface/shared_preferences_async_platform_interface.dart';

import 'package:mycotech/main.dart';
import 'package:mycotech/models/farm_state.dart';

void main() {
  setUp(() {
    // FarmState builds a PendingWriteQueue backed by shared_preferences,
    // which needs a platform instance registered before use.
    SharedPreferencesAsyncPlatform.instance =
        InMemorySharedPreferencesAsync.empty();
  });

  testWidgets('renders dashboard shell', (WidgetTester tester) async {
    await tester.pumpWidget(
      ChangeNotifierProvider(create: (_) => FarmState(), child: const MyApp()),
    );

    expect(find.text('Dashboard'), findsWidgets);
    expect(find.byIcon(Icons.menu_rounded), findsOneWidget);
  });
}
