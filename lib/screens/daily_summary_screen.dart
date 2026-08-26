import 'package:flutter/material.dart';
import 'package:google_fonts/google_fonts.dart';
import 'package:provider/provider.dart';

import '../models/farm_state.dart';
import '../services/report_export.dart';
import '../theme/app_colors.dart';
import '../utils/toast.dart';
import '../widgets/glass_card.dart';

class DailySummaryScreen extends StatefulWidget {
  const DailySummaryScreen({super.key});

  @override
  State<DailySummaryScreen> createState() => _DailySummaryScreenState();
}

class _DailySummaryScreenState extends State<DailySummaryScreen> {
  /// null means "All months". Otherwise a `yyyy-MM` key.
  String? _selectedMonthKey;
  bool _sortAscending = false;

  Future<void> _openSummarySheet(BuildContext context) async {
    final farmState = context.read<FarmState>();
    final harvestController = TextEditingController();
    final soldController = TextEditingController();
    final wasteController = TextEditingController();
    final tasksController = TextEditingController();
    final notesController = TextEditingController();
    var selectedDate = DateTime.now();

    await showModalBottomSheet<void>(
      context: context,
      isScrollControlled: true,
      backgroundColor: Colors.transparent,
      builder: (context) {
        return StatefulBuilder(
          builder: (context, setSheetState) {
            Future<void> pickDate() async {
              final picked = await showDatePicker(
                context: context,
                initialDate: selectedDate,
                firstDate: DateTime(2024),
                lastDate: DateTime(2028),
                builder: (context, child) {
                  return Theme(
                    data: Theme.of(context).copyWith(
                      colorScheme: Theme.of(context).colorScheme.copyWith(
                        primary: AppColors.accentPrimary,
                        surface: AppColors.bgSurface,
                      ),
                    ),
                    child: child!,
                  );
                },
              );

              if (picked != null) {
                setSheetState(() => selectedDate = picked);
              }
            }

            return _SheetContainer(
              child: Column(
                mainAxisSize: MainAxisSize.min,
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  const _SheetTitle(title: 'Add Daily Summary'),
                  const SizedBox(height: 18),
                  const _SheetLabel(label: 'Date'),
                  const SizedBox(height: 8),
                  _SheetField(
                    child: InkWell(
                      onTap: pickDate,
                      child: Padding(
                        padding: const EdgeInsets.symmetric(vertical: 14),
                        child: Row(
                          children: [
                            const Icon(
                              Icons.calendar_today_rounded,
                              size: 18,
                              color: AppColors.textMuted,
                            ),
                            const SizedBox(width: 10),
                            Text(
                              _formatDate(selectedDate),
                              style: const TextStyle(
                                color: AppColors.textPrimary,
                              ),
                            ),
                          ],
                        ),
                      ),
                    ),
                  ),
                  const SizedBox(height: 14),
                  Row(
                    children: [
                      Expanded(
                        child: _NumberField(
                          label: 'Harvest kg',
                          controller: harvestController,
                        ),
                      ),
                      const SizedBox(width: 12),
                      Expanded(
                        child: _NumberField(
                          label: 'Sold kg',
                          controller: soldController,
                        ),
                      ),
                    ],
                  ),
                  const SizedBox(height: 14),
                  Row(
                    children: [
                      Expanded(
                        child: _NumberField(
                          label: 'Waste kg',
                          controller: wasteController,
                        ),
                      ),
                      const SizedBox(width: 12),
                      Expanded(
                        child: _NumberField(
                          label: 'Tasks done',
                          controller: tasksController,
                          decimal: false,
                        ),
                      ),
                    ],
                  ),
                  const SizedBox(height: 14),
                  const _SheetLabel(label: 'Day notes'),
                  const SizedBox(height: 8),
                  _SheetField(
                    child: TextField(
                      controller: notesController,
                      maxLines: 4,
                      style: const TextStyle(color: AppColors.textPrimary),
                      decoration: const InputDecoration(
                        hintText:
                            'Demand, weather, stock, disease, labor notes...',
                        hintStyle: TextStyle(color: AppColors.textMuted),
                        border: InputBorder.none,
                      ),
                    ),
                  ),
                  const SizedBox(height: 18),
                  _SheetActions(
                    onCancel: () => Navigator.of(context).pop(),
                    onSave: () {
                      final harvest =
                          double.tryParse(harvestController.text.trim()) ?? 0;
                      final sold =
                          double.tryParse(soldController.text.trim()) ?? 0;
                      final waste =
                          double.tryParse(wasteController.text.trim()) ?? 0;
                      final tasks =
                          int.tryParse(tasksController.text.trim()) ?? 0;
                      if (harvest <= 0 && sold <= 0 && tasks <= 0) {
                        return;
                      }

                      farmState.addDailySummary(
                        date: selectedDate,
                        harvestKg: harvest,
                        soldKg: sold,
                        wasteKg: waste,
                        completedTasks: tasks,
                        notes: notesController.text,
                      );
                      Navigator.of(context).pop();
                      showAppToast(context, 'Daily summary saved.');
                    },
                  ),
                ],
              ),
            );
          },
        );
      },
    );
  }

  Future<void> _exportReport(BuildContext context, String format) async {
    final farmState = context.read<FarmState>();
    try {
      if (format == 'pdf') {
        await exportFarmReportPdf(farmState);
      } else {
        await exportFarmReportCsv(farmState);
      }
    } catch (error) {
      if (context.mounted) {
        showAppToast(context, 'Could not export report: $error');
      }
    }
  }

  @override
  Widget build(BuildContext context) {
    return Consumer<FarmState>(
      builder: (context, farmState, child) {
        final allSummaries = farmState.dailySummaries;

        final months = <String>{
          for (final summary in allSummaries) _monthKey(summary.date),
        }.toList()..sort((a, b) => b.compareTo(a));

        // The selected month may no longer exist (e.g. its data was cleared
        // elsewhere) - fall back to "All months" rather than showing an
        // empty list with no obvious way out.
        final selectedMonthKey =
            _selectedMonthKey != null && months.contains(_selectedMonthKey)
            ? _selectedMonthKey
            : null;

        final summaries =
            (selectedMonthKey == null
                    ? allSummaries.toList()
                    : allSummaries
                          .where((s) => _monthKey(s.date) == selectedMonthKey)
                          .toList())
              ..sort(
                (a, b) => _sortAscending
                    ? a.date.compareTo(b.date)
                    : b.date.compareTo(a.date),
              );

        final totalHarvest = summaries.fold<double>(
          0,
          (sum, item) => sum + item.harvestKg,
        );
        final totalSold = summaries.fold<double>(
          0,
          (sum, item) => sum + item.soldKg,
        );
        final totalWaste = summaries.fold<double>(
          0,
          (sum, item) => sum + item.wasteKg,
        );

        final headerActions = Wrap(
          spacing: 8,
          runSpacing: 8,
          children: [
            PopupMenuButton<String>(
              onSelected: (format) => _exportReport(context, format),
              color: AppColors.glass1,
              itemBuilder: (context) => const [
                PopupMenuItem(value: 'csv', child: Text('Export as CSV')),
                PopupMenuItem(value: 'pdf', child: Text('Export as PDF')),
              ],
              child: IgnorePointer(
                child: OutlinedButton.icon(
                  onPressed: () {},
                  icon: const Icon(Icons.ios_share_rounded, size: 18),
                  label: const Text('Export Report'),
                  style: OutlinedButton.styleFrom(
                    foregroundColor: AppColors.textSecondary,
                    side: const BorderSide(color: AppColors.borderSoft),
                  ),
                ),
              ),
            ),
            ElevatedButton.icon(
              onPressed: () => _openSummarySheet(context),
              icon: const Icon(Icons.add_rounded, size: 18),
              label: const Text('Add Summary'),
              style: ElevatedButton.styleFrom(
                backgroundColor: AppColors.accentPrimary,
                foregroundColor: AppColors.bgDeep,
              ),
            ),
          ],
        );

        return Column(
          children: [
            LayoutBuilder(
              builder: (context, constraints) {
                final narrow = constraints.maxWidth < 560;
                if (narrow) {
                  return Column(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    children: [
                      const _SectionHeader(
                        title: 'Daily Summaries',
                        subtitle:
                            'Collect production data for future predictions',
                      ),
                      const SizedBox(height: 12),
                      headerActions,
                    ],
                  );
                }

                return Row(
                  children: [
                    const Expanded(
                      child: _SectionHeader(
                        title: 'Daily Summaries',
                        subtitle:
                            'Collect production data for future predictions',
                      ),
                    ),
                    headerActions,
                  ],
                );
              },
            ),
            const SizedBox(height: 16),
            LayoutBuilder(
              builder: (context, constraints) {
                final cardWidth = constraints.maxWidth < 760
                    ? (constraints.maxWidth - 12) / 2
                    : (constraints.maxWidth - 24) / 3;
                return Wrap(
                  spacing: 12,
                  runSpacing: 12,
                  children: [
                    _SummaryStatCard(
                      width: cardWidth,
                      title: 'Harvest Logged',
                      value: '${totalHarvest.round()} kg',
                    ),
                    _SummaryStatCard(
                      width: cardWidth,
                      title: 'Sold Logged',
                      value: '${totalSold.round()} kg',
                    ),
                    _SummaryStatCard(
                      width: cardWidth,
                      title: 'Waste Logged',
                      value: '${totalWaste.round()} kg',
                    ),
                  ],
                );
              },
            ),
            const SizedBox(height: 16),
            Row(
              children: [
                Expanded(
                  child: _MonthFilterDropdown(
                    months: months,
                    selectedMonthKey: selectedMonthKey,
                    onChanged: (value) =>
                        setState(() => _selectedMonthKey = value),
                  ),
                ),
                const SizedBox(width: 10),
                _SortToggleButton(
                  ascending: _sortAscending,
                  onPressed: () =>
                      setState(() => _sortAscending = !_sortAscending),
                ),
              ],
            ),
            const SizedBox(height: 16),
            if (summaries.isEmpty)
              const Padding(
                padding: EdgeInsets.symmetric(vertical: 32),
                child: Text(
                  'No daily summaries for this month yet.',
                  style: TextStyle(color: AppColors.textMuted),
                ),
              )
            else
              ListView.separated(
                shrinkWrap: true,
                physics: const NeverScrollableScrollPhysics(),
                itemCount: summaries.length,
                separatorBuilder: (context, index) =>
                    const SizedBox(height: 12),
                itemBuilder: (context, index) {
                  return _SummaryCard(summary: summaries[index]);
                },
              ),
            const SizedBox(height: 16),
          ],
        );
      },
    );
  }
}

String _monthKey(DateTime date) =>
    '${date.year}-${date.month.toString().padLeft(2, '0')}';

String _monthLabel(String monthKey) {
  const monthNames = [
    'January',
    'February',
    'March',
    'April',
    'May',
    'June',
    'July',
    'August',
    'September',
    'October',
    'November',
    'December',
  ];
  final parts = monthKey.split('-');
  final year = parts[0];
  final month = int.parse(parts[1]);
  return '${monthNames[month - 1]} $year';
}

class _MonthFilterDropdown extends StatelessWidget {
  const _MonthFilterDropdown({
    required this.months,
    required this.selectedMonthKey,
    required this.onChanged,
  });

  final List<String> months;
  final String? selectedMonthKey;
  final ValueChanged<String?> onChanged;

  @override
  Widget build(BuildContext context) {
    return Container(
      padding: const EdgeInsets.symmetric(horizontal: 14),
      decoration: BoxDecoration(
        color: AppColors.glass3,
        borderRadius: BorderRadius.circular(14),
        border: Border.all(color: AppColors.borderSoft),
      ),
      child: DropdownButtonHideUnderline(
        child: DropdownButton<String?>(
          value: selectedMonthKey,
          isExpanded: true,
          dropdownColor: AppColors.glass1,
          icon: const Icon(
            Icons.expand_more_rounded,
            color: AppColors.textMuted,
          ),
          style: const TextStyle(color: AppColors.textPrimary, fontSize: 14),
          items: [
            const DropdownMenuItem<String?>(
              value: null,
              child: Text('All months'),
            ),
            for (final monthKey in months)
              DropdownMenuItem<String?>(
                value: monthKey,
                child: Text(_monthLabel(monthKey)),
              ),
          ],
          onChanged: onChanged,
        ),
      ),
    );
  }
}

class _SortToggleButton extends StatelessWidget {
  const _SortToggleButton({required this.ascending, required this.onPressed});

  final bool ascending;
  final VoidCallback onPressed;

  @override
  Widget build(BuildContext context) {
    return OutlinedButton.icon(
      onPressed: onPressed,
      icon: Icon(
        ascending ? Icons.arrow_upward_rounded : Icons.arrow_downward_rounded,
        size: 18,
      ),
      label: Text(ascending ? 'Oldest first' : 'Newest first'),
      style: OutlinedButton.styleFrom(
        foregroundColor: AppColors.textSecondary,
        side: const BorderSide(color: AppColors.borderSoft),
      ),
    );
  }
}

class _SummaryStatCard extends StatelessWidget {
  const _SummaryStatCard({
    required this.width,
    required this.title,
    required this.value,
  });

  final double width;
  final String title;
  final String value;

  @override
  Widget build(BuildContext context) {
    return SizedBox(
      width: width,
      child: GlassCard(
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Text(
              title,
              style: const TextStyle(fontSize: 12, color: AppColors.textMuted),
            ),
            const SizedBox(height: 10),
            Text(
              value,
              style: GoogleFonts.outfit(
                fontSize: 24,
                fontWeight: FontWeight.w700,
                color: AppColors.textPrimary,
              ),
            ),
          ],
        ),
      ),
    );
  }
}

class _SummaryCard extends StatelessWidget {
  const _SummaryCard({required this.summary});

  final DailySummary summary;

  @override
  Widget build(BuildContext context) {
    return GlassCard(
      child: Row(
        children: [
          Container(
            width: 44,
            height: 44,
            decoration: BoxDecoration(
              color: AppColors.accentPrimary.withValues(alpha: 0.16),
              borderRadius: BorderRadius.circular(14),
              border: Border.all(color: AppColors.borderSoft),
            ),
            child: const Icon(
              Icons.summarize_rounded,
              color: AppColors.accentPrimary,
            ),
          ),
          const SizedBox(width: 14),
          Expanded(
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                Text(
                  _formatDate(summary.date),
                  style: GoogleFonts.outfit(
                    fontSize: 15,
                    fontWeight: FontWeight.w700,
                    color: AppColors.textPrimary,
                  ),
                ),
                const SizedBox(height: 6),
                Text(
                  'Harvest ${summary.harvestKg.round()}kg / Sold ${summary.soldKg.round()}kg / Waste ${summary.wasteKg.round()}kg / Tasks ${summary.completedTasks}',
                  style: const TextStyle(
                    fontSize: 12,
                    color: AppColors.textSecondary,
                  ),
                ),
                const SizedBox(height: 6),
                Text(
                  summary.notes,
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

class _SheetContainer extends StatelessWidget {
  const _SheetContainer({required this.child});

  final Widget child;

  @override
  Widget build(BuildContext context) {
    return Padding(
      padding: EdgeInsets.only(
        left: 20,
        right: 20,
        top: 20,
        bottom: MediaQuery.of(context).viewInsets.bottom + 20,
      ),
      child: SingleChildScrollView(
        child: GlassCard(
          padding: const EdgeInsets.fromLTRB(22, 22, 22, 18),
          child: child,
        ),
      ),
    );
  }
}

class _SheetTitle extends StatelessWidget {
  const _SheetTitle({required this.title});

  final String title;

  @override
  Widget build(BuildContext context) {
    return Text(
      title,
      style: GoogleFonts.outfit(
        fontSize: 20,
        fontWeight: FontWeight.w700,
        color: AppColors.textPrimary,
      ),
    );
  }
}

class _SheetLabel extends StatelessWidget {
  const _SheetLabel({required this.label});

  final String label;

  @override
  Widget build(BuildContext context) {
    return Text(
      label,
      style: GoogleFonts.outfit(
        fontSize: 12,
        fontWeight: FontWeight.w600,
        color: AppColors.textSecondary,
      ),
    );
  }
}

class _SheetField extends StatelessWidget {
  const _SheetField({required this.child});

  final Widget child;

  @override
  Widget build(BuildContext context) {
    return Container(
      padding: const EdgeInsets.symmetric(horizontal: 14),
      decoration: BoxDecoration(
        color: AppColors.glass3,
        borderRadius: BorderRadius.circular(14),
        border: Border.all(color: AppColors.borderSoft),
      ),
      child: child,
    );
  }
}

class _NumberField extends StatelessWidget {
  const _NumberField({
    required this.label,
    required this.controller,
    this.decimal = true,
  });

  final String label;
  final TextEditingController controller;
  final bool decimal;

  @override
  Widget build(BuildContext context) {
    return Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        _SheetLabel(label: label),
        const SizedBox(height: 8),
        _SheetField(
          child: TextField(
            controller: controller,
            keyboardType: TextInputType.numberWithOptions(decimal: decimal),
            style: const TextStyle(color: AppColors.textPrimary),
            decoration: const InputDecoration(
              hintText: '0',
              hintStyle: TextStyle(color: AppColors.textMuted),
              border: InputBorder.none,
            ),
          ),
        ),
      ],
    );
  }
}

class _SheetActions extends StatelessWidget {
  const _SheetActions({required this.onCancel, required this.onSave});

  final VoidCallback onCancel;
  final VoidCallback onSave;

  @override
  Widget build(BuildContext context) {
    return Row(
      children: [
        Expanded(
          child: OutlinedButton(
            onPressed: onCancel,
            style: OutlinedButton.styleFrom(
              padding: const EdgeInsets.symmetric(vertical: 14),
              side: const BorderSide(color: AppColors.borderSoft),
              foregroundColor: AppColors.textSecondary,
            ),
            child: const Text('Cancel'),
          ),
        ),
        const SizedBox(width: 12),
        Expanded(
          child: ElevatedButton(
            onPressed: onSave,
            style: ElevatedButton.styleFrom(
              backgroundColor: AppColors.accentPrimary,
              foregroundColor: AppColors.bgDeep,
              padding: const EdgeInsets.symmetric(vertical: 14),
            ),
            child: const Text('Save'),
          ),
        ),
      ],
    );
  }
}

String _formatDate(DateTime date) {
  final monthNames = [
    'Jan',
    'Feb',
    'Mar',
    'Apr',
    'May',
    'Jun',
    'Jul',
    'Aug',
    'Sep',
    'Oct',
    'Nov',
    'Dec',
  ];
  return '${monthNames[date.month - 1]} ${date.day}, ${date.year}';
}
