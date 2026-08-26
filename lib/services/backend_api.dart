import 'dart:convert';

import 'package:flutter/foundation.dart';
import 'package:http/http.dart' as http;

import 'pending_write_queue.dart';

class BackendApiException implements Exception {
  const BackendApiException(this.message);

  final String message;

  @override
  String toString() => message;
}

class BackendApi {
  BackendApi({http.Client? client, PendingWriteQueue? pendingWrites})
    : _client = client ?? http.Client(),
      pendingWrites = pendingWrites ?? PendingWriteQueue();

  static const _configuredBaseUrl = String.fromEnvironment('API_BASE_URL');
  static const _configuredUsername = String.fromEnvironment(
    'API_USERNAME',
    defaultValue: 'admin',
  );
  static const _configuredPassword = String.fromEnvironment(
    'API_PASSWORD',
    defaultValue: 'admin',
  );

  final http.Client _client;
  final PendingWriteQueue pendingWrites;
  String? _token;
  Map<String, dynamic>? _activeFarm;

  String get baseUrl {
    if (_configuredBaseUrl.isNotEmpty) {
      return _configuredBaseUrl;
    }
    if (!kIsWeb && defaultTargetPlatform == TargetPlatform.android) {
      return 'http://10.0.2.2:8080';
    }
    return 'http://localhost:8080';
  }

  Future<void> authenticate({bool force = false}) async {
    if (_token != null && !force) {
      return;
    }

    final response = await _client.post(
      Uri.parse('$baseUrl/api/authenticate'),
      headers: const {'Content-Type': 'application/json'},
      body: jsonEncode({
        'username': _configuredUsername,
        'password': _configuredPassword,
        'rememberMe': true,
      }),
    );

    if (response.statusCode < 200 || response.statusCode >= 300) {
      throw BackendApiException(
        'Backend login failed (${response.statusCode}). Check API_USERNAME/API_PASSWORD.',
      );
    }

    final payload = jsonDecode(response.body) as Map<String, dynamic>;
    _token = payload['id_token'] as String?;
    if (_token == null || _token!.isEmpty) {
      throw const BackendApiException('Backend login did not return a JWT.');
    }
  }

  Future<List<Map<String, dynamic>>> getList(String path) async {
    final response = await _send('GET', path);
    final payload = jsonDecode(response.body) as List<dynamic>;
    return payload.cast<Map<String, dynamic>>();
  }

  /// Returns null (instead of throwing) when the write couldn't reach the
  /// backend at all - the request has been queued in [pendingWrites] and
  /// will be replayed by [retryPendingWrites]. A real server-side rejection
  /// (validation error, 4xx/5xx) still throws normally, since retrying an
  /// invalid request would never succeed.
  Future<Map<String, dynamic>?> post(
    String path,
    Map<String, dynamic> body,
  ) async {
    try {
      final response = await _send('POST', path, body: body);
      return jsonDecode(response.body) as Map<String, dynamic>;
    } on BackendApiException {
      rethrow;
    } catch (_) {
      await pendingWrites.enqueue(
        PendingWrite(method: 'POST', path: path, body: body),
      );
      return null;
    }
  }

  Future<Map<String, dynamic>?> put(
    String path,
    Map<String, dynamic> body,
  ) async {
    try {
      final response = await _send('PUT', path, body: body);
      return jsonDecode(response.body) as Map<String, dynamic>;
    } on BackendApiException {
      rethrow;
    } catch (_) {
      await pendingWrites.enqueue(
        PendingWrite(method: 'PUT', path: path, body: body),
      );
      return null;
    }
  }

  Future<void> delete(String path) async {
    try {
      await _send('DELETE', path);
    } on BackendApiException {
      rethrow;
    } catch (_) {
      await pendingWrites.enqueue(PendingWrite(method: 'DELETE', path: path));
    }
  }

  /// Replays queued offline writes against the real endpoints, in the order
  /// they were made.
  Future<void> retryPendingWrites() async {
    await pendingWrites.retry((write) async {
      switch (write.method) {
        case 'POST':
          await _send('POST', write.path, body: write.body);
        case 'PUT':
          await _send('PUT', write.path, body: write.body);
        case 'DELETE':
          await _send('DELETE', write.path);
      }
    });
  }

  Future<int> pendingWriteCount() => pendingWrites.count();

  Future<Map<String, dynamic>> activeFarm() async {
    if (_activeFarm != null) {
      return _activeFarm!;
    }

    final farms = await getList('/api/farms?size=1&sort=id,asc');
    if (farms.isNotEmpty) {
      _activeFarm = farms.first;
      return _activeFarm!;
    }

    _activeFarm = await post('/api/farms', {
      'name': 'MycoTech Farm',
      'code': 'MYCOTECH',
      'location': 'Galle',
      'timezone': 'Asia/Colombo',
      'status': 'ACTIVE',
      'createdAt': DateTime.now().toUtc().toIso8601String(),
    });
    return _activeFarm!;
  }

  Future<http.Response> _send(
    String method,
    String path, {
    Map<String, dynamic>? body,
    bool retried = false,
  }) async {
    await authenticate();

    final uri = Uri.parse('$baseUrl$path');
    final headers = {
      'Accept': 'application/json',
      'Content-Type': 'application/json',
      'Authorization': 'Bearer $_token',
    };

    final response = switch (method) {
      'GET' => await _client.get(uri, headers: headers),
      'POST' => await _client.post(
        uri,
        headers: headers,
        body: jsonEncode(body),
      ),
      'PUT' => await _client.put(uri, headers: headers, body: jsonEncode(body)),
      'DELETE' => await _client.delete(uri, headers: headers),
      _ => throw BackendApiException('Unsupported HTTP method $method'),
    };

    if (response.statusCode == 401 && !retried) {
      _token = null;
      await authenticate(force: true);
      return _send(method, path, body: body, retried: true);
    }

    if (response.statusCode < 200 || response.statusCode >= 300) {
      throw BackendApiException(
        '$method $path failed (${response.statusCode}): ${response.body}',
      );
    }

    return response;
  }
}
