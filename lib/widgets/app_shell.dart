import 'package:flutter/material.dart';
import 'package:provider/provider.dart';

import '../models/farm_state.dart';
import '../screens/cultivation_screen.dart';
import '../screens/daily_summary_screen.dart';
import '../screens/dashboard_screen.dart';
import '../screens/demand_screen.dart';
import '../screens/distribution_screen.dart';
import '../screens/inventory_screen.dart';
import '../screens/notifications_screen.dart';
import '../screens/scanner_screen.dart';
import '../screens/settings_screen.dart';
import '../screens/tasks_screen.dart';
import '../theme/app_colors.dart';
import 'sidebar.dart';
import 'top_header.dart';

class AppShell extends StatefulWidget {
  const AppShell({super.key});

  @override
  State<AppShell> createState() => _AppShellState();
}

class _AppShellState extends State<AppShell> {
  final GlobalKey<ScaffoldState> _scaffoldKey = GlobalKey<ScaffoldState>();
  String currentScreen = 'dashboard';

  @override
  void initState() {
    super.initState();
    WidgetsBinding.instance.addPostFrameCallback((_) {
      context.read<FarmState>().loadFromBackend();
    });
  }

  void _handleNavigate(String screen) {
    if (screen == currentScreen) {
      return;
    }

    setState(() {
      currentScreen = screen;
    });
  }

  String get _pageTitle => switch (currentScreen) {
    'cultivation' => 'Cultivation Cycles',
    'summary' => 'Daily Summaries',
    'tasks' => 'Tasks & Reminders',
    'inventory' => 'Inventory',
    'scanner' => 'AI Scanner',
    'demand' => 'Demand Forecast',
    'distribution' => 'Distribution Map',
    'notifications' => 'Notifications',
    'settings' => 'Settings',
    _ => 'Dashboard',
  };

  String get _pageBreadcrumb => switch (currentScreen) {
    'cultivation' => 'Farm Management / Cultivation',
    'summary' => 'Farm Management / Daily Summaries',
    'tasks' => 'Farm Management / Tasks',
    'inventory' => 'Farm Management / Inventory',
    'scanner' => 'AI Features / Scanner',
    'demand' => 'AI Features / Demand',
    'distribution' => 'AI Features / Distribution',
    'notifications' => 'System / Notifications',
    'settings' => 'System / Settings',
    _ => 'MycoTech / Overview',
  };

  Widget _buildActiveScreen() {
    switch (currentScreen) {
      case 'dashboard':
        return DashboardScreen(onNavigate: _handleNavigate);
      case 'cultivation':
        return const CultivationScreen();
      case 'summary':
        return const DailySummaryScreen();
      case 'tasks':
        return const TasksScreen();
      case 'inventory':
        return const InventoryScreen();
      case 'scanner':
        return const ScannerScreen();
      case 'demand':
        return const DemandScreen();
      case 'distribution':
        return const DistributionScreen();
      case 'notifications':
        return const NotificationsScreen();
      case 'settings':
        return const SettingsScreen();
      default:
        return DashboardScreen(onNavigate: _handleNavigate);
    }
  }

  @override
  Widget build(BuildContext context) {
    final isWide = MediaQuery.sizeOf(context).width > 900;
    final farmState = context.watch<FarmState>();
    final content = Padding(
      padding: EdgeInsets.fromLTRB(isWide ? 24 : 16, 18, isWide ? 24 : 16, 24),
      child: Column(
        children: [
          TopHeader(
            title: _pageTitle,
            breadcrumb: _pageBreadcrumb,
            onMenuPressed: isWide
                ? null
                : () => _scaffoldKey.currentState?.openDrawer(),
            onNotificationsPressed: () => _handleNavigate('notifications'),
            onSettingsPressed: () => _handleNavigate('settings'),
          ),
          if (farmState.pendingWriteCount > 0) ...[
            const SizedBox(height: 12),
            _PendingSyncBanner(
              count: farmState.pendingWriteCount,
              onSyncNow: farmState.retryPendingWrites,
            ),
          ],
          const SizedBox(height: 24),
          Expanded(
            child: SingleChildScrollView(
              child: _connectionGate(farmState) ?? _buildActiveScreen(),
            ),
          ),
        ],
      ),
    );

    return Scaffold(
      key: _scaffoldKey,
      backgroundColor: Colors.transparent,
      drawer: isWide
          ? null
          : Drawer(
              backgroundColor: Colors.transparent,
              shadowColor: Colors.transparent,
              width: 284,
              child: SafeArea(
                child: Sidebar(
                  currentScreen: currentScreen,
                  onNavigate: (screen) {
                    Navigator.of(context).pop();
                    _handleNavigate(screen);
                  },
                ),
              ),
            ),
      body: Container(
        decoration: const BoxDecoration(
          gradient: LinearGradient(
            begin: Alignment.topLeft,
            end: Alignment.bottomRight,
            colors: [Color(0xFF02110C), Color(0xFF062117), Color(0xFF02100B)],
          ),
        ),
        child: Stack(
          children: [
            Positioned(
              top: -120,
              left: -90,
              child: Container(
                width: 320,
                height: 320,
                decoration: const BoxDecoration(
                  shape: BoxShape.circle,
                  gradient: RadialGradient(
                    colors: [Color(0x3057D89A), Color(0x0057D89A)],
                  ),
                ),
              ),
            ),
            Positioned(
              bottom: -140,
              right: -80,
              child: Container(
                width: 280,
                height: 280,
                decoration: const BoxDecoration(
                  shape: BoxShape.circle,
                  gradient: RadialGradient(
                    colors: [Color(0x200F6949), Color(0x000F6949)],
                  ),
                ),
              ),
            ),
            SafeArea(
              child: isWide
                  ? Row(
                      children: [
                        SizedBox(
                          width: 260,
                          child: Sidebar(
                            currentScreen: currentScreen,
                            onNavigate: _handleNavigate,
                          ),
                        ),
                        Expanded(child: content),
                      ],
                    )
                  : content,
            ),
          ],
        ),
      ),
    );
  }

  Widget? _connectionGate(FarmState farmState) {
    if (farmState.isLoading && !farmState.hasLoadedCoreData) {
      return const Center(
        child: CircularProgressIndicator(color: AppColors.accentPrimary),
      );
    }

    if (farmState.errorMessage != null && !farmState.hasLoadedCoreData) {
      return Center(
        child: ConstrainedBox(
          constraints: const BoxConstraints(maxWidth: 560),
          child: Container(
            padding: const EdgeInsets.all(22),
            decoration: BoxDecoration(
              color: AppColors.glass1,
              borderRadius: BorderRadius.circular(18),
              border: Border.all(color: AppColors.borderSoft),
            ),
            child: Column(
              mainAxisSize: MainAxisSize.min,
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                const Text(
                  'Backend connection needed',
                  style: TextStyle(
                    color: AppColors.textPrimary,
                    fontSize: 18,
                    fontWeight: FontWeight.w700,
                  ),
                ),
                const SizedBox(height: 10),
                Text(
                  farmState.errorMessage!,
                  style: const TextStyle(color: AppColors.textSecondary),
                ),
                const SizedBox(height: 16),
                ElevatedButton.icon(
                  onPressed: farmState.loadFromBackend,
                  icon: const Icon(Icons.refresh_rounded),
                  label: const Text('Retry'),
                  style: ElevatedButton.styleFrom(
                    backgroundColor: AppColors.accentPrimary,
                    foregroundColor: AppColors.bgDeep,
                  ),
                ),
              ],
            ),
          ),
        ),
      );
    }

    return null;
  }
}

class _PendingSyncBanner extends StatelessWidget {
  const _PendingSyncBanner({required this.count, required this.onSyncNow});

  final int count;
  final Future<void> Function() onSyncNow;

  @override
  Widget build(BuildContext context) {
    return Container(
      width: double.infinity,
      padding: const EdgeInsets.symmetric(horizontal: 16, vertical: 10),
      decoration: BoxDecoration(
        color: const Color(0xFFF6C078).withValues(alpha: 0.12),
        borderRadius: BorderRadius.circular(12),
        border: Border.all(
          color: const Color(0xFFF6C078).withValues(alpha: 0.4),
        ),
      ),
      child: Row(
        children: [
          const Icon(
            Icons.cloud_off_rounded,
            size: 16,
            color: Color(0xFFF6C078),
          ),
          const SizedBox(width: 10),
          Expanded(
            child: Text(
              count == 1
                  ? '1 change waiting to sync'
                  : '$count changes waiting to sync',
              style: const TextStyle(fontSize: 12, color: Color(0xFFF6C078)),
            ),
          ),
          TextButton(
            onPressed: onSyncNow,
            style: TextButton.styleFrom(
              foregroundColor: const Color(0xFFF6C078),
            ),
            child: const Text('Sync now'),
          ),
        ],
      ),
    );
  }
}
