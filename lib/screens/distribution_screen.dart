import 'package:fl_chart/fl_chart.dart';
import 'package:flutter/material.dart';
import 'package:google_fonts/google_fonts.dart';
import 'package:provider/provider.dart';

import '../models/farm_state.dart';
import '../services/ai_api.dart';
import '../theme/app_colors.dart';
import '../utils/toast.dart';
import '../widgets/glass_card.dart';

/// Average retail pack weight used to convert a predicted-kg demand figure
/// into a packet count for the next-day distribution recommendation.
const double _kPacketSizeKg = 0.25;

class DistributionScreen extends StatelessWidget {
  const DistributionScreen({super.key});

  static const List<String> _days = [
    'Mon',
    'Tue',
    'Wed',
    'Thu',
    'Fri',
    'Sat',
    'Sun',
  ];

  Future<void> _openShopSheet(BuildContext context, {Shop? existing}) async {
    final farmState = context.read<FarmState>();
    final nameController = TextEditingController(text: existing?.name ?? '');
    final contactController = TextEditingController(
      text: existing?.contact ?? '',
    );
    final addressController = TextEditingController(
      text: existing?.address ?? '',
    );
    final notesController = TextEditingController(text: existing?.notes ?? '');
    var selectedDistrict = existing?.district ?? farmState.districts.first.name;
    final isEditing = existing != null;

    await showModalBottomSheet<void>(
      context: context,
      isScrollControlled: true,
      backgroundColor: Colors.transparent,
      builder: (context) {
        return StatefulBuilder(
          builder: (context, setSheetState) {
            return _SheetContainer(
              child: Column(
                mainAxisSize: MainAxisSize.min,
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  _SheetTitle(title: isEditing ? 'Edit Shop' : 'Add Shop'),
                  const SizedBox(height: 18),
                  const _SheetLabel(label: 'Shop name'),
                  const SizedBox(height: 8),
                  _SheetField(
                    child: TextField(
                      controller: nameController,
                      enabled:
                          !isEditing, // Don't allow changing shop name easily
                      style: TextStyle(
                        color: isEditing
                            ? AppColors.textMuted
                            : AppColors.textPrimary,
                      ),
                      decoration: const InputDecoration(
                        hintText: 'e.g. Galle Fresh Mart',
                        hintStyle: TextStyle(color: AppColors.textMuted),
                        border: InputBorder.none,
                      ),
                    ),
                  ),
                  const SizedBox(height: 14),
                  _DropdownField(
                    label: 'District',
                    value: selectedDistrict,
                    items: farmState.districts
                        .map((item) => item.name)
                        .toList(),
                    onChanged: (value) {
                      if (value == null) {
                        return;
                      }
                      setSheetState(() => selectedDistrict = value);
                    },
                  ),
                  const SizedBox(height: 14),
                  const _SheetLabel(label: 'Contact'),
                  const SizedBox(height: 8),
                  _SheetField(
                    child: TextField(
                      controller: contactController,
                      style: const TextStyle(color: AppColors.textPrimary),
                      decoration: const InputDecoration(
                        hintText: 'Phone number',
                        hintStyle: TextStyle(color: AppColors.textMuted),
                        border: InputBorder.none,
                      ),
                    ),
                  ),
                  const SizedBox(height: 14),
                  const _SheetLabel(label: 'Address'),
                  const SizedBox(height: 8),
                  _SheetField(
                    child: TextField(
                      controller: addressController,
                      style: const TextStyle(color: AppColors.textPrimary),
                      decoration: const InputDecoration(
                        hintText: 'Shop address',
                        hintStyle: TextStyle(color: AppColors.textMuted),
                        border: InputBorder.none,
                      ),
                    ),
                  ),
                  const SizedBox(height: 14),
                  const _SheetLabel(label: 'Notes'),
                  const SizedBox(height: 8),
                  _SheetField(
                    child: TextField(
                      controller: notesController,
                      maxLines: 3,
                      style: const TextStyle(color: AppColors.textPrimary),
                      decoration: const InputDecoration(
                        hintText: 'Delivery preferences or buyer details',
                        hintStyle: TextStyle(color: AppColors.textMuted),
                        border: InputBorder.none,
                      ),
                    ),
                  ),
                  const SizedBox(height: 18),
                  _SheetActions(
                    onCancel: () => Navigator.of(context).pop(),
                    onSave: () {
                      if (nameController.text.trim().isEmpty) {
                        return;
                      }

                      if (isEditing) {
                        farmState.updateShop(
                          Shop(
                            id: existing.id,
                            name: existing.name,
                            contact: contactController.text,
                            address: addressController.text,
                            district: selectedDistrict,
                            notes: notesController.text,
                          ),
                        );
                        showAppToast(context, 'Shop updated.');
                      } else {
                        farmState.addShop(
                          name: nameController.text,
                          district: selectedDistrict,
                          contact: contactController.text,
                          address: addressController.text,
                          notes: notesController.text,
                        );
                        showAppToast(context, 'Shop added.');
                      }
                      Navigator.of(context).pop();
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

  Future<void> _openRouteSheet(
    BuildContext context, {
    DeliveryRoute? route,
  }) async {
    final farmState = context.read<FarmState>();
    final shops = farmState.shops;
    final descriptionController = TextEditingController(
      text: route?.description ?? '',
    );
    final distanceController = TextEditingController(
      text: route == null ? '' : route.distanceKm.toStringAsFixed(1),
    );
    final kgController = TextEditingController(
      text: route == null ? '' : route.deliveryKg.toStringAsFixed(0),
    );
    final statusController = TextEditingController(
      text: route?.status ?? 'Scheduled',
    );
    var selectedShop = route?.shopName ?? shops.first.name;
    var selectedDistrict = route?.district ?? shops.first.district;

    await showModalBottomSheet<void>(
      context: context,
      isScrollControlled: true,
      backgroundColor: Colors.transparent,
      builder: (context) {
        return StatefulBuilder(
          builder: (context, setSheetState) {
            return _SheetContainer(
              child: Column(
                mainAxisSize: MainAxisSize.min,
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  _SheetTitle(
                    title: route == null
                        ? 'Add Delivery Route'
                        : 'Edit Delivery Route',
                  ),
                  const SizedBox(height: 18),
                  _DropdownField(
                    label: 'Shop',
                    value: selectedShop,
                    items: shops.map((item) => item.name).toList(),
                    onChanged: (value) {
                      if (value == null) {
                        return;
                      }
                      final shop = shops.firstWhere(
                        (item) => item.name == value,
                      );
                      setSheetState(() {
                        selectedShop = shop.name;
                        selectedDistrict = shop.district;
                      });
                    },
                  ),
                  const SizedBox(height: 14),
                  const _SheetLabel(label: 'Route details'),
                  const SizedBox(height: 8),
                  _SheetField(
                    child: TextField(
                      controller: descriptionController,
                      style: const TextStyle(color: AppColors.textPrimary),
                      decoration: const InputDecoration(
                        hintText: 'Via Baddegama, direct route...',
                        hintStyle: TextStyle(color: AppColors.textMuted),
                        border: InputBorder.none,
                      ),
                    ),
                  ),
                  const SizedBox(height: 14),
                  Row(
                    children: [
                      Expanded(
                        child: _NumberField(
                          label: 'Distance km',
                          controller: distanceController,
                        ),
                      ),
                      const SizedBox(width: 12),
                      Expanded(
                        child: _NumberField(
                          label: 'Delivery kg',
                          controller: kgController,
                        ),
                      ),
                    ],
                  ),
                  const SizedBox(height: 14),
                  const _SheetLabel(label: 'Status'),
                  const SizedBox(height: 8),
                  _SheetField(
                    child: TextField(
                      controller: statusController,
                      style: const TextStyle(color: AppColors.textPrimary),
                      decoration: const InputDecoration(
                        hintText: 'Scheduled, packed, delivered...',
                        hintStyle: TextStyle(color: AppColors.textMuted),
                        border: InputBorder.none,
                      ),
                    ),
                  ),
                  const SizedBox(height: 18),
                  _SheetActions(
                    onCancel: () => Navigator.of(context).pop(),
                    onSave: () {
                      final distance =
                          double.tryParse(distanceController.text.trim()) ?? 0;
                      final kg = double.tryParse(kgController.text.trim()) ?? 0;
                      if (distance <= 0 || kg <= 0) {
                        return;
                      }

                      if (route == null) {
                        farmState.addDeliveryRoute(
                          shopName: selectedShop,
                          district: selectedDistrict,
                          description: descriptionController.text,
                          distanceKm: distance,
                          deliveryKg: kg,
                          status: statusController.text,
                        );
                      } else {
                        farmState.updateDeliveryRoute(
                          DeliveryRoute(
                            id: route.id,
                            shopName: selectedShop,
                            district: selectedDistrict,
                            description:
                                descriptionController.text.trim().isEmpty
                                ? 'Direct route'
                                : descriptionController.text.trim(),
                            distanceKm: distance,
                            deliveryKg: kg,
                            status: statusController.text.trim().isEmpty
                                ? 'Scheduled'
                                : statusController.text.trim(),
                          ),
                        );
                      }

                      Navigator.of(context).pop();
                      showAppToast(
                        context,
                        route == null ? 'Route added.' : 'Route updated.',
                      );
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

  @override
  Widget build(BuildContext context) {
    return Consumer<FarmState>(
      builder: (context, farmState, child) {
        return LayoutBuilder(
          builder: (context, constraints) {
            final width = constraints.maxWidth;
            final pinColumns = width >= 1080
                ? 3
                : width >= 720
                ? 2
                : 1;
            final districtTotals = _districtTotals(farmState.deliveryRoutes);
            final trendData = _weeklyTrend(
              farmState.dailySummaries,
              farmState.deliveryRoutes,
            );

            return SingleChildScrollView(
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  GlassCard(
                    child: ConstrainedBox(
                      constraints: const BoxConstraints(minHeight: 360),
                      child: Stack(
                        children: [
                          Positioned.fill(
                            child: ClipRRect(
                              borderRadius: BorderRadius.circular(20),
                              child: CustomPaint(
                                painter: const _GridPatternPainter(),
                              ),
                            ),
                          ),
                          Padding(
                            padding: const EdgeInsets.all(22),
                            child: Column(
                              crossAxisAlignment: CrossAxisAlignment.start,
                              children: [
                                Text(
                                  'Sri Lanka Distribution Network',
                                  style: GoogleFonts.outfit(
                                    fontSize: 15,
                                    fontWeight: FontWeight.w700,
                                    color: AppColors.textPrimary,
                                  ),
                                ),
                                const SizedBox(height: 4),
                                Text(
                                  '${farmState.shops.length} shops / ${farmState.deliveryRoutes.length} active routes',
                                  style: const TextStyle(
                                    fontSize: 12,
                                    color: AppColors.textMuted,
                                  ),
                                ),
                                const SizedBox(height: 20),
                                GridView.count(
                                  crossAxisCount: pinColumns,
                                  shrinkWrap: true,
                                  physics: const NeverScrollableScrollPhysics(),
                                  crossAxisSpacing: 12,
                                  mainAxisSpacing: 12,
                                  childAspectRatio: pinColumns == 1
                                      ? 1.6
                                      : 1.05,
                                  children: districtTotals.entries.map((entry) {
                                    return _PinCard(
                                      location: entry.key.toUpperCase(),
                                      level: _pinLevel(entry.value),
                                      entries: farmState.deliveryRoutes
                                          .where(
                                            (route) =>
                                                route.district == entry.key,
                                          )
                                          .map(
                                            (route) => _PinEntry(
                                              label: route.shopName,
                                              amount:
                                                  '${route.deliveryKg.round()}kg',
                                            ),
                                          )
                                          .toList(),
                                      total: '${entry.value.round()}kg',
                                    );
                                  }).toList(),
                                ),
                              ],
                            ),
                          ),
                        ],
                      ),
                    ),
                  ),
                  if (farmState.districts.isNotEmpty) ...[
                    const SizedBox(height: 16),
                    _DistributionRecommendationCard(
                      districts: farmState.districts,
                      forecasts: farmState.demandForecasts,
                    ),
                  ],
                  const SizedBox(height: 16),
                  GlassCard(
                    child: Column(
                      crossAxisAlignment: CrossAxisAlignment.start,
                      children: [
                        Row(
                          children: [
                            const Expanded(
                              child: _SectionHeader(
                                title: "Today's Delivery Routes",
                                subtitle:
                                    'Add, change, or delete shop delivery plans',
                              ),
                            ),
                            Wrap(
                              spacing: 8,
                              children: [
                                OutlinedButton.icon(
                                  onPressed: () => _openShopSheet(context),
                                  icon: const Icon(
                                    Icons.storefront_rounded,
                                    size: 18,
                                  ),
                                  label: const Text('Add Shop'),
                                  style: OutlinedButton.styleFrom(
                                    foregroundColor: AppColors.textSecondary,
                                    side: const BorderSide(
                                      color: AppColors.borderSoft,
                                    ),
                                  ),
                                ),
                                ElevatedButton.icon(
                                  onPressed: farmState.shops.isEmpty
                                      ? null
                                      : () => _openRouteSheet(context),
                                  icon: const Icon(
                                    Icons.add_road_rounded,
                                    size: 18,
                                  ),
                                  label: const Text('Add Route'),
                                  style: ElevatedButton.styleFrom(
                                    backgroundColor: AppColors.accentPrimary,
                                    foregroundColor: AppColors.bgDeep,
                                  ),
                                ),
                              ],
                            ),
                          ],
                        ),
                        const SizedBox(height: 18),
                        for (final entry
                            in farmState.deliveryRoutes.indexed) ...[
                          _RouteCard(
                            routeNumber: entry.$1 + 1,
                            route: entry.$2,
                            onEdit: () =>
                                _openRouteSheet(context, route: entry.$2),
                            onDelete: () {
                              farmState.deleteDeliveryRoute(entry.$2.id);
                              showAppToast(context, 'Route deleted.');
                            },
                          ),
                          const SizedBox(height: 12),
                        ],
                      ],
                    ),
                  ),
                  const SizedBox(height: 16),
                  GlassCard(
                    child: Column(
                      crossAxisAlignment: CrossAxisAlignment.start,
                      children: [
                        const _SectionHeader(
                          title: 'Shop Details',
                          subtitle:
                              'Buyer contact details used by route planning',
                        ),
                        const SizedBox(height: 18),
                        for (final shop in farmState.shops) ...[
                          _ShopRow(
                            shop: shop,
                            onEdit: () =>
                                _openShopSheet(context, existing: shop),
                            onDelete: () {
                              farmState.deleteShop(shop.id);
                              showAppToast(context, 'Shop deleted.');
                            },
                          ),
                          const SizedBox(height: 12),
                        ],
                      ],
                    ),
                  ),
                  const SizedBox(height: 16),
                  GlassCard(
                    child: Column(
                      crossAxisAlignment: CrossAxisAlignment.start,
                      children: [
                        const _SectionHeader(
                          title: 'Weekly Distribution Trend',
                          subtitle:
                              'Daily sold kg from saved summaries and routes',
                        ),
                        const SizedBox(height: 18),
                        SizedBox(
                          height: 280,
                          child: LineChart(
                            LineChartData(
                              minX: 0,
                              maxX: 6,
                              minY: 0,
                              maxY: 340,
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
                                    interval: 80,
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
                              borderData: FlBorderData(show: false),
                              lineBarsData: [
                                LineChartBarData(
                                  isCurved: true,
                                  color: AppColors.accentPrimary,
                                  barWidth: 3.5,
                                  dotData: const FlDotData(show: true),
                                  belowBarData: BarAreaData(
                                    show: true,
                                    gradient: LinearGradient(
                                      begin: Alignment.topCenter,
                                      end: Alignment.bottomCenter,
                                      colors: [
                                        AppColors.accentPrimary.withValues(
                                          alpha: 0.30,
                                        ),
                                        AppColors.accentPrimary.withValues(
                                          alpha: 0.02,
                                        ),
                                      ],
                                    ),
                                  ),
                                  spots: List.generate(
                                    trendData.length,
                                    (index) => FlSpot(
                                      index.toDouble(),
                                      trendData[index],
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
                ],
              ),
            );
          },
        );
      },
    );
  }
}

class _RouteCard extends StatelessWidget {
  const _RouteCard({
    required this.routeNumber,
    required this.route,
    required this.onEdit,
    required this.onDelete,
  });

  final int routeNumber;
  final DeliveryRoute route;
  final VoidCallback onEdit;
  final VoidCallback onDelete;

  @override
  Widget build(BuildContext context) {
    return Container(
      padding: const EdgeInsets.symmetric(horizontal: 16, vertical: 14),
      decoration: BoxDecoration(
        color: AppColors.glass3,
        borderRadius: BorderRadius.circular(18),
        border: Border.all(color: AppColors.borderSoft),
      ),
      child: Row(
        children: [
          Container(
            width: 34,
            height: 34,
            decoration: const BoxDecoration(
              color: AppColors.accentPrimary,
              shape: BoxShape.circle,
            ),
            alignment: Alignment.center,
            child: Text(
              '$routeNumber',
              style: const TextStyle(
                fontSize: 13,
                fontWeight: FontWeight.w700,
                color: AppColors.bgDeep,
              ),
            ),
          ),
          const SizedBox(width: 14),
          Expanded(
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                Text(
                  'Farm to ${route.shopName}',
                  style: GoogleFonts.outfit(
                    fontSize: 14,
                    fontWeight: FontWeight.w700,
                    color: AppColors.textPrimary,
                  ),
                ),
                const SizedBox(height: 4),
                Text(
                  '${route.description} / ${route.status}',
                  style: const TextStyle(
                    fontSize: 12,
                    color: AppColors.textMuted,
                  ),
                ),
              ],
            ),
          ),
          const SizedBox(width: 12),
          Text(
            '${route.deliveryKg.round()}kg / ${route.distanceKm.toStringAsFixed(1)} km',
            style: const TextStyle(fontSize: 12, color: AppColors.textMuted),
          ),
          IconButton(
            onPressed: onEdit,
            icon: const Icon(Icons.edit_outlined),
            color: AppColors.textSecondary,
            tooltip: 'Edit route',
          ),
          IconButton(
            onPressed: onDelete,
            icon: const Icon(Icons.delete_outline_rounded),
            color: const Color(0xFFF6C078),
            tooltip: 'Delete route',
          ),
        ],
      ),
    );
  }
}

/// Ranks districts by predicted demand (falling back to the last manually
/// reported figure where no AI forecast is available yet) and converts the
/// forecast into a recommended packet count, so a farmer can see where to
/// send tomorrow's distribution and how many packets to prepare.
class _DistributionRecommendationCard extends StatelessWidget {
  const _DistributionRecommendationCard({
    required this.districts,
    required this.forecasts,
  });

  final List<DistrictDemand> districts;
  final Map<String, DemandForecast> forecasts;

  @override
  Widget build(BuildContext context) {
    final ranked = [...districts]
      ..sort((a, b) {
        final aKg = forecasts[a.name]?.predictedKg ?? a.dailyDemandKg;
        final bKg = forecasts[b.name]?.predictedKg ?? b.dailyDemandKg;
        return bKg.compareTo(aKg);
      });

    return GlassCard(
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          const _SectionHeader(
            title: 'AI Recommended Distribution — Tomorrow',
            subtitle:
                'Predicted demand and packet quantities by district, ranked by priority',
          ),
          const SizedBox(height: 18),
          for (final entry in ranked.take(5).indexed) ...[
            _RecommendationRow(
              rank: entry.$1 + 1,
              district: entry.$2.name,
              forecast: forecasts[entry.$2.name],
              fallbackKg: entry.$2.dailyDemandKg,
            ),
            const SizedBox(height: 12),
          ],
        ],
      ),
    );
  }
}

class _RecommendationRow extends StatelessWidget {
  const _RecommendationRow({
    required this.rank,
    required this.district,
    required this.forecast,
    required this.fallbackKg,
  });

  final int rank;
  final String district;
  final DemandForecast? forecast;
  final double fallbackKg;

  @override
  Widget build(BuildContext context) {
    final predictedKg = forecast?.predictedKg ?? fallbackKg;
    final packets = (predictedKg / _kPacketSizeKg).round();
    final (icon, trendColor) = switch (forecast?.trend) {
      'rising' => (Icons.trending_up_rounded, AppColors.accentPrimary),
      'falling' => (Icons.trending_down_rounded, const Color(0xFFF6C078)),
      _ => (Icons.trending_flat_rounded, AppColors.textMuted),
    };

    return Container(
      padding: const EdgeInsets.all(14),
      decoration: BoxDecoration(
        color: AppColors.glass3,
        borderRadius: BorderRadius.circular(16),
        border: Border.all(color: AppColors.borderSoft),
      ),
      child: Row(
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
          Expanded(
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                Text(
                  district,
                  style: GoogleFonts.outfit(
                    fontSize: 14,
                    fontWeight: FontWeight.w700,
                    color: AppColors.textPrimary,
                  ),
                ),
                const SizedBox(height: 2),
                Row(
                  mainAxisSize: MainAxisSize.min,
                  children: [
                    Icon(icon, size: 13, color: trendColor),
                    const SizedBox(width: 4),
                    Text(
                      forecast == null
                          ? 'Gathering data'
                          : '${forecast!.confidence} confidence',
                      style: TextStyle(fontSize: 11, color: trendColor),
                    ),
                  ],
                ),
              ],
            ),
          ),
          Column(
            crossAxisAlignment: CrossAxisAlignment.end,
            children: [
              Text(
                '$packets packets',
                style: GoogleFonts.outfit(
                  fontSize: 14,
                  fontWeight: FontWeight.w700,
                  color: AppColors.textPrimary,
                ),
              ),
              const SizedBox(height: 2),
              Text(
                '${predictedKg.round()}kg',
                style: const TextStyle(
                  fontSize: 11,
                  color: AppColors.textMuted,
                ),
              ),
            ],
          ),
        ],
      ),
    );
  }
}

class _ShopRow extends StatelessWidget {
  const _ShopRow({
    required this.shop,
    required this.onEdit,
    required this.onDelete,
  });

  final Shop shop;
  final VoidCallback onEdit;
  final VoidCallback onDelete;

  @override
  Widget build(BuildContext context) {
    return Container(
      padding: const EdgeInsets.all(14),
      decoration: BoxDecoration(
        color: AppColors.glass3,
        borderRadius: BorderRadius.circular(18),
        border: Border.all(color: AppColors.borderSoft),
      ),
      child: Row(
        children: [
          const Icon(Icons.storefront_rounded, color: AppColors.accentPrimary),
          const SizedBox(width: 12),
          Expanded(
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                Text(
                  shop.name,
                  style: GoogleFonts.outfit(
                    fontSize: 14,
                    fontWeight: FontWeight.w700,
                    color: AppColors.textPrimary,
                  ),
                ),
                const SizedBox(height: 4),
                Text(
                  '${shop.district} / ${shop.contact} / ${shop.address}',
                  style: const TextStyle(
                    fontSize: 12,
                    color: AppColors.textMuted,
                  ),
                ),
                const SizedBox(height: 4),
                Text(
                  shop.notes,
                  style: const TextStyle(
                    fontSize: 12,
                    color: AppColors.textSecondary,
                  ),
                ),
              ],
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
              if (value == 'delete') onDelete();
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
                      'Edit Shop',
                      style: TextStyle(color: AppColors.textPrimary),
                    ),
                  ],
                ),
              ),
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
                      'Delete Shop',
                      style: TextStyle(color: Color(0xFFF6C078)),
                    ),
                  ],
                ),
              ),
            ],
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

enum _PinLevel { high, medium, low }

class _PinCard extends StatelessWidget {
  const _PinCard({
    required this.location,
    required this.level,
    required this.entries,
    required this.total,
  });

  final String location;
  final _PinLevel level;
  final List<_PinEntry> entries;
  final String total;

  @override
  Widget build(BuildContext context) {
    final style = _styleFor(level);

    return Container(
      padding: const EdgeInsets.all(16),
      decoration: BoxDecoration(
        color: style.background,
        borderRadius: BorderRadius.circular(18),
        border: Border.all(color: style.border),
      ),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Row(
            children: [
              Container(
                width: 10,
                height: 10,
                decoration: BoxDecoration(
                  color: style.dot,
                  shape: BoxShape.circle,
                ),
              ),
              const SizedBox(width: 8),
              Text(
                location,
                style: GoogleFonts.outfit(
                  fontSize: 13,
                  fontWeight: FontWeight.w700,
                  color: AppColors.textPrimary,
                ),
              ),
            ],
          ),
          const SizedBox(height: 14),
          for (final entry in entries.take(3)) ...[
            Row(
              children: [
                Expanded(
                  child: Text(
                    entry.label,
                    style: const TextStyle(
                      fontSize: 12,
                      color: AppColors.textSecondary,
                    ),
                  ),
                ),
                Text(
                  entry.amount,
                  style: const TextStyle(
                    fontSize: 12,
                    fontWeight: FontWeight.w600,
                    color: AppColors.textPrimary,
                  ),
                ),
              ],
            ),
            const SizedBox(height: 8),
          ],
          const Spacer(),
          const Divider(color: AppColors.borderSoft, height: 1),
          const SizedBox(height: 12),
          Row(
            children: [
              const Expanded(
                child: Text(
                  'Total',
                  style: TextStyle(fontSize: 12, color: AppColors.textMuted),
                ),
              ),
              Text(
                total,
                style: GoogleFonts.outfit(
                  fontSize: 16,
                  fontWeight: FontWeight.w700,
                  color: style.dot,
                ),
              ),
            ],
          ),
        ],
      ),
    );
  }

  _PinCardStyle _styleFor(_PinLevel level) {
    return switch (level) {
      _PinLevel.high => _PinCardStyle(
        background: AppColors.accentPrimary.withValues(alpha: 0.14),
        border: AppColors.accentPrimary.withValues(alpha: 0.45),
        dot: AppColors.accentPrimary,
      ),
      _PinLevel.medium => const _PinCardStyle(
        background: Color(0x0FFFFFFF),
        border: AppColors.borderSoft,
        dot: AppColors.textSecondary,
      ),
      _PinLevel.low => _PinCardStyle(
        background: AppColors.accentStrong.withValues(alpha: 0.20),
        border: AppColors.accentStrong.withValues(alpha: 0.45),
        dot: const Color(0xFF8EDBB2),
      ),
    };
  }
}

class _PinCardStyle {
  const _PinCardStyle({
    required this.background,
    required this.border,
    required this.dot,
  });

  final Color background;
  final Color border;
  final Color dot;
}

class _PinEntry {
  const _PinEntry({required this.label, required this.amount});

  final String label;
  final String amount;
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

class _DropdownField extends StatelessWidget {
  const _DropdownField({
    required this.label,
    required this.value,
    required this.items,
    required this.onChanged,
  });

  final String label;
  final String value;
  final List<String> items;
  final ValueChanged<String?> onChanged;

  @override
  Widget build(BuildContext context) {
    return Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        _SheetLabel(label: label),
        const SizedBox(height: 8),
        _SheetField(
          child: DropdownButtonHideUnderline(
            child: DropdownButton<String>(
              value: value,
              dropdownColor: AppColors.bgPanel,
              style: const TextStyle(color: AppColors.textPrimary),
              isExpanded: true,
              items: items
                  .map(
                    (item) => DropdownMenuItem(value: item, child: Text(item)),
                  )
                  .toList(),
              onChanged: onChanged,
            ),
          ),
        ),
      ],
    );
  }
}

class _NumberField extends StatelessWidget {
  const _NumberField({required this.label, required this.controller});

  final String label;
  final TextEditingController controller;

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
            keyboardType: const TextInputType.numberWithOptions(decimal: true),
            style: const TextStyle(color: AppColors.textPrimary),
            decoration: const InputDecoration(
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

class _GridPatternPainter extends CustomPainter {
  const _GridPatternPainter();

  @override
  void paint(Canvas canvas, Size size) {
    final paint = Paint()
      ..color = AppColors.accentPrimary.withValues(alpha: 0.08)
      ..strokeWidth = 1;

    const spacing = 30.0;
    for (double x = 0; x <= size.width; x += spacing) {
      canvas.drawLine(Offset(x, 0), Offset(x, size.height), paint);
    }
    for (double y = 0; y <= size.height; y += spacing) {
      canvas.drawLine(Offset(0, y), Offset(size.width, y), paint);
    }
  }

  @override
  bool shouldRepaint(covariant CustomPainter oldDelegate) => false;
}

Map<String, double> _districtTotals(List<DeliveryRoute> routes) {
  final totals = <String, double>{};
  for (final route in routes) {
    totals.update(
      route.district,
      (value) => value + route.deliveryKg,
      ifAbsent: () => route.deliveryKg,
    );
  }
  return totals;
}

List<double> _weeklyTrend(
  List<DailySummary> summaries,
  List<DeliveryRoute> routes,
) {
  if (summaries.isEmpty) {
    final total = routes.fold<double>(
      0,
      (sum, route) => sum + route.deliveryKg,
    );
    return [
      total * 0.82,
      total * 0.9,
      total * 0.86,
      total,
      total * 0.94,
      total * 1.04,
      total,
    ];
  }

  final values = summaries
      .take(7)
      .map((summary) => summary.soldKg)
      .toList()
      .reversed
      .toList();
  while (values.length < 7) {
    values.insert(0, values.first * 0.94);
  }
  return values;
}

_PinLevel _pinLevel(double totalKg) {
  if (totalKg >= 75) {
    return _PinLevel.high;
  }
  if (totalKg >= 45) {
    return _PinLevel.medium;
  }
  return _PinLevel.low;
}
