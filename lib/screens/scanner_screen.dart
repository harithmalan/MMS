import 'dart:convert';
import 'dart:io';
import 'dart:math';

import 'package:flutter/foundation.dart' show kIsWeb;
import 'package:flutter/material.dart';
import 'package:google_fonts/google_fonts.dart';
import 'package:http/http.dart' as http;
import 'package:image_picker/image_picker.dart';
import 'package:url_launcher/url_launcher.dart';

import '../services/ai_api.dart';
import '../theme/app_colors.dart';
import '../utils/toast.dart';
import '../widgets/glass_card.dart';
import 'package:provider/provider.dart';
import '../models/farm_state.dart';

// Camera is only truly available on mobile via image_picker
bool get _cameraSupported => !kIsWeb && (Platform.isAndroid || Platform.isIOS);

class ScannerScreen extends StatefulWidget {
  const ScannerScreen({super.key});
  @override
  State<ScannerScreen> createState() => _ScannerScreenState();
}

class _ScannerScreenState extends State<ScannerScreen> {
  final ImagePicker _picker = ImagePicker();
  bool _isScanning = false;
  String? _errorMessage;
  _ScanResult? _currentResult;
  XFile? _pickedFile;

  Future<void> _takePhoto() async {
    if (!_cameraSupported) {
      showAppToast(
        context,
        'Camera is only available on mobile. Please use Upload Image on desktop.',
      );
      return;
    }
    final XFile? image = await _picker.pickImage(
      source: ImageSource.camera,
      imageQuality: 85,
      maxWidth: 1024,
    );
    if (image != null) {
      setState(() => _pickedFile = image);
      await _runScan(image);
    }
  }

  Future<void> _uploadImage() async {
    final XFile? image = await _picker.pickImage(
      source: ImageSource.gallery,
      imageQuality: 85,
      maxWidth: 1024,
    );
    if (image != null) {
      setState(() => _pickedFile = image);
      await _runScan(image);
    }
  }

  Future<void> _runScan(XFile imageFile) async {
    if (_isScanning) return;
    setState(() {
      _isScanning = true;
      _errorMessage = null;
      _currentResult = null;
    });
    try {
      final request = http.MultipartRequest(
        'POST',
        Uri.parse('${AiApi.baseUrl}/scan'),
      );
      final bytes = await imageFile.readAsBytes();
      request.files.add(
        http.MultipartFile.fromBytes('image', bytes, filename: imageFile.name),
      );
      final streamedResponse = await request.send().timeout(
        const Duration(seconds: 30),
      );
      final body = await streamedResponse.stream.bytesToString();
      if (streamedResponse.statusCode == 200) {
        final decoded = jsonDecode(body) as Map<String, dynamic>;
        final result = _ScanResult.fromJson(decoded);
        if (mounted) {
          setState(() {
            _isScanning = false;
            _currentResult = result;
            if (result.status != 'not_mushroom' &&
                result.status != 'low_quality') {
              context.read<FarmState>().addScanHistory(
                targetCode: result.genus ?? 'Unknown',
                confidence: result.confidence / 100.0,
                safety: result.safety ?? 'varies',
              );
            }
          });
          if (result.status == 'low_quality') {
            showAppToast(context, 'Photo too blurry — please retake it');
          } else if (result.status == 'not_mushroom') {
            showAppToast(context, 'Not a mushroom image — please try again');
          } else if (result.status == 'low_confidence') {
            showAppToast(context, 'Low confidence — species unrecognized');
          } else {
            showAppToast(
              context,
              '${result.genus} identified — ${result.confidence.toStringAsFixed(1)}% confidence',
            );
          }
        }
      } else {
        throw Exception('Server returned ${streamedResponse.statusCode}');
      }
    } catch (e) {
      if (mounted) {
        setState(() {
          _isScanning = false;
          _errorMessage =
              'Could not reach the AI server.\nMake sure api_server.py is running on port 5001.\n\nError: $e';
        });
        showAppToast(context, 'Scan failed — check API server');
      }
    }
  }

  Future<void> _openUrl(String url) async {
    final uri = Uri.parse(url);
    if (await canLaunchUrl(uri)) {
      await launchUrl(uri, mode: LaunchMode.externalApplication);
    } else {
      if (mounted) showAppToast(context, 'Could not open browser');
    }
  }

  Future<void> _webSearch(String query) => _openUrl(
    'https://www.google.com/search?q=${Uri.encodeComponent("$query mushroom")}',
  );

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
        return Column(
          children: [leftPanel, const SizedBox(height: 16), rightPanel],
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
              const _SectionTitle(
                title: 'Scan Mushroom',
                subtitle: 'Capture a fresh image for AI species analysis',
              ),
              const SizedBox(height: 18),
              GestureDetector(
                onTap: _isScanning ? null : _uploadImage,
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
                    child: ClipRRect(
                      borderRadius: BorderRadius.circular(16),
                      child: _buildDropZoneContent(),
                    ),
                  ),
                ),
              ),
              const SizedBox(height: 16),
              Row(
                children: [
                  Expanded(
                    child: ElevatedButton.icon(
                      onPressed: _isScanning ? null : _takePhoto,
                      icon: const Icon(Icons.photo_camera_rounded, size: 18),
                      label: Text(
                        _cameraSupported ? 'Take Photo' : 'Camera (Mobile)',
                      ),
                      style: ElevatedButton.styleFrom(
                        backgroundColor: AppColors.accentPrimary,
                        foregroundColor: AppColors.bgDeep,
                        disabledBackgroundColor: AppColors.accentPrimary
                            .withValues(alpha: 0.4),
                        padding: const EdgeInsets.symmetric(vertical: 14),
                        shape: RoundedRectangleBorder(
                          borderRadius: BorderRadius.circular(14),
                        ),
                      ),
                    ),
                  ),
                  const SizedBox(width: 10),
                  Expanded(
                    child: OutlinedButton.icon(
                      onPressed: _isScanning ? null : _uploadImage,
                      icon: const Icon(Icons.upload_rounded, size: 18),
                      label: const Text('Upload Image'),
                      style: OutlinedButton.styleFrom(
                        padding: const EdgeInsets.symmetric(vertical: 14),
                        side: const BorderSide(color: AppColors.borderSoft),
                        foregroundColor: AppColors.textSecondary,
                        shape: RoundedRectangleBorder(
                          borderRadius: BorderRadius.circular(14),
                        ),
                      ),
                    ),
                  ),
                ],
              ),
              if (!_cameraSupported) ...[
                const SizedBox(height: 10),
                Container(
                  width: double.infinity,
                  padding: const EdgeInsets.all(10),
                  decoration: BoxDecoration(
                    color: const Color(0xFFFFB930).withValues(alpha: 0.1),
                    borderRadius: BorderRadius.circular(10),
                    border: Border.all(
                      color: const Color(0xFFFFB930).withValues(alpha: 0.3),
                    ),
                  ),
                  child: const Row(
                    children: [
                      Icon(
                        Icons.info_outline_rounded,
                        size: 14,
                        color: Color(0xFFFFB930),
                      ),
                      SizedBox(width: 8),
                      Expanded(
                        child: Text(
                          'Camera capture is only available on mobile. Use Upload Image on desktop.',
                          style: TextStyle(
                            fontSize: 11,
                            color: Color(0xFFFFB930),
                          ),
                        ),
                      ),
                    ],
                  ),
                ),
              ],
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
                text: 'Avoid motion blur — hold steady',
              ),
              SizedBox(height: 14),
              _TipRow(
                icon: Icons.spa_rounded,
                text: 'Capture the cap, gills and stem clearly',
              ),
              SizedBox(height: 14),
              _TipRow(
                icon: Icons.warning_amber_rounded,
                text: 'Never eat based solely on AI result',
              ),
            ],
          ),
        ),
        const SizedBox(height: 16),
        Container(
          width: double.infinity,
          padding: const EdgeInsets.all(14),
          decoration: BoxDecoration(
            color: const Color(0xFF1A2E26),
            borderRadius: BorderRadius.circular(16),
            border: Border.all(
              color: const Color(0xFF57D89A).withValues(alpha: 0.25),
            ),
          ),
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              Row(
                children: [
                  const Icon(
                    Icons.psychology_rounded,
                    size: 16,
                    color: Color(0xFF57D89A),
                  ),
                  const SizedBox(width: 8),
                  Text(
                    'AI MODEL DISCLAIMER',
                    style: GoogleFonts.outfit(
                      fontSize: 10,
                      fontWeight: FontWeight.w700,
                      letterSpacing: 1.2,
                      color: const Color(0xFF57D89A),
                    ),
                  ),
                ],
              ),
              const SizedBox(height: 8),
              const Text(
                'This AI is trained on 10 mushroom genera and may make mistakes. It cannot identify every species and can be confused by unusual angles or species outside its training data. Always consult a qualified mycologist before consuming any wild mushroom.',
                style: TextStyle(
                  fontSize: 11,
                  height: 1.5,
                  color: AppColors.textMuted,
                ),
              ),
            ],
          ),
        ),
      ],
    );
  }

  Widget _buildDropZoneContent() {
    if (_isScanning) {
      return const Center(
        child: Column(
          mainAxisSize: MainAxisSize.min,
          children: [
            CircularProgressIndicator(color: AppColors.accentPrimary),
            SizedBox(height: 14),
            Text(
              'Analysing image…',
              style: TextStyle(color: AppColors.textMuted, fontSize: 13),
            ),
          ],
        ),
      );
    }
    if (_pickedFile != null) {
      if (kIsWeb) {
        return FutureBuilder<String>(
          future: _pickedFile!.readAsBytes().then(
            (b) => 'data:image/jpeg;base64,${base64Encode(b)}',
          ),
          builder: (context, snap) => snap.hasData
              ? Image.network(snap.data!, fit: BoxFit.cover)
              : const Center(
                  child: CircularProgressIndicator(
                    color: AppColors.accentPrimary,
                  ),
                ),
        );
      }
      return Image.file(File(_pickedFile!.path), fit: BoxFit.cover);
    }
    return Center(
      child: Column(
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
          const SizedBox(height: 6),
          const Text(
            'Supports JPG, PNG',
            style: TextStyle(fontSize: 11, color: AppColors.textMuted),
          ),
        ],
      ),
    );
  }

  Widget _buildResultPanel() {
    return Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        if (_errorMessage != null)
          _ErrorCard(message: _errorMessage!)
        else if (_currentResult == null)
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
                    'Upload or capture a mushroom photo to get AI analysis',
                    style: TextStyle(fontSize: 13, color: AppColors.textMuted),
                    textAlign: TextAlign.center,
                  ),
                ],
              ),
            ),
          )
        else if (_currentResult!.status == 'low_quality')
          _LowQualityCard(onTryAgain: _uploadImage)
        else if (_currentResult!.status == 'not_mushroom')
          _NotMushroomCard(onTryAgain: _uploadImage)
        else if (_currentResult!.status == 'low_confidence')
          _LowConfidenceCard(
            result: _currentResult!,
            onGoogleLens: () => _openUrl('https://lens.google.com/'),
            onWebSearch: () => _webSearch(_currentResult!.genus ?? 'mushroom'),
          )
        else ...[
          _ResultHeader(result: _currentResult!, onWebSearch: _webSearch),
          const SizedBox(height: 12),
          _SafetyBanner(safety: _currentResult!.safety ?? 'varies'),
          const SizedBox(height: 12),
          GlassCard(
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                _DetailRow(
                  icon: Icons.info_outline_rounded,
                  label: 'Description',
                  value: _currentResult!.description ?? '-',
                ),
                const SizedBox(height: 12),
                _DetailRow(
                  icon: Icons.forest_rounded,
                  label: 'Habitat',
                  value: _currentResult!.habitat ?? '-',
                ),
                const SizedBox(height: 12),
                _DetailRow(
                  icon: Icons.calendar_today_rounded,
                  label: 'Season',
                  value: _currentResult!.season ?? '-',
                ),
              ],
            ),
          ),
          const SizedBox(height: 12),
          GlassCard(
            child: Row(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                const Icon(
                  Icons.warning_amber_rounded,
                  color: Color(0xFFFFB930),
                  size: 20,
                ),
                const SizedBox(width: 10),
                Expanded(
                  child: Text(
                    _currentResult!.warning ?? '',
                    style: const TextStyle(
                      fontSize: 12,
                      height: 1.5,
                      color: AppColors.textSecondary,
                    ),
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
                itemCount: context.watch<FarmState>().scanHistory.length.clamp(
                  0,
                  4,
                ),
                separatorBuilder: (_, _) => const SizedBox(height: 12),
                itemBuilder: (context, index) => _HistoryRow(
                  entry: context.watch<FarmState>().scanHistory[index],
                ),
              ),
            ],
          ),
        ),
        const SizedBox(height: 8),
        Container(
          width: double.infinity,
          padding: const EdgeInsets.symmetric(horizontal: 12, vertical: 8),
          decoration: BoxDecoration(
            color: AppColors.glass3,
            borderRadius: BorderRadius.circular(10),
          ),
          child: const Text(
            'This AI model can make mistakes. Identification is limited to 10 genera and should never replace expert mycological advice.',
            style: TextStyle(
              fontSize: 11,
              color: AppColors.textMuted,
              height: 1.4,
            ),
          ),
        ),
      ],
    );
  }
}

// ── Models ────────────────────────────────────────────────────────────────────

class _ScanResult {
  const _ScanResult({
    required this.status,
    this.genus,
    this.commonName,
    this.safety,
    required this.confidence,
    this.description,
    this.habitat,
    this.season,
    this.warning,
    this.message,
  });

  factory _ScanResult.fromJson(Map<String, dynamic> j) => _ScanResult(
    status: j['status'] as String? ?? 'not_mushroom',
    genus: j['genus'] as String?,
    commonName: j['common_name'] as String?,
    safety: j['safety'] as String?,
    confidence: (j['confidence'] as num?)?.toDouble() ?? 0.0,
    description: j['description'] as String?,
    habitat: j['habitat'] as String?,
    season: j['season'] as String?,
    warning: j['warning'] as String?,
    message: j['message'] as String?,
  );

  final String status;
  final String? genus,
      commonName,
      safety,
      description,
      habitat,
      season,
      warning,
      message;
  final double confidence;
}

class _HistoryEntry {
  const _HistoryEntry({
    required this.scientificName,
    required this.commonName,
    required this.dateLabel,
    required this.safety,
    required this.confidence,
  });
  final String scientificName, commonName, dateLabel, safety;
  final double confidence;
}

// ── Specialized result cards ─────────────────────────────────────────────────

class _NotMushroomCard extends StatelessWidget {
  const _NotMushroomCard({required this.onTryAgain});
  final VoidCallback onTryAgain;

  @override
  Widget build(BuildContext context) {
    return GlassCard(
      child: Column(
        children: [
          const SizedBox(height: 16),
          Container(
            width: 72,
            height: 72,
            decoration: BoxDecoration(
              color: const Color(0xFFFF5C5C).withValues(alpha: 0.12),
              shape: BoxShape.circle,
            ),
            child: const Icon(
              Icons.image_not_supported_rounded,
              size: 36,
              color: Color(0xFFFF5C5C),
            ),
          ),
          const SizedBox(height: 16),
          Text(
            'Not a Mushroom Image',
            style: GoogleFonts.outfit(
              fontSize: 18,
              fontWeight: FontWeight.w700,
              color: AppColors.textPrimary,
            ),
          ),
          const SizedBox(height: 8),
          const Padding(
            padding: EdgeInsets.symmetric(horizontal: 16),
            child: Text(
              'This image does not appear to contain a mushroom.\nPlease upload a clear, close-up photo of a mushroom.',
              style: TextStyle(
                fontSize: 13,
                color: AppColors.textMuted,
                height: 1.5,
              ),
              textAlign: TextAlign.center,
            ),
          ),
          const SizedBox(height: 20),
          Padding(
            padding: const EdgeInsets.symmetric(horizontal: 8),
            child: SizedBox(
              width: double.infinity,
              child: ElevatedButton.icon(
                onPressed: onTryAgain,
                icon: const Icon(Icons.upload_rounded, size: 16),
                label: const Text('Try Another Image'),
                style: ElevatedButton.styleFrom(
                  backgroundColor: AppColors.accentPrimary,
                  foregroundColor: AppColors.bgDeep,
                  padding: const EdgeInsets.symmetric(vertical: 12),
                  shape: RoundedRectangleBorder(
                    borderRadius: BorderRadius.circular(12),
                  ),
                ),
              ),
            ),
          ),
          const SizedBox(height: 16),
        ],
      ),
    );
  }
}

class _LowQualityCard extends StatelessWidget {
  const _LowQualityCard({required this.onTryAgain});
  final VoidCallback onTryAgain;

  @override
  Widget build(BuildContext context) {
    return GlassCard(
      child: Column(
        children: [
          const SizedBox(height: 16),
          Container(
            width: 72,
            height: 72,
            decoration: BoxDecoration(
              color: const Color(0xFFF6C078).withValues(alpha: 0.12),
              shape: BoxShape.circle,
            ),
            child: const Icon(
              Icons.blur_on_rounded,
              size: 36,
              color: Color(0xFFF6C078),
            ),
          ),
          const SizedBox(height: 16),
          Text(
            'Photo Too Blurry',
            style: GoogleFonts.outfit(
              fontSize: 18,
              fontWeight: FontWeight.w700,
              color: AppColors.textPrimary,
            ),
          ),
          const SizedBox(height: 8),
          const Padding(
            padding: EdgeInsets.symmetric(horizontal: 16),
            child: Text(
              'This photo is too blurry or out of focus to analyse.\nHold the camera steady and make sure the mushroom is well lit, then try again.',
              style: TextStyle(
                fontSize: 13,
                color: AppColors.textMuted,
                height: 1.5,
              ),
              textAlign: TextAlign.center,
            ),
          ),
          const SizedBox(height: 20),
          Padding(
            padding: const EdgeInsets.symmetric(horizontal: 8),
            child: SizedBox(
              width: double.infinity,
              child: ElevatedButton.icon(
                onPressed: onTryAgain,
                icon: const Icon(Icons.upload_rounded, size: 16),
                label: const Text('Retake Photo'),
                style: ElevatedButton.styleFrom(
                  backgroundColor: AppColors.accentPrimary,
                  foregroundColor: AppColors.bgDeep,
                  padding: const EdgeInsets.symmetric(vertical: 12),
                  shape: RoundedRectangleBorder(
                    borderRadius: BorderRadius.circular(12),
                  ),
                ),
              ),
            ),
          ),
          const SizedBox(height: 16),
        ],
      ),
    );
  }
}

class _LowConfidenceCard extends StatelessWidget {
  const _LowConfidenceCard({
    required this.result,
    required this.onGoogleLens,
    required this.onWebSearch,
  });
  final _ScanResult result;
  final VoidCallback onGoogleLens, onWebSearch;

  @override
  Widget build(BuildContext context) {
    return GlassCard(
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Row(
            children: [
              Container(
                width: 52,
                height: 52,
                decoration: BoxDecoration(
                  color: const Color(0xFFFFB930).withValues(alpha: 0.15),
                  borderRadius: BorderRadius.circular(14),
                ),
                child: const Icon(
                  Icons.help_outline_rounded,
                  size: 28,
                  color: Color(0xFFFFB930),
                ),
              ),
              const SizedBox(width: 14),
              Expanded(
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    Text(
                      'Mushroom Not Recognized',
                      style: GoogleFonts.outfit(
                        fontSize: 17,
                        fontWeight: FontWeight.w700,
                        color: AppColors.textPrimary,
                      ),
                    ),
                    const SizedBox(height: 3),
                    Text(
                      'Closest match: ${result.genus ?? "Unknown"} (${result.confidence.toStringAsFixed(1)}% confidence)',
                      style: const TextStyle(
                        fontSize: 12,
                        color: AppColors.textMuted,
                      ),
                    ),
                  ],
                ),
              ),
            ],
          ),
          const SizedBox(height: 14),
          const Text(
            'This mushroom could not be confidently identified. It may be a species outside our training dataset of 10 genera. Please use one of the options below for a more accurate identification.',
            style: TextStyle(
              fontSize: 12,
              color: AppColors.textSecondary,
              height: 1.5,
            ),
          ),
          const SizedBox(height: 16),
          SizedBox(
            width: double.infinity,
            child: ElevatedButton.icon(
              onPressed: onGoogleLens,
              icon: const Icon(Icons.document_scanner_rounded, size: 16),
              label: const Text('Search with Google Lens'),
              style: ElevatedButton.styleFrom(
                backgroundColor: const Color(0xFF4285F4),
                foregroundColor: Colors.white,
                padding: const EdgeInsets.symmetric(vertical: 12),
                shape: RoundedRectangleBorder(
                  borderRadius: BorderRadius.circular(12),
                ),
              ),
            ),
          ),
          const SizedBox(height: 10),
          SizedBox(
            width: double.infinity,
            child: OutlinedButton.icon(
              onPressed: onWebSearch,
              icon: const Icon(Icons.search_rounded, size: 16),
              label: Text('Search "${result.genus}" on Google'),
              style: OutlinedButton.styleFrom(
                padding: const EdgeInsets.symmetric(vertical: 12),
                side: const BorderSide(color: AppColors.borderSoft),
                foregroundColor: AppColors.textSecondary,
                shape: RoundedRectangleBorder(
                  borderRadius: BorderRadius.circular(12),
                ),
              ),
            ),
          ),
        ],
      ),
    );
  }
}

// ── Common result widgets ─────────────────────────────────────────────────────

class _ResultHeader extends StatelessWidget {
  const _ResultHeader({required this.result, required this.onWebSearch});
  final _ScanResult result;
  final void Function(String) onWebSearch;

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
                  size: 40,
                  color: AppColors.accentPrimary,
                ),
              ),
              const SizedBox(width: 16),
              Expanded(
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    Text(
                      result.genus ?? 'Unknown',
                      style: GoogleFonts.outfit(
                        fontSize: 20,
                        fontWeight: FontWeight.w700,
                        color: AppColors.textPrimary,
                      ),
                    ),
                    const SizedBox(height: 4),
                    Text(
                      result.commonName ?? '',
                      style: const TextStyle(
                        fontSize: 13,
                        fontStyle: FontStyle.italic,
                        color: AppColors.textMuted,
                      ),
                    ),
                  ],
                ),
              ),
              Tooltip(
                message: 'Search on web',
                child: InkWell(
                  onTap: () => onWebSearch(result.genus ?? 'mushroom'),
                  borderRadius: BorderRadius.circular(12),
                  child: Container(
                    padding: const EdgeInsets.all(10),
                    decoration: BoxDecoration(
                      color: AppColors.glass3,
                      borderRadius: BorderRadius.circular(12),
                      border: Border.all(color: AppColors.borderSoft),
                    ),
                    child: const Icon(
                      Icons.travel_explore_rounded,
                      size: 20,
                      color: AppColors.accentPrimary,
                    ),
                  ),
                ),
              ),
            ],
          ),
          const SizedBox(height: 18),
          Row(
            mainAxisAlignment: MainAxisAlignment.spaceBetween,
            children: [
              const Text(
                'AI Confidence',
                style: TextStyle(
                  fontSize: 12,
                  fontWeight: FontWeight.w600,
                  color: AppColors.textSecondary,
                ),
              ),
              Text(
                '${result.confidence.toStringAsFixed(1)}%',
                style: const TextStyle(
                  fontSize: 12,
                  fontWeight: FontWeight.w700,
                  color: AppColors.accentPrimary,
                ),
              ),
            ],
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
                widthFactor: (result.confidence / 100.0).clamp(0.0, 1.0),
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
          const SizedBox(height: 16),
          SizedBox(
            width: double.infinity,
            child: OutlinedButton.icon(
              onPressed: () => onWebSearch(result.genus ?? 'mushroom'),
              icon: const Icon(Icons.open_in_new_rounded, size: 16),
              label: Text('Learn more about ${result.genus}'),
              style: OutlinedButton.styleFrom(
                padding: const EdgeInsets.symmetric(vertical: 12),
                side: const BorderSide(color: AppColors.accentPrimary),
                foregroundColor: AppColors.accentPrimary,
                shape: RoundedRectangleBorder(
                  borderRadius: BorderRadius.circular(12),
                ),
              ),
            ),
          ),
        ],
      ),
    );
  }
}

class _SafetyBanner extends StatelessWidget {
  const _SafetyBanner({required this.safety});
  final String safety;

  @override
  Widget build(BuildContext context) {
    final s = safety.toLowerCase();
    final isEdible = s == 'edible';
    final isVaries = s == 'varies';
    final color = isEdible
        ? const Color(0xFF57D89A)
        : isVaries
        ? const Color(0xFFFFB930)
        : const Color(0xFFFF5C5C);
    final icon = isEdible
        ? Icons.check_circle_rounded
        : isVaries
        ? Icons.info_rounded
        : Icons.dangerous_rounded;
    final label = isEdible
        ? 'EDIBLE'
        : isVaries
        ? 'VARIES BY SPECIES'
        : 'TOXIC';
    final sub = isEdible
        ? 'This genus is generally considered edible'
        : isVaries
        ? 'This genus has both edible and toxic species — expert ID required'
        : 'This genus may be highly poisonous — do NOT consume';

    return Container(
      width: double.infinity,
      padding: const EdgeInsets.symmetric(horizontal: 16, vertical: 14),
      decoration: BoxDecoration(
        color: color.withValues(alpha: 0.12),
        borderRadius: BorderRadius.circular(16),
        border: Border.all(color: color.withValues(alpha: 0.4)),
      ),
      child: Row(
        children: [
          Icon(icon, color: color, size: 22),
          const SizedBox(width: 12),
          Expanded(
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                Text(
                  label,
                  style: GoogleFonts.outfit(
                    fontSize: 14,
                    fontWeight: FontWeight.w800,
                    color: color,
                    letterSpacing: 1.2,
                  ),
                ),
                Text(
                  sub,
                  style: TextStyle(
                    fontSize: 11,
                    color: color.withValues(alpha: 0.8),
                  ),
                ),
              ],
            ),
          ),
        ],
      ),
    );
  }
}

class _DetailRow extends StatelessWidget {
  const _DetailRow({
    required this.icon,
    required this.label,
    required this.value,
  });
  final IconData icon;
  final String label, value;

  @override
  Widget build(BuildContext context) {
    return Row(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        Container(
          width: 32,
          height: 32,
          decoration: BoxDecoration(
            color: AppColors.glass3,
            borderRadius: BorderRadius.circular(10),
          ),
          child: Icon(icon, size: 16, color: AppColors.accentPrimary),
        ),
        const SizedBox(width: 12),
        Expanded(
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              Text(
                label.toUpperCase(),
                style: const TextStyle(
                  fontSize: 10,
                  fontWeight: FontWeight.w600,
                  letterSpacing: 1.2,
                  color: AppColors.textMuted,
                ),
              ),
              const SizedBox(height: 3),
              Text(
                value,
                style: const TextStyle(
                  fontSize: 13,
                  height: 1.5,
                  color: AppColors.textSecondary,
                ),
              ),
            ],
          ),
        ),
      ],
    );
  }
}

class _ErrorCard extends StatelessWidget {
  const _ErrorCard({required this.message});
  final String message;

  @override
  Widget build(BuildContext context) {
    return GlassCard(
      child: Row(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          const Icon(
            Icons.error_outline_rounded,
            color: Color(0xFFFF5C5C),
            size: 22,
          ),
          const SizedBox(width: 12),
          Expanded(
            child: Text(
              message,
              style: const TextStyle(
                fontSize: 12,
                height: 1.5,
                color: AppColors.textSecondary,
              ),
            ),
          ),
        ],
      ),
    );
  }
}

class _SectionTitle extends StatelessWidget {
  const _SectionTitle({required this.title, required this.subtitle});
  final String title, subtitle;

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
          style: const TextStyle(fontSize: 12, color: AppColors.textMuted),
        ),
      ],
    );
  }
}

class _TipRow extends StatelessWidget {
  const _TipRow({required this.icon, required this.text});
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

class _HistoryRow extends StatelessWidget {
  const _HistoryRow({required this.entry});
  final AiScanHistory entry;

  @override
  Widget build(BuildContext context) {
    final s = entry.safety.toLowerCase();
    final isEdible =
        s == 'edible' || s == 'success'; // Mapping JDL SUCCESS to edible
    final isVaries = s == 'varies' || s == 'warning';
    final safetyColor = isEdible
        ? const Color(0xFF57D89A)
        : isVaries
        ? const Color(0xFFFFB930)
        : const Color(0xFFFF5C5C);
    final safetyLabel = isEdible
        ? 'EDIBLE'
        : isVaries
        ? 'VARIES'
        : (s == 'toxic' || s == 'failed' ? 'TOXIC' : 'UNKNOWN');

    final dateLabel =
        '${entry.scannedAt.day}/${entry.scannedAt.month} ${entry.scannedAt.hour}:${entry.scannedAt.minute.toString().padLeft(2, '0')}';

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
                entry.targetCode,
                style: GoogleFonts.outfit(
                  fontSize: 14,
                  fontWeight: FontWeight.w600,
                  color: AppColors.textPrimary,
                ),
              ),
              const SizedBox(height: 2),
              Row(
                children: [
                  Container(
                    padding: const EdgeInsets.symmetric(
                      horizontal: 6,
                      vertical: 2,
                    ),
                    decoration: BoxDecoration(
                      color: safetyColor.withValues(alpha: 0.15),
                      borderRadius: BorderRadius.circular(4),
                    ),
                    child: Text(
                      safetyLabel,
                      style: TextStyle(
                        fontSize: 9,
                        fontWeight: FontWeight.w700,
                        color: safetyColor,
                      ),
                    ),
                  ),
                  const SizedBox(width: 6),
                  Text(
                    dateLabel,
                    style: const TextStyle(
                      fontSize: 11,
                      color: AppColors.textMuted,
                    ),
                  ),
                ],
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
  const _DashedBorderPainter({required this.color, required this.radius});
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
  bool shouldRepaint(covariant _DashedBorderPainter old) =>
      old.color != color || old.radius != radius;
}
