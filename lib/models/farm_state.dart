import 'dart:convert';

import 'package:flutter/foundation.dart';

import '../services/backend_api.dart';

enum CultivationCycleStatus { planning, active, harvesting, completed }

class DistrictDemand {
  const DistrictDemand({
    required this.name,
    required this.dailyDemandKg,
    this.backendId,
  });

  final String name;
  final double dailyDemandKg;
  final int? backendId;
}

class MushroomSpecies {
  const MushroomSpecies({
    required this.name,
    required this.growthDays,
    required this.notes,
    this.backendId,
  });

  final String name;
  final int growthDays;
  final String notes;
  final int? backendId;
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
    this.backendId,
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
  final int? backendId;
}

class Shop {
  const Shop({
    required this.id,
    required this.name,
    required this.district,
    required this.contact,
    required this.address,
    required this.notes,
    this.backendId,
  });

  final String id;
  final String name;
  final String district;
  final String contact;
  final String address;
  final String notes;
  final int? backendId;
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
    this.backendId,
  });

  final String id;
  final String shopName;
  final String district;
  final String description;
  final double distanceKm;
  final double deliveryKg;
  final String status;
  final int? backendId;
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
    this.backendId,
  });

  final String id;
  final DateTime date;
  final double harvestKg;
  final double soldKg;
  final double wasteKg;
  final int completedTasks;
  final String notes;
  final int? backendId;
}

class AppNotification {
  const AppNotification({
    required this.id,
    required this.title,
    required this.message,
    required this.createdAt,
    this.isRead = false,
    this.backendId,
  });

  final String id;
  final String title;
  final String message;
  final DateTime createdAt;
  final bool isRead;
  final int? backendId;

  AppNotification copyWith({bool? isRead}) {
    return AppNotification(
      id: id,
      title: title,
      message: message,
      createdAt: createdAt,
      isRead: isRead ?? this.isRead,
      backendId: backendId,
    );
  }
}

class InventoryStockItem {
  const InventoryStockItem({
    required this.id,
    required this.name,
    required this.quantity,
    required this.unit,
    required this.category,
    required this.reorderLevel,
    required this.active,
    this.backendId,
  });

  final String id;
  final String name;
  final double quantity;
  final String unit;
  final String category;
  final double reorderLevel;
  final bool active;
  final int? backendId;
}

class FarmTaskItem {
  const FarmTaskItem({
    required this.id,
    required this.title,
    required this.description,
    required this.priority,
    required this.status,
    required this.dueAt,
    this.backendId,
  });

  final String id;
  final String title;
  final String description;
  final String priority;
  final String status;
  final DateTime? dueAt;
  final int? backendId;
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
  FarmState({BackendApi? api}) : _api = api ?? BackendApi();

  final BackendApi _api;

  final List<DistrictDemand> _districts = [];
  final List<MushroomSpecies> _species = [];
  final List<CultivationCycle> _cycles = [];
  final List<Shop> _shops = [];
  final List<DeliveryRoute> _deliveryRoutes = [];
  final List<DailySummary> _dailySummaries = [];
  final List<AppNotification> _notifications = [];
  final List<InventoryStockItem> _inventoryItems = [];
  final List<FarmTaskItem> _tasks = [];

  Map<String, dynamic>? _farm;
  bool _isLoading = false;
  String? _errorMessage;

  AppSettings _settings = const AppSettings(
    farmName: 'MycoTech Farm',
    managerName: 'Farm Manager',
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
  List<InventoryStockItem> get inventoryItems =>
      List.unmodifiable(_inventoryItems);
  List<FarmTaskItem> get tasks => List.unmodifiable(_tasks);
  AppSettings get settings => _settings;
  bool get isLoading => _isLoading;
  String? get errorMessage => _errorMessage;
  bool get hasLoadedCoreData => _districts.isNotEmpty && _species.isNotEmpty;

  int get unreadNotificationCount =>
      _notifications.where((notification) => !notification.isRead).length;

  Future<void> loadFromBackend() async {
    if (_isLoading) {
      return;
    }

    _isLoading = true;
    _errorMessage = null;
    notifyListeners();

    try {
      _farm = await _api.activeFarm();
      await _loadCollections();
      await _bootstrapStarterDataIfNeeded();
      await _loadCollections();
      _settings = _settings.copyWith(
        farmName: _string(_farm, 'name', fallback: _settings.farmName),
        defaultDistrict: _string(
          _farm,
          'location',
          fallback: _settings.defaultDistrict,
        ),
      );
    } catch (error) {
      _errorMessage = error.toString();
    } finally {
      _isLoading = false;
      notifyListeners();
    }
  }

  Future<void> refresh() => loadFromBackend();

  Future<void> addDistrict(String name, double dailyDemandKg) async {
    final trimmedName = name.trim();
    if (trimmedName.isEmpty || dailyDemandKg <= 0) {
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

    await _write(() async {
      await _api.post('/api/demand-records', {
        'demandDate': _date(DateTime.now()),
        'source': 'MANUAL',
        'expectedQuantityKg': dailyDemandKg,
        'actualQuantityKg': 0,
        'marketPrice': 0,
        'notes': trimmedName,
        'farm': _farmRef(),
      });
    });
  }

  Future<void> deleteDistrict(String name) async {
    if (_districts.length <= 1) {
      return;
    }

    final district = _districts.firstWhere((item) => item.name == name);
    _districts.removeWhere((item) => item.name == name);
    _cycles.removeWhere((cycle) => cycle.district == name);
    _addNotification(
      title: 'District removed',
      message: '$name and related cultivation cycles were removed.',
    );
    notifyListeners();

    if (district.backendId != null) {
      await _write(() => _api.delete('/api/demand-records/${district.backendId}'));
    }
  }

  Future<void> addSpecies(String name, int growthDays, String notes) async {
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

    await _write(() async {
      await _api.post('/api/mushroom-strains', {
        'name': trimmedName,
        'species': trimmedName,
        'expectedIncubationDays': growthDays,
        'expectedFruitingDays': 0,
        'notes': notes.trim().isEmpty ? 'No notes added.' : notes.trim(),
        'farm': _farmRef(),
      });
    });
  }

  Future<void> deleteSpecies(String name) async {
    if (_species.length <= 1) {
      return;
    }

    final item = _species.firstWhere((species) => species.name == name);
    _species.removeWhere((species) => species.name == name);
    _cycles.removeWhere((cycle) => cycle.species == name);
    _addNotification(
      title: 'Species removed',
      message: '$name and related cultivation cycles were removed.',
    );
    notifyListeners();

    if (item.backendId != null) {
      await _write(() => _api.delete('/api/mushroom-strains/${item.backendId}'));
    }
  }

  Future<void> addCultivationCycle({
    required String name,
    required String species,
    required String district,
    required DateTime startDate,
    required DateTime expectedHarvestDate,
    required int bagCount,
    required String notes,
  }) async {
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

    final matchingStrains = _species.where((item) => item.name == species);
    final strain = matchingStrains.isEmpty ? null : matchingStrains.first;
    await _write(() async {
      await _api.post('/api/cultivation-batches', {
        'code': 'BATCH-${DateTime.now().microsecondsSinceEpoch}',
        'batchNumber': trimmedName,
        'stage': 'INCUBATION',
        'status': 'ACTIVE',
        'startDate': _date(startDate),
        'expectedHarvestDate': _date(expectedHarvestDate),
        'substrateWeightKg': bagCount,
        'notes': notes.trim().isEmpty ? 'No notes added.' : notes.trim(),
        'createdAt': DateTime.now().toUtc().toIso8601String(),
        'farm': _farmRef(),
        if (strain?.backendId != null) 'strain': {'id': strain!.backendId},
      });
    });
  }

  Future<void> addShop({
    required String name,
    required String district,
    required String contact,
    required String address,
    required String notes,
  }) async {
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

    await _write(() async {
      await _api.post('/api/customers', {
        'name': trimmedName,
        'contactName': district,
        'phone': contact,
        'address': _encodeNotes(address: address, notes: notes),
        'active': true,
        'farm': _farmRef(),
      });
    });
  }

  Future<void> deleteShop(String id) async {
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

    if (shop.backendId != null) {
      await _write(() => _api.delete('/api/customers/${shop.backendId}'));
    }
  }

  Future<void> addDeliveryRoute({
    required String shopName,
    required String district,
    required String description,
    required double distanceKm,
    required double deliveryKg,
    required String status,
  }) async {
    final route = DeliveryRoute(
      id: DateTime.now().microsecondsSinceEpoch.toString(),
      shopName: shopName,
      district: district,
      description: description.trim().isEmpty ? 'Direct route' : description.trim(),
      distanceKm: distanceKm,
      deliveryKg: deliveryKg,
      status: status.trim().isEmpty ? 'Scheduled' : status.trim(),
    );
    _deliveryRoutes.insert(0, route);
    _addNotification(
      title: 'Delivery route added',
      message: '$shopName was added to today\'s delivery routes.',
    );
    notifyListeners();

    await _write(() => _api.post('/api/distribution-trips', _routeBody(route)));
  }

  Future<void> updateDeliveryRoute(DeliveryRoute route) async {
    final routeIndex = _deliveryRoutes.indexWhere((item) => item.id == route.id);
    if (routeIndex == -1) {
      return;
    }

    _deliveryRoutes[routeIndex] = route;
    _addNotification(
      title: 'Delivery route updated',
      message: '${route.shopName} route details were changed.',
    );
    notifyListeners();

    if (route.backendId != null) {
      await _write(
        () => _api.put(
          '/api/distribution-trips/${route.backendId}',
          _routeBody(route)..['id'] = route.backendId,
        ),
      );
    }
  }

  Future<void> deleteDeliveryRoute(String id) async {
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

    if (route.backendId != null) {
      await _write(() => _api.delete('/api/distribution-trips/${route.backendId}'));
    }
  }

  Future<void> addDailySummary({
    required DateTime date,
    required double harvestKg,
    required double soldKg,
    required double wasteKg,
    required int completedTasks,
    required String notes,
  }) async {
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

    await _write(() async {
      await _api.post('/api/daily-summaries', {
        'summaryDate': _date(date),
        'totalHarvestKg': harvestKg,
        'totalSalesAmount': soldKg,
        'activeBatchCount': _cycles
            .where((cycle) => cycle.status == CultivationCycleStatus.active)
            .length,
        'openIssueCount': 0,
        'completedTaskCount': completedTasks,
        'lowStockItemCount': wasteKg.round(),
        'notes': notes.trim().isEmpty ? 'No notes added.' : notes.trim(),
        'farm': _farmRef(),
      });
    });
  }

  Future<void> addInventoryItem({
    required String name,
    required double quantity,
    required String unit,
    required String category,
  }) async {
    if (name.trim().isEmpty || quantity < 0 || unit.trim().isEmpty) {
      return;
    }

    _inventoryItems.insert(
      0,
      InventoryStockItem(
        id: DateTime.now().microsecondsSinceEpoch.toString(),
        name: name.trim(),
        quantity: quantity,
        unit: unit.trim(),
        category: category.trim().isEmpty ? 'OTHER' : category.trim(),
        reorderLevel: 10,
        active: true,
      ),
    );
    notifyListeners();

    await _write(() async {
      await _api.post('/api/inventory-items', {
        'name': name.trim(),
        'sku': 'INV-${DateTime.now().microsecondsSinceEpoch}',
        'category': _inventoryCategory(category),
        'unit': unit.trim(),
        'quantityOnHand': quantity,
        'reorderLevel': 10,
        'active': true,
        'farm': _farmRef(),
      });
    });
  }

  void updateSettings(AppSettings settings) {
    _settings = settings;
    _addNotification(
      title: 'Settings updated',
      message: 'Farm preferences were saved.',
    );
    notifyListeners();
  }

  Future<void> markNotificationRead(String id) async {
    final index = _notifications.indexWhere(
      (notification) => notification.id == id,
    );
    if (index == -1) {
      return;
    }

    final notification = _notifications[index];
    _notifications[index] = notification.copyWith(isRead: true);
    notifyListeners();

    if (notification.backendId != null) {
      await _write(() async {
        await _api.put('/api/app-notifications/${notification.backendId}', {
          'id': notification.backendId,
          'notificationType': 'SYSTEM',
          'status': 'READ',
          'title': notification.title,
          'message': notification.message,
          'createdAt': notification.createdAt.toUtc().toIso8601String(),
          'readAt': DateTime.now().toUtc().toIso8601String(),
          'farm': _farmRef(),
        });
      });
    }
  }

  Future<void> markAllNotificationsRead() async {
    for (var index = 0; index < _notifications.length; index += 1) {
      _notifications[index] = _notifications[index].copyWith(isRead: true);
    }
    notifyListeners();
  }

  Future<void> _loadCollections() async {
    final results = await Future.wait([
      _api.getList('/api/demand-records?size=200&sort=id,asc'),
      _api.getList('/api/mushroom-strains?size=200&sort=id,asc'),
      _api.getList('/api/cultivation-batches?size=200&sort=id,desc'),
      _api.getList('/api/customers?size=200&sort=id,asc'),
      _api.getList('/api/distribution-trips?size=200&sort=id,desc'),
      _api.getList('/api/daily-summaries?size=200&sort=summaryDate,desc'),
      _api.getList('/api/app-notifications?size=200&sort=createdAt,desc'),
      _api.getList('/api/inventory-items?size=200&sort=id,asc'),
      _api.getList('/api/farm-tasks?size=200&sort=id,desc'),
    ]);

    _districts
      ..clear()
      ..addAll(results[0].map(_demandFromJson));
    _species
      ..clear()
      ..addAll(results[1].map(_speciesFromJson));
    _cycles
      ..clear()
      ..addAll(results[2].map(_cycleFromJson));
    _shops
      ..clear()
      ..addAll(results[3].map(_shopFromJson));
    _deliveryRoutes
      ..clear()
      ..addAll(results[4].map(_routeFromJson));
    _dailySummaries
      ..clear()
      ..addAll(results[5].map(_summaryFromJson));
    _notifications
      ..clear()
      ..addAll(results[6].map(_notificationFromJson));
    _inventoryItems
      ..clear()
      ..addAll(results[7].map(_inventoryFromJson));
    _tasks
      ..clear()
      ..addAll(results[8].map(_taskFromJson));
  }

  Future<void> _bootstrapStarterDataIfNeeded() async {
    if (_districts.isNotEmpty &&
        _species.isNotEmpty &&
        _inventoryItems.isNotEmpty) {
      return;
    }

    if (_districts.isEmpty) {
      for (final entry in const [
        ('Neluwa', 95.0),
        ('Pelawatta', 77.0),
        ('Thawalama', 60.0),
      ]) {
        await _api.post('/api/demand-records', {
          'demandDate': _date(DateTime.now()),
          'source': 'MANUAL',
          'expectedQuantityKg': entry.$2,
          'actualQuantityKg': 0,
          'marketPrice': 0,
          'notes': entry.$1,
          'farm': _farmRef(),
        });
      }
    }

    if (_species.isEmpty) {
      for (final entry in const [
        ('Oyster', 28, 'Fast cycle and strong local demand.'),
        ('Shiitake', 45, 'Premium variety for steady buyers.'),
        ('Button', 35, 'Reliable everyday production.'),
      ]) {
        await _api.post('/api/mushroom-strains', {
          'name': entry.$1,
          'species': entry.$1,
          'expectedIncubationDays': entry.$2,
          'expectedFruitingDays': 0,
          'notes': entry.$3,
          'farm': _farmRef(),
        });
      }
    }

    if (_inventoryItems.isEmpty) {
      for (final entry in const [
        ('Oyster Mushroom Spawn', 42.0, 'kg', 'SPAWN', 8.0),
        ('Substrate Sawdust', 12.0, 'kg', 'SUBSTRATE', 25.0),
        ('Polypropylene Bags', 85.0, 'pcs', 'PACKAGING', 40.0),
      ]) {
        await _api.post('/api/inventory-items', {
          'name': entry.$1,
          'sku': 'INV-${entry.$1.toUpperCase().replaceAll(' ', '-')}',
          'category': entry.$4,
          'unit': entry.$3,
          'quantityOnHand': entry.$2,
          'reorderLevel': entry.$5,
          'active': true,
          'farm': _farmRef(),
        });
      }
    }
  }

  Future<void> _write(Future<void> Function() action) async {
    try {
      _errorMessage = null;
      await action();
      await _loadCollections();
    } catch (error) {
      _errorMessage = error.toString();
    } finally {
      notifyListeners();
    }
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

  Map<String, dynamic> _farmRef() {
    final id = _farm?['id'];
    if (id == null) {
      throw const BackendApiException('No active farm is loaded.');
    }
    return {'id': id};
  }

  Map<String, dynamic> _routeBody(DeliveryRoute route) {
    return {
      'tripCode': route.backendId == null
          ? 'ROUTE-${DateTime.now().microsecondsSinceEpoch}'
          : route.id,
      'routeName': route.shopName,
      'driverName': route.district,
      'vehicleNumber': 'Mobile',
      'status': _deliveryStatus(route.status),
      'scheduledAt': DateTime.now().toUtc().toIso8601String(),
      'notes': jsonEncode({
        'description': route.description,
        'distanceKm': route.distanceKm,
        'deliveryKg': route.deliveryKg,
      }),
      'farm': _farmRef(),
    };
  }

  DistrictDemand _demandFromJson(Map<String, dynamic> json) {
    return DistrictDemand(
      backendId: _int(json['id']),
      name: _string(json, 'notes', fallback: 'District ${json['id']}'),
      dailyDemandKg: _double(json['expectedQuantityKg']),
    );
  }

  MushroomSpecies _speciesFromJson(Map<String, dynamic> json) {
    return MushroomSpecies(
      backendId: _int(json['id']),
      name: _string(json, 'name', fallback: 'Mushroom'),
      growthDays: _int(json['expectedIncubationDays']) +
          _int(json['expectedFruitingDays']),
      notes: _string(json, 'notes', fallback: 'No notes added.'),
    );
  }

  CultivationCycle _cycleFromJson(Map<String, dynamic> json) {
    final strain = json['strain'] as Map<String, dynamic>?;
    final farm = json['farm'] as Map<String, dynamic>?;
    return CultivationCycle(
      backendId: _int(json['id']),
      id: '${json['id']}',
      name: _string(json, 'batchNumber', fallback: _string(json, 'code')),
      species: _string(strain, 'name', fallback: 'Unassigned'),
      district: _string(farm, 'location', fallback: _settings.defaultDistrict),
      startDate: _parseDate(_string(json, 'startDate')),
      expectedHarvestDate: _parseDate(
        _string(json, 'expectedHarvestDate', fallback: _string(json, 'startDate')),
      ),
      bagCount: _double(json['substrateWeightKg']).round(),
      status: _cycleStatus(_string(json, 'status'), _string(json, 'stage')),
      notes: _string(json, 'notes', fallback: 'No notes added.'),
    );
  }

  Shop _shopFromJson(Map<String, dynamic> json) {
    final addressParts = _decodeNotes(_string(json, 'address'));
    return Shop(
      backendId: _int(json['id']),
      id: '${json['id']}',
      name: _string(json, 'name', fallback: 'Customer'),
      district: _string(json, 'contactName', fallback: _settings.defaultDistrict),
      contact: _string(json, 'phone', fallback: 'No contact added'),
      address: addressParts.$1,
      notes: addressParts.$2,
    );
  }

  DeliveryRoute _routeFromJson(Map<String, dynamic> json) {
    final notes = _routeNotes(_string(json, 'notes'));
    return DeliveryRoute(
      backendId: _int(json['id']),
      id: '${json['id']}',
      shopName: _string(json, 'routeName', fallback: 'Route ${json['id']}'),
      district: _string(json, 'driverName', fallback: _settings.defaultDistrict),
      description: notes.$1,
      distanceKm: notes.$2,
      deliveryKg: notes.$3,
      status: _deliveryStatusLabel(_string(json, 'status')),
    );
  }

  DailySummary _summaryFromJson(Map<String, dynamic> json) {
    return DailySummary(
      backendId: _int(json['id']),
      id: '${json['id']}',
      date: _parseDate(_string(json, 'summaryDate')),
      harvestKg: _double(json['totalHarvestKg']),
      soldKg: _double(json['totalSalesAmount']),
      wasteKg: _int(json['lowStockItemCount']).toDouble(),
      completedTasks: _int(json['completedTaskCount']),
      notes: _string(json, 'notes', fallback: 'No notes added.'),
    );
  }

  AppNotification _notificationFromJson(Map<String, dynamic> json) {
    return AppNotification(
      backendId: _int(json['id']),
      id: '${json['id']}',
      title: _string(json, 'title', fallback: 'Notification'),
      message: _string(json, 'message', fallback: ''),
      createdAt: _parseDateTime(_string(json, 'createdAt')),
      isRead: _string(json, 'status') != 'UNREAD',
    );
  }

  InventoryStockItem _inventoryFromJson(Map<String, dynamic> json) {
    return InventoryStockItem(
      backendId: _int(json['id']),
      id: '${json['id']}',
      name: _string(json, 'name', fallback: 'Inventory item'),
      quantity: _double(json['quantityOnHand']),
      unit: _string(json, 'unit', fallback: 'unit'),
      category: _string(json, 'category', fallback: 'OTHER'),
      reorderLevel: _double(json['reorderLevel']),
      active: json['active'] == true,
    );
  }

  FarmTaskItem _taskFromJson(Map<String, dynamic> json) {
    return FarmTaskItem(
      backendId: _int(json['id']),
      id: '${json['id']}',
      title: _string(json, 'title', fallback: 'Task'),
      description: _string(json, 'description', fallback: ''),
      priority: _string(json, 'priority', fallback: 'MEDIUM'),
      status: _string(json, 'status', fallback: 'TODO'),
      dueAt: _string(json, 'dueAt').isEmpty
          ? null
          : _parseDateTime(_string(json, 'dueAt')),
    );
  }
}

String _date(DateTime date) => date.toIso8601String().substring(0, 10);

String _string(Map<String, dynamic>? json, String key, {String fallback = ''}) {
  final value = json?[key];
  if (value == null) {
    return fallback;
  }
  final text = value.toString();
  return text.isEmpty ? fallback : text;
}

int _int(Object? value) {
  if (value is int) {
    return value;
  }
  if (value is num) {
    return value.toInt();
  }
  return int.tryParse(value?.toString() ?? '') ?? 0;
}

double _double(Object? value) {
  if (value is num) {
    return value.toDouble();
  }
  return double.tryParse(value?.toString() ?? '') ?? 0;
}

DateTime _parseDate(String value) {
  return DateTime.tryParse(value) ?? DateTime.now();
}

DateTime _parseDateTime(String value) {
  return DateTime.tryParse(value)?.toLocal() ?? DateTime.now();
}

CultivationCycleStatus _cycleStatus(String status, String stage) {
  if (status == 'COMPLETED' || stage == 'COMPLETED') {
    return CultivationCycleStatus.completed;
  }
  if (stage == 'HARVESTING') {
    return CultivationCycleStatus.harvesting;
  }
  if (status == 'PLANNED') {
    return CultivationCycleStatus.planning;
  }
  return CultivationCycleStatus.active;
}

String _inventoryCategory(String category) {
  final normalized = category.toUpperCase().replaceAll(' ', '_');
  const allowed = {
    'SUBSTRATE',
    'SPAWN',
    'PACKAGING',
    'CLEANING_SUPPLY',
    'EQUIPMENT',
    'FINISHED_PRODUCT',
    'OTHER',
  };
  return allowed.contains(normalized) ? normalized : 'OTHER';
}

String _deliveryStatus(String status) {
  final normalized = status.toUpperCase().replaceAll(' ', '_');
  if (normalized.contains('PACK')) {
    return 'LOADING';
  }
  if (normalized.contains('MORNING') || normalized.contains('TRANSIT')) {
    return 'IN_TRANSIT';
  }
  if (normalized.contains('DELIVER')) {
    return 'DELIVERED';
  }
  return 'PLANNED';
}

String _deliveryStatusLabel(String status) {
  return switch (status) {
    'LOADING' => 'Packed',
    'IN_TRANSIT' => 'Morning delivery',
    'DELIVERED' => 'Delivered',
    'FAILED' => 'Failed',
    'CANCELLED' => 'Cancelled',
    _ => 'Scheduled',
  };
}

String _encodeNotes({required String address, required String notes}) {
  return jsonEncode({
    'address': address.trim().isEmpty ? 'No address added' : address.trim(),
    'notes': notes.trim().isEmpty ? 'No notes added.' : notes.trim(),
  });
}

(String, String) _decodeNotes(String value) {
  try {
    final payload = jsonDecode(value) as Map<String, dynamic>;
    return (
      payload['address']?.toString() ?? 'No address added',
      payload['notes']?.toString() ?? 'No notes added.',
    );
  } catch (_) {
    return (value.isEmpty ? 'No address added' : value, 'No notes added.');
  }
}

(String, double, double) _routeNotes(String value) {
  try {
    final payload = jsonDecode(value) as Map<String, dynamic>;
    return (
      payload['description']?.toString() ?? 'Direct route',
      _double(payload['distanceKm']),
      _double(payload['deliveryKg']),
    );
  } catch (_) {
    return (value.isEmpty ? 'Direct route' : value, 0, 0);
  }
}
