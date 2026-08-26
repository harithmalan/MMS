import 'dart:convert';

import 'package:flutter/foundation.dart';
import 'package:http/http.dart' as http;

class DemandForecast {
  const DemandForecast({
    required this.predictedKg,
    required this.trend,
    required this.confidence,
    required this.dataPointsUsed,
  });

  factory DemandForecast.fromJson(Map<String, dynamic> json) {
    return DemandForecast(
      predictedKg: (json['predicted_kg'] as num?)?.toDouble() ?? 0,
      trend: json['trend'] as String? ?? 'unknown',
      confidence: json['confidence'] as String? ?? 'low',
      dataPointsUsed: (json['data_points_used'] as num?)?.toInt() ?? 0,
    );
  }

  final double predictedKg;
  final String trend;
  final String confidence;
  final int dataPointsUsed;
}

/// Client for the standalone Flask AI service (mushroom classification +
/// demand forecasting), kept separate from [BackendApi] because it talks to
/// a different server (Training_Data/api_server.py) than the Spring Boot
/// backend.
class AiApi {
  AiApi({http.Client? client}) : _client = client ?? http.Client();

  final http.Client _client;

  static const _configuredBaseUrl = String.fromEnvironment('AI_API_BASE_URL');

  /// Same platform-aware resolution as [BackendApi.baseUrl]: on a real
  /// device or the Android emulator, `localhost` refers to the device
  /// itself, not the development machine running the Flask server.
  static String get baseUrl {
    if (_configuredBaseUrl.isNotEmpty) {
      return _configuredBaseUrl;
    }
    if (!kIsWeb && defaultTargetPlatform == TargetPlatform.android) {
      return 'http://10.0.2.2:5001';
    }
    return 'http://localhost:5001';
  }

  Future<DemandForecast> predictDemand(
    List<Map<String, dynamic>> history,
  ) async {
    final response = await _client
        .post(
          Uri.parse('$baseUrl/predict-demand'),
          headers: {'Content-Type': 'application/json'},
          body: jsonEncode({'history': history}),
        )
        .timeout(const Duration(seconds: 8));

    if (response.statusCode != 200) {
      throw Exception('Demand forecast failed (${response.statusCode})');
    }

    return DemandForecast.fromJson(
      jsonDecode(response.body) as Map<String, dynamic>,
    );
  }
}
