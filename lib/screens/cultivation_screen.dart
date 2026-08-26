import 'package:flutter/material.dart';
import 'package:google_fonts/google_fonts.dart';
import 'package:provider/provider.dart';

import '../models/farm_state.dart';
import '../theme/app_colors.dart';
import '../utils/toast.dart';
import '../widgets/glass_card.dart';

class CultivationScreen extends StatelessWidget {
  const CultivationScreen({super.key});

  Future<void> _openAddCycleSheet(BuildContext context) async {
    final farmState = context.read<FarmState>();
    final nameController = TextEditingController();
    final bagsController = TextEditingController(text: '100');
    final notesController = TextEditingController();
    var selectedSpecies = farmState.species.first.name;
    var selectedDistrict = farmState.districts.first.name;
    var startDate = DateTime.now();
    var harvestDate = DateTime.now().add(const Duration(days: 28));

    await showModalBottomSheet<void>(
      context: context,
      isScrollControlled: true,
      backgroundColor: Colors.transparent,
      builder: (context) {
        return StatefulBuilder(
          builder: (context, setSheetState) {
            Future<void> pickDate({
              required DateTime initialDate,
              required ValueChanged<DateTime> onPicked,
            }) async {
              final picked = await showDatePicker(
                context: context,
                initialDate: initialDate,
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
                onPicked(picked);
              }
            }

            return _SheetContainer(
              child: Column(
                mainAxisSize: MainAxisSize.min,
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  const _SheetTitle(title: 'Add Cultivation Cycle'),
                  const SizedBox(height: 18),
                  const _SheetLabel(label: 'Cycle name'),
                  const SizedBox(height: 8),
                  _SheetField(
                    child: TextField(
                      controller: nameController,
                      style: const TextStyle(color: AppColors.textPrimary),
                      decoration: const InputDecoration(
                        hintText: 'e.g. Bay B1 Oyster Batch',
                        hintStyle: TextStyle(color: AppColors.textMuted),
                        border: InputBorder.none,
                      ),
                    ),
                  ),
                  const SizedBox(height: 14),
                  Row(
                    children: [
                      Expanded(
                        child: _DropdownField(
                          label: 'Species',
                          value: selectedSpecies,
                          items: farmState.species
                              .map((item) => item.name)
                              .toList(),
                          onChanged: (value) {
                            if (value == null) {
                              return;
                            }

                            setSheetState(() {
                              selectedSpecies = value;
                              final species = farmState.species.firstWhere(
                                (item) => item.name == selectedSpecies,
                              );
                              harvestDate = startDate.add(
                                Duration(days: species.growthDays),
                              );
                            });
                          },
                        ),
                      ),
                      const SizedBox(width: 12),
                      Expanded(
                        child: _DropdownField(
                          label: 'District',
                          value: selectedDistrict,
                          items: farmState.districts
                              .map((item) => item.name)
                              .toList(),
                          onChanged: (value) {
                            if (value == null) {
                              return;
                            }

                            setSheetState(() {
                              selectedDistrict = value;
                            });
                          },
                        ),
                      ),
                    ],
                  ),
                  const SizedBox(height: 14),
                  Row(
                    children: [
                      Expanded(
                        child: _DateField(
                          label: 'Start date',
                          value: _formatDate(startDate),
                          onTap: () => pickDate(
                            initialDate: startDate,
                            onPicked: (picked) {
                              setSheetState(() {
                                startDate = picked;
                              });
                            },
                          ),
                        ),
                      ),
                      const SizedBox(width: 12),
                      Expanded(
                        child: _DateField(
                          label: 'Harvest date',
                          value: _formatDate(harvestDate),
                          onTap: () => pickDate(
                            initialDate: harvestDate,
                            onPicked: (picked) {
                              setSheetState(() {
                                harvestDate = picked;
                              });
                            },
                          ),
                        ),
                      ),
                    ],
                  ),
                  const SizedBox(height: 14),
                  const _SheetLabel(label: 'Bag count'),
                  const SizedBox(height: 8),
                  _SheetField(
                    child: TextField(
                      controller: bagsController,
                      keyboardType: TextInputType.number,
                      style: const TextStyle(color: AppColors.textPrimary),
                      decoration: const InputDecoration(
                        hintText: 'Enter number of bags',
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
                        hintText: 'Add growth room or handling notes',
                        hintStyle: TextStyle(color: AppColors.textMuted),
                        border: InputBorder.none,
                      ),
                    ),
                  ),
                  const SizedBox(height: 18),
                  _SheetActions(
                    onCancel: () => Navigator.of(context).pop(),
                    onSave: () {
                      final bagCount =
                          int.tryParse(bagsController.text.trim()) ?? 0;
                      if (nameController.text.trim().isEmpty || bagCount <= 0) {
                        return;
                      }

                      farmState.addCultivationCycle(
                        name: nameController.text,
                        species: selectedSpecies,
                        district: selectedDistrict,
                        startDate: startDate,
                        expectedHarvestDate: harvestDate,
                        bagCount: bagCount,
                        notes: notesController.text,
                      );
                      Navigator.of(context).pop();
                      showAppToast(context, 'Cultivation cycle added.');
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

  Future<void> _openSpeciesSheet(
    BuildContext context, {
    MushroomSpecies? existing,
  }) async {
    final farmState = context.read<FarmState>();
    final nameController = TextEditingController(text: existing?.name ?? '');
    final growthController = TextEditingController(
      text: existing?.growthDays.toString() ?? '30',
    );
    final notesController = TextEditingController(text: existing?.notes ?? '');
    final isEditing = existing != null;

    await showModalBottomSheet<void>(
      context: context,
      isScrollControlled: true,
      backgroundColor: Colors.transparent,
      builder: (context) {
        return _SheetContainer(
          child: Column(
            mainAxisSize: MainAxisSize.min,
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              _SheetTitle(
                title: isEditing
                    ? 'Edit Mushroom Species'
                    : 'Add Mushroom Species',
              ),
              const SizedBox(height: 18),
              const _SheetLabel(label: 'Species name'),
              const SizedBox(height: 8),
              _SheetField(
                child: TextField(
                  controller: nameController,
                  enabled:
                      !isEditing, // Do not allow changing name for an existing species
                  style: TextStyle(
                    color: isEditing
                        ? AppColors.textMuted
                        : AppColors.textPrimary,
                  ),
                  decoration: const InputDecoration(
                    hintText: 'e.g. Milky',
                    hintStyle: TextStyle(color: AppColors.textMuted),
                    border: InputBorder.none,
                  ),
                ),
              ),
              const SizedBox(height: 14),
              const _SheetLabel(label: 'Growth days'),
              const SizedBox(height: 8),
              _SheetField(
                child: TextField(
                  controller: growthController,
                  keyboardType: TextInputType.number,
                  style: const TextStyle(color: AppColors.textPrimary),
                  decoration: const InputDecoration(
                    hintText: 'Enter growth duration',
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
                    hintText: 'Add cultivation notes',
                    hintStyle: TextStyle(color: AppColors.textMuted),
                    border: InputBorder.none,
                  ),
                ),
              ),
              const SizedBox(height: 18),
              _SheetActions(
                onCancel: () => Navigator.of(context).pop(),
                onSave: () {
                  final growthDays =
                      int.tryParse(growthController.text.trim()) ?? 0;
                  if (nameController.text.trim().isEmpty || growthDays <= 0) {
                    return;
                  }

                  if (isEditing) {
                    farmState.updateSpecies(
                      existing.name,
                      growthDays,
                      notesController.text,
                    );
                    showAppToast(context, 'Mushroom species updated.');
                  } else {
                    farmState.addSpecies(
                      nameController.text,
                      growthDays,
                      notesController.text,
                    );
                    showAppToast(context, 'Mushroom species added.');
                  }
                  Navigator.of(context).pop();
                },
              ),
            ],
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
            final speciesColumns = width >= 980
                ? 4
                : width >= 680
                ? 2
                : 1;

            return SingleChildScrollView(
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Wrap(
                    spacing: 12,
                    runSpacing: 12,
                    alignment: WrapAlignment.spaceBetween,
                    crossAxisAlignment: WrapCrossAlignment.center,
                    children: [
                      const _SectionHeader(
                        title: 'Cultivation Cycles',
                        subtitle: 'Track batches from planting through harvest',
                      ),
                      Wrap(
                        spacing: 10,
                        runSpacing: 10,
                        children: [
                          OutlinedButton.icon(
                            onPressed: () => _openSpeciesSheet(context),
                            icon: const Icon(Icons.spa_rounded, size: 18),
                            label: const Text('Add Species'),
                            style: OutlinedButton.styleFrom(
                              foregroundColor: AppColors.textSecondary,
                              side: const BorderSide(
                                color: AppColors.borderSoft,
                              ),
                              padding: const EdgeInsets.symmetric(
                                horizontal: 16,
                                vertical: 14,
                              ),
                            ),
                          ),
                          ElevatedButton.icon(
                            onPressed: () => _openAddCycleSheet(context),
                            icon: const Icon(Icons.add_rounded, size: 18),
                            label: const Text('Add Cycle'),
                            style: ElevatedButton.styleFrom(
                              backgroundColor: AppColors.accentPrimary,
                              foregroundColor: AppColors.bgDeep,
                              padding: const EdgeInsets.symmetric(
                                horizontal: 16,
                                vertical: 14,
                              ),
                            ),
                          ),
                        ],
                      ),
                    ],
                  ),
                  const SizedBox(height: 16),
                  for (final cycle in farmState.cycles) ...[
                    _CycleCard(cycle: cycle),
                    const SizedBox(height: 12),
                  ],
                  const SizedBox(height: 8),
                  const _SectionHeader(
                    title: 'Mushroom Species',
                    subtitle: 'Manage varieties available for future cycles',
                  ),
                  const SizedBox(height: 14),
                  GridView.builder(
                    shrinkWrap: true,
                    physics: const NeverScrollableScrollPhysics(),
                    gridDelegate: SliverGridDelegateWithFixedCrossAxisCount(
                      crossAxisCount: speciesColumns,
                      crossAxisSpacing: 12,
                      mainAxisSpacing: 12,
                      childAspectRatio: speciesColumns == 1 ? 2.1 : 1.35,
                    ),
                    itemCount: farmState.species.length,
                    itemBuilder: (context, index) {
                      final item = farmState.species[index];
                      return _SpeciesCard(
                        species: item,
                        onEdit: () =>
                            _openSpeciesSheet(context, existing: item),
                        onDelete: farmState.species.length <= 1
                            ? null
                            : () {
                                farmState.deleteSpecies(item.name);
                                showAppToast(context, 'Species deleted.');
                              },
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
}

class _CycleCard extends StatelessWidget {
  const _CycleCard({required this.cycle});

  final CultivationCycle cycle;

  @override
  Widget build(BuildContext context) {
    return GlassCard(
      child: Row(
        children: [
          Container(
            width: 46,
            height: 46,
            decoration: BoxDecoration(
              color: AppColors.accentPrimary.withValues(alpha: 0.16),
              borderRadius: BorderRadius.circular(14),
              border: Border.all(color: AppColors.borderSoft),
            ),
            child: const Icon(
              Icons.eco_rounded,
              color: AppColors.accentPrimary,
            ),
          ),
          const SizedBox(width: 14),
          Expanded(
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                Text(
                  cycle.name,
                  style: GoogleFonts.outfit(
                    fontSize: 15,
                    fontWeight: FontWeight.w700,
                    color: AppColors.textPrimary,
                  ),
                ),
                const SizedBox(height: 6),
                Text(
                  '${cycle.species} / ${cycle.district} / ${cycle.bagCount} bags',
                  style: const TextStyle(
                    fontSize: 12,
                    color: AppColors.textMuted,
                  ),
                ),
                const SizedBox(height: 8),
                Text(
                  '${_formatDate(cycle.startDate)} to ${_formatDate(cycle.expectedHarvestDate)}',
                  style: const TextStyle(
                    fontSize: 12,
                    color: AppColors.textSecondary,
                  ),
                ),
              ],
            ),
          ),
          const SizedBox(width: 12),
          _StatusBadge(status: cycle.status),
        ],
      ),
    );
  }
}

class _SpeciesCard extends StatelessWidget {
  const _SpeciesCard({
    required this.species,
    required this.onEdit,
    required this.onDelete,
  });

  final MushroomSpecies species;
  final VoidCallback onEdit;
  final VoidCallback? onDelete;

  @override
  Widget build(BuildContext context) {
    return GlassCard(
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Row(
            children: [
              Container(
                width: 40,
                height: 40,
                decoration: BoxDecoration(
                  color: AppColors.accentPrimary.withValues(alpha: 0.14),
                  borderRadius: BorderRadius.circular(12),
                  border: Border.all(color: AppColors.borderSoft),
                ),
                child: const Icon(
                  Icons.spa_rounded,
                  color: AppColors.accentPrimary,
                  size: 20,
                ),
              ),
              const Spacer(),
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
                          'Edit Species',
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
                            'Delete Species',
                            style: TextStyle(color: Color(0xFFF6C078)),
                          ),
                        ],
                      ),
                    ),
                ],
              ),
            ],
          ),
          const SizedBox(height: 12),
          Text(
            species.name,
            style: GoogleFonts.outfit(
              fontSize: 15,
              fontWeight: FontWeight.w700,
              color: AppColors.textPrimary,
            ),
          ),
          const SizedBox(height: 6),
          Text(
            '${species.growthDays} day cycle',
            style: const TextStyle(
              fontSize: 12,
              color: AppColors.textSecondary,
            ),
          ),
          const SizedBox(height: 8),
          Text(
            species.notes,
            maxLines: 2,
            overflow: TextOverflow.ellipsis,
            style: const TextStyle(
              fontSize: 12,
              height: 1.4,
              color: AppColors.textMuted,
            ),
          ),
        ],
      ),
    );
  }
}

class _StatusBadge extends StatelessWidget {
  const _StatusBadge({required this.status});

  final CultivationCycleStatus status;

  @override
  Widget build(BuildContext context) {
    final label = switch (status) {
      CultivationCycleStatus.planning => 'Planning',
      CultivationCycleStatus.active => 'Active',
      CultivationCycleStatus.harvesting => 'Harvesting',
      CultivationCycleStatus.completed => 'Completed',
    };

    return Container(
      padding: const EdgeInsets.symmetric(horizontal: 12, vertical: 8),
      decoration: BoxDecoration(
        color: AppColors.accentPrimary.withValues(alpha: 0.16),
        borderRadius: BorderRadius.circular(999),
        border: Border.all(color: AppColors.borderSoft),
      ),
      child: Text(
        label,
        style: const TextStyle(
          fontSize: 11,
          fontWeight: FontWeight.w700,
          color: AppColors.accentPrimary,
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

class _DateField extends StatelessWidget {
  const _DateField({
    required this.label,
    required this.value,
    required this.onTap,
  });

  final String label;
  final String value;
  final VoidCallback onTap;

  @override
  Widget build(BuildContext context) {
    return Column(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        _SheetLabel(label: label),
        const SizedBox(height: 8),
        _SheetField(
          child: InkWell(
            onTap: onTap,
            borderRadius: BorderRadius.circular(14),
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
                  Expanded(
                    child: Text(
                      value,
                      style: const TextStyle(color: AppColors.textPrimary),
                    ),
                  ),
                ],
              ),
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
