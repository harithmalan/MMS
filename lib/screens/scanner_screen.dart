import 'dart:math';

import 'package:flutter/material.dart';
import 'package:google_fonts/google_fonts.dart';

import '../theme/app_colors.dart';
import '../utils/toast.dart';
import '../widgets/glass_card.dart';

class ScannerScreen extends StatefulWidget {
  const ScannerScreen({super.key});

  @override
  State<ScannerScreen> createState() => _ScannerScreenState();
}

class _ScannerScreenState extends State<ScannerScreen> {
  static final List<_ScanResult> _scanOptions = [
    const _ScanResult(
      scientificName: 'Pleurotus ostreatus',
      commonName: 'Oyster Mushroom',
      confidence: 0.96,
      recommendation:
          'This batch appears healthy and harvest-ready. Maintain steady humidity through the next cycle and prioritize collection within the next 12 hours for peak texture.',
      tags: ['Healthy', 'Ready to harvest', 'High quality'],
    ),
    const _ScanResult(
      scientificName: 'Lentinula edodes',
      commonName: 'Shiitake Mushroom',
      confidence: 0.91,
      recommendation:
          'Caps show strong development with only minor moisture variation. Continue indirect airflow and avoid overwatering the surrounding logs during the next inspection window.',
      tags: ['Healthy', 'Strong cap growth', 'Monitor moisture'],
    ),
    const _ScanResult(
      scientificName: 'Agaricus bisporus',
      commonName: 'Button Mushroom',
      confidence: 0.88,
      recommendation:
          'Growth is consistent, but density suggests the bed could benefit from a short ventilation check. Review airflow and keep the casing layer evenly hydrated.',
      tags: ['Stable growth', 'Check ventilation', 'Good color'],
    ),
    const _ScanResult(
      scientificName: 'Flammulina velutipes',
      commonName: 'Enoki Mushroom',
      confidence: 0.94,
      recommendation:
          'Specimen quality is high and stem formation is uniform. Preserve cooler conditions and prepare this cluster for packaging soon to protect shelf life.',
      tags: ['Healthy', 'Cool-temp crop', 'Packaging ready'],
    ),
  ];

  final Random _random = Random();
  bool _isScanning = false;
  _ScanResult? _currentResult;
  late final List<_HistoryEntry> _scanHistory = [
    const _HistoryEntry(
      scientificName: 'Pleurotus ostreatus',
      commonName: 'Oyster Mushroom',
      dateLabel: 'Today | 08:42 AM',
      confidence: 0.96,
    ),
    const _HistoryEntry(
      scientificName: 'Lentinula edodes',
      commonName: 'Shiitake Mushroom',
      dateLabel: 'Yesterday | 04:15 PM',
      confidence: 0.91,
    ),
    const _HistoryEntry(
      scientificName: 'Flammulina velutipes',
      commonName: 'Enoki Mushroom',
      dateLabel: 'May 23 | 09:05 AM',
      confidence: 0.94,
    ),
  ];

  Future<void> _simulateScan() async {
    if (_isScanning) {
      return;
    }

    setState(() {
      _isScanning = true;
    });

    await Future<void>.delayed(const Duration(milliseconds: 1500));

    if (!mounted) {
      return;
    }

    final result = _scanOptions[_random.nextInt(_scanOptions.length)];

    setState(() {
      _isScanning = false;
      _currentResult = result;
      _scanHistory.insert(
        0,
        _HistoryEntry(
          scientificName: result.scientificName,
          commonName: result.commonName,
          dateLabel: 'Just now',
          confidence: result.confidence,
        ),
      );
      if (_scanHistory.length > 4) {
        _scanHistory.removeLast();
      }
    });

    showAppToast(context, 'Scan complete - ${result.scientificName} identified!');
  }

  @override
  Widget build(BuildContext context) {
    return LayoutBuilder(
      builder: (context, constraints) {
        final wide = constraints.maxWidth >= 980;
        final leftPanel = _buildScanPanel();
        final rightPanel = _buildResultPanel();

        if (wide) {
          return Row(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              Expanded(flex: 5, child: leftPanel),
              const SizedBox(width: 16),
              Expanded(flex: 6, child: rightPanel),
            ],
          );
        }

        return SingleChildScrollView(
          child: Column(
            children: [
              leftPanel,
              const SizedBox(height: 16),
              rightPanel,
            ],
          ),
        );
      },
    );
  }

  Widget _buildScanPanel() {
    return Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        GlassCard(
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              _SectionTitle(
                title: 'Scan Mushroom',
                subtitle: 'Capture a fresh image for AI species analysis',
              ),
              const SizedBox(height: 18),
              GestureDetector(
                onTap: _simulateScan,
                child: CustomPaint(
                  painter: _DashedBorderPainter(
                    color: AppColors.borderGlow,
                    radius: 16,
                  ),
                  child: Container(
                    height: 200,
                    width: double.infinity,
                    decoration: BoxDecoration(
                      color: AppColors.accentStrong.withValues(alpha: 0.14),
                      borderRadius: BorderRadius.circular(16),
                    ),
                    child: Center(
                      child: _isScanning
                          ? const CircularProgressIndicator(
                              color: AppColors.accentPrimary,
                            )
                          : Column(
                              mainAxisSize: MainAxisSize.min,
                              children: [
                                const Icon(
                                  Icons.photo_camera_rounded,
                                  size: 64,
                                  color: AppColors.accentPrimary,
                                ),
                                const SizedBox(height: 14),
                                Text(
                                  'Tap to scan or drop image',
                                  style: GoogleFonts.outfit(
                                    fontSize: 16,
                                    fontWeight: FontWeight.w600,
                                    color: AppColors.textPrimary,
                                  ),
                                ),
                              ],
                            ),
                    ),
                  ),
                ),
              ),
              const SizedBox(height: 16),
              Row(
                children: [
                  Expanded(
                    child: ElevatedButton(
                      onPressed: _simulateScan,
                      style: ElevatedButton.styleFrom(
                        backgroundColor: AppColors.accentPrimary,
                        foregroundColor: AppColors.bgDeep,
                        padding: const EdgeInsets.symmetric(vertical: 14),
                        shape: RoundedRectangleBorder(
                          borderRadius: BorderRadius.circular(14),
                        ),
                      ),
                      child: const Text('Take Photo'),
                    ),
                  ),
                  const SizedBox(width: 10),
                  Expanded(
                    child: OutlinedButton(
                      onPressed: _simulateScan,
                      style: OutlinedButton.styleFrom(
                        padding: const EdgeInsets.symmetric(vertical: 14),
                        side: const BorderSide(color: AppColors.borderSoft),
                        foregroundColor: AppColors.textSecondary,
                        shape: RoundedRectangleBorder(
                          borderRadius: BorderRadius.circular(14),
                        ),
                      ),
                      child: const Text('Upload Image'),
                    ),
                  ),
                ],
              ),
            ],
          ),
        ),
        const SizedBox(height: 16),
        GlassCard(
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: const [
              _SectionTitle(
                title: 'Scan Tips',
                subtitle: 'A few quick checks before you capture',
              ),
              SizedBox(height: 16),
              _TipRow(
                icon: Icons.wb_sunny_outlined,
                text: 'Ensure good lighting',
              ),
              SizedBox(height: 14),
              _TipRow(
                icon: Icons.crop_free_rounded,
                text: 'Keep mushroom in frame',
              ),
              SizedBox(height: 14),
              _TipRow(
                icon: Icons.photo_camera_back_outlined,
                text: 'Avoid motion blur',
              ),
            ],
          ),
        ),
      ],
    );
  }

  Widget _buildResultPanel() {
    return Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        if (_currentResult == null)
          GlassCard(
            child: SizedBox(
              width: double.infinity,
              height: 280,
              child: Column(
                mainAxisAlignment: MainAxisAlignment.center,
                children: [
                  Icon(
                    Icons.spa_rounded,
                    size: 72,
                    color: AppColors.textMuted.withValues(alpha: 0.6),
                  ),
                  const SizedBox(height: 16),
                  Text(
                    'No scan yet',
                    style: GoogleFonts.outfit(
                      fontSize: 22,
                      fontWeight: FontWeight.w700,
                      color: AppColors.textPrimary,
                    ),
                  ),
                  const SizedBox(height: 8),
                  const Text(
                    'Scan a mushroom to see AI analysis',
                    style: TextStyle(
                      fontSize: 13,
                      color: AppColors.textMuted,
                    ),
                  ),
                ],
              ),
            ),
          )
        else ...[
          _ResultHeader(result: _currentResult!),
          const SizedBox(height: 12),
          Wrap(
            spacing: 8,
            runSpacing: 8,
            children: _currentResult!.tags
                .map(
                  (tag) => Container(
                    padding: const EdgeInsets.symmetric(horizontal: 12, vertical: 8),
                    decoration: BoxDecoration(
                      color: AppColors.accentPrimary.withValues(alpha: 0.15),
                      borderRadius: BorderRadius.circular(999),
                      border: Border.all(color: AppColors.borderSoft),
                    ),
                    child: Text(
                      tag,
                      style: const TextStyle(
                        fontSize: 12,
                        fontWeight: FontWeight.w600,
                        color: AppColors.textPrimary,
                      ),
                    ),
                  ),
                )
                .toList(),
          ),
          const SizedBox(height: 12),
          GlassCard(
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                Text(
                  'AI RECOMMENDATION',
                  style: GoogleFonts.outfit(
                    fontSize: 10,
                    fontWeight: FontWeight.w600,
                    letterSpacing: 1.4,
                    color: AppColors.textMuted,
                  ),
                ),
                const SizedBox(height: 10),
                Text(
                  _currentResult!.recommendation,
                  style: const TextStyle(
                    fontSize: 13,
                    height: 1.6,
                    color: AppColors.textSecondary,
                  ),
                ),
              ],
            ),
          ),
        ],
        const SizedBox(height: 16),
        GlassCard(
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              const _SectionTitle(
                title: 'Recent Scans',
                subtitle: 'Latest identified samples and confidence levels',
              ),
              const SizedBox(height: 16),
              ListView.separated(
                shrinkWrap: true,
                physics: const NeverScrollableScrollPhysics(),
                itemCount: _scanHistory.length.clamp(0, 3),
                separatorBuilder: (_, index) => const SizedBox(height: 12),
                itemBuilder: (context, index) {
                  final entry = _scanHistory[index];
                  return _HistoryRow(entry: entry);
                },
              ),
            ],
          ),
        ),
      ],
    );
  }
}

class _SectionTitle extends StatelessWidget {
  const _SectionTitle({
    required this.title,
    required this.subtitle,
  });

  final String title;
  final String subtitle;

  @override
  Widget build(BuildContext context) {
    return Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        Text(
          title,
          style: GoogleFonts.outfit(
            fontSize: 18,
            fontWeight: FontWeight.w700,
            color: AppColors.textPrimary,
          ),
        ),
        const SizedBox(height: 4),
        Text(
          subtitle,
          style: const TextStyle(
            fontSize: 12,
            color: AppColors.textMuted,
          ),
        ),
      ],
    );
  }
}

class _TipRow extends StatelessWidget {
  const _TipRow({
    required this.icon,
    required this.text,
  });

  final IconData icon;
  final String text;

  @override
  Widget build(BuildContext context) {
    return Row(
      children: [
        Container(
          width: 36,
          height: 36,
          decoration: BoxDecoration(
            color: AppColors.glass3,
            borderRadius: BorderRadius.circular(12),
            border: Border.all(color: AppColors.borderSoft),
          ),
          child: Icon(icon, size: 18, color: AppColors.accentPrimary),
        ),
        const SizedBox(width: 12),
        Expanded(
          child: Text(
            text,
            style: const TextStyle(
              fontSize: 13,
              color: AppColors.textSecondary,
            ),
          ),
        ),
      ],
    );
  }
}

class _ResultHeader extends StatelessWidget {
  const _ResultHeader({required this.result});

  final _ScanResult result;

  @override
  Widget build(BuildContext context) {
    return GlassCard(
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Row(
            children: [
              Container(
                width: 68,
                height: 68,
                decoration: BoxDecoration(
                  color: AppColors.accentPrimary.withValues(alpha: 0.14),
                  borderRadius: BorderRadius.circular(18),
                  border: Border.all(color: AppColors.borderSoft),
                ),
                child: const Icon(
                  Icons.spa_rounded,
                  size: 52,
                  color: AppColors.accentPrimary,
                ),
              ),
              const SizedBox(width: 16),
              Expanded(
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    Text(
                      result.scientificName,
                      style: GoogleFonts.outfit(
                        fontSize: 20,
                        fontWeight: FontWeight.w700,
                        color: AppColors.textPrimary,
                      ),
                    ),
                    const SizedBox(height: 4),
                    Text(
                      result.commonName,
                      style: const TextStyle(
                        fontSize: 13,
                        fontStyle: FontStyle.italic,
                        color: AppColors.textMuted,
                      ),
                    ),
                  ],
                ),
              ),
            ],
          ),
          const SizedBox(height: 18),
          Text(
            'Confidence: ${(result.confidence * 100).round()}%',
            style: const TextStyle(
              fontSize: 12,
              fontWeight: FontWeight.w600,
              color: AppColors.textSecondary,
            ),
          ),
          const SizedBox(height: 8),
          Container(
            height: 8,
            width: double.infinity,
            decoration: BoxDecoration(
              color: AppColors.glass3,
              borderRadius: BorderRadius.circular(999),
            ),
            child: Align(
              alignment: Alignment.centerLeft,
              child: FractionallySizedBox(
                widthFactor: result.confidence,
                child: Container(
                  decoration: BoxDecoration(
                    borderRadius: BorderRadius.circular(999),
                    gradient: const LinearGradient(
                      colors: [AppColors.accentPrimary, AppColors.accentStrong],
                    ),
                  ),
                ),
              ),
            ),
          ),
        ],
      ),
    );
  }
}

class _HistoryRow extends StatelessWidget {
  const _HistoryRow({required this.entry});

  final _HistoryEntry entry;

  @override
  Widget build(BuildContext context) {
    return Row(
      children: [
        Container(
          width: 42,
          height: 42,
          decoration: BoxDecoration(
            color: AppColors.accentPrimary.withValues(alpha: 0.12),
            borderRadius: BorderRadius.circular(12),
            border: Border.all(color: AppColors.borderSoft),
          ),
          child: const Icon(
            Icons.spa_rounded,
            size: 22,
            color: AppColors.accentPrimary,
          ),
        ),
        const SizedBox(width: 12),
        Expanded(
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              Text(
                entry.scientificName,
                style: GoogleFonts.outfit(
                  fontSize: 14,
                  fontWeight: FontWeight.w600,
                  color: AppColors.textPrimary,
                ),
              ),
              const SizedBox(height: 2),
              Text(
                '${entry.commonName} | ${entry.dateLabel}',
                style: const TextStyle(
                  fontSize: 11,
                  color: AppColors.textMuted,
                ),
              ),
            ],
          ),
        ),
        const SizedBox(width: 10),
        Text(
          '${(entry.confidence * 100).round()}%',
          style: const TextStyle(
            fontSize: 12,
            fontWeight: FontWeight.w700,
            color: AppColors.accentPrimary,
          ),
        ),
      ],
    );
  }
}

class _DashedBorderPainter extends CustomPainter {
  const _DashedBorderPainter({
    required this.color,
    required this.radius,
  });

  final Color color;
  final double radius;

  @override
  void paint(Canvas canvas, Size size) {
    final rect = RRect.fromRectAndRadius(
      Offset.zero & size,
      Radius.circular(radius),
    );
    final paint = Paint()
      ..color = color
      ..style = PaintingStyle.stroke
      ..strokeWidth = 1.4;

    const dashWidth = 10.0;
    const dashSpace = 7.0;
    final path = Path()..addRRect(rect);

    for (final metric in path.computeMetrics()) {
      double distance = 0;
      while (distance < metric.length) {
        final nextDistance = min(distance + dashWidth, metric.length);
        canvas.drawPath(metric.extractPath(distance, nextDistance), paint);
        distance += dashWidth + dashSpace;
      }
    }
  }

  @override
  bool shouldRepaint(covariant _DashedBorderPainter oldDelegate) {
    return oldDelegate.color != color || oldDelegate.radius != radius;
  }
}

class _ScanResult {
  const _ScanResult({
    required this.scientificName,
    required this.commonName,
    required this.confidence,
    required this.recommendation,
    required this.tags,
  });

  final String scientificName;
  final String commonName;
  final double confidence;
  final String recommendation;
  final List<String> tags;
}

class _HistoryEntry {
  const _HistoryEntry({
    required this.scientificName,
    required this.commonName,
    required this.dateLabel,
    required this.confidence,
  });

  final String scientificName;
  final String commonName;
  final String dateLabel;
  final double confidence;
}
