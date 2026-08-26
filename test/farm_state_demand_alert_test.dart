import 'dart:convert';

import 'package:flutter_test/flutter_test.dart';
import 'package:http/http.dart' as http;
import 'package:http/testing.dart';
import 'package:mycotech/models/farm_state.dart';
import 'package:mycotech/services/ai_api.dart';
import 'package:mycotech/services/backend_api.dart';
import 'package:mycotech/services/pending_write_queue.dart';
import 'package:shared_preferences_platform_interface/in_memory_shared_preferences_async.dart';
import 'package:shared_preferences_platform_interface/shared_preferences_async_platform_interface.dart';

/// Builds a fake backend that serves a single district ("Neluwa") with a
/// three-point rising demand history, plus whatever farm-tasks have been
/// posted to it so far - enough for FarmState.loadFromBackend() to run its
/// real logic end to end without a live Spring Boot server.
MockClient _fakeBackend(List<Map<String, dynamic>> postedTasks) {
  return MockClient((request) async {
    final path = request.url.path;

    if (request.method == 'POST' && path == '/api/authenticate') {
      return http.Response(jsonEncode({'id_token': 'fake-token'}), 200);
    }
    if (request.method == 'GET' && path == '/api/farms') {
      return http.Response(
        jsonEncode([
          {'id': 1, 'name': 'Test Farm', 'location': 'Galle'},
        ]),
        200,
      );
    }
    if (request.method == 'GET' && path == '/api/demand-records') {
      return http.Response(
        jsonEncode([
          {
            'id': 1,
            'demandDate': '2026-08-06',
            'source': 'MANUAL',
            'district': 'Neluwa',
            'expectedQuantityKg': 80,
            'actualQuantityKg': 80,
          },
          {
            'id': 2,
            'demandDate': '2026-08-13',
            'source': 'MANUAL',
            'district': 'Neluwa',
            'expectedQuantityKg': 90,
            'actualQuantityKg': 90,
          },
          {
            'id': 3,
            'demandDate': '2026-08-20',
            'source': 'MANUAL',
            'district': 'Neluwa',
            'expectedQuantityKg': 100,
            'actualQuantityKg': 100,
          },
        ]),
        200,
      );
    }
    if (request.method == 'GET' && path == '/api/mushroom-strains') {
      return http.Response(
        jsonEncode([
          {
            'id': 1,
            'name': 'Oyster',
            'expectedIncubationDays': 28,
            'expectedFruitingDays': 0,
            'notes': '',
          },
        ]),
        200,
      );
    }
    if (request.method == 'GET' && path == '/api/inventory-items') {
      return http.Response(
        jsonEncode([
          {
            'id': 1,
            'name': 'Spawn',
            'quantityOnHand': 10,
            'unit': 'kg',
            'category': 'SPAWN',
            'reorderLevel': 2,
            'active': true,
          },
        ]),
        200,
      );
    }
    if (request.method == 'GET' && path == '/api/farm-tasks') {
      return http.Response(jsonEncode(postedTasks), 200);
    }
    if (request.method == 'GET') {
      // Every other collection the initial load fetches - not relevant here.
      return http.Response(jsonEncode([]), 200);
    }
    if (request.method == 'POST' && path == '/api/farm-tasks') {
      final body = jsonDecode(request.body) as Map<String, dynamic>;
      final saved = {'id': postedTasks.length + 1, ...body};
      postedTasks.add(saved);
      return http.Response(jsonEncode(saved), 200);
    }

    return http.Response('not stubbed: ${request.method} $path', 404);
  });
}

MockClient _fakeAiService(String trend, String confidence) {
  return MockClient((request) async {
    return http.Response(
      jsonEncode({
        'predicted_kg': 120.0,
        'trend': trend,
        'confidence': confidence,
        'data_points_used': 3,
      }),
      200,
    );
  });
}

FarmState _buildFarmState({
  required List<Map<String, dynamic>> postedTasks,
  required PendingWriteQueue pendingWrites,
  required String trend,
  required String confidence,
}) {
  return FarmState(
    api: BackendApi(
      client: _fakeBackend(postedTasks),
      pendingWrites: pendingWrites,
    ),
    aiApi: AiApi(client: _fakeAiService(trend, confidence)),
  );
}

void main() {
  setUp(() {
    // FarmState's write path always checks the pending-write queue (even on
    // success, to keep the sync badge accurate), which is backed by
    // shared_preferences - an in-memory platform instance keeps each test
    // isolated without needing a real file or platform channel.
    SharedPreferencesAsyncPlatform.instance =
        InMemorySharedPreferencesAsync.empty();
  });

  test(
    'a rising, non-low-confidence forecast creates a restock task once',
    () async {
      final farmState = _buildFarmState(
        postedTasks: <Map<String, dynamic>>[],
        pendingWrites: PendingWriteQueue(),
        trend: 'rising',
        confidence: 'high',
      );

      await farmState.loadFromBackend();
      await farmState.debugRefreshDemandForecasts();

      final restockTasks = farmState.tasks.where(
        (task) => task.title == 'Prepare more stock for Neluwa',
      );
      expect(restockTasks, hasLength(1));
      expect(restockTasks.first.priority, 'HIGH');
      expect(farmState.demandForecasts['Neluwa']?.trend, 'rising');

      // Refreshing again should not spam a second alert for the same
      // still-open task.
      await farmState.debugRefreshDemandForecasts();
      final restockTasksAfterSecondRefresh = farmState.tasks.where(
        (task) => task.title == 'Prepare more stock for Neluwa',
      );
      expect(restockTasksAfterSecondRefresh, hasLength(1));
    },
  );

  test('a stable forecast does not create a restock task', () async {
    final farmState = _buildFarmState(
      postedTasks: <Map<String, dynamic>>[],
      pendingWrites: PendingWriteQueue(),
      trend: 'stable',
      confidence: 'medium',
    );

    await farmState.loadFromBackend();
    await farmState.debugRefreshDemandForecasts();

    expect(
      farmState.tasks.where(
        (task) => task.title == 'Prepare more stock for Neluwa',
      ),
      isEmpty,
    );
  });

  test('a rising but low-confidence forecast does not create a task', () async {
    final farmState = _buildFarmState(
      postedTasks: <Map<String, dynamic>>[],
      pendingWrites: PendingWriteQueue(),
      trend: 'rising',
      confidence: 'low',
    );

    await farmState.loadFromBackend();
    await farmState.debugRefreshDemandForecasts();

    expect(
      farmState.tasks.where(
        (task) => task.title == 'Prepare more stock for Neluwa',
      ),
      isEmpty,
    );
  });
}
