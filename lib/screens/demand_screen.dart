import 'package:fl_chart/fl_chart.dart';
import 'package:flutter/material.dart';
import 'package:google_fonts/google_fonts.dart';
import 'package:provider/provider.dart';

import '../models/farm_state.dart';
import '../services/ai_api.dart';
import '../theme/app_colors.dart';
import '../utils/toast.dart';
import '../widgets/glass_card.dart';

class DemandScreen extends StatelessWidget {
  const DemandScreen({super.key});

  static const List<String> _days = [
    'Mon',
    'Tue',
    'Wed',
    'Thu',
    'Fri',
    'Sat',
    'Sun',
  ];

  Future<void> _openDistrictSheet(
    BuildContext context, {
    String? existingName,
    double? existingDemand,
  }) async {
    final nameController = TextEditingController(text: existingName ?? '');
    final demandController = TextEditingController(
      text: existingDemand?.toString() ?? '',
    );
    final farmState = context.read<FarmState>();
    final isEditing = existingName != null;

    await showModalBottomSheet<void>(
      context: context,
      isScrollControlled: true,
      backgroundColor: Colors.transparent,
      builder: (context) {
        return Padding(
          padding: EdgeInsets.only(
            left: 20,
            right: 20,
            top: 20,
            bottom: MediaQuery.of(context).viewInsets.bottom + 20,
          ),
          child: GlassCard(
            padding: const EdgeInsets.fromLTRB(22, 22, 22, 18),
            child: Column(
              mainAxisSize: MainAxisSize.min,
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                Text(
                  isEditing ? 'Edit District' : 'Add District',
                  style: GoogleFonts.outfit(
                    fontSize: 20,
                    fontWeight: FontWeight.w700,
                    color: AppColors.textPrimary,
                  ),
                ),
                const SizedBox(height: 18),
                const _SheetLabel(label: 'District name'),
                const SizedBox(height: 8),
                _SheetField(
                  child: TextField(
                    controller: nameController,
                    enabled:
                        !isEditing, // Do not allow changing name for an existing district
                    style: TextStyle(
                      color: isEditing
                          ? AppColors.textMuted
                          : AppColors.textPrimary,
                    ),
                    decoration: const InputDecoration(
                      hintText: 'Enter district name',
                      hintStyle: TextStyle(color: AppColors.textMuted),
                      border: InputBorder.none,
                    ),
                  ),
                ),
                const SizedBox(height: 14),
                const _SheetLabel(label: 'Daily demand kg'),
                const SizedBox(height: 8),
                _SheetField(
                  child: TextField(
                    controller: demandController,
                    keyboardType: const TextInputType.numberWithOptions(
                      decimal: true,
                    ),
                    style: const TextStyle(color: AppColors.textPrimary),
                    decoration: const InputDecoration(
                      hintText: 'e.g. 55',
                      hintStyle: TextStyle(color: AppColors.textMuted),
                      border: InputBorder.none,
                    ),
                  ),
                ),
                const SizedBox(height: 18),
                Row(
                  children: [
                    Expanded(
                      child: OutlinedButton(
                        onPressed: () => Navigator.of(context).pop(),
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
                        onPressed: () {
                          final demand =
                              double.tryParse(demandController.text.trim()) ??
                              0;
                          if (nameController.text.trim().isEmpty ||
                              demand <= 0) {
                            return;
                          }

                          if (isEditing) {
                            farmState.updateDistrictDemand(
                              existingName,
                              demand,
                            );
                            showAppToast(context, 'District updated.');
                          } else {
                            farmState.addDistrict(nameController.text, demand);
                            showAppToast(context, 'District added.');
                          }
                          Navigator.of(context).pop();
                        },
                        style: ElevatedButton.styleFrom(
                          backgroundColor: AppColors.accentPrimary,
                          foregroundColor: AppColors.bgDeep,
                          padding: const EdgeInsets.symmetric(vertical: 14),
                        ),

                        child: const Text('Save'),
                      ),
                    ),
                  ],
                ),
              ],
            ),
          ),
        );
      },
    );
  }

  @override
  Widget build(BuildContext context) {
    return Consumer<FarmState>(
      builder: (context, farmState, child) {
        return LayoutBuilder(
          builder: (context, constraints) {
            final width = constraints.maxWidth;
            final statCardWidth = width < 760
                ? (width - 12) / 2
                : (width - 24) / 3;
            final varietyColumns = width < 860 ? 2 : 3;
            final totalDemand = farmState.districts.fold<double>(
              0,
              (total, item) => total + item.dailyDemandKg,
            );
            final sortedDistricts = [...farmState.districts]
              ..sort((a, b) => b.dailyDemandKg.compareTo(a.dailyDemandKg));
            final chartDistricts = sortedDistricts.take(3).toList();

            return SingleChildScrollView(
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Wrap(
                    spacing: 12,
                    runSpacing: 12,
                    children: [
                      _MiniStatCard(
                        width: statCardWidth,
                        title: 'Total Weekly Demand',
                        value: '${(totalDemand * 7).round()} kg',
                        detail:
                            '${farmState.districts.length} active districts',
                      ),
                      _MiniStatCard(
                        width: statCardWidth,
                        title: 'Top Market',
                        value: '${sortedDistricts.first.name} District',
                        detail:
                            '${sortedDistricts.first.dailyDemandKg.round()} kg avg/day',
                      ),
                      _MiniStatCard(
                        width: statCardWidth,
                        title: 'Best Variety',
                        value: '${farmState.species.first.name} Mushroom',
                        detail: 'Managed in cultivation',
                      ),
                    ],
                  ),
                  const SizedBox(height: 16),
                  GlassCard(
                    child: Column(
                      crossAxisAlignment: CrossAxisAlignment.start,
                      children: [
                        const _SectionHeader(
                          title: 'Weekly Market Demand by District',
                          subtitle:
                              'Comparing daily district pull across the week',
                        ),
                        const SizedBox(height: 18),
                        SizedBox(
                          height: 300,
                          child: BarChart(
                            BarChartData(
                              minY: 0,
                              maxY: 110,
                              alignment: BarChartAlignment.spaceAround,
                              gridData: FlGridData(
                                show: true,
                                drawVerticalLine: false,
                                getDrawingHorizontalLine: (value) {
                                  return const FlLine(
                                    color: AppColors.glass3,
                                    strokeWidth: 1,
                                  );
                                },
                              ),
                              borderData: FlBorderData(show: false),
                              titlesData: FlTitlesData(
                                topTitles: const AxisTitles(
                                  sideTitles: SideTitles(showTitles: false),
                                ),
                                rightTitles: const AxisTitles(
                                  sideTitles: SideTitles(showTitles: false),
                                ),
                                leftTitles: AxisTitles(
                                  sideTitles: SideTitles(
                                    showTitles: true,
                                    reservedSize: 32,
                                    interval: 20,
                                    getTitlesWidget: (value, meta) {
                                      return Text(
                                        value.toInt().toString(),
                                        style: const TextStyle(
                                          fontSize: 11,
                                          color: AppColors.textMuted,
                                        ),
                                      );
                                    },
                                  ),
                                ),
                                bottomTitles: AxisTitles(
                                  sideTitles: SideTitles(
                                    showTitles: true,
                                    reservedSize: 26,
                                    getTitlesWidget: (value, meta) {
                                      final index = value.toInt();
                                      if (index < 0 || index >= _days.length) {
                                        return const SizedBox.shrink();
                                      }
                                      return Padding(
                                        padding: const EdgeInsets.only(top: 8),
                                        child: Text(
                                          _days[index],
                                          style: const TextStyle(
                                            fontSize: 11,
                                            color: AppColors.textMuted,
                                          ),
                                        ),
                                      );
                                    },
                                  ),
                                ),
                              ),
                              barGroups: List.generate(_days.length, (
                                dayIndex,
                              ) {
                                return BarChartGroupData(
                                  x: dayIndex,
                                  barsSpace: 4,
                                  barRods: List.generate(
                                    chartDistricts.length,
                                    (districtIndex) {
                                      final district =
                                          chartDistricts[districtIndex];
                                      final multiplier =
                                          0.78 + (dayIndex * 0.04);
                                      return BarChartRodData(
                                        toY:
                                            (district.dailyDemandKg *
                                                    multiplier)
                                                .clamp(0, 110),
                                        width: 10,
                                        borderRadius: BorderRadius.circular(6),
                                        color: _chartColor(districtIndex),
                                      );
                                    },
                                  ),
                                );
                              }),
                            ),
                          ),
                        ),
                        const SizedBox(height: 18),
                        Wrap(
                          spacing: 16,
                          runSpacing: 8,
                          children: List.generate(
                            chartDistricts.length,
                            (index) => _LegendItem(
                              color: _chartColor(index),
                              label: chartDistricts[index].name,
                            ),
                          ),
                        ),
                      ],
                    ),
                  ),
                  const SizedBox(height: 16),
                  GlassCard(
                    child: Column(
                      crossAxisAlignment: CrossAxisAlignment.start,
                      children: [
                        Row(
                          children: [
                            const Expanded(
                              child: _SectionHeader(
                                title: 'Districts by Demand',
                                subtitle: 'Add or remove market districts',
                              ),
                            ),
                            ElevatedButton.icon(
                              onPressed: () => _openDistrictSheet(context),
                              icon: const Icon(Icons.add_rounded, size: 18),
                              label: const Text('Add District'),
                              style: ElevatedButton.styleFrom(
                                backgroundColor: AppColors.accentPrimary,
                                foregroundColor: AppColors.bgDeep,
                              ),
                            ),
                          ],
                        ),
                        const SizedBox(height: 18),
                        for (final entry in sortedDistricts.indexed) ...[
                          _DistrictRow(
                            rank: entry.$1 + 1,
                            district: entry.$2.name,
                            amount: '${entry.$2.dailyDemandKg.round()}kg',
                            value:
                                (entry.$2.dailyDemandKg /
                                        sortedDistricts.first.dailyDemandKg)
                                    .clamp(0.08, 1),
                            level: _demandLevel(entry.$2.dailyDemandKg),
                            forecast: farmState.demandForecasts[entry.$2.name],
                            onEdit: () {
                              _openDistrictSheet(
                                context,
                                existingName: entry.$2.name,
                                existingDemand: entry.$2.dailyDemandKg,
                              );
                            },
                            onDelete: farmState.districts.length <= 1
                                ? null
                                : () {
                                    farmState.deleteDistrict(entry.$2.name);
                                    showAppToast(context, 'District deleted.');
                                  },
                          ),
                          const SizedBox(height: 12),
                        ],
                      ],
                    ),
                  ),
                  const SizedBox(height: 16),
                  const _SectionHeader(
                    title: 'Variety Demand Insights',
                    subtitle:
                        'Short-term movement across key mushroom varieties',
                  ),
                  const SizedBox(height: 14),
                  GridView.count(
                    crossAxisCount: varietyColumns,
                    shrinkWrap: true,
                    physics: const NeverScrollableScrollPhysics(),
                    crossAxisSpacing: 12,
                    mainAxisSpacing: 12,
                    childAspectRatio: width < 860 ? 1.45 : 1.2,
                    children: List.generate(farmState.species.length, (index) {
                      final species = farmState.species[index];
                      return _VarietyCard(
                        name: species.name,
                        label: '${species.growthDays} day cycle',
                        change: '+${8 + index * 3}%',
                        trend: index.isEven ? _Trend.up : _Trend.flat,
                      );
                    }),
                  ),
                ],
              ),
            );
          },
        );
      },
    );
  }
}

class _MiniStatCard extends StatelessWidget {
  const _MiniStatCard({
    required this.width,
    required this.title,
    required this.value,
    required this.detail,
  });

  final double width;
  final String title;
  final String value;
  final String detail;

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
              style: GoogleFonts.outfit(
                fontSize: 12,
                fontWeight: FontWeight.w600,
                color: AppColors.textMuted,
              ),
            ),
            const SizedBox(height: 10),
            Text(
              value,
              style: GoogleFonts.outfit(
                fontSize: 22,
                fontWeight: FontWeight.w700,
                color: AppColors.textPrimary,
              ),
            ),
            const SizedBox(height: 6),
            Text(
              detail,
              style: const TextStyle(
                fontSize: 12,
                color: AppColors.textSecondary,
              ),
            ),
          ],
        ),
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

class _LegendItem extends StatelessWidget {
  const _LegendItem({required this.color, required this.label});

  final Color color;
  final String label;

  @override
  Widget build(BuildContext context) {
    return Row(
      mainAxisSize: MainAxisSize.min,
      children: [
        Container(
          width: 10,
          height: 10,
          decoration: BoxDecoration(color: color, shape: BoxShape.circle),
        ),
        const SizedBox(width: 8),
        Text(
          label,
          style: const TextStyle(fontSize: 12, color: AppColors.textSecondary),
        ),
      ],
    );
  }
}

enum _DemandLevel { high, medium, low }

class _DistrictRow extends StatelessWidget {
  const _DistrictRow({
    required this.rank,
    required this.district,
    required this.amount,
    required this.value,
    required this.level,
    required this.onEdit,
    required this.onDelete,
    this.forecast,
  });

  final int rank;
  final String district;
  final String amount;
  final double value;
  final _DemandLevel level;
  final VoidCallback onEdit;
  final VoidCallback? onDelete;
  final DemandForecast? forecast;

  @override
  Widget build(BuildContext context) {
    final barColor = switch (level) {
      _DemandLevel.high => AppColors.accentPrimary,
      _DemandLevel.medium => const Color(0xFF8EDBB2),
      _DemandLevel.low => const Color(0xFF5E8A76),
    };

    return Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        Row(
          children: [
            Container(
              width: 28,
              height: 28,
              decoration: const BoxDecoration(
                color: AppColors.accentPrimary,
                shape: BoxShape.circle,
              ),
              alignment: Alignment.center,
              child: Text(
                '$rank',
                style: const TextStyle(
                  fontSize: 12,
                  fontWeight: FontWeight.w700,
                  color: AppColors.bgDeep,
                ),
              ),
            ),
            const SizedBox(width: 12),
            SizedBox(
              width: 92,
              child: Text(
                district,
                style: const TextStyle(
                  fontSize: 13,
                  fontWeight: FontWeight.w600,
                  color: AppColors.textPrimary,
                ),
              ),
            ),
            const SizedBox(width: 12),
            Expanded(
              child: Container(
                height: 8,
                decoration: BoxDecoration(
                  color: AppColors.glass3,
                  borderRadius: BorderRadius.circular(999),
                ),
                child: Align(
                  alignment: Alignment.centerLeft,
                  child: FractionallySizedBox(
                    widthFactor: value,
                    child: Container(
                      decoration: BoxDecoration(
                        color: barColor,
                        borderRadius: BorderRadius.circular(999),
                      ),
                    ),
                  ),
                ),
              ),
            ),
            const SizedBox(width: 12),
            SizedBox(
              width: 44,
              child: Text(
                amount,
                textAlign: TextAlign.right,
                style: GoogleFonts.outfit(
                  fontSize: 14,
                  fontWeight: FontWeight.w700,
                  color: AppColors.textPrimary,
                ),
              ),
            ),
            PopupMenuButton<String>(
              icon: const Icon(
                Icons.more_vert_rounded,
                color: AppColors.textSecondary,
                size: 20,
              ),
              padding: EdgeInsets.zero,
              splashRadius: 20,
              color: AppColors.bgPanel,
              shape: RoundedRectangleBorder(
                borderRadius: BorderRadius.circular(12),
              ),
              onSelected: (value) {
                if (value == 'edit') onEdit();
                if (value == 'delete' && onDelete != null) onDelete!();
              },
              itemBuilder: (context) => [
                const PopupMenuItem(
                  value: 'edit',
                  child: Row(
                    children: [
                      Icon(
                        Icons.edit_rounded,
                        size: 18,
                        color: AppColors.textPrimary,
                      ),
                      SizedBox(width: 10),
                      Text(
                        'Edit Demand',
                        style: TextStyle(color: AppColors.textPrimary),
                      ),
                    ],
                  ),
                ),
                if (onDelete != null)
                  const PopupMenuItem(
                    value: 'delete',
                    child: Row(
                      children: [
                        Icon(
                          Icons.delete_outline_rounded,
                          size: 18,
                          color: Color(0xFFF6C078),
                        ),
                        SizedBox(width: 10),
                        Text(
                          'Delete District',
                          style: TextStyle(color: Color(0xFFF6C078)),
                        ),
                      ],
                    ),
                  ),
              ],
            ),
          ],
        ),
        if (forecast != null) ...[
          const SizedBox(height: 6),
          Padding(
            padding: const EdgeInsets.only(left: 40),
            child: _ForecastBadge(forecast: forecast!),
          ),
        ],
      ],
    );
  }
}

class _ForecastBadge extends StatelessWidget {
  const _ForecastBadge({required this.forecast});

  final DemandForecast forecast;

  @override
  Widget build(BuildContext context) {
    final (icon, color) = switch (forecast.trend) {
      'rising' => (Icons.trending_up_rounded, AppColors.accentPrimary),
      'falling' => (Icons.trending_down_rounded, const Color(0xFFF6C078)),
      _ => (Icons.trending_flat_rounded, AppColors.textMuted),
    };

    return Row(
      mainAxisSize: MainAxisSize.min,
      children: [
        Icon(icon, size: 14, color: color),
        const SizedBox(width: 4),
        Text(
          'AI forecast: ${forecast.predictedKg.round()}kg (${forecast.confidence} confidence)',
          style: TextStyle(fontSize: 11, color: color),
        ),
      ],
    );
  }
}

enum _Trend { up, flat, down }

class _VarietyCard extends StatelessWidget {
  const _VarietyCard({
    required this.name,
    required this.label,
    required this.change,
    required this.trend,
  });

  final String name;
  final String label;
  final String change;
  final _Trend trend;

  @override
  Widget build(BuildContext context) {
    final trendColor = switch (trend) {
      _Trend.up => AppColors.accentPrimary,
      _Trend.flat => AppColors.textMuted,
      _Trend.down => const Color(0xFF8EDBB2),
    };

    return GlassCard(
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Container(
            width: 42,
            height: 42,
            decoration: BoxDecoration(
              color: AppColors.accentPrimary.withValues(alpha: 0.14),
              borderRadius: BorderRadius.circular(14),
              border: Border.all(color: AppColors.borderSoft),
            ),
            child: const Icon(
              Icons.spa_rounded,
              color: AppColors.accentPrimary,
              size: 20,
            ),
          ),
          const SizedBox(height: 14),
          Text(
            name,
            style: GoogleFonts.outfit(
              fontSize: 15,
              fontWeight: FontWeight.w700,
              color: AppColors.textPrimary,
            ),
          ),
          const SizedBox(height: 4),
          Text(
            label,
            style: const TextStyle(fontSize: 12, color: AppColors.textMuted),
          ),
          const Spacer(),
          Text(
            change,
            style: GoogleFonts.outfit(
              fontSize: 24,
              fontWeight: FontWeight.w700,
              color: trendColor,
            ),
          ),
        ],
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

Color _chartColor(int index) {
  return switch (index) {
    0 => AppColors.accentPrimary,
    1 => AppColors.accentMid,
    _ => const Color(0xFF9CC9B4),
  };
}

_DemandLevel _demandLevel(double demand) {
  if (demand >= 70) {
    return _DemandLevel.high;
  }
  if (demand >= 40) {
    return _DemandLevel.medium;
  }
  return _DemandLevel.low;
}
