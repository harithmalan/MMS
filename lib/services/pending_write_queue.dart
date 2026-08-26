import 'dart:convert';

import 'package:shared_preferences/shared_preferences.dart';

class PendingWrite {
  const PendingWrite({required this.method, required this.path, this.body});

  final String method;
  final String path;
  final Map<String, dynamic>? body;

  Map<String, dynamic> toJson() => {
    'method': method,
    'path': path,
    if (body != null) 'body': body,
  };

  factory PendingWrite.fromJson(Map<String, dynamic> json) => PendingWrite(
    method: json['method'] as String,
    path: json['path'] as String,
    body: (json['body'] as Map?)?.cast<String, dynamic>(),
  );
}

/// Persists writes that failed because the device had no connectivity, so
/// they survive an app restart and can be replayed once the backend is
/// reachable again instead of being silently lost.
///
/// Backed by `shared_preferences` (rather than a file via `path_provider`)
/// so this works uniformly on web - which has no writable filesystem and no
/// `path_provider` web implementation - as well as desktop and mobile.
class PendingWriteQueue {
  PendingWriteQueue({SharedPreferencesAsync? preferences})
    : _preferences = preferences ?? SharedPreferencesAsync();

  static const _storageKey = 'mycotech_pending_writes';

  final SharedPreferencesAsync _preferences;

  Future<List<PendingWrite>> load() async {
    try {
      final raw = await _preferences.getString(_storageKey);
      if (raw == null || raw.isEmpty) {
        return [];
      }
      final decoded = jsonDecode(raw) as List<dynamic>;
      return decoded
          .cast<Map<String, dynamic>>()
          .map(PendingWrite.fromJson)
          .toList();
    } catch (_) {
      return [];
    }
  }

  Future<void> _save(List<PendingWrite> writes) async {
    if (writes.isEmpty) {
      await _preferences.remove(_storageKey);
      return;
    }
    await _preferences.setString(
      _storageKey,
      jsonEncode(writes.map((write) => write.toJson()).toList()),
    );
  }

  Future<void> enqueue(PendingWrite write) async {
    final writes = await load();
    writes.add(write);
    await _save(writes);
  }

  Future<int> count() async => (await load()).length;

  /// Replays every queued write in order via [send]. A write is removed
  /// only once it succeeds; the first failure stops the run so writes never
  /// get applied out of order or silently dropped.
  Future<void> retry(Future<void> Function(PendingWrite write) send) async {
    final writes = await load();
    if (writes.isEmpty) {
      return;
    }

    var applied = 0;
    for (final write in writes) {
      try {
        await send(write);
        applied += 1;
      } catch (_) {
        break;
      }
    }
    if (applied > 0) {
      await _save(writes.sublist(applied));
    }
  }
}
