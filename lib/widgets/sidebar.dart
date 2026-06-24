import 'package:flutter/material.dart';
import 'package:google_fonts/google_fonts.dart';

import '../theme/app_colors.dart';

class Sidebar extends StatelessWidget {
  const Sidebar({
    super.key,
    required this.currentScreen,
    required this.onNavigate,
  });

  final String currentScreen;
  final ValueChanged<String> onNavigate;

  @override
  Widget build(BuildContext context) {
    return Container(
      decoration: const BoxDecoration(
        gradient: LinearGradient(
          begin: Alignment.topCenter,
          end: Alignment.bottomCenter,
          colors: [Color(0xFF062917), Color(0xFF041A10)],
        ),
        border: Border(right: BorderSide(color: AppColors.borderSoft)),
      ),
      child: Column(
        children: [
          Padding(
            padding: const EdgeInsets.fromLTRB(20, 28, 20, 20),
            child: _SidebarLogo(),
          ),
          Expanded(
            child: SingleChildScrollView(
              padding: const EdgeInsets.symmetric(horizontal: 14),
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children:
                    const [
                      _SidebarSection(
                        label: 'OVERVIEW',
                        items: [
                          _NavItemData(
                            id: 'dashboard',
                            label: 'Dashboard',
                            icon: Icons.space_dashboard_rounded,
                          ),
                        ],
                      ),
                      _SidebarSection(
                        label: 'FARM MANAGEMENT',
                        items: [
                          _NavItemData(
                            id: 'tasks',
                            label: 'Tasks & Reminders',
                            icon: Icons.event_note_rounded,
                            badge: 3,
                          ),
                          _NavItemData(
                            id: 'cultivation',
                            label: 'Cultivation',
                            icon: Icons.eco_rounded,
                          ),
                          _NavItemData(
                            id: 'summary',
                            label: 'Daily Summary',
                            icon: Icons.summarize_rounded,
                          ),
                          _NavItemData(
                            id: 'inventory',
                            label: 'Inventory',
                            icon: Icons.inventory_2_rounded,
                            badge: 2,
                          ),
                        ],
                      ),
                      _SidebarSection(
                        label: 'AI FEATURES',
                        items: [
                          _NavItemData(
                            id: 'scanner',
                            label: 'AI Scanner',
                            icon: Icons.document_scanner_rounded,
                          ),
                          _NavItemData(
                            id: 'demand',
                            label: 'Demand Forecast',
                            icon: Icons.trending_up_rounded,
                          ),
                          _NavItemData(
                            id: 'distribution',
                            label: 'Distribution Map',
                            icon: Icons.map_rounded,
                          ),
                        ],
                      ),
                      _SidebarSection(
                        label: 'SYSTEM',
                        items: [
                          _NavItemData(
                            id: 'notifications',
                            label: 'Notifications',
                            icon: Icons.notifications_none_rounded,
                          ),
                          _NavItemData(
                            id: 'settings',
                            label: 'Settings',
                            icon: Icons.settings_outlined,
                          ),
                        ],
                      ),
                    ].map((section) {
                      return _ResolvedSidebarSection(
                        section: section,
                        currentScreen: currentScreen,
                        onNavigate: onNavigate,
                      );
                    }).toList(),
              ),
            ),
          ),
          Padding(
            padding: const EdgeInsets.fromLTRB(16, 12, 16, 18),
            child: _UserCard(),
          ),
        ],
      ),
    );
  }
}

class _SidebarLogo extends StatelessWidget {
  @override
  Widget build(BuildContext context) {
    return Row(
      children: [
        Container(
          width: 42,
          height: 42,
          decoration: BoxDecoration(
            borderRadius: BorderRadius.circular(12),
            gradient: const LinearGradient(
              begin: Alignment.topLeft,
              end: Alignment.bottomRight,
              colors: [AppColors.accentPrimary, AppColors.accentStrong],
            ),
          ),
          child: const Icon(Icons.spa, color: AppColors.bgDeep, size: 22),
        ),
        const SizedBox(width: 12),
        Expanded(
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              Text(
                'MycoTech',
                style: GoogleFonts.outfit(
                  fontSize: 18,
                  fontWeight: FontWeight.w700,
                  color: AppColors.textPrimary,
                ),
              ),
              const SizedBox(height: 2),
              Text(
                'FARM INTELLIGENCE',
                style: GoogleFonts.outfit(
                  fontSize: 10,
                  fontWeight: FontWeight.w600,
                  letterSpacing: 1.4,
                  color: AppColors.textMuted,
                ),
              ),
            ],
          ),
        ),
      ],
    );
  }
}

class _ResolvedSidebarSection extends StatelessWidget {
  const _ResolvedSidebarSection({
    required this.section,
    required this.currentScreen,
    required this.onNavigate,
  });

  final _SidebarSection section;
  final String currentScreen;
  final ValueChanged<String> onNavigate;

  @override
  Widget build(BuildContext context) {
    return Padding(
      padding: const EdgeInsets.only(bottom: 18),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Padding(
            padding: const EdgeInsets.fromLTRB(8, 0, 8, 8),
            child: Text(
              section.label,
              style: GoogleFonts.outfit(
                fontSize: 10,
                fontWeight: FontWeight.w600,
                letterSpacing: 1.4,
                color: AppColors.textMuted,
              ),
            ),
          ),
          for (final item in section.items)
            _SidebarNavItem(
              item: item,
              isActive: item.id == currentScreen,
              onTap: () => onNavigate(item.id),
            ),
        ],
      ),
    );
  }
}

class _SidebarNavItem extends StatelessWidget {
  const _SidebarNavItem({
    required this.item,
    required this.isActive,
    required this.onTap,
  });

  final _NavItemData item;
  final bool isActive;
  final VoidCallback onTap;

  @override
  Widget build(BuildContext context) {
    final activeColor = isActive
        ? AppColors.accentPrimary
        : AppColors.textSecondary;

    return Padding(
      padding: const EdgeInsets.symmetric(vertical: 3),
      child: Material(
        color: Colors.transparent,
        child: InkWell(
          borderRadius: BorderRadius.circular(16),
          overlayColor: WidgetStatePropertyAll(
            Colors.white.withValues(alpha: isActive ? 0.05 : 0.07),
          ),
          onTap: onTap,
          child: Container(
            height: 48,
            decoration: BoxDecoration(
              color: isActive
                  ? AppColors.accentPrimary.withValues(alpha: 0.18)
                  : Colors.transparent,
              borderRadius: BorderRadius.circular(16),
            ),
            child: Row(
              children: [
                AnimatedContainer(
                  duration: const Duration(milliseconds: 180),
                  curve: Curves.easeOut,
                  width: 3,
                  height: isActive ? 24 : 0,
                  decoration: BoxDecoration(
                    color: AppColors.accentPrimary,
                    borderRadius: BorderRadius.circular(999),
                  ),
                ),
                const SizedBox(width: 13),
                Icon(item.icon, size: 20, color: activeColor),
                const SizedBox(width: 12),
                Expanded(
                  child: Text(
                    item.label,
                    style: TextStyle(
                      fontSize: 14,
                      fontWeight: isActive ? FontWeight.w600 : FontWeight.w500,
                      color: activeColor,
                    ),
                  ),
                ),
                if (item.badge != null)
                  Container(
                    padding: const EdgeInsets.symmetric(
                      horizontal: 9,
                      vertical: 5,
                    ),
                    decoration: BoxDecoration(
                      color: isActive
                          ? AppColors.accentStrong.withValues(alpha: 0.9)
                          : AppColors.glass3,
                      borderRadius: BorderRadius.circular(999),
                      border: Border.all(color: AppColors.borderSoft),
                    ),
                    child: Text(
                      '${item.badge}',
                      style: TextStyle(
                        fontSize: 11,
                        fontWeight: FontWeight.w700,
                        color: isActive
                            ? AppColors.textPrimary
                            : AppColors.textSecondary,
                      ),
                    ),
                  ),
                const SizedBox(width: 12),
              ],
            ),
          ),
        ),
      ),
    );
  }
}

class _UserCard extends StatelessWidget {
  @override
  Widget build(BuildContext context) {
    return Container(
      padding: const EdgeInsets.all(14),
      decoration: BoxDecoration(
        color: AppColors.glass3,
        borderRadius: BorderRadius.circular(20),
        border: Border.all(color: AppColors.borderSoft),
      ),
      child: Row(
        children: [
          Container(
            width: 42,
            height: 42,
            decoration: const BoxDecoration(
              shape: BoxShape.circle,
              gradient: LinearGradient(
                begin: Alignment.topLeft,
                end: Alignment.bottomRight,
                colors: [AppColors.accentPrimary, AppColors.accentStrong],
              ),
            ),
            alignment: Alignment.center,
            child: Text(
              'HM',
              style: GoogleFonts.outfit(
                fontSize: 14,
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
                  'Harith Malan',
                  style: GoogleFonts.outfit(
                    fontSize: 14,
                    fontWeight: FontWeight.w600,
                    color: AppColors.textPrimary,
                  ),
                ),
                const SizedBox(height: 2),
                const Text(
                  'Farm Manager | Galle',
                  style: TextStyle(fontSize: 12, color: AppColors.textMuted),
                ),
              ],
            ),
          ),
          IconButton(
            onPressed: () {
              final sidebar = context.findAncestorWidgetOfExactType<Sidebar>();
              sidebar?.onNavigate('settings');
            },
            icon: const Icon(
              Icons.settings_outlined,
              size: 20,
              color: AppColors.textSecondary,
            ),
            splashRadius: 20,
            visualDensity: VisualDensity.compact,
          ),
        ],
      ),
    );
  }
}

class _SidebarSection {
  const _SidebarSection({required this.label, required this.items});

  final String label;
  final List<_NavItemData> items;
}

class _NavItemData {
  const _NavItemData({
    required this.id,
    required this.label,
    required this.icon,
    this.badge,
  });

  final String id;
  final String label;
  final IconData icon;
  final int? badge;
}
