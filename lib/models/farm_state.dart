import 'package:flutter/foundation.dart';

enum CultivationCycleStatus { planning, active, harvesting, completed }

class DistrictDemand {
  const DistrictDemand({required this.name, required this.dailyDemandKg});

  final String name;
  final double dailyDemandKg;
}

class MushroomSpecies {
  const MushroomSpecies({
    required this.name,
    required this.growthDays,
    required this.notes,
  });

  final String name;
  final int growthDays;
  final String notes;
}

class CultivationCycle {
  const CultivationCycle({
    required this.id,
    required this.name,
    required this.species,
    required this.district,
    required this.startDate,
    required this.expectedHarvestDate,
    required this.bagCount,
    required this.status,
    required this.notes,
  });

  final String id;
  final String name;
  final String species;
  final String district;
  final DateTime startDate;
  final DateTime expectedHarvestDate;
  final int bagCount;
  final CultivationCycleStatus status;
  final String notes;
}

class Shop {
  const Shop({
    required this.id,
    required this.name,
    required this.district,
    required this.contact,
    required this.address,
    required this.notes,
  });

  final String id;
  final String name;
  final String district;
  final String contact;
  final String address;
  final String notes;
}

class DeliveryRoute {
  const DeliveryRoute({
    required this.id,
    required this.shopName,
    required this.district,
    required this.description,
    required this.distanceKm,
    required this.deliveryKg,
    required this.status,
  });

  final String id;
  final String shopName;
  final String district;
  final String description;
  final double distanceKm;
  final double deliveryKg;
  final String status;
}

class DailySummary {
  const DailySummary({
    required this.id,
    required this.date,
    required this.harvestKg,
    required this.soldKg,
    required this.wasteKg,
    required this.completedTasks,
    required this.notes,
  });

  final String id;
  final DateTime date;
  final double harvestKg;
  final double soldKg;
  final double wasteKg;
  final int completedTasks;
  final String notes;
}

class AppNotification {
  const AppNotification({
    required this.id,
    required this.title,
    required this.message,
    required this.createdAt,
    this.isRead = false,
  });

  final String id;
  final String title;
  final String message;
  final DateTime createdAt;
  final bool isRead;

  AppNotification copyWith({bool? isRead}) {
    return AppNotification(
      id: id,
      title: title,
      message: message,
      createdAt: createdAt,
      isRead: isRead ?? this.isRead,
    );
  }
}

class AppSettings {
  const AppSettings({
    required this.farmName,
    required this.managerName,
    required this.defaultDistrict,
    required this.dailySummaryEnabled,
    required this.lowStockAlertsEnabled,
    required this.cycleAlertsEnabled,
  });

  final String farmName;
  final String managerName;
  final String defaultDistrict;
  final bool dailySummaryEnabled;
  final bool lowStockAlertsEnabled;
  final bool cycleAlertsEnabled;

  AppSettings copyWith({
    String? farmName,
    String? managerName,
    String? defaultDistrict,
    bool? dailySummaryEnabled,
    bool? lowStockAlertsEnabled,
    bool? cycleAlertsEnabled,
  }) {
    return AppSettings(
      farmName: farmName ?? this.farmName,
      managerName: managerName ?? this.managerName,
      defaultDistrict: defaultDistrict ?? this.defaultDistrict,
      dailySummaryEnabled: dailySummaryEnabled ?? this.dailySummaryEnabled,
      lowStockAlertsEnabled:
          lowStockAlertsEnabled ?? this.lowStockAlertsEnabled,
      cycleAlertsEnabled: cycleAlertsEnabled ?? this.cycleAlertsEnabled,
    );
  }
}

class FarmState extends ChangeNotifier {
  final List<DistrictDemand> _districts = [
    const DistrictDemand(name: 'Neluwa', dailyDemandKg: 95),
    const DistrictDemand(name: 'Pelawatta', dailyDemandKg: 77),
    const DistrictDemand(name: 'Thawalama', dailyDemandKg: 60),
    const DistrictDemand(name: 'Baddegama', dailyDemandKg: 48),
    const DistrictDemand(name: 'Elpitiya', dailyDemandKg: 32),
    const DistrictDemand(name: 'Hikkaduwa', dailyDemandKg: 21),
  ];

  final List<MushroomSpecies> _species = [
    const MushroomSpecies(
      name: 'Oyster',
      growthDays: 28,
      notes: 'Fast cycle and strong market demand.',
    ),
    const MushroomSpecies(
      name: 'Shiitake',
      growthDays: 45,
      notes: 'Premium variety for steady buyers.',
    ),
    const MushroomSpecies(
      name: 'Button',
      growthDays: 35,
      notes: 'Reliable everyday production.',
    ),
    const MushroomSpecies(
      name: 'Enoki',
      growthDays: 30,
      notes: 'Best for cooler grow rooms.',
    ),
  ];

  final List<CultivationCycle> _cycles = [
    CultivationCycle(
      id: 'cycle-1',
      name: 'Bay A3 Oyster Batch',
      species: 'Oyster',
      district: 'Neluwa',
      startDate: DateTime(2026, 6, 1),
      expectedHarvestDate: DateTime(2026, 6, 29),
      bagCount: 320,
      status: CultivationCycleStatus.active,
      notes: 'Maintain humidity above 82%.',
    ),
    CultivationCycle(
      id: 'cycle-2',
      name: 'Log Row C Shiitake',
      species: 'Shiitake',
      district: 'Pelawatta',
      startDate: DateTime(2026, 5, 18),
      expectedHarvestDate: DateTime(2026, 7, 2),
      bagCount: 140,
      status: CultivationCycleStatus.harvesting,
      notes: 'Harvest every morning this week.',
    ),
  ];

  final List<Shop> _shops = [
    const Shop(
      id: 'shop-1',
      name: 'Neluwa Market',
      district: 'Neluwa',
      contact: '077 123 4567',
      address: 'Main market road, Neluwa',
      notes: 'Prefers morning oyster deliveries.',
    ),
    const Shop(
      id: 'shop-2',
      name: 'Pelawatta Hub',
      district: 'Pelawatta',
      contact: '077 765 4321',
      address: 'Pelawatta junction',
      notes: 'Bulk buyer for mixed varieties.',
    ),
    const Shop(
      id: 'shop-3',
      name: 'Thawalama Fresh',
      district: 'Thawalama',
      contact: '071 222 3344',
      address: 'Thawalama town',
      notes: 'Needs chilled crates.',
    ),
  ];

  final List<DeliveryRoute> _deliveryRoutes = [
    const DeliveryRoute(
      id: 'route-1',
      shopName: 'Neluwa Market',
      district: 'Neluwa',
      description: 'Direct route',
      distanceKm: 8.2,
      deliveryKg: 85,
      status: 'Morning delivery',
    ),
    const DeliveryRoute(
      id: 'route-2',
      shopName: 'Pelawatta Hub',
      district: 'Pelawatta',
      description: 'Via Baddegama',
      distanceKm: 14.5,
      deliveryKg: 50,
      status: 'Packed',
    ),
    const DeliveryRoute(
      id: 'route-3',
      shopName: 'Thawalama Fresh',
      district: 'Thawalama',
      description: 'Morning delivery',
      distanceKm: 11.8,
      deliveryKg: 36,
      status: 'Scheduled',
    ),
  ];

  final List<DailySummary> _dailySummaries = [
    DailySummary(
      id: 'summary-1',
      date: DateTime(2026, 6, 24),
      harvestKg: 248,
      soldKg: 220,
      wasteKg: 6,
      completedTasks: 7,
      notes: 'Oyster output was strong; substrate stock needs reorder.',
    ),
    DailySummary(
      id: 'summary-2',
      date: DateTime(2026, 6, 23),
      harvestKg: 228,
      soldKg: 205,
      wasteKg: 8,
      completedTasks: 6,
      notes: 'Demand rose in Neluwa and Pelawatta.',
    ),
  ];

  final List<AppNotification> _notifications = [
    AppNotification(
      id: 'note-1',
      title: 'Ventilation check overdue',
      message: 'Bay A3 needs ventilation and humidity inspection.',
      createdAt: DateTime(2026, 6, 24, 8, 30),
    ),
    AppNotification(
      id: 'note-2',
      title: 'Substrate stock low',
      message: 'Sawdust stock is below the configured alert level.',
      createdAt: DateTime(2026, 6, 24, 7, 15),
    ),
  ];

  AppSettings _settings = const AppSettings(
    farmName: 'MycoTech Farm',
    managerName: 'Harith Malan',
    defaultDistrict: 'Galle',
    dailySummaryEnabled: true,
    lowStockAlertsEnabled: true,
    cycleAlertsEnabled: true,
  );

  List<DistrictDemand> get districts => List.unmodifiable(_districts);
  List<MushroomSpecies> get species => List.unmodifiable(_species);
  List<CultivationCycle> get cycles => List.unmodifiable(_cycles);
  List<Shop> get shops => List.unmodifiable(_shops);
  List<DeliveryRoute> get deliveryRoutes => List.unmodifiable(_deliveryRoutes);
  List<DailySummary> get dailySummaries => List.unmodifiable(_dailySummaries);
  List<AppNotification> get notifications => List.unmodifiable(_notifications);
  AppSettings get settings => _settings;

  int get unreadNotificationCount =>
      _notifications.where((notification) => !notification.isRead).length;

  void addDistrict(String name, double dailyDemandKg) {
    final trimmedName = name.trim();
    if (trimmedName.isEmpty) {
      return;
    }

    _districts.add(
      DistrictDemand(name: trimmedName, dailyDemandKg: dailyDemandKg),
    );
    _addNotification(
      title: 'District added',
      message: '$trimmedName is now available for demand and cycles.',
    );
    notifyListeners();
  }

  void deleteDistrict(String name) {
    if (_districts.length <= 1) {
      return;
    }

    _districts.removeWhere((district) => district.name == name);
    _cycles.removeWhere((cycle) => cycle.district == name);
    _addNotification(
      title: 'District removed',
      message: '$name and related cultivation cycles were removed.',
    );
    notifyListeners();
  }

  void addSpecies(String name, int growthDays, String notes) {
    final trimmedName = name.trim();
    if (trimmedName.isEmpty) {
      return;
    }

    _species.add(
      MushroomSpecies(
        name: trimmedName,
        growthDays: growthDays,
        notes: notes.trim().isEmpty ? 'No notes added.' : notes.trim(),
      ),
    );
    _addNotification(
      title: 'Species added',
      message: '$trimmedName can now be used in cultivation cycles.',
    );
    notifyListeners();
  }

  void deleteSpecies(String name) {
    if (_species.length <= 1) {
      return;
    }

    _species.removeWhere((item) => item.name == name);
    _cycles.removeWhere((cycle) => cycle.species == name);
    _addNotification(
      title: 'Species removed',
      message: '$name and related cultivation cycles were removed.',
    );
    notifyListeners();
  }

  void addCultivationCycle({
    required String name,
    required String species,
    required String district,
    required DateTime startDate,
    required DateTime expectedHarvestDate,
    required int bagCount,
    required String notes,
  }) {
    final trimmedName = name.trim();
    if (trimmedName.isEmpty) {
      return;
    }

    _cycles.insert(
      0,
      CultivationCycle(
        id: DateTime.now().microsecondsSinceEpoch.toString(),
        name: trimmedName,
        species: species,
        district: district,
        startDate: startDate,
        expectedHarvestDate: expectedHarvestDate,
        bagCount: bagCount,
        status: CultivationCycleStatus.active,
        notes: notes.trim().isEmpty ? 'No notes added.' : notes.trim(),
      ),
    );
    _addNotification(
      title: 'Cultivation cycle added',
      message: '$trimmedName was added for $species in $district.',
    );
    notifyListeners();
  }

  void addShop({
    required String name,
    required String district,
    required String contact,
    required String address,
    required String notes,
  }) {
    final trimmedName = name.trim();
    if (trimmedName.isEmpty) {
      return;
    }

    _shops.insert(
      0,
      Shop(
        id: DateTime.now().microsecondsSinceEpoch.toString(),
        name: trimmedName,
        district: district,
        contact: contact.trim().isEmpty ? 'No contact added' : contact.trim(),
        address: address.trim().isEmpty ? 'No address added' : address.trim(),
        notes: notes.trim().isEmpty ? 'No notes added.' : notes.trim(),
      ),
    );
    _addNotification(
      title: 'Shop added',
      message: '$trimmedName is now available for delivery routes.',
    );
    notifyListeners();
  }

  void deleteShop(String id) {
    final index = _shops.indexWhere((item) => item.id == id);
    if (index == -1) {
      return;
    }

    final shop = _shops[index];
    _shops.removeAt(index);
    _deliveryRoutes.removeWhere((route) => route.shopName == shop.name);
    _addNotification(
      title: 'Shop removed',
      message: '${shop.name} and related routes were removed.',
    );
    notifyListeners();
  }

  void addDeliveryRoute({
    required String shopName,
    required String district,
    required String description,
    required double distanceKm,
    required double deliveryKg,
    required String status,
  }) {
    _deliveryRoutes.insert(
      0,
      DeliveryRoute(
        id: DateTime.now().microsecondsSinceEpoch.toString(),
        shopName: shopName,
        district: district,
        description: description.trim().isEmpty
            ? 'Direct route'
            : description.trim(),
        distanceKm: distanceKm,
        deliveryKg: deliveryKg,
        status: status.trim().isEmpty ? 'Scheduled' : status.trim(),
      ),
    );
    _addNotification(
      title: 'Delivery route added',
      message: '$shopName was added to today\'s delivery routes.',
    );
    notifyListeners();
  }

  void updateDeliveryRoute(DeliveryRoute route) {
    final routeIndex = _deliveryRoutes.indexWhere(
      (item) => item.id == route.id,
    );
    if (routeIndex == -1) {
      return;
    }

    _deliveryRoutes[routeIndex] = route;
    _addNotification(
      title: 'Delivery route updated',
      message: '${route.shopName} route details were changed.',
    );
    notifyListeners();
  }

  void deleteDeliveryRoute(String id) {
    final routeIndex = _deliveryRoutes.indexWhere((item) => item.id == id);
    if (routeIndex == -1) {
      return;
    }

    final route = _deliveryRoutes[routeIndex];
    _deliveryRoutes.removeAt(routeIndex);
    _addNotification(
      title: 'Delivery route deleted',
      message: '${route.shopName} was removed from today\'s routes.',
    );
    notifyListeners();
  }

  void addDailySummary({
    required DateTime date,
    required double harvestKg,
    required double soldKg,
    required double wasteKg,
    required int completedTasks,
    required String notes,
  }) {
    _dailySummaries.insert(
      0,
      DailySummary(
        id: DateTime.now().microsecondsSinceEpoch.toString(),
        date: date,
        harvestKg: harvestKg,
        soldKg: soldKg,
        wasteKg: wasteKg,
        completedTasks: completedTasks,
        notes: notes.trim().isEmpty ? 'No notes added.' : notes.trim(),
      ),
    );
    _addNotification(
      title: 'Daily summary added',
      message:
          'Production data for ${date.day}/${date.month}/${date.year} was saved.',
    );
    notifyListeners();
  }

  void updateSettings(AppSettings settings) {
    _settings = settings;
    _addNotification(
      title: 'Settings updated',
      message: 'Farm preferences were saved.',
    );
    notifyListeners();
  }

  void markNotificationRead(String id) {
    final index = _notifications.indexWhere(
      (notification) => notification.id == id,
    );
    if (index == -1) {
      return;
    }

    _notifications[index] = _notifications[index].copyWith(isRead: true);
    notifyListeners();
  }

  void markAllNotificationsRead() {
    for (var index = 0; index < _notifications.length; index += 1) {
      _notifications[index] = _notifications[index].copyWith(isRead: true);
    }
    notifyListeners();
  }

  void _addNotification({required String title, required String message}) {
    _notifications.insert(
      0,
      AppNotification(
        id: DateTime.now().microsecondsSinceEpoch.toString(),
        title: title,
        message: message,
        createdAt: DateTime.now(),
      ),
    );
  }
}
