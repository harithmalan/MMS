import 'package:flutter/material.dart';
import 'package:google_fonts/google_fonts.dart';
import 'package:provider/provider.dart';

import '../models/farm_state.dart';
import '../theme/app_colors.dart';
import '../widgets/glass_card.dart';

class InventoryScreen extends StatefulWidget {
  const InventoryScreen({super.key});

  @override
  State<InventoryScreen> createState() => _InventoryScreenState();
}

class _InventoryScreenState extends State<InventoryScreen> {
  final TextEditingController _searchController = TextEditingController();
  String _activeFilter = 'All';

  @override
  void dispose() {
    _searchController.dispose();
    super.dispose();
  }

  List<_InventoryItem> _filteredItems(List<_InventoryItem> source) {
    final query = _searchController.text.trim().toLowerCase();

    return source.where((item) {
      final matchesQuery =
          query.isEmpty || item.name.toLowerCase().contains(query);
      final matchesFilter = switch (_activeFilter) {
        'In Stock' => item.status == _InventoryStatus.ok,
        'Low Stock' => item.status == _InventoryStatus.low,
        'Critical' => item.status == _InventoryStatus.critical,
        _ => true,
      };
      return matchesQuery && matchesFilter;
    }).toList();
  }

  Future<void> _openItemSheet({_InventoryItem? item}) async {
    final isEdit = item != null;
    final nameController = TextEditingController(text: item?.name ?? '');
    final quantityController = TextEditingController(
      text: item?.quantity ?? '',
    );
    final unitController = TextEditingController(text: item?.unit ?? '');
    final categoryController = TextEditingController(
      text: item?.category ?? '',
    );

    final resultItem = await showModalBottomSheet<_InventoryItem>(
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
                  isEdit ? 'Edit Inventory Item' : 'Add Inventory Item',
                  style: GoogleFonts.outfit(
                    fontSize: 20,
                    fontWeight: FontWeight.w700,
                    color: AppColors.textPrimary,
                  ),
                ),
                const SizedBox(height: 18),
                const _SheetLabel(label: 'Name'),
                const SizedBox(height: 8),
                _SheetField(
                  child: TextField(
                    controller: nameController,
                    style: const TextStyle(color: AppColors.textPrimary),
                    decoration: const InputDecoration(
                      hintText: 'Enter item name',
                      hintStyle: TextStyle(color: AppColors.textMuted),
                      border: InputBorder.none,
                    ),
                  ),
                ),
                const SizedBox(height: 14),
                const _SheetLabel(label: 'Quantity'),
                const SizedBox(height: 8),
                _SheetField(
                  child: TextField(
                    controller: quantityController,
                    keyboardType: const TextInputType.numberWithOptions(
                      decimal: true,
                    ),
                    style: const TextStyle(color: AppColors.textPrimary),
                    decoration: const InputDecoration(
                      hintText: 'e.g. 24',
                      hintStyle: TextStyle(color: AppColors.textMuted),
                      border: InputBorder.none,
                    ),
                  ),
                ),
                const SizedBox(height: 14),
                const _SheetLabel(label: 'Unit'),
                const SizedBox(height: 8),
                _SheetField(
                  child: TextField(
                    controller: unitController,
                    style: const TextStyle(color: AppColors.textPrimary),
                    decoration: const InputDecoration(
                      hintText: 'kg, pcs, bags...',
                      hintStyle: TextStyle(color: AppColors.textMuted),
                      border: InputBorder.none,
                    ),
                  ),
                ),
                const SizedBox(height: 14),
                const _SheetLabel(label: 'Category'),
                const SizedBox(height: 8),
                _SheetField(
                  child: TextField(
                    controller: categoryController,
                    style: const TextStyle(color: AppColors.textPrimary),
                    decoration: const InputDecoration(
                      hintText: 'Spawn, packaging, chemicals...',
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
                          shape: RoundedRectangleBorder(
                            borderRadius: BorderRadius.circular(16),
                          ),
                          foregroundColor: AppColors.textSecondary,
                        ),
                        child: const Text('Cancel'),
                      ),
                    ),
                    const SizedBox(width: 12),
                    Expanded(
                      child: ElevatedButton(
                        onPressed: () {
                          final trimmedName = nameController.text.trim();
                          final trimmedQuantity = quantityController.text
                              .trim();
                          final trimmedUnit = unitController.text.trim();
                          final trimmedCategory = categoryController.text
                              .trim();

                          if (trimmedName.isEmpty ||
                              trimmedQuantity.isEmpty ||
                              trimmedUnit.isEmpty) {
                            return;
                          }

                          Navigator.of(context).pop(
                            _InventoryItem(
                              id: isEdit ? item.id : '',
                              name: trimmedName,
                              quantity: trimmedQuantity,
                              unit: trimmedUnit,
                              category: trimmedCategory,
                              status: _InventoryStatus.ok,
                              progress: 0.65,
                              restockedDaysAgo: 0,
                              icon: _categoryIcon(trimmedCategory),
                            ),
                          );
                        },
                        style: ElevatedButton.styleFrom(
                          backgroundColor: AppColors.accentPrimary,
                          foregroundColor: AppColors.bgDeep,
                          padding: const EdgeInsets.symmetric(vertical: 14),
                          shape: RoundedRectangleBorder(
                            borderRadius: BorderRadius.circular(16),
                          ),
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

    if (!mounted || resultItem == null) {
      return;
    }

    final quantity = double.tryParse(resultItem.quantity) ?? 0;
    if (isEdit) {
      context.read<FarmState>().updateInventoryItem(
        id: resultItem.id,
        name: resultItem.name,
        quantity: quantity,
        unit: resultItem.unit,
        category: resultItem.category,
      );
    } else {
      context.read<FarmState>().addInventoryItem(
        name: resultItem.name,
        quantity: quantity,
        unit: resultItem.unit,
        category: resultItem.category,
      );
    }

    setState(() {
      _activeFilter = 'All';
      _searchController.clear();
    });
  }

  @override
  Widget build(BuildContext context) {
    final items = _filteredItems(
      context.watch<FarmState>().inventoryItems.map(_fromBackendItem).toList(),
    );

    return LayoutBuilder(
      builder: (context, constraints) {
        final width = constraints.maxWidth;
        final columns = width >= 1120
            ? 3
            : width >= 720
            ? 2
            : 1;
        final toolbarStacked = width < 920;

        return Stack(
          children: [
            Column(
              children: [
                if (toolbarStacked) ...[
                  _InventorySearchField(
                    controller: _searchController,
                    onChanged: (_) => setState(() {}),
                  ),
                  const SizedBox(height: 12),
                  Row(
                    children: [
                      Expanded(
                        child: SingleChildScrollView(
                          scrollDirection: Axis.horizontal,
                          child: Row(
                            children:
                                ['All', 'In Stock', 'Low Stock', 'Critical']
                                    .map(
                                      (filter) => Padding(
                                        padding: const EdgeInsets.only(
                                          right: 10,
                                        ),
                                        child: _FilterChip(
                                          label: filter,
                                          isActive: _activeFilter == filter,
                                          onTap: () {
                                            setState(() {
                                              _activeFilter = filter;
                                            });
                                          },
                                        ),
                                      ),
                                    )
                                    .toList(),
                          ),
                        ),
                      ),
                    ],
                  ),
                ] else
                  Row(
                    children: [
                      Expanded(
                        child: _InventorySearchField(
                          controller: _searchController,
                          onChanged: (_) => setState(() {}),
                        ),
                      ),
                      const SizedBox(width: 14),
                      Flexible(
                        child: SingleChildScrollView(
                          scrollDirection: Axis.horizontal,
                          child: Row(
                            children:
                                ['All', 'In Stock', 'Low Stock', 'Critical']
                                    .map(
                                      (filter) => Padding(
                                        padding: const EdgeInsets.only(
                                          right: 10,
                                        ),
                                        child: _FilterChip(
                                          label: filter,
                                          isActive: _activeFilter == filter,
                                          onTap: () {
                                            setState(() {
                                              _activeFilter = filter;
                                            });
                                          },
                                        ),
                                      ),
                                    )
                                    .toList(),
                          ),
                        ),
                      ),
                    ],
                  ),
                const SizedBox(height: 16),
                GridView.builder(
                  shrinkWrap: true,
                  physics: const NeverScrollableScrollPhysics(),
                  padding: const EdgeInsets.only(bottom: 24),
                  gridDelegate: SliverGridDelegateWithFixedCrossAxisCount(
                    crossAxisCount: columns,
                    crossAxisSpacing: 12,
                    mainAxisSpacing: 12,
                    childAspectRatio: columns == 1
                        ? 2.0
                        : columns == 2
                        ? 1.35
                        : 1.05,
                  ),
                  itemCount: items.length,
                  itemBuilder: (context, index) {
                    final item = items[index];
                    return _InventoryCard(
                      item: item,
                      onEdit: () => _openItemSheet(item: item),
                      onDelete: () {
                        context.read<FarmState>().deleteInventoryItem(item.id);
                      },
                    );
                  },
                ),
              ],
            ),
            Positioned(
              right: 0,
              bottom: 0,
              child: FloatingActionButton(
                onPressed: () => _openItemSheet(),
                backgroundColor: AppColors.accentPrimary,
                foregroundColor: AppColors.bgDeep,
                child: const Icon(Icons.add_rounded),
              ),
            ),
          ],
        );
      },
    );
  }
}

class _InventorySearchField extends StatelessWidget {
  const _InventorySearchField({
    required this.controller,
    required this.onChanged,
  });

  final TextEditingController controller;
  final ValueChanged<String> onChanged;

  @override
  Widget build(BuildContext context) {
    return Container(
      padding: const EdgeInsets.symmetric(horizontal: 14),
      decoration: BoxDecoration(
        color: AppColors.glass3,
        borderRadius: BorderRadius.circular(18),
        border: Border.all(color: AppColors.borderSoft),
      ),
      child: TextField(
        controller: controller,
        onChanged: onChanged,
        style: const TextStyle(color: AppColors.textPrimary, fontSize: 14),
        decoration: const InputDecoration(
          icon: Icon(
            Icons.search_rounded,
            color: AppColors.textMuted,
            size: 20,
          ),
          hintText: 'Search inventory',
          hintStyle: TextStyle(color: AppColors.textMuted),
          border: InputBorder.none,
        ),
      ),
    );
  }
}

class _FilterChip extends StatelessWidget {
  const _FilterChip({
    required this.label,
    required this.isActive,
    required this.onTap,
  });

  final String label;
  final bool isActive;
  final VoidCallback onTap;

  @override
  Widget build(BuildContext context) {
    return InkWell(
      onTap: onTap,
      borderRadius: BorderRadius.circular(999),
      child: AnimatedContainer(
        duration: const Duration(milliseconds: 180),
        padding: const EdgeInsets.symmetric(horizontal: 16, vertical: 10),
        decoration: BoxDecoration(
          color: isActive ? AppColors.accentPrimary : AppColors.glass3,
          borderRadius: BorderRadius.circular(999),
          border: Border.all(
            color: isActive ? Colors.transparent : AppColors.borderSoft,
          ),
        ),
        child: Text(
          label,
          style: TextStyle(
            fontSize: 13,
            fontWeight: FontWeight.w600,
            color: isActive ? Colors.white : AppColors.textSecondary,
          ),
        ),
      ),
    );
  }
}

class _InventoryCard extends StatelessWidget {
  const _InventoryCard({required this.item, this.onEdit, this.onDelete});

  final _InventoryItem item;
  final VoidCallback? onEdit;
  final VoidCallback? onDelete;

  @override
  Widget build(BuildContext context) {
    final statusStyle = _statusStyle(item.status);
    final progressColors = _progressGradient(item.status);

    return GlassCard(
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Row(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              Container(
                width: 46,
                height: 46,
                decoration: BoxDecoration(
                  color: AppColors.accentPrimary.withValues(alpha: 0.16),
                  borderRadius: BorderRadius.circular(12),
                  border: Border.all(color: AppColors.borderSoft),
                ),
                child: Icon(
                  item.icon,
                  color: AppColors.accentPrimary,
                  size: 22,
                ),
              ),
              const Spacer(),
              Container(
                padding: const EdgeInsets.symmetric(
                  horizontal: 10,
                  vertical: 6,
                ),
                decoration: BoxDecoration(
                  color: statusStyle.background,
                  borderRadius: BorderRadius.circular(999),
                  border: Border.all(color: AppColors.borderSoft),
                ),
                child: Text(
                  statusStyle.label,
                  style: TextStyle(
                    fontSize: 11,
                    fontWeight: FontWeight.w700,
                    color: statusStyle.foreground,
                  ),
                ),
              ),
              const SizedBox(width: 4),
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
                  if (value == 'edit') onEdit?.call();
                  if (value == 'delete') onDelete?.call();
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
                        SizedBox(width: 8),
                        Text(
                          'Edit',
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
                          color: Colors.redAccent,
                        ),
                        SizedBox(width: 8),
                        Text(
                          'Delete',
                          style: TextStyle(color: Colors.redAccent),
                        ),
                      ],
                    ),
                  ),
                ],
              ),
            ],
          ),
          const SizedBox(height: 18),
          Text(
            item.name,
            style: GoogleFonts.outfit(
              fontSize: 15,
              fontWeight: FontWeight.w700,
              color: AppColors.textPrimary,
            ),
          ),
          const SizedBox(height: 4),
          Text(
            item.unit.toUpperCase(),
            style: const TextStyle(fontSize: 12, color: AppColors.textMuted),
          ),
          const SizedBox(height: 14),
          Row(
            crossAxisAlignment: CrossAxisAlignment.end,
            children: [
              Text(
                item.quantity,
                style: GoogleFonts.outfit(
                  fontSize: 24,
                  fontWeight: FontWeight.w700,
                  color: AppColors.textPrimary,
                ),
              ),
              const SizedBox(width: 6),
              Padding(
                padding: const EdgeInsets.only(bottom: 4),
                child: Text(
                  item.unit,
                  style: const TextStyle(
                    fontSize: 13,
                    color: AppColors.textSecondary,
                  ),
                ),
              ),
            ],
          ),
          const SizedBox(height: 14),
          Container(
            height: 5,
            width: double.infinity,
            decoration: BoxDecoration(
              color: AppColors.glass3,
              borderRadius: BorderRadius.circular(999),
            ),
            child: Align(
              alignment: Alignment.centerLeft,
              child: FractionallySizedBox(
                widthFactor: item.progress.clamp(0.0, 1.0),
                child: Container(
                  decoration: BoxDecoration(
                    borderRadius: BorderRadius.circular(999),
                    gradient: LinearGradient(colors: progressColors),
                  ),
                ),
              ),
            ),
          ),
          const Spacer(),
          const SizedBox(height: 14),
          Row(
            children: [
              Expanded(
                child: Text(
                  'Last restocked: ${item.restockedDaysAgo} days ago',
                  style: const TextStyle(
                    fontSize: 11,
                    color: AppColors.textMuted,
                  ),
                ),
              ),
              const SizedBox(width: 10),
              if (item.status == _InventoryStatus.critical)
                const Icon(
                  Icons.warning_amber_rounded,
                  size: 18,
                  color: Color(0xFFF6C078),
                )
              else
                TextButton(
                  onPressed: () {},
                  style: TextButton.styleFrom(
                    foregroundColor: AppColors.accentPrimary,
                    padding: const EdgeInsets.symmetric(
                      horizontal: 10,
                      vertical: 8,
                    ),
                    minimumSize: Size.zero,
                    tapTargetSize: MaterialTapTargetSize.shrinkWrap,
                  ),
                  child: const Text(
                    'Reorder',
                    style: TextStyle(fontSize: 12, fontWeight: FontWeight.w600),
                  ),
                ),
            ],
          ),
        ],
      ),
    );
  }

  _StatusStyle _statusStyle(_InventoryStatus status) {
    switch (status) {
      case _InventoryStatus.ok:
        return _StatusStyle(
          label: 'OK',
          background: AppColors.accentPrimary.withValues(alpha: 0.18),
          foreground: AppColors.accentPrimary,
        );
      case _InventoryStatus.low:
        return _StatusStyle(
          label: 'LOW',
          background: Colors.white.withValues(alpha: 0.08),
          foreground: AppColors.textSecondary,
        );
      case _InventoryStatus.critical:
        return _StatusStyle(
          label: 'CRITICAL',
          background: AppColors.accentStrong.withValues(alpha: 0.28),
          foreground: const Color(0xFFF6C078),
        );
    }
  }

  List<Color> _progressGradient(_InventoryStatus status) {
    switch (status) {
      case _InventoryStatus.ok:
        return const [AppColors.accentPrimary, AppColors.accentStrong];
      case _InventoryStatus.low:
        return const [Color(0xFF9CE7BF), AppColors.accentMid];
      case _InventoryStatus.critical:
        return const [Color(0xFF6CB292), Color(0xFF355E4A)];
    }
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

IconData _categoryIcon(String category) {
  final normalized = category.toLowerCase();
  if (normalized.contains('pack')) {
    return Icons.inventory_2_rounded;
  }
  if (normalized.contains('chem')) {
    return Icons.science_rounded;
  }
  if (normalized.contains('spawn')) {
    return Icons.spa_rounded;
  }
  return Icons.widgets_rounded;
}

enum _InventoryStatus { ok, low, critical }

class _InventoryItem {
  const _InventoryItem({
    required this.id,
    required this.name,
    required this.quantity,
    required this.unit,
    required this.category,
    required this.status,
    required this.progress,
    required this.restockedDaysAgo,
    required this.icon,
  });

  final String id;
  final String name;
  final String quantity;
  final String unit;
  final String category;
  final _InventoryStatus status;
  final double progress;
  final int restockedDaysAgo;
  final IconData icon;
}

_InventoryItem _fromBackendItem(InventoryStockItem item) {
  final reorderLevel = item.reorderLevel <= 0 ? 1 : item.reorderLevel;
  final progress = (item.quantity / (reorderLevel * 2)).clamp(0.05, 1.0);
  final status = item.quantity <= reorderLevel * 0.5
      ? _InventoryStatus.critical
      : item.quantity <= reorderLevel
      ? _InventoryStatus.low
      : _InventoryStatus.ok;

  return _InventoryItem(
    id: item.id,
    name: item.name,
    quantity: item.quantity.toStringAsFixed(
      item.quantity.truncateToDouble() == item.quantity ? 0 : 1,
    ),
    unit: item.unit,
    category: item.category,
    status: status,
    progress: progress,
    restockedDaysAgo: 0,
    icon: _categoryIcon(item.category),
  );
}

class _StatusStyle {
  const _StatusStyle({
    required this.label,
    required this.background,
    required this.foreground,
  });

  final String label;
  final Color background;
  final Color foreground;
}
