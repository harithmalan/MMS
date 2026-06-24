import 'package:flutter/material.dart';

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
          const SizedBox(height: 24),
          Expanded(child: _buildActiveScreen()),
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
}
