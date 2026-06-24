import 'package:flutter/material.dart';
import 'package:google_fonts/google_fonts.dart';

import '../theme/app_colors.dart';
import '../utils/toast.dart';
import '../widgets/glass_card.dart';

class TasksScreen extends StatefulWidget {
  const TasksScreen({super.key});

  @override
  State<TasksScreen> createState() => _TasksScreenState();
}

class _TasksScreenState extends State<TasksScreen> {
  String _activeFilter = 'All';

  final List<_TaskItem> _tasks = [
    _TaskItem(
      name: 'Water all substrate bags',
      detail: '4 subtasks',
      dueText: '08:00 AM',
      status: _TaskStatus.pending,
      priorityColor: AppColors.accentPrimary,
    ),
    _TaskItem(
      name: 'Check ventilation & humidity',
      detail: '2 subtasks',
      dueText: 'Yesterday 06:00 PM',
      status: _TaskStatus.overdue,
      priorityColor: const Color(0xFFF6C078),
    ),
    _TaskItem(
      name: 'Harvest Oyster mushrooms Bay A3',
      detail: 'Bay A3 ready for morning collection',
      dueText: '10:00 AM',
      status: _TaskStatus.pending,
      priorityColor: AppColors.accentMid,
    ),
    _TaskItem(
      name: 'Apply fertilizer to Shiitake logs',
      detail: 'Nutrition cycle completed for row C',
      dueText: 'Completed 09:15 AM',
      status: _TaskStatus.done,
      priorityColor: AppColors.accentPrimary,
    ),
    _TaskItem(
      name: 'Prepare shipping batch for Neluwa',
      detail: 'Label crates and chill before dispatch',
      dueText: '02:00 PM',
      status: _TaskStatus.pending,
      priorityColor: const Color(0xFF7BECAE),
    ),
  ];

  List<_TaskItem> get _filteredTasks {
    switch (_activeFilter) {
      case 'Pending':
        return _tasks.where((task) => task.status == _TaskStatus.pending).toList();
      case 'Done':
        return _tasks.where((task) => task.status == _TaskStatus.done).toList();
      case 'Overdue':
        return _tasks.where((task) => task.status == _TaskStatus.overdue).toList();
      case 'All':
      default:
        return _tasks;
    }
  }

  Future<void> _openAddTaskSheet() async {
    final nameController = TextEditingController();
    final notesController = TextEditingController();
    DateTime? selectedDate;
    String selectedPriority = 'Medium';

    final createdTask = await showModalBottomSheet<_TaskItem>(
      context: context,
      isScrollControlled: true,
      backgroundColor: Colors.transparent,
      builder: (context) {
        return StatefulBuilder(
          builder: (context, setSheetState) {
            Future<void> pickDate() async {
              final now = DateTime.now();
              final picked = await showDatePicker(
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

              if (picked != null) {
                setSheetState(() {
                  selectedDate = picked;
                });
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
                      'Add New Task',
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
                    _SheetLabel(label: 'Due date'),
                    const SizedBox(height: 8),
                    _SheetField(
                      child: InkWell(
                        onTap: pickDate,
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
                                selectedDate == null
                                    ? 'Select a due date'
                                    : _formatDate(selectedDate!),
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
                            DropdownMenuItem(value: 'High', child: Text('High')),
                            DropdownMenuItem(value: 'Medium', child: Text('Medium')),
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
                              if (trimmedName.isEmpty) {
                                return;
                              }

                              Navigator.of(context).pop(
                                _TaskItem(
                                  name: trimmedName,
                                  detail: notesController.text.trim().isEmpty
                                      ? '$selectedPriority priority task'
                                      : notesController.text.trim(),
                                  dueText: selectedDate == null
                                      ? 'No due date set'
                                      : _formatDate(selectedDate!),
                                  status: _TaskStatus.pending,
                                  priorityColor: _priorityColor(selectedPriority),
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
      },
    );

    if (!mounted || createdTask == null) {
      return;
    }

    setState(() {
      _tasks.insert(0, createdTask);
      _activeFilter = 'All';
    });
  }

  void _toggleTask(_TaskItem task) {
    final index = _tasks.indexOf(task);
    if (index == -1) {
      return;
    }

    final updatedStatus =
        task.status == _TaskStatus.done ? _TaskStatus.pending : _TaskStatus.done;
    final updatedDueText =
        updatedStatus == _TaskStatus.done ? 'Completed 09:15 AM' : task.originalDueText;

    setState(() {
      _tasks[index] = task.copyWith(
        status: updatedStatus,
        dueText: updatedDueText,
      );
    });

    if (updatedStatus == _TaskStatus.done) {
      showAppToast(context, 'Task marked as complete!');
    }
  }

  @override
  Widget build(BuildContext context) {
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
                      child: _AddTaskButton(onPressed: _openAddTaskSheet),
                    ),
                  )
                else
                  _AddTaskButton(onPressed: _openAddTaskSheet),
              ],
            );
          },
        ),
        const SizedBox(height: 16),
        Expanded(
          child: ListView.separated(
            itemCount: tasks.length,
            separatorBuilder: (_, index) => const SizedBox(height: 12),
            itemBuilder: (context, index) {
              final task = tasks[index];
              return _TaskCard(
                task: task,
                isChecked: task.status == _TaskStatus.done,
                onToggle: () => _toggleTask(task),
              );
            },
          ),
        ),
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
        shape: RoundedRectangleBorder(
          borderRadius: BorderRadius.circular(16),
        ),
      ),
    );
  }
}

class _TaskCard extends StatelessWidget {
  const _TaskCard({
    required this.task,
    required this.isChecked,
    required this.onToggle,
  });

  final _TaskItem task;
  final bool isChecked;
  final VoidCallback onToggle;

  @override
  Widget build(BuildContext context) {
    final badge = _statusBadge(task.status);

    return GlassCard(
      padding: EdgeInsets.zero,
      child: ClipRRect(
        borderRadius: BorderRadius.circular(20),
        child: IntrinsicHeight(
          child: Row(
            children: [
              Container(
                width: 3,
                color: task.priorityColor,
              ),
              Expanded(
                child: Padding(
                  padding: const EdgeInsets.symmetric(horizontal: 18, vertical: 16),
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
                              task.name,
                              style: GoogleFonts.outfit(
                                fontSize: 14,
                                fontWeight: FontWeight.w700,
                                color: task.status == _TaskStatus.done
                                    ? AppColors.textMuted
                                    : AppColors.textPrimary,
                                decoration: task.status == _TaskStatus.done
                                    ? TextDecoration.lineThrough
                                    : TextDecoration.none,
                              ),
                            ),
                            const SizedBox(height: 6),
                            Text(
                              task.detail,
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
                                  task.dueText,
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

  Widget _statusBadge(_TaskStatus status) {
    switch (status) {
      case _TaskStatus.done:
        return _StatusBadge(
          label: 'Done',
          background: AppColors.accentPrimary.withValues(alpha: 0.18),
          foreground: AppColors.accentPrimary,
        );
      case _TaskStatus.overdue:
        return _StatusBadge(
          label: 'Overdue !',
          background: AppColors.accentStrong.withValues(alpha: 0.28),
          foreground: const Color(0xFFF6C078),
        );
      case _TaskStatus.pending:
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
          ? const Icon(
              Icons.check_rounded,
              size: 14,
              color: AppColors.bgDeep,
            )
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

enum _TaskStatus { pending, overdue, done }

class _TaskItem {
  const _TaskItem({
    required this.name,
    required this.detail,
    required this.dueText,
    required this.status,
    required this.priorityColor,
    String? originalDueText,
  }) : originalDueText = originalDueText ?? dueText;

  final String name;
  final String detail;
  final String dueText;
  final String originalDueText;
  final _TaskStatus status;
  final Color priorityColor;

  _TaskItem copyWith({
    String? name,
    String? detail,
    String? dueText,
    _TaskStatus? status,
    Color? priorityColor,
  }) {
    return _TaskItem(
      name: name ?? this.name,
      detail: detail ?? this.detail,
      dueText: dueText ?? this.dueText,
      originalDueText: originalDueText,
      status: status ?? this.status,
      priorityColor: priorityColor ?? this.priorityColor,
    );
  }
}
