import 'dart:convert';

import 'package:flutter_test/flutter_test.dart';
import 'package:mycotech/services/pending_write_queue.dart';
import 'package:shared_preferences_platform_interface/in_memory_shared_preferences_async.dart';
import 'package:shared_preferences_platform_interface/shared_preferences_async_platform_interface.dart';

void main() {
  setUp(() {
    SharedPreferencesAsyncPlatform.instance =
        InMemorySharedPreferencesAsync.empty();
  });

  test('load returns empty list when no file exists yet', () async {
    final queue = PendingWriteQueue();
    expect(await queue.load(), isEmpty);
    expect(await queue.count(), 0);
  });

  test('enqueue persists writes across a fresh queue instance', () async {
    final queue = PendingWriteQueue();
    await queue.enqueue(
      const PendingWrite(
        method: 'POST',
        path: '/api/demand-records',
        body: {'district': 'Neluwa', 'expectedQuantityKg': 95.0},
      ),
    );
    await queue.enqueue(
      const PendingWrite(method: 'DELETE', path: '/api/farm-tasks/12'),
    );

    // A brand new instance backed by the same platform store should see
    // both writes, proving they were actually persisted rather than held
    // in memory on the original instance.
    final reloaded = PendingWriteQueue();
    final writes = await reloaded.load();

    expect(writes, hasLength(2));
    expect(writes[0].method, 'POST');
    expect(writes[0].path, '/api/demand-records');
    expect(writes[0].body?['district'], 'Neluwa');
    expect(writes[1].method, 'DELETE');
    expect(writes[1].body, isNull);
  });

  test('retry removes only writes that succeeded, in order', () async {
    final queue = PendingWriteQueue();
    await queue.enqueue(const PendingWrite(method: 'POST', path: '/a'));
    await queue.enqueue(const PendingWrite(method: 'POST', path: '/b'));
    await queue.enqueue(const PendingWrite(method: 'POST', path: '/c'));

    final sent = <String>[];
    await queue.retry((write) async {
      sent.add(write.path);
      if (write.path == '/b') {
        throw Exception('backend still unreachable');
      }
    });

    // '/a' succeeded and should be gone; '/b' failed so it and everything
    // after it (which was never attempted) must remain queued in order.
    expect(sent, ['/a', '/b']);
    final remaining = await queue.load();
    expect(remaining.map((w) => w.path), ['/b', '/c']);
  });

  test('retry with all writes succeeding empties the queue', () async {
    final queue = PendingWriteQueue();
    await queue.enqueue(const PendingWrite(method: 'PUT', path: '/x'));
    await queue.enqueue(const PendingWrite(method: 'PUT', path: '/y'));

    await queue.retry((write) async {});

    expect(await queue.load(), isEmpty);
  });

  test('retry on an empty queue is a no-op', () async {
    final queue = PendingWriteQueue();
    var callCount = 0;
    await queue.retry((write) async => callCount++);
    expect(callCount, 0);
  });

  test('PendingWrite round-trips through JSON without a body', () {
    const write = PendingWrite(method: 'DELETE', path: '/api/shops/3');
    final decoded = PendingWrite.fromJson(
      jsonDecode(jsonEncode(write.toJson())) as Map<String, dynamic>,
    );
    expect(decoded.method, 'DELETE');
    expect(decoded.path, '/api/shops/3');
    expect(decoded.body, isNull);
  });
}
