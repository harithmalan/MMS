import 'package:flutter/material.dart';
import 'package:google_fonts/google_fonts.dart';
import 'package:provider/provider.dart';

import '../models/farm_state.dart';
import '../theme/app_colors.dart';
import '../utils/toast.dart';
import '../widgets/glass_card.dart';

class SettingsScreen extends StatefulWidget {
  const SettingsScreen({super.key});

  @override
  State<SettingsScreen> createState() => _SettingsScreenState();
}

class _SettingsScreenState extends State<SettingsScreen> {
  late final TextEditingController _farmNameController;
  late final TextEditingController _managerNameController;
  late final TextEditingController _defaultDistrictController;
  late bool _dailySummaryEnabled;
  late bool _lowStockAlertsEnabled;
  late bool _cycleAlertsEnabled;

  @override
  void initState() {
    super.initState();
    final settings = context.read<FarmState>().settings;
    _farmNameController = TextEditingController(text: settings.farmName);
    _managerNameController = TextEditingController(text: settings.managerName);
    _defaultDistrictController = TextEditingController(
      text: settings.defaultDistrict,
    );
    _dailySummaryEnabled = settings.dailySummaryEnabled;
    _lowStockAlertsEnabled = settings.lowStockAlertsEnabled;
    _cycleAlertsEnabled = settings.cycleAlertsEnabled;
  }

  @override
  void dispose() {
    _farmNameController.dispose();
    _managerNameController.dispose();
    _defaultDistrictController.dispose();
    super.dispose();
  }

  void _saveSettings() {
    context.read<FarmState>().updateSettings(
      AppSettings(
        farmName: _farmNameController.text.trim().isEmpty
            ? 'MycoTech Farm'
            : _farmNameController.text.trim(),
        managerName: _managerNameController.text.trim().isEmpty
            ? 'Farm Manager'
            : _managerNameController.text.trim(),
        defaultDistrict: _defaultDistrictController.text.trim().isEmpty
            ? 'Galle'
            : _defaultDistrictController.text.trim(),
        dailySummaryEnabled: _dailySummaryEnabled,
        lowStockAlertsEnabled: _lowStockAlertsEnabled,
        cycleAlertsEnabled: _cycleAlertsEnabled,
      ),
    );
    showAppToast(context, 'Settings saved.');
  }

  @override
  Widget build(BuildContext context) {
    return SingleChildScrollView(
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          const _SectionHeader(
            title: 'Farm Settings',
            subtitle: 'Manage profile details and alert preferences',
          ),
          const SizedBox(height: 16),
          GlassCard(
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                const _SectionHeader(
                  title: 'Profile',
                  subtitle: 'Shown across farm management screens',
                ),
                const SizedBox(height: 18),
                _SettingsTextField(
                  label: 'Farm name',
                  controller: _farmNameController,
                ),
                const SizedBox(height: 14),
                _SettingsTextField(
                  label: 'Manager name',
                  controller: _managerNameController,
                ),
                const SizedBox(height: 14),
                _SettingsTextField(
                  label: 'Default district',
                  controller: _defaultDistrictController,
                ),
              ],
            ),
          ),
          const SizedBox(height: 16),
          GlassCard(
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                const _SectionHeader(
                  title: 'Notifications',
                  subtitle: 'Choose which alerts should be generated',
                ),
                const SizedBox(height: 14),
                _SettingsSwitch(
                  title: 'Daily farm summary',
                  subtitle: 'Receive a morning summary notification',
                  value: _dailySummaryEnabled,
                  onChanged: (value) {
                    setState(() {
                      _dailySummaryEnabled = value;
                    });
                  },
                ),
                _SettingsSwitch(
                  title: 'Low stock alerts',
                  subtitle: 'Warn when inventory is near reorder level',
                  value: _lowStockAlertsEnabled,
                  onChanged: (value) {
                    setState(() {
                      _lowStockAlertsEnabled = value;
                    });
                  },
                ),
                _SettingsSwitch(
                  title: 'Cultivation cycle alerts',
                  subtitle: 'Notify when harvest dates are approaching',
                  value: _cycleAlertsEnabled,
                  onChanged: (value) {
                    setState(() {
                      _cycleAlertsEnabled = value;
                    });
                  },
                ),
              ],
            ),
          ),
          const SizedBox(height: 18),
          Align(
            alignment: Alignment.centerRight,
            child: ElevatedButton.icon(
              onPressed: _saveSettings,
              icon: const Icon(Icons.save_rounded, size: 18),
              label: const Text('Save Settings'),
              style: ElevatedButton.styleFrom(
                backgroundColor: AppColors.accentPrimary,
                foregroundColor: AppColors.bgDeep,
                padding: const EdgeInsets.symmetric(
                  horizontal: 18,
                  vertical: 14,
                ),
              ),
            ),
          ),
        ],
      ),
    );
  }
}

class _SettingsTextField extends StatelessWidget {
  const _SettingsTextField({required this.label, required this.controller});

  final String label;
  final TextEditingController controller;

  @override
  Widget build(BuildContext context) {
    return Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        Text(
          label,
          style: GoogleFonts.outfit(
            fontSize: 12,
            fontWeight: FontWeight.w600,
            color: AppColors.textSecondary,
          ),
        ),
        const SizedBox(height: 8),
        Container(
          padding: const EdgeInsets.symmetric(horizontal: 14),
          decoration: BoxDecoration(
            color: AppColors.glass3,
            borderRadius: BorderRadius.circular(14),
            border: Border.all(color: AppColors.borderSoft),
          ),
          child: TextField(
            controller: controller,
            style: const TextStyle(color: AppColors.textPrimary),
            decoration: const InputDecoration(
              border: InputBorder.none,
              hintStyle: TextStyle(color: AppColors.textMuted),
            ),
          ),
        ),
      ],
    );
  }
}

class _SettingsSwitch extends StatelessWidget {
  const _SettingsSwitch({
    required this.title,
    required this.subtitle,
    required this.value,
    required this.onChanged,
  });

  final String title;
  final String subtitle;
  final bool value;
  final ValueChanged<bool> onChanged;

  @override
  Widget build(BuildContext context) {
    return SwitchListTile(
      contentPadding: EdgeInsets.zero,
      value: value,
      onChanged: onChanged,
      activeThumbColor: AppColors.accentPrimary,
      title: Text(
        title,
        style: GoogleFonts.outfit(
          fontSize: 14,
          fontWeight: FontWeight.w700,
          color: AppColors.textPrimary,
        ),
      ),
      subtitle: Text(
        subtitle,
        style: const TextStyle(fontSize: 12, color: AppColors.textMuted),
      ),
    );
  }
}

class _SectionHeader extends StatelessWidget {
  const _SectionHeader({required this.title, required this.subtitle});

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
          style: const TextStyle(fontSize: 12, color: AppColors.textMuted),
        ),
      ],
    );
  }
}
