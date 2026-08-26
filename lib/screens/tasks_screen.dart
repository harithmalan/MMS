import 'package:flutter/material.dart';
import 'package:google_fonts/google_fonts.dart';

import 'package:provider/provider.dart';
import '../models/farm_state.dart';
import '../theme/app_colors.dart';
import '../utils/notifications.dart';
import '../utils/toast.dart';
import '../widgets/glass_card.dart';

class TasksScreen extends StatefulWidget {
  const TasksScreen({super.key});

  @override
  State<TasksScreen> createState() => _TasksScreenState();
}

class _TasksScreenState extends State<TasksScreen> {
  String _activeFilter = 'All';

  List<FarmTaskItem> get _filteredTasks {
    final tasks = context.watch<FarmState>().tasks;
    switch (_activeFilter) {
      case 'Pending':
        return tasks.where((task) => task.status != 'DONE').toList();
      case 'Done':
        return tasks.where((task) => task.status == 'DONE').toList();
      case 'Overdue':
        return tasks
            .where(
              (task) =>
                  task.dueAt != null &&
                  task.dueAt!.isBefore(DateTime.now()) &&
                  task.status != 'DONE',
            )
            .toList();
      case 'All':
      default:
        return tasks;
    }
  }

  Future<void> _openTaskSheet({FarmTaskItem? existing}) async {
    final nameController = TextEditingController(text: existing?.title ?? '');
    final notesController = TextEditingController(
      text: existing?.description ?? '',
    );
    DateTime? selectedDate = existing?.dueAt;
    TimeOfDay? selectedTime = existing?.dueAt != null
        ? TimeOfDay.fromDateTime(existing!.dueAt!)
        : null;
    String selectedPriority = existing?.priority ?? 'Medium';
    final isEditing = existing != null;

    await showModalBottomSheet<void>(
      context: context,
      isScrollControlled: true,
      backgroundColor: Colors.transparent,
      builder: (context) {
        return StatefulBuilder(
          builder: (context, setSheetState) {
            Future<void> pickDateTime() async {
              final now = DateTime.now();
              final pickedDate = await showDatePicker(
                context: context,
                initialDate: selectedDate ?? now,
                firstDate: DateTime(now.year - 1),
                lastDate: DateTime(now.year + 2),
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

              if (pickedDate != null) {
                if (!context.mounted) return;
                final pickedTime = await showTimePicker(
                  context: context,
                  initialTime: selectedTime ?? TimeOfDay.now(),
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

                if (pickedTime != null) {
                  setSheetState(() {
                    selectedDate = pickedDate;
                    selectedTime = pickedTime;
                  });
                }
              }
            }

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
                      isEditing ? 'Edit Task' : 'Add New Task',
                      style: GoogleFonts.outfit(
                        fontSize: 20,
                        fontWeight: FontWeight.w700,
                        color: AppColors.textPrimary,
                      ),
                    ),
                    const SizedBox(height: 18),
                    _SheetLabel(label: 'Task name'),
                    const SizedBox(height: 8),
                    _SheetField(
                      child: TextField(
                        controller: nameController,
                        style: const TextStyle(color: AppColors.textPrimary),
                        decoration: const InputDecoration(
                          hintText: 'Enter task name',
                          border: InputBorder.none,
                          hintStyle: TextStyle(color: AppColors.textMuted),
                        ),
                      ),
                    ),
                    const SizedBox(height: 14),
                    _SheetLabel(label: 'Due date & time'),
                    const SizedBox(height: 8),
                    _SheetField(
                      child: InkWell(
                        onTap: pickDateTime,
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
                              Text(
                                selectedDate == null || selectedTime == null
                                    ? 'Select a due date & time'
                                    : '${_formatDate(selectedDate!)} ${selectedTime!.format(context)}',
                                style: TextStyle(
                                  color: selectedDate == null
                                      ? AppColors.textMuted
                                      : AppColors.textPrimary,
                                ),
                              ),
                            ],
                          ),
                        ),
                      ),
                    ),
                    const SizedBox(height: 14),
                    _SheetLabel(label: 'Priority'),
                    const SizedBox(height: 8),
                    _SheetField(
                      child: DropdownButtonHideUnderline(
                        child: DropdownButton<String>(
                          value: selectedPriority,
                          dropdownColor: AppColors.bgPanel,
                          style: const TextStyle(color: AppColors.textPrimary),
                          isExpanded: true,
                          items: const [
                            DropdownMenuItem(
                              value: 'High',
                              child: Text('High'),
                            ),
                            DropdownMenuItem(
                              value: 'Medium',
                              child: Text('Medium'),
                            ),
                            DropdownMenuItem(value: 'Low', child: Text('Low')),
                          ],
                          onChanged: (value) {
                            if (value == null) {
                              return;
                            }
                            setSheetState(() {
                              selectedPriority = value;
                            });
                          },
                        ),
                      ),
                    ),
                    const SizedBox(height: 14),
                    _SheetLabel(label: 'Notes'),
                    const SizedBox(height: 8),
                    _SheetField(
                      child: TextField(
                        controller: notesController,
                        maxLines: 4,
                        style: const TextStyle(color: AppColors.textPrimary),
                        decoration: const InputDecoration(
                          hintText: 'Add extra context for this task',
                          border: InputBorder.none,
                          hintStyle: TextStyle(color: AppColors.textMuted),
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
                              side: const BorderSide(
                                color: AppColors.borderSoft,
                              ),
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
                              if (trimmedName.isEmpty) {
                                return;
                              }

                              DateTime? finalDue;
                              if (selectedDate != null &&
                                  selectedTime != null) {
                                finalDue = DateTime(
                                  selectedDate!.year,
                                  selectedDate!.month,
                                  selectedDate!.day,
                                  selectedTime!.hour,
                                  selectedTime!.minute,
                                );
                              }

                              if (isEditing) {
                                context.read<FarmState>().updateTask(
                                  FarmTaskItem(
                                    id: existing.id,
                                    title: trimmedName,
                                    description: notesController.text.trim(),
                                    priority: selectedPriority,
                                    status: existing.status,
                                    dueAt: finalDue,
                                    createdAt: existing.createdAt,
                                  ),
                                );
                              } else {
                                context.read<FarmState>().addTask(
                                  title: trimmedName,
                                  description: notesController.text.trim(),
                                  priority: selectedPriority,
                                  dueAt: finalDue,
                                );
                              }

                              if (!isEditing &&
                                  finalDue != null &&
                                  finalDue.isAfter(DateTime.now())) {
                                LocalNotificationService.scheduleNotification(
                                  id:
                                      DateTime.now().millisecondsSinceEpoch %
                                      1000000000,
                                  title: 'Upcoming Task: $trimmedName',
                                  body: notesController.text.trim().isEmpty
                                      ? 'Check your tasks for details.'
                                      : notesController.text.trim(),
                                  scheduledDate: finalDue,
                                );
                              }

                              Navigator.of(context).pop();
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
      },
    );
  }

  void _toggleTask(FarmTaskItem task) {
    final updatedStatus = task.status == 'DONE' ? 'TODO' : 'DONE';
    context.read<FarmState>().updateTaskStatus(task.id, updatedStatus);

    if (updatedStatus == 'DONE') {
      showAppToast(context, 'Task marked as complete!');
    }
  }

  @override
  Widget build(BuildContext context) {
    final farmState = context.watch<FarmState>();
    final tasks = _filteredTasks;

    return Column(
      children: [
        LayoutBuilder(
          builder: (context, constraints) {
            final narrow = constraints.maxWidth < 820;

            return Wrap(
              spacing: 10,
              runSpacing: 10,
              crossAxisAlignment: WrapCrossAlignment.center,
              alignment: WrapAlignment.spaceBetween,
              children: [
                Wrap(
                  spacing: 10,
                  runSpacing: 10,
                  children: ['All', 'Pending', 'Done', 'Overdue']
                      .map(
                        (filter) => _FilterChipPlaceholder(
                          filter: filter,
                          isActive: _activeFilter == filter,
                          onTap: () {
                            setState(() {
                              _activeFilter = filter;
                            });
                          },
                        ),
                      )
                      .toList(),
                ),
                if (narrow)
                  SizedBox(
                    width: double.infinity,
                    child: Align(
                      alignment: Alignment.centerRight,
                      child: _AddTaskButton(onPressed: () => _openTaskSheet()),
                    ),
                  )
                else if (tasks.isEmpty && !farmState.isLoading)
                  Padding(
                    padding: const EdgeInsets.only(top: 60),
                    child: _AddTaskButton(onPressed: () => _openTaskSheet()),
                  )
                else if (tasks.isNotEmpty)
                  _AddTaskButton(onPressed: () => _openTaskSheet()),
                if (farmState.isLoading)
                  const Center(child: CircularProgressIndicator()),
              ],
            );
          },
        ),
        const SizedBox(height: 16),
        ListView.separated(
          shrinkWrap: true,
          physics: const NeverScrollableScrollPhysics(),
          itemCount: tasks.length,
          separatorBuilder: (_, index) => const SizedBox(height: 12),
          itemBuilder: (context, index) {
            final task = tasks[index];
            return _TaskCard(
              task: task,
              isChecked: task.status == 'DONE',
              onToggle: () => _toggleTask(task),
              onEdit: () => _openTaskSheet(existing: task),
              onDelete: () {
                context.read<FarmState>().deleteTask(task.id);
                showAppToast(context, 'Task deleted.');
              },
            );
          },
        ),
        const SizedBox(height: 16),
      ],
    );
  }
}

class _FilterChipPlaceholder extends StatelessWidget {
  const _FilterChipPlaceholder({
    required this.filter,
    required this.isActive,
    required this.onTap,
  });

  final String filter;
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
          filter,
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

class _AddTaskButton extends StatelessWidget {
  const _AddTaskButton({required this.onPressed});

  final VoidCallback onPressed;

  @override
  Widget build(BuildContext context) {
    return ElevatedButton.icon(
      onPressed: onPressed,
      icon: const Icon(Icons.add_rounded, size: 18),
      label: const Text('Add Task'),
      style: ElevatedButton.styleFrom(
        backgroundColor: AppColors.accentPrimary,
        foregroundColor: AppColors.bgDeep,
        padding: const EdgeInsets.symmetric(horizontal: 18, vertical: 14),
        shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(16)),
      ),
    );
  }
}

class _TaskCard extends StatelessWidget {
  const _TaskCard({
    required this.task,
    required this.isChecked,
    required this.onToggle,
    required this.onEdit,
    required this.onDelete,
  });

  final FarmTaskItem task;
  final bool isChecked;
  final VoidCallback onToggle;
  final VoidCallback onEdit;
  final VoidCallback onDelete;

  @override
  Widget build(BuildContext context) {
    final badge = _statusBadge(task);

    String dueText = 'No due date set';
    if (task.dueAt != null) {
      dueText =
          '${_formatDate(task.dueAt!)} ${TimeOfDay.fromDateTime(task.dueAt!).format(context)}';
    }

    return GlassCard(
      padding: EdgeInsets.zero,
      child: ClipRRect(
        borderRadius: BorderRadius.circular(20),
        child: IntrinsicHeight(
          child: Row(
            children: [
              Container(width: 3, color: _priorityColor(task.priority)),
              Expanded(
                child: Padding(
                  padding: const EdgeInsets.symmetric(
                    horizontal: 18,
                    vertical: 16,
                  ),
                  child: Row(
                    children: [
                      GestureDetector(
                        onTap: onToggle,
                        child: _TaskCheckbox(isChecked: isChecked),
                      ),
                      const SizedBox(width: 14),
                      Expanded(
                        child: Column(
                          crossAxisAlignment: CrossAxisAlignment.start,
                          children: [
                            Text(
                              task.title,
                              style: GoogleFonts.outfit(
                                fontSize: 14,
                                fontWeight: FontWeight.w700,
                                color: task.status == 'DONE'
                                    ? AppColors.textMuted
                                    : AppColors.textPrimary,
                                decoration: task.status == 'DONE'
                                    ? TextDecoration.lineThrough
                                    : TextDecoration.none,
                              ),
                            ),
                            const SizedBox(height: 6),
                            Text(
                              task.description.isEmpty
                                  ? 'Task details'
                                  : task.description,
                              style: const TextStyle(
                                fontSize: 12,
                                color: AppColors.textMuted,
                              ),
                            ),
                            const SizedBox(height: 8),
                            Row(
                              children: [
                                const Icon(
                                  Icons.schedule_rounded,
                                  size: 14,
                                  color: AppColors.textMuted,
                                ),
                                const SizedBox(width: 6),
                                Text(
                                  dueText,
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
                      const SizedBox(width: 12),
                      badge,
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
                                  'Edit Task',
                                  style: TextStyle(
                                    color: AppColors.textPrimary,
                                  ),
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
                                  'Delete Task',
                                  style: TextStyle(color: Color(0xFFF6C078)),
                                ),
                              ],
                            ),
                          ),
                        ],
                      ),
                    ],
                  ),
                ),
              ),
            ],
          ),
        ),
      ),
    );
  }

  Widget _statusBadge(FarmTaskItem task) {
    if (task.status == 'DONE') {
      return _StatusBadge(
        label: 'Done',
        background: AppColors.accentPrimary.withValues(alpha: 0.18),
        foreground: AppColors.accentPrimary,
      );
    } else if (task.dueAt != null && task.dueAt!.isBefore(DateTime.now())) {
      return _StatusBadge(
        label: 'Overdue !',
        background: AppColors.accentStrong.withValues(alpha: 0.28),
        foreground: const Color(0xFFF6C078),
      );
    } else {
      return _StatusBadge(
        label: 'Pending',
        background: Colors.white.withValues(alpha: 0.08),
        foreground: AppColors.textSecondary,
      );
    }
  }
}

class _TaskCheckbox extends StatelessWidget {
  const _TaskCheckbox({required this.isChecked});

  final bool isChecked;

  @override
  Widget build(BuildContext context) {
    return AnimatedContainer(
      duration: const Duration(milliseconds: 180),
      width: 24,
      height: 24,
      decoration: BoxDecoration(
        shape: BoxShape.circle,
        color: isChecked ? AppColors.accentPrimary : Colors.transparent,
        border: Border.all(
          color: isChecked ? AppColors.accentPrimary : AppColors.borderSoft,
          width: 2,
        ),
      ),
      child: isChecked
          ? const Icon(Icons.check_rounded, size: 14, color: AppColors.bgDeep)
          : null,
    );
  }
}

class _StatusBadge extends StatelessWidget {
  const _StatusBadge({
    required this.label,
    required this.background,
    required this.foreground,
  });

  final String label;
  final Color background;
  final Color foreground;

  @override
  Widget build(BuildContext context) {
    return Container(
      padding: const EdgeInsets.symmetric(horizontal: 12, vertical: 8),
      decoration: BoxDecoration(
        color: background,
        borderRadius: BorderRadius.circular(999),
        border: Border.all(color: AppColors.borderSoft),
      ),
      child: Text(
        label,
        style: TextStyle(
          fontSize: 11,
          fontWeight: FontWeight.w700,
          color: foreground,
        ),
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

Color _priorityColor(String priority) {
  switch (priority) {
    case 'High':
      return const Color(0xFFF6C078);
    case 'Low':
      return const Color(0xFF7BECAE);
    case 'Medium':
    default:
      return AppColors.accentPrimary;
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
