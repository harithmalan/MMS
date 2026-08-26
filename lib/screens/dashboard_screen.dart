import 'package:fl_chart/fl_chart.dart';
import 'package:flutter/material.dart';
import 'package:google_fonts/google_fonts.dart';

import 'package:provider/provider.dart';
import '../models/farm_state.dart';
import '../theme/app_colors.dart';
import '../widgets/glass_card.dart';

class DashboardScreen extends StatelessWidget {
  const DashboardScreen({super.key, required this.onNavigate});

  static const List<String> _days = [
    'Mon',
    'Tue',
    'Wed',
    'Thu',
    'Fri',
    'Sat',
    'Sun',
  ];

  final ValueChanged<String> onNavigate;

  @override
  Widget build(BuildContext context) {
    return LayoutBuilder(
      builder: (context, constraints) {
        final width = constraints.maxWidth;
        final compactActions = width < 980;
        final compactColumns = width < 1100;
        final statCardWidth = width < 760 ? (width - 12) / 2 : (width - 36) / 4;
        final actionCardWidth = width < 760
            ? (width - 12) / 2
            : compactActions
            ? (width - 24) / 3
            : (width - 36) / 4;

        return SingleChildScrollView(
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              Wrap(
                spacing: 12,
                runSpacing: 12,
                children: [
                  _StatCard(
                    width: statCardWidth,
                    icon: Icons.agriculture_rounded,
                    iconTint: const Color(0x2257D89A),
                    iconColor: AppColors.accentPrimary,
                    trend: 'Up 12%',
                    value: '248 kg',
                    label: "Today's Harvest",
                    detail: '18kg above yesterday with stronger oyster output.',
                  ),
                  _StatCard(
                    width: statCardWidth,
                    icon: Icons.task_alt_rounded,
                    iconTint: const Color(0x18FFFFFF),
                    iconColor: AppColors.textPrimary,
                    trend: 'Up 8%',
                    value: '7 / 10',
                    label: 'Tasks Completed',
                    detail: 'Morning watering and bag prep finished on time.',
                  ),
                  _StatCard(
                    width: statCardWidth,
                    icon: Icons.insights_rounded,
                    iconTint: const Color(0x2039C9C1),
                    iconColor: const Color(0xFF7BECAE),
                    trend: 'Up 5%',
                    value: '82 / 100',
                    label: 'Demand Score',
                    detail:
                        'Retail requests remain strong through the weekend.',
                  ),
                  _StatCard(
                    width: statCardWidth,
                    icon: Icons.inventory_2_rounded,
                    iconTint: const Color(0x300F6949),
                    iconColor: AppColors.accentMid,
                    trend: 'Down 2%',
                    value: '18 Items',
                    label: 'Inventory',
                    detail:
                        'Two substrate materials are nearing reorder threshold.',
                  ),
                ],
              ),
              const SizedBox(height: 18),
              Wrap(
                spacing: 12,
                runSpacing: 12,
                children: [
                  _QuickActionCard(
                    width: actionCardWidth,
                    icon: Icons.spa_rounded,
                    label: 'Scan Mushroom',
                    onTap: () => onNavigate('scanner'),
                  ),
                  _QuickActionCard(
                    width: actionCardWidth,
                    icon: Icons.alarm_rounded,
                    label: 'Add Reminder',
                    onTap: () => onNavigate('tasks'),
                  ),
                  _QuickActionCard(
                    width: actionCardWidth,
                    icon: Icons.bar_chart_rounded,
                    label: 'View Forecast',
                    onTap: () => onNavigate('demand'),
                  ),
                  _QuickActionCard(
                    width: actionCardWidth,
                    icon: Icons.summarize_rounded,
                    label: 'Day Summary',
                    onTap: () => onNavigate('summary'),
                  ),
                ],
              ),
              const SizedBox(height: 18),
              if (compactColumns) ...[
                const _HarvestOverviewCard(),
                const SizedBox(height: 12),
                const _TaskCompletionCard(),
              ] else ...[
                const Row(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    Expanded(flex: 6, child: _HarvestOverviewCard()),
                    SizedBox(width: 12),
                    Expanded(flex: 4, child: _TaskCompletionCard()),
                  ],
                ),
              ],
              const SizedBox(height: 18),
              if (compactColumns) ...[
                const _RecentActivityCard(),
                const SizedBox(height: 12),
                const _ActiveAlertsCard(),
              ] else ...[
                const Row(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    Expanded(child: _RecentActivityCard()),
                    SizedBox(width: 12),
                    Expanded(child: _ActiveAlertsCard()),
                  ],
                ),
              ],
            ],
          ),
        );
      },
    );
  }
}

class _StatCard extends StatelessWidget {
  const _StatCard({
    required this.width,
    required this.icon,
    required this.iconTint,
    required this.iconColor,
    required this.trend,
    required this.value,
    required this.label,
    required this.detail,
  });

  final double width;
  final IconData icon;
  final Color iconTint;
  final Color iconColor;
  final String trend;
  final String value;
  final String label;
  final String detail;

  @override
  Widget build(BuildContext context) {
    return SizedBox(
      width: width,
      child: GlassCard(
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Row(
              children: [
                Container(
                  width: 44,
                  height: 44,
                  decoration: BoxDecoration(
                    color: iconTint,
                    borderRadius: BorderRadius.circular(14),
                    border: Border.all(color: AppColors.borderSoft),
                  ),
                  child: Icon(icon, color: iconColor, size: 22),
                ),
                const SizedBox(width: 8),
                Expanded(
                  child: Align(
                    alignment: Alignment.centerRight,
                    child: FittedBox(
                      fit: BoxFit.scaleDown,
                      child: Container(
                        padding: const EdgeInsets.symmetric(
                          horizontal: 10,
                          vertical: 6,
                        ),
                        decoration: BoxDecoration(
                          color: AppColors.glass3,
                          borderRadius: BorderRadius.circular(999),
                          border: Border.all(color: AppColors.borderSoft),
                        ),
                        child: Text(
                          trend,
                          style: TextStyle(
                            fontSize: 11,
                            fontWeight: FontWeight.w700,
                            color: trend.startsWith('Down')
                                ? const Color(0xFFF6C078)
                                : AppColors.accentPrimary,
                          ),
                        ),
                      ),
                    ),
                  ),
                ),
              ],
            ),
            const SizedBox(height: 18),
            Text(
              value,
              style: GoogleFonts.outfit(
                fontSize: 26,
                fontWeight: FontWeight.w700,
                color: AppColors.textPrimary,
              ),
            ),
            const SizedBox(height: 6),
            Text(
              label,
              style: const TextStyle(fontSize: 13, color: AppColors.textMuted),
            ),
            const SizedBox(height: 8),
            Text(
              detail,
              style: const TextStyle(
                fontSize: 11,
                height: 1.5,
                color: AppColors.textSecondary,
              ),
            ),
          ],
        ),
      ),
    );
  }
}

class _QuickActionCard extends StatelessWidget {
  const _QuickActionCard({
    required this.width,
    required this.icon,
    required this.label,
    required this.onTap,
  });

  final double width;
  final IconData icon;
  final String label;
  final VoidCallback onTap;

  @override
  Widget build(BuildContext context) {
    return SizedBox(
      width: width,
      child: GlassCard(
        padding: EdgeInsets.zero,
        child: Material(
          color: Colors.transparent,
          child: InkWell(
            onTap: onTap,
            borderRadius: BorderRadius.circular(20),
            overlayColor: WidgetStatePropertyAll(
              Colors.white.withValues(alpha: 0.06),
            ),
            child: Padding(
              padding: const EdgeInsets.symmetric(horizontal: 18, vertical: 18),
              child: Column(
                children: [
                  Container(
                    width: 48,
                    height: 48,
                    decoration: BoxDecoration(
                      color: AppColors.glass3,
                      borderRadius: BorderRadius.circular(16),
                      border: Border.all(color: AppColors.borderSoft),
                    ),
                    child: Icon(icon, color: AppColors.accentPrimary, size: 24),
                  ),
                  const SizedBox(height: 12),
                  Text(
                    label,
                    textAlign: TextAlign.center,
                    style: GoogleFonts.outfit(
                      fontSize: 14,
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
    );
  }
}

class _HarvestOverviewCard extends StatefulWidget {
  const _HarvestOverviewCard();

  @override
  State<_HarvestOverviewCard> createState() => _HarvestOverviewCardState();
}

class _HarvestOverviewCardState extends State<_HarvestOverviewCard> {
  int _selectedMonth = DateTime.now().month;
  int _selectedWeek = 1;

  final List<String> _months = [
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

  @override
  Widget build(BuildContext context) {
    final summaries = context.watch<FarmState>().dailySummaries;

    final startDay = (_selectedWeek - 1) * 7 + 1;
    final currentYear = DateTime.now().year;

    List<double> weekData = List.filled(7, 0.0);
    double maxY = 100.0;

    for (int i = 0; i < 7; i++) {
      final day = startDay + i;
      if (day > 31) break;

      final summary = summaries
          .where(
            (s) =>
                s.date.year == currentYear &&
                s.date.month == _selectedMonth &&
                s.date.day == day,
          )
          .firstOrNull;

      final val = summary?.harvestKg ?? 0.0;
      weekData[i] = val;
      if (val > maxY) maxY = val;
    }

    maxY = ((maxY / 50).ceil() * 50).toDouble();
    if (maxY < 50) maxY = 50;

    return GlassCard(
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          _SectionHeader(
            title: 'Weekly Harvest Overview',
            subtitle: 'Yield trend across the selected week',
            action: Row(
              children: [
                DropdownButton<int>(
                  value: _selectedMonth,
                  dropdownColor: AppColors.bgDeep,
                  style: const TextStyle(
                    color: AppColors.textPrimary,
                    fontSize: 13,
                  ),
                  underline: const SizedBox(),
                  icon: const Icon(
                    Icons.arrow_drop_down,
                    color: AppColors.textSecondary,
                  ),
                  items: List.generate(12, (index) {
                    return DropdownMenuItem(
                      value: index + 1,
                      child: Text(_months[index]),
                    );
                  }),
                  onChanged: (val) {
                    if (val != null) setState(() => _selectedMonth = val);
                  },
                ),
                const SizedBox(width: 8),
                DropdownButton<int>(
                  value: _selectedWeek,
                  dropdownColor: AppColors.bgDeep,
                  style: const TextStyle(
                    color: AppColors.textPrimary,
                    fontSize: 13,
                  ),
                  underline: const SizedBox(),
                  icon: const Icon(
                    Icons.arrow_drop_down,
                    color: AppColors.textSecondary,
                  ),
                  items: List.generate(4, (index) {
                    return DropdownMenuItem(
                      value: index + 1,
                      child: Text('W${index + 1}'),
                    );
                  }),
                  onChanged: (val) {
                    if (val != null) setState(() => _selectedWeek = val);
                  },
                ),
              ],
            ),
          ),
          const SizedBox(height: 18),
          SizedBox(
            height: 280,
            child: LineChart(
              LineChartData(
                minX: 0,
                maxX: 6,
                minY: 0,
                maxY: maxY,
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
                      reservedSize: 34,
                      interval: (maxY / 4).clamp(1.0, 1000.0).toDouble(),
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
                      reservedSize: 28,
                      getTitlesWidget: (value, meta) {
                        final index = value.toInt();
                        if (index < 0 ||
                            index >= DashboardScreen._days.length) {
                          return const SizedBox.shrink();
                        }
                        return Padding(
                          padding: const EdgeInsets.only(top: 8),
                          child: Text(
                            DashboardScreen._days[index],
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
                borderData: FlBorderData(show: false),
                lineBarsData: [
                  LineChartBarData(
                    isCurved: true,
                    color: AppColors.accentPrimary,
                    barWidth: 3.5,
                    dotData: FlDotData(
                      show: true,
                      getDotPainter: (spot, percent, barData, index) {
                        return FlDotCirclePainter(
                          radius: 3.6,
                          color: AppColors.accentPrimary,
                          strokeWidth: 2,
                          strokeColor: AppColors.bgPanel,
                        );
                      },
                    ),
                    belowBarData: BarAreaData(
                      show: true,
                      gradient: LinearGradient(
                        begin: Alignment.topCenter,
                        end: Alignment.bottomCenter,
                        colors: [
                          AppColors.accentPrimary.withValues(alpha: 0.30),
                          AppColors.accentPrimary.withValues(alpha: 0.02),
                        ],
                      ),
                    ),
                    spots: List.generate(
                      weekData.length,
                      (index) => FlSpot(index.toDouble(), weekData[index]),
                    ),
                  ),
                ],
                lineTouchData: LineTouchData(
                  touchTooltipData: LineTouchTooltipData(
                    getTooltipColor: (_) => AppColors.bgPanel,
                    getTooltipItems: (spots) {
                      return spots.map((spot) {
                        return LineTooltipItem(
                          '${DashboardScreen._days[spot.x.toInt()]}: ${spot.y.toInt()} kg',
                          const TextStyle(
                            color: AppColors.textPrimary,
                            fontWeight: FontWeight.w600,
                          ),
                        );
                      }).toList();
                    },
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

class _TaskCompletionCard extends StatelessWidget {
  const _TaskCompletionCard();

  @override
  Widget build(BuildContext context) {
    return GlassCard(
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          const _SectionHeader(
            title: 'Task Completion',
            subtitle: 'Daily task performance snapshot',
          ),
          const SizedBox(height: 16),
          Center(
            child: SizedBox(
              width: 170,
              height: 170,
              child: Stack(
                alignment: Alignment.center,
                children: [
                  PieChart(
                    PieChartData(
                      startDegreeOffset: -90,
                      sectionsSpace: 0,
                      centerSpaceRadius: 54,
                      sections: [
                        PieChartSectionData(
                          value: 70,
                          color: AppColors.accentPrimary,
                          radius: 26,
                          showTitle: false,
                        ),
                        PieChartSectionData(
                          value: 30,
                          color: AppColors.glass3,
                          radius: 26,
                          showTitle: false,
                        ),
                      ],
                    ),
                  ),
                  Column(
                    mainAxisSize: MainAxisSize.min,
                    children: [
                      Text(
                        '70%',
                        style: GoogleFonts.outfit(
                          fontSize: 28,
                          fontWeight: FontWeight.w700,
                          color: AppColors.textPrimary,
                        ),
                      ),
                      const Text(
                        'Completed',
                        style: TextStyle(
                          fontSize: 12,
                          color: AppColors.textMuted,
                        ),
                      ),
                    ],
                  ),
                ],
              ),
            ),
          ),
          const SizedBox(height: 20),
          const _TaskStatusRow(
            label: 'Watering',
            status: 'Done',
            statusColor: AppColors.accentPrimary,
          ),
          const SizedBox(height: 12),
          const _TaskStatusRow(
            label: 'Fertilizing',
            status: 'Pending',
            statusColor: Color(0xFFF6C078),
          ),
          const SizedBox(height: 12),
          const _TaskStatusRow(
            label: 'Check Ventilation',
            status: 'Overdue',
            statusColor: Color(0xFFFF8F7A),
          ),
        ],
      ),
    );
  }
}

class _RecentActivityCard extends StatelessWidget {
  const _RecentActivityCard();

  @override
  Widget build(BuildContext context) {
    return GlassCard(
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: const [
          _SectionHeader(
            title: 'Recent Activity',
            subtitle: 'Latest actions across the farm floor',
          ),
          SizedBox(height: 18),
          _ActivityRow(
            icon: Icons.agriculture_rounded,
            text: 'Harvested 248kg Oyster',
            time: '12m ago',
          ),
          SizedBox(height: 14),
          _ActivityRow(
            icon: Icons.document_scanner_rounded,
            text: 'Scanner identified batch #A3',
            time: '39m ago',
          ),
          SizedBox(height: 14),
          _ActivityRow(
            icon: Icons.inventory_2_rounded,
            text: 'Inventory updated: Bags',
            time: '1h ago',
          ),
          SizedBox(height: 14),
          _ActivityRow(
            icon: Icons.task_alt_rounded,
            text: 'Task: Watering done',
            time: '2h ago',
          ),
        ],
      ),
    );
  }
}

class _ActiveAlertsCard extends StatelessWidget {
  const _ActiveAlertsCard();

  @override
  Widget build(BuildContext context) {
    return GlassCard(
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: const [
          _SectionHeader(
            title: 'Active Alerts',
            subtitle: 'Items that need attention today',
          ),
          SizedBox(height: 18),
          _AlertRow(text: 'Substrate stock low (12kg left)'),
          SizedBox(height: 14),
          _AlertRow(text: 'Ventilation check overdue'),
        ],
      ),
    );
  }
}

class _SectionHeader extends StatelessWidget {
  const _SectionHeader({
    required this.title,
    required this.subtitle,
    this.action,
  });

  final String title;
  final String subtitle;
  final Widget? action;

  @override
  Widget build(BuildContext context) {
    return Row(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        Expanded(
          child: Column(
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
                  fontSize: 13,
                  color: AppColors.textSecondary,
                ),
              ),
            ],
          ),
        ),
        if (action != null) action!,
      ],
    );
  }
}

class _TaskStatusRow extends StatelessWidget {
  const _TaskStatusRow({
    required this.label,
    required this.status,
    required this.statusColor,
  });

  final String label;
  final String status;
  final Color statusColor;

  @override
  Widget build(BuildContext context) {
    return Row(
      children: [
        Container(
          width: 10,
          height: 10,
          decoration: BoxDecoration(color: statusColor, shape: BoxShape.circle),
        ),
        const SizedBox(width: 10),
        Expanded(
          child: Text(
            label,
            style: const TextStyle(
              fontSize: 14,
              color: AppColors.textSecondary,
            ),
          ),
        ),
        Container(
          padding: const EdgeInsets.symmetric(horizontal: 10, vertical: 6),
          decoration: BoxDecoration(
            color: statusColor.withValues(alpha: 0.14),
            borderRadius: BorderRadius.circular(999),
            border: Border.all(color: statusColor.withValues(alpha: 0.28)),
          ),
          child: Text(
            status,
            style: TextStyle(
              fontSize: 11,
              fontWeight: FontWeight.w700,
              color: statusColor,
            ),
          ),
        ),
      ],
    );
  }
}

class _ActivityRow extends StatelessWidget {
  const _ActivityRow({
    required this.icon,
    required this.text,
    required this.time,
  });

  final IconData icon;
  final String text;
  final String time;

  @override
  Widget build(BuildContext context) {
    return Row(
      children: [
        Container(
          width: 38,
          height: 38,
          decoration: BoxDecoration(
            color: AppColors.glass3,
            shape: BoxShape.circle,
            border: Border.all(color: AppColors.borderSoft),
          ),
          child: Icon(icon, color: AppColors.accentPrimary, size: 18),
        ),
        const SizedBox(width: 12),
        Expanded(
          child: Text(
            text,
            style: const TextStyle(
              fontSize: 14,
              color: AppColors.textSecondary,
            ),
          ),
        ),
        const SizedBox(width: 12),
        Text(
          time,
          style: const TextStyle(fontSize: 12, color: AppColors.textMuted),
        ),
      ],
    );
  }
}

class _AlertRow extends StatelessWidget {
  const _AlertRow({required this.text});

  final String text;

  @override
  Widget build(BuildContext context) {
    return Container(
      width: double.infinity,
      decoration: BoxDecoration(
        color: AppColors.glass3,
        borderRadius: BorderRadius.circular(14),
        border: Border.all(color: AppColors.borderSoft),
      ),
      child: ClipRRect(
        borderRadius: BorderRadius.circular(14),
        child: Row(
          children: [
            Container(width: 3, height: 56, color: const Color(0xFFF6C078)),
            Expanded(
              child: Padding(
                padding: const EdgeInsets.symmetric(
                  horizontal: 14,
                  vertical: 14,
                ),
                child: Row(
                  children: [
                    const Icon(
                      Icons.warning_amber_rounded,
                      size: 18,
                      color: Color(0xFFF6C078),
                    ),
                    const SizedBox(width: 10),
                    Expanded(
                      child: Text(
                        text,
                        style: const TextStyle(
                          fontSize: 14,
                          color: AppColors.textSecondary,
                        ),
                      ),
                    ),
                  ],
                ),
              ),
            ),
          ],
        ),
      ),
    );
  }
}
