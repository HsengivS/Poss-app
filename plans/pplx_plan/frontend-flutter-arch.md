# Flutter Frontend Architecture - MG Restaurant POS

**Cross-Platform Frontend (Android, iOS, Windows, Linux)**

---

## 1. Technology Stack & Dependencies

### Core Framework
```
Framework          : Flutter 3.16+
Language           : Dart 3.0+
State Management   : Riverpod 2.4+ (recommended) OR GetX 4.6+
HTTP Client        : Dio 5.3+
Local Storage      : Hive 2.2+ or SharedPreferences
Navigation         : Go Router 12.0+
Forms & Validation : Flutter Form Builder / Provider
Date/Time          : Intl 0.18+ & DateTime
Charts             : FL Chart 0.66+
Real-time          : Socket.io-client-dart
UI Components      : Material 3 + Cupertino (iOS)
Printing           : Esc Pos Bluetooth / Print (thermal printer)
```

### pubspec.yaml Dependencies
```yaml
dependencies:
  flutter:
    sdk: flutter
  flutter_localizations:
    sdk: flutter
  
  # State Management
  riverpod: ^2.4.0
  flutter_riverpod: ^2.4.0
  
  # HTTP & Networking
  dio: ^5.3.0
  socket_io_client: ^2.0.0
  
  # Navigation
  go_router: ^12.0.0
  
  # Local Storage
  hive: ^2.2.0
  hive_flutter: ^1.1.0
  
  # Forms & Validation
  flutter_form_builder: ^9.1.0
  form_builder_validators: ^10.0.0
  
  # Date & Time
  intl: ^0.18.0
  
  # Charts & Graphs
  fl_chart: ^0.66.0
  
  # UI Components
  cupertino_icons: ^1.0.0
  google_fonts: ^6.1.0
  
  # Utilities
  uuid: ^4.0.0
  connectivity_plus: ^5.0.0
  
  # Printer
  esc_pos_bluetooth: ^0.0.12
  
  # Logging
  logger: ^2.1.0

dev_dependencies:
  flutter_test:
    sdk: flutter
  flutter_lints: ^2.0.0
  build_runner: ^2.4.0
  riverpod_generator: ^2.3.0
```

---

## 2. Project Structure

```
mg_pos_app/
├── lib/
│   ├── main.dart                              # Entry point
│   ├── app_config.dart                        # Environment config
│   │
│   ├── models/                                # Data models
│   │   ├── auth_model.dart
│   │   ├── order_model.dart
│   │   ├── bill_model.dart
│   │   ├── menu_model.dart
│   │   ├── table_model.dart
│   │   ├── inventory_model.dart
│   │   ├── kot_model.dart
│   │   └── user_model.dart
│   │
│   ├── providers/                             # Riverpod providers (state management)
│   │   ├── auth_provider.dart
│   │   ├── order_provider.dart
│   │   ├── bill_provider.dart
│   │   ├── table_provider.dart
│   │   ├── menu_provider.dart
│   │   ├── inventory_provider.dart
│   │   ├── socket_provider.dart
│   │   ├── notification_provider.dart
│   │   └── settings_provider.dart
│   │
│   ├── services/                              # Business logic layer
│   │   ├── api/
│   │   │   ├── api_client.dart                # Dio HTTP client
│   │   │   ├── auth_service.dart
│   │   │   ├── order_service.dart
│   │   │   ├── bill_service.dart
│   │   │   ├── table_service.dart
│   │   │   ├── menu_service.dart
│   │   │   ├── inventory_service.dart
│   │   │   └── report_service.dart
│   │   ├── socket/
│   │   │   └── socket_service.dart            # WebSocket/Socket.io
│   │   ├── printer/
│   │   │   └── printer_service.dart           # ESC/POS printer
│   │   ├── storage/
│   │   │   ├── local_storage.dart             # Hive storage
│   │   │   └── secure_storage.dart            # Encrypted token storage
│   │   └── notification/
│   │       └── notification_service.dart
│   │
│   ├── screens/                               # UI Screens (Pages)
│   │   ├── auth/
│   │   │   ├── login_screen.dart
│   │   │   └── role_selection_screen.dart
│   │   ├── pos/
│   │   │   ├── billing_screen.dart            # Main POS terminal
│   │   │   ├── menu_screen.dart
│   │   │   ├── cart_screen.dart
│   │   │   ├── payment_screen.dart
│   │   │   ├── bill_preview_screen.dart
│   │   │   └── bill_history_screen.dart
│   │   ├── kitchen/
│   │   │   ├── kitchen_display_screen.dart    # KDS
│   │   │   ├── kot_details_screen.dart
│   │   │   └── order_status_screen.dart
│   │   ├── tables/
│   │   │   ├── table_management_screen.dart
│   │   │   └── table_details_screen.dart
│   │   ├── inventory/
│   │   │   ├── inventory_screen.dart
│   │   │   ├── stock_form_screen.dart
│   │   │   └── low_stock_alerts_screen.dart
│   │   ├── reports/
│   │   │   ├── reports_screen.dart
│   │   │   ├── sales_report_screen.dart
│   │   │   ├── payment_report_screen.dart
│   │   │   └── inventory_report_screen.dart
│   │   ├── settings/
│   │   │   ├── settings_screen.dart
│   │   │   ├── user_management_screen.dart
│   │   │   └── restaurant_settings_screen.dart
│   │   └── dashboard/
│   │       └── dashboard_screen.dart
│   │
│   ├── widgets/                               # Reusable widgets
│   │   ├── common/
│   │   │   ├── custom_button.dart
│   │   │   ├── custom_text_field.dart
│   │   │   ├── custom_modal.dart
│   │   │   ├── loading_spinner.dart
│   │   │   ├── error_widget.dart
│   │   │   ├── app_bar_custom.dart
│   │   │   ├── drawer_menu.dart
│   │   │   └── bottom_navigation.dart
│   │   ├── billing/
│   │   │   ├── menu_item_card.dart
│   │   │   ├── cart_item_widget.dart
│   │   │   ├── category_tab.dart
│   │   │   ├── variant_selector.dart
│   │   │   ├── addon_selector.dart
│   │   │   └── bill_summary.dart
│   │   ├── kitchen/
│   │   │   ├── kot_card.dart
│   │   │   ├── item_status_indicator.dart
│   │   │   └── order_timer.dart
│   │   ├── tables/
│   │   │   ├── table_card.dart
│   │   │   └── table_grid.dart
│   │   ├── inventory/
│   │   │   ├── stock_item_card.dart
│   │   │   └── low_stock_badge.dart
│   │   └── reports/
│   │       ├── chart_widget.dart
│   │       └── report_filter_widget.dart
│   │
│   ├── utils/
│   │   ├── constants.dart                     # App constants
│   │   ├── extensions.dart                    # Extension methods
│   │   ├── validators.dart                    # Input validation
│   │   ├── formatters.dart                    # Date, currency formatting
│   │   ├── calculators.dart                   # Tax, discount calculations
│   │   ├── logger.dart                        # Logging utilities
│   │   └── helpers.dart                       # Helper functions
│   │
│   ├── routing/
│   │   └── app_router.dart                    # Go Router configuration
│   │
│   ├── theme/
│   │   ├── app_theme.dart                     # Material 3 theme
│   │   ├── colors.dart
│   │   ├── text_styles.dart
│   │   └── dimensions.dart
│   │
│   └── config/
│       ├── environment.dart
│       └── dependencies.dart
│
├── android/                                   # Android native code
│   ├── app/
│   │   └── build.gradle
│   └── build.gradle
│
├── ios/                                       # iOS native code
│   └── Podfile
│
├── windows/                                   # Windows native code
│   └── CMakeLists.txt
│
├── linux/                                     # Linux native code
│   └── CMakeLists.txt
│
├── pubspec.yaml                               # Dependencies
├── analysis_options.yaml                      # Linting rules
└── README.md
```

---

## 3. State Management Architecture (Riverpod)

### 3.1 Auth Provider

```dart
// lib/providers/auth_provider.dart
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:mg_pos_app/models/user_model.dart';
import 'package:mg_pos_app/services/api/auth_service.dart';
import 'package:mg_pos_app/services/storage/secure_storage.dart';

// Auth state notifier
class AuthNotifier extends StateNotifier<AsyncValue<UserModel?>> {
  final AuthService authService;
  final SecureStorage secureStorage;

  AuthNotifier(this.authService, this.secureStorage)
      : super(const AsyncValue.loading());

  Future<void> login(String username, String password) async {
    state = const AsyncValue.loading();
    state = await AsyncValue.guard(() async {
      final response = await authService.login(username, password);
      await secureStorage.saveToken(response.token);
      return response.user;
    });
  }

  Future<void> logout() async {
    state = const AsyncValue.loading();
    await secureStorage.clearToken();
    state = const AsyncValue.data(null);
  }

  Future<void> checkAuthStatus() async {
    state = const AsyncValue.loading();
    state = await AsyncValue.guard(() async {
      final token = await secureStorage.getToken();
      if (token == null) return null;
      // Validate token with backend
      return await authService.getCurrentUser();
    });
  }
}

// Providers
final authServiceProvider = Provider((ref) => AuthService());
final secureStorageProvider = Provider((ref) => SecureStorage());

final authProvider =
    StateNotifierProvider<AuthNotifier, AsyncValue<UserModel?>>((ref) {
  final authService = ref.watch(authServiceProvider);
  final secureStorage = ref.watch(secureStorageProvider);
  return AuthNotifier(authService, secureStorage)..checkAuthStatus();
});

final isAuthenticatedProvider = Provider((ref) {
  return ref.watch(authProvider).maybeWhen(
        data: (user) => user != null,
        orElse: () => false,
      );
});

final currentUserProvider = Provider((ref) {
  return ref.watch(authProvider).maybeWhen(
        data: (user) => user,
        orElse: () => null,
      );
});
```

### 3.2 Order Provider

```dart
// lib/providers/order_provider.dart
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:mg_pos_app/models/order_model.dart';
import 'package:mg_pos_app/services/api/order_service.dart';

class OrderNotifier extends StateNotifier<AsyncValue<OrderModel>> {
  final OrderService orderService;

  OrderNotifier(this.orderService)
      : super(AsyncValue.data(OrderModel.empty()));

  void addItem(MenuItemModel item, {String? variant, List<String>? addons}) {
    state.whenData((order) {
      final updatedOrder = order.copyWith(
        items: [
          ...order.items,
          OrderItemModel(
            menuItem: item,
            quantity: 1,
            variant: variant,
            addons: addons ?? [],
          ),
        ],
      );
      state = AsyncValue.data(updatedOrder);
    });
  }

  void removeItem(String itemId) {
    state.whenData((order) {
      final updatedOrder = order.copyWith(
        items: order.items
            .where((item) => item.menuItem.id != itemId)
            .toList(),
      );
      state = AsyncValue.data(updatedOrder);
    });
  }

  void updateQuantity(String itemId, int quantity) {
    state.whenData((order) {
      final updatedItems = order.items.map((item) {
        return item.menuItem.id == itemId
            ? item.copyWith(quantity: quantity)
            : item;
      }).toList();
      final updatedOrder = order.copyWith(items: updatedItems);
      state = AsyncValue.data(updatedOrder);
    });
  }

  void applyDiscount(double amount) {
    state.whenData((order) {
      final updatedOrder = order.copyWith(discount: amount);
      state = AsyncValue.data(updatedOrder);
    });
  }

  Future<void> createOrder({
    required String orderType,
    String? tableId,
  }) async {
    state = const AsyncValue.loading();
    state = await AsyncValue.guard(() async {
      return await orderService.createOrder(
        state.maybeWhen(data: (order) => order, orElse: () => OrderModel.empty()),
        orderType: orderType,
        tableId: tableId,
      );
    });
  }

  void resetOrder() {
    state = AsyncValue.data(OrderModel.empty());
  }
}

final orderServiceProvider = Provider((ref) => OrderService());

final currentOrderProvider =
    StateNotifierProvider<OrderNotifier, AsyncValue<OrderModel>>((ref) {
  return OrderNotifier(ref.watch(orderServiceProvider));
});

final orderTotalProvider = Provider((ref) {
  return ref.watch(currentOrderProvider).maybeWhen(
        data: (order) => order.total,
        orElse: () => 0.0,
      );
});
```

### 3.3 Socket.io Provider (Real-time)

```dart
// lib/providers/socket_provider.dart
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:mg_pos_app/models/kot_model.dart';
import 'package:mg_pos_app/services/socket/socket_service.dart';

class SocketNotifier extends StateNotifier<AsyncValue<List<KOTModel>>> {
  final SocketService socketService;

  SocketNotifier(this.socketService) : super(const AsyncValue.data([])) {
    _initializeSocket();
  }

  void _initializeSocket() {
    socketService.on('new_kot', (data) {
      state.whenData((kots) {
        final newKOT = KOTModel.fromJson(data);
        state = AsyncValue.data([...kots, newKOT]);
      });
    });

    socketService.on('kot_updated', (data) {
      state.whenData((kots) {
        final updatedKOT = KOTModel.fromJson(data);
        final updatedKOTs = kots.map((kot) {
          return kot.id == updatedKOT.id ? updatedKOT : kot;
        }).toList();
        state = AsyncValue.data(updatedKOTs);
      });
    });
  }

  void markItemComplete(String kotId, String itemId) {
    socketService.emit('item:complete', {
      'kot_id': kotId,
      'item_id': itemId,
    });
  }

  void disconnect() {
    socketService.disconnect();
  }
}

final socketServiceProvider = Provider((ref) => SocketService());

final kotListProvider =
    StateNotifierProvider<SocketNotifier, AsyncValue<List<KOTModel>>>((ref) {
  return SocketNotifier(ref.watch(socketServiceProvider));
});
```

---

## 4. Services Layer

### 4.1 API Client (Dio)

```dart
// lib/services/api/api_client.dart
import 'package:dio/dio.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:mg_pos_app/services/storage/secure_storage.dart';

class ApiClient {
  final String baseUrl;
  final SecureStorage secureStorage;
  late final Dio _dio;

  ApiClient({
    required this.baseUrl,
    required this.secureStorage,
  }) {
    _initializeDio();
  }

  void _initializeDio() {
    _dio = Dio(BaseOptions(
      baseUrl: baseUrl,
      contentType: 'application/json',
      connectTimeout: const Duration(seconds: 10),
      receiveTimeout: const Duration(seconds: 10),
    ));

    // Request interceptor - add JWT token
    _dio.interceptors.add(
      InterceptorsWrapper(
        onRequest: (options, handler) async {
          final token = await secureStorage.getToken();
          if (token != null) {
            options.headers['Authorization'] = 'Bearer $token';
          }
          return handler.next(options);
        },
        onError: (error, handler) async {
          if (error.response?.statusCode == 401) {
            // Token expired - redirect to login
            await secureStorage.clearToken();
          }
          return handler.next(error);
        },
      ),
    );
  }

  Future<Response<T>> get<T>(
    String path, {
    Map<String, dynamic>? queryParameters,
  }) {
    return _dio.get<T>(
      path,
      queryParameters: queryParameters,
    );
  }

  Future<Response<T>> post<T>(
    String path, {
    data,
    Map<String, dynamic>? queryParameters,
  }) {
    return _dio.post<T>(
      path,
      data: data,
      queryParameters: queryParameters,
    );
  }

  Future<Response<T>> put<T>(
    String path, {
    data,
  }) {
    return _dio.put<T>(path, data: data);
  }

  Future<Response<T>> delete<T>(String path) {
    return _dio.delete<T>(path);
  }
}

final apiClientProvider = Provider((ref) {
  final baseUrl = 'http://localhost:8000/api/v1'; // From environment
  final secureStorage = SecureStorage();
  return ApiClient(baseUrl: baseUrl, secureStorage: secureStorage);
});
```

### 4.2 Order Service

```dart
// lib/services/api/order_service.dart
import 'package:mg_pos_app/models/order_model.dart';
import 'package:mg_pos_app/services/api/api_client.dart';

class OrderService {
  final ApiClient apiClient;

  OrderService(this.apiClient);

  Future<OrderModel> createOrder(
    OrderModel order, {
    required String orderType,
    String? tableId,
  }) async {
    final response = await apiClient.post(
      '/orders',
      data: {
        'order_type': orderType,
        'table_id': tableId,
        'items': order.items
            .map((item) => {
                  'menu_item_id': item.menuItem.id,
                  'quantity': item.quantity,
                  'variant': item.variant,
                  'addons': item.addons,
                })
            .toList(),
      },
    );
    return OrderModel.fromJson(response.data);
  }

  Future<List<OrderModel>> getActiveOrders() async {
    final response = await apiClient.get('/orders/active');
    return (response.data as List)
        .map((item) => OrderModel.fromJson(item))
        .toList();
  }

  Future<OrderModel> getOrderById(String orderId) async {
    final response = await apiClient.get('/orders/$orderId');
    return OrderModel.fromJson(response.data);
  }

  Future<void> cancelOrder(String orderId, String reason) async {
    await apiClient.post(
      '/orders/$orderId/cancel',
      data: {'reason': reason},
    );
  }
}
```

### 4.3 Printer Service (ESC/POS)

```dart
// lib/services/printer/printer_service.dart
import 'package:esc_pos_bluetooth/esc_pos_bluetooth.dart';
import 'package:esc_pos_utils/esc_pos_utils.dart';

class PrinterService {
  final EscPosBluetoothPrinter _printer = EscPosBluetoothPrinter();

  Future<List<PrinterBluetooth>> getPairedPrinters() async {
    return await _printer.getPrinters();
  }

  Future<void> connectPrinter(PrinterBluetooth printer) async {
    await _printer.connect(printer: printer);
  }

  Future<void> printBill(BillData billData) async {
    List<int> bytes = [];

    final profile = await CapabilityProfile.load();
    final generator = Generator(PaperSize.mm80, profile);

    bytes += generator.setGlobalCodeTable('CHARSET');
    bytes += generator.reset();

    // Header
    bytes += generator.text(
      'INVOICE',
      styles: const PosStyles(
        align: PosAlign.center,
        height: PosTextSize.size2,
        width: PosTextSize.size2,
      ),
    );

    // Bill details
    bytes += generator.text(
      'Bill #${billData.billNumber}',
      styles: const PosStyles(align: PosAlign.center),
    );
    bytes += generator.text(
      'Date: ${billData.createdAt}',
      styles: const PosStyles(align: PosAlign.center),
    );

    bytes += generator.hr();

    // Items
    for (var item in billData.items) {
      bytes += generator.row([
        PosColumn(
          text: item.name,
          width: 8,
          styles: const PosStyles(align: PosAlign.left),
        ),
        PosColumn(
          text: 'x${item.quantity}',
          width: 2,
          styles: const PosStyles(align: PosAlign.right),
        ),
        PosColumn(
          text: 'Rs.${item.total}',
          width: 2,
          styles: const PosStyles(align: PosAlign.right),
        ),
      ]);
    }

    bytes += generator.hr();

    // Totals
    bytes += generator.row([
      PosColumn(
        text: 'Subtotal:',
        width: 10,
      ),
      PosColumn(
        text: 'Rs.${billData.subtotal}',
        width: 2,
        styles: const PosStyles(align: PosAlign.right),
      ),
    ]);

    bytes += generator.row([
      PosColumn(
        text: 'Tax (18%):',
        width: 10,
      ),
      PosColumn(
        text: 'Rs.${billData.tax}',
        width: 2,
        styles: const PosStyles(align: PosAlign.right),
      ),
    ]);

    bytes += generator.row([
      PosColumn(
        text: 'TOTAL:',
        width: 10,
        styles: const PosStyles(height: PosTextSize.size2),
      ),
      PosColumn(
        text: 'Rs.${billData.total}',
        width: 2,
        styles: const PosStyles(align: PosAlign.right, height: PosTextSize.size2),
      ),
    ]);

    bytes += generator.hr();
    bytes += generator.text(
      'Thank You!',
      styles: const PosStyles(align: PosAlign.center),
    );

    // Cut paper
    bytes += generator.cut();

    await _printer.printData(bytes);
  }

  Future<void> disconnectPrinter() async {
    await _printer.disconnect();
  }
}
```

### 4.4 Socket.io Service

```dart
// lib/services/socket/socket_service.dart
import 'package:socket_io_client/socket_io_client.dart' as IO;

class SocketService {
  late IO.Socket _socket;
  final String socketUrl;

  SocketService({required this.socketUrl});

  Future<void> connect(String token, String outletId) async {
    _socket = IO.io(
      socketUrl,
      IO.OptionBuilder()
          .setTransports(['websocket'])
          .disableAutoConnect()
          .setAuth({'token': token, 'outlet_id': outletId})
          .build(),
    );

    _socket.onConnect((_) {
      print('Socket connected');
    });

    _socket.onDisconnect((_) {
      print('Socket disconnected');
    });

    _socket.connect();
  }

  void on(String event, Function(dynamic) callback) {
    _socket.on(event, callback);
  }

  void emit(String event, [dynamic data]) {
    _socket.emit(event, data);
  }

  void disconnect() {
    _socket.disconnect();
  }

  bool get isConnected => _socket.connected;
}
```

---

## 5. Screens (UI)

### 5.1 Billing Screen (Main POS)

```dart
// lib/screens/pos/billing_screen.dart
import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:mg_pos_app/providers/order_provider.dart';
import 'package:mg_pos_app/models/order_model.dart';

class BillingScreen extends ConsumerWidget {
  const BillingScreen({Key? key}) : super(key: key);

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final orderState = ref.watch(currentOrderProvider);
    final orderTotal = ref.watch(orderTotalProvider);

    return Scaffold(
      appBar: AppBar(
        title: const Text('POS Terminal'),
        actions: [
          IconButton(
            icon: const Icon(Icons.history),
            onPressed: () => Navigator.pushNamed(context, '/bill-history'),
          ),
        ],
      ),
      body: Row(
        children: [
          // Menu Section (60%)
          Expanded(
            flex: 3,
            child: MenuSection(),
          ),
          // Cart Section (40%)
          Expanded(
            flex: 2,
            child: CartSection(total: orderTotal),
          ),
        ],
      ),
    );
  }
}

class MenuSection extends ConsumerStatefulWidget {
  @override
  ConsumerState<MenuSection> createState() => _MenuSectionState();
}

class _MenuSectionState extends ConsumerState<MenuSection> {
  String selectedCategory = '';

  @override
  Widget build(BuildContext context) {
    return Column(
      children: [
        // Category Tabs
        SingleChildScrollView(
          scrollDirection: Axis.horizontal,
          child: Row(
            children: [
              CategoryTab(
                name: 'All',
                isSelected: selectedCategory == '',
                onTap: () => setState(() => selectedCategory = ''),
              ),
              // More category tabs...
            ],
          ),
        ),
        // Menu Items Grid
        Expanded(
          child: GridView.builder(
            gridDelegate: const SliverGridDelegateWithFixedCrossAxisCount(
              crossAxisCount: 3,
              childAspectRatio: 1.2,
            ),
            itemBuilder: (context, index) {
              return MenuItemCard(
                item: menuItems[index],
                onTap: () {
                  ref.read(currentOrderProvider.notifier).addItem(menuItems[index]);
                },
              );
            },
          ),
        ),
      ],
    );
  }
}

class CartSection extends ConsumerWidget {
  final double total;

  const CartSection({required this.total});

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final orderState = ref.watch(currentOrderProvider);

    return Container(
      color: Colors.grey[100],
      child: Column(
        children: [
          Expanded(
            child: orderState.maybeWhen(
              data: (order) => ListView.builder(
                itemCount: order.items.length,
                itemBuilder: (context, index) {
                  final item = order.items[index];
                  return CartItemWidget(
                    item: item,
                    onQuantityChanged: (quantity) {
                      ref
                          .read(currentOrderProvider.notifier)
                          .updateQuantity(item.menuItem.id, quantity);
                    },
                    onRemove: () {
                      ref
                          .read(currentOrderProvider.notifier)
                          .removeItem(item.menuItem.id);
                    },
                  );
                },
              ),
              loading: () => const Center(child: CircularProgressIndicator()),
              error: (err, stack) => Center(child: Text('Error: $err')),
            ),
          ),
          // Bill Summary
          BillSummaryWidget(total: total),
          // Checkout Button
          Padding(
            padding: const EdgeInsets.all(16.0),
            child: ElevatedButton(
              onPressed: () {
                Navigator.pushNamed(context, '/payment');
              },
              style: ElevatedButton.styleFrom(
                minimumSize: const Size(double.infinity, 50),
              ),
              child: Text('Proceed to Payment: Rs.$total'),
            ),
          ),
        ],
      ),
    );
  }
}
```

### 5.2 Kitchen Display Screen (KDS)

```dart
// lib/screens/kitchen/kitchen_display_screen.dart
import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:mg_pos_app/providers/socket_provider.dart';
import 'package:mg_pos_app/models/kot_model.dart';

class KitchenDisplayScreen extends ConsumerWidget {
  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final kotsState = ref.watch(kotListProvider);

    return Scaffold(
      appBar: AppBar(
        title: const Text('Kitchen Display System'),
      ),
      body: kotsState.maybeWhen(
        data: (kots) => GridView.builder(
          gridDelegate: const SliverGridDelegateWithFixedCrossAxisCount(
            crossAxisCount: 4,
            childAspectRatio: 1.0,
          ),
          itemCount: kots.length,
          itemBuilder: (context, index) {
            final kot = kots[index];
            return KOTCard(
              kot: kot,
              onItemStatusChanged: (itemId, status) {
                ref
                    .read(kotListProvider.notifier)
                    .markItemComplete(kot.id, itemId);
              },
            );
          },
        ),
        loading: () => const Center(child: CircularProgressIndicator()),
        error: (err, stack) => Center(child: Text('Error: $err')),
      ),
    );
  }
}

class KOTCard extends StatefulWidget {
  final KOTModel kot;
  final Function(String, String) onItemStatusChanged;

  const KOTCard({
    required this.kot,
    required this.onItemStatusChanged,
  });

  @override
  State<KOTCard> createState() => _KOTCardState();
}

class _KOTCardState extends State<KOTCard> {
  @override
  Widget build(BuildContext context) {
    return Card(
      elevation: 4,
      child: Container(
        decoration: BoxDecoration(
          border: Border.all(
            color: _getStatusColor(widget.kot.status),
            width: 3,
          ),
        ),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            // Header
            Container(
              color: _getStatusColor(widget.kot.status),
              padding: const EdgeInsets.all(8),
              child: Row(
                mainAxisAlignment: MainAxisAlignment.spaceBetween,
                children: [
                  Text(
                    'Order #${widget.kot.orderNumber}',
                    style: const TextStyle(
                      color: Colors.white,
                      fontWeight: FontWeight.bold,
                      fontSize: 16,
                    ),
                  ),
                  Text(
                    _getTimeElapsed(widget.kot.createdAt),
                    style: const TextStyle(color: Colors.white),
                  ),
                ],
              ),
            ),
            // Items
            Expanded(
              child: ListView.builder(
                itemCount: widget.kot.items.length,
                itemBuilder: (context, index) {
                  final item = widget.kot.items[index];
                  return Padding(
                    padding: const EdgeInsets.all(8.0),
                    child: Column(
                      crossAxisAlignment: CrossAxisAlignment.start,
                      children: [
                        Text(
                          '${item.quantity}x ${item.name}',
                          style: const TextStyle(fontWeight: FontWeight.bold),
                        ),
                        if (item.variant != null)
                          Text('Variant: ${item.variant}'),
                        if (item.addons.isNotEmpty)
                          Text('Add-ons: ${item.addons.join(", ")}'),
                        // Status buttons
                        Row(
                          mainAxisAlignment: MainAxisAlignment.spaceEvenly,
                          children: [
                            ElevatedButton(
                              onPressed: item.status != 'pending'
                                  ? null
                                  : () {
                                      widget.onItemStatusChanged(item.id, 'in_progress');
                                    },
                              child: const Text('Start'),
                            ),
                            ElevatedButton(
                              onPressed: item.status != 'in_progress'
                                  ? null
                                  : () {
                                      widget.onItemStatusChanged(item.id, 'ready');
                                    },
                              child: const Text('Ready'),
                            ),
                          ],
                        ),
                      ],
                    ),
                  );
                },
              ),
            ),
          ],
        ),
      ),
    );
  }

  Color _getStatusColor(String status) {
    switch (status) {
      case 'pending':
        return Colors.red;
      case 'in_progress':
        return Colors.orange;
      case 'ready':
        return Colors.green;
      default:
        return Colors.grey;
    }
  }

  String _getTimeElapsed(DateTime createdAt) {
    final elapsed = DateTime.now().difference(createdAt);
    final minutes = elapsed.inMinutes;
    return '$minutes min';
  }
}
```

### 5.3 Table Management Screen

```dart
// lib/screens/tables/table_management_screen.dart
import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';

class TableManagementScreen extends ConsumerWidget {
  @override
  Widget build(BuildContext context, WidgetRef ref) {
    return Scaffold(
      appBar: AppBar(
        title: const Text('Table Management'),
      ),
      body: GridView.builder(
        gridDelegate: const SliverGridDelegateWithFixedCrossAxisCount(
          crossAxisCount: 5,
          childAspectRatio: 1.0,
        ),
        itemCount: 20, // Example
        itemBuilder: (context, index) {
          return TableCard(
            tableNumber: 'T${index + 1}',
            capacity: 4,
            status: 'free', // or 'running', 'billed'
            onTap: () {
              // Handle table selection
            },
          );
        },
      ),
    );
  }
}

class TableCard extends StatelessWidget {
  final String tableNumber;
  final int capacity;
  final String status;
  final VoidCallback onTap;

  const TableCard({
    required this.tableNumber,
    required this.capacity,
    required this.status,
    required this.onTap,
  });

  @override
  Widget build(BuildContext context) {
    Color statusColor = _getStatusColor();

    return GestureDetector(
      onTap: onTap,
      child: Card(
        elevation: 4,
        color: statusColor,
        child: Column(
          mainAxisAlignment: MainAxisAlignment.center,
          children: [
            Text(
              tableNumber,
              style: const TextStyle(
                fontSize: 24,
                fontWeight: FontWeight.bold,
                color: Colors.white,
              ),
            ),
            Text(
              'Seats: $capacity',
              style: const TextStyle(color: Colors.white70),
            ),
            Text(
              status.toUpperCase(),
              style: const TextStyle(
                color: Colors.white,
                fontWeight: FontWeight.bold,
              ),
            ),
          ],
        ),
      ),
    );
  }

  Color _getStatusColor() {
    switch (status) {
      case 'free':
        return Colors.green;
      case 'running':
        return Colors.orange;
      case 'billed':
        return Colors.red;
      default:
        return Colors.grey;
    }
  }
}
```

---

## 6. Routing Configuration (Go Router)

```dart
// lib/routing/app_router.dart
import 'package:go_router/go_router.dart';
import 'package:flutter/material.dart';
import 'package:mg_pos_app/screens/auth/login_screen.dart';
import 'package:mg_pos_app/screens/pos/billing_screen.dart';
import 'package:mg_pos_app/screens/kitchen/kitchen_display_screen.dart';
import 'package:mg_pos_app/screens/tables/table_management_screen.dart';
import 'package:mg_pos_app/screens/inventory/inventory_screen.dart';
import 'package:mg_pos_app/screens/reports/reports_screen.dart';

final goRouterProvider = GoRouter(
  initialLocation: '/login',
  routes: [
    GoRoute(
      path: '/login',
      builder: (context, state) => const LoginScreen(),
    ),
    GoRoute(
      path: '/billing',
      builder: (context, state) => const BillingScreen(),
    ),
    GoRoute(
      path: '/kitchen',
      builder: (context, state) => KitchenDisplayScreen(),
    ),
    GoRoute(
      path: '/tables',
      builder: (context, state) => TableManagementScreen(),
    ),
    GoRoute(
      path: '/inventory',
      builder: (context, state) => const InventoryScreen(),
    ),
    GoRoute(
      path: '/reports',
      builder: (context, state) => const ReportsScreen(),
    ),
  ],
  redirect: (context, state) {
    // Handle authentication redirects
    final isLoggedIn = false; // Check from auth provider
    if (!isLoggedIn && state.subloc != '/login') {
      return '/login';
    }
    return null;
  },
);
```

---

## 7. Themes & Styling

```dart
// lib/theme/app_theme.dart
import 'package:flutter/material.dart';

class AppTheme {
  static ThemeData lightTheme = ThemeData(
    useMaterial3: true,
    colorScheme: ColorScheme.fromSeed(
      seedColor: const Color(0xFF2563EB),
      brightness: Brightness.light,
    ),
    appBarTheme: const AppBarTheme(
      elevation: 2,
      centerTitle: true,
    ),
    elevatedButtonTheme: ElevatedButtonThemeData(
      style: ElevatedButton.styleFrom(
        padding: const EdgeInsets.symmetric(horizontal: 20, vertical: 12),
        shape: RoundedRectangleBorder(
          borderRadius: BorderRadius.circular(8),
        ),
      ),
    ),
    inputDecorationTheme: InputDecorationTheme(
      border: OutlineInputBorder(
        borderRadius: BorderRadius.circular(8),
      ),
      contentPadding: const EdgeInsets.symmetric(horizontal: 16, vertical: 12),
    ),
  );

  static ThemeData darkTheme = ThemeData(
    useMaterial3: true,
    brightness: Brightness.dark,
    colorScheme: ColorScheme.fromSeed(
      seedColor: const Color(0xFF2563EB),
      brightness: Brightness.dark,
    ),
  );
}
```

---

## 8. Main Entry Point

```dart
// lib/main.dart
import 'package:flutter/material.dart';
import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:mg_pos_app/theme/app_theme.dart';
import 'package:mg_pos_app/routing/app_router.dart';

void main() async {
  WidgetsFlutterBinding.ensureInitialized();
  
  // Initialize local storage
  await Hive.initFlutter();
  
  runApp(
    const ProviderScope(
      child: MyApp(),
    ),
  );
}

class MyApp extends ConsumerWidget {
  const MyApp({Key? key}) : super(key: key);

  @override
  Widget build(BuildContext context, WidgetRef ref) {
    final goRouter = ref.watch(goRouterProvider);

    return MaterialApp.router(
      title: 'MG Restaurant POS',
      theme: AppTheme.lightTheme,
      darkTheme: AppTheme.darkTheme,
      routerConfig: goRouter,
      debugShowCheckedModeBanner: false,
    );
  }
}
```

---

## 9. Build Configuration

### 9.1 Android (pubspec.yaml Android section)
```yaml
flutter:
  uses-material-design: true
  assets:
    - assets/images/
    - assets/icons/

# android/app/build.gradle
android {
  compileSdkVersion 34
  defaultConfig {
    applicationId "com.mg.pos"
    minSdkVersion 21
    targetSdkVersion 34
  }
}
```

### 9.2 iOS (Podfile)
```ruby
platform :ios, '12.0'

target 'Runner' do
  flutter_root = File.expand_path(File.join(packages_path, 'flutter'))
  load File.join(flutter_root, 'packages', 'flutter_tools', 'bin', 'podhelper')

  flutter_ios_podfile_setup
end
```

### 9.3 Windows (windows/CMakeLists.txt)
```cmake
cmake_minimum_required(VERSION 3.14)
project(mg_pos_app LANGUAGES CXX)

set(BINARY_NAME "mg_pos_app")
set(CMAKE_VERBOSE_MAKEFILE ON)

add_executable(${BINARY_NAME} WIN32
  runner.cpp
  utils.cpp
  utils.h
)
```

### 9.4 Linux (linux/CMakeLists.txt)
```cmake
cmake_minimum_required(VERSION 3.10)
project(mg_pos_app LANGUAGES CXX)

set(BINARY_NAME "mg_pos_app")
set(CMAKE_CXX_STANDARD 14)

add_executable(${BINARY_NAME}
  main.cc
  flutter_window.cc
  flutter_window.h
)
```

---

## 10. Cross-Platform Build & Deployment

### 10.1 Android APK
```bash
# Build release APK
flutter build apk --release

# Build split APKs (for different architectures)
flutter build apk --split-per-abi --release

# Output: build/app/outputs/flutter-apk/app-release.apk
```

### 10.2 iOS IPA
```bash
# Build release IPA
flutter build ios --release

# Archive and export for App Store
xcode-project archive
xcode-project export
```

### 10.3 Windows EXE
```bash
# Build release Windows app
flutter build windows --release

# Output: build/windows/runner/Release/mg_pos_app.exe
```

### 10.4 Linux AppImage
```bash
# Build release Linux app
flutter build linux --release

# Create AppImage (requires additional tools)
# Output: build/linux/x64/release/bundle/
```

---

## 11. Platform-Specific Features

### 11.1 Android & iOS Printer Integration
```dart
// Android: Use ESC/POS Bluetooth
import 'package:esc_pos_bluetooth/esc_pos_bluetooth.dart';

// iOS: Use Network Printer (WiFi)
import 'package:esc_pos_network/esc_pos_network.dart';
```

### 11.2 Windows & Linux Local Printing
```dart
// Windows/Linux: Use native printing
import 'package:printing/printing.dart';
import 'package:pdf/pdf.dart';
```

### 11.3 Responsive Layout
```dart
class ResponsiveLayout extends StatelessWidget {
  final Widget mobilelayout;
  final Widget tabletLayout;
  final Widget desktopLayout;

  @override
  Widget build(BuildContext context) {
    return LayoutBuilder(
      builder: (context, constraints) {
        if (constraints.maxWidth < 600) {
          return mobileLayout;
        } else if (constraints.maxWidth < 1200) {
          return tabletLayout;
        } else {
          return desktopLayout;
        }
      },
    );
  }
}
```

---

## 12. Environment Configuration

```dart
// lib/config/environment.dart
class Environment {
  static const String apiUrl = String.fromEnvironment(
    'API_URL',
    defaultValue: 'http://localhost:8000/api/v1',
  );
  
  static const String socketUrl = String.fromEnvironment(
    'SOCKET_URL',
    defaultValue: 'http://localhost:8000',
  );
  
  static const String environment = String.fromEnvironment(
    'ENV',
    defaultValue: 'development',
  );
}

// Run with: flutter run --dart-define=API_URL=https://api.example.com
```

---

## 13. Performance Optimizations

- **Widget Optimization**: Use const constructors where possible
- **Image Caching**: Implement image caching with `CachedNetworkImage`
- **Lazy Loading**: Use `ListView.builder` instead of `ListView`
- **State Management**: Use Riverpod selectors to rebuild only affected widgets
- **Database**: Use Hive for local caching
- **Async Operations**: Use Future/Stream with proper error handling

---

## 14. Security Considerations

- **Token Storage**: Use Flutter Secure Storage for JWT tokens (Keychain/Keystore)
- **HTTPS**: Use SSL pinning for backend communication
- **Input Validation**: Validate all user inputs
- **Sensitive Data**: Never log sensitive information
- **Database Encryption**: Encrypt Hive database for sensitive local data

---

## Summary of Changes

| Aspect | React | Flutter |
|--------|-------|---------|
| **Language** | JavaScript/JSX | Dart |
| **Platforms** | Web only | Android, iOS, Windows, Linux, Web |
| **State Mgmt** | Context API | Riverpod / GetX |
| **Styling** | CSS Modules | Flutter Widgets |
| **HTTP** | Axios | Dio |
| **Forms** | React Hook Form | Flutter Form Builder |
| **Routing** | React Router | Go Router |
| **Build** | Vite/Webpack | Flutter CLI |
| **Deployment** | npm build | flutter build [platform] |

---

**Flutter Frontend Architecture v1.0**
*MG Restaurant POS - Cross-Platform (Android, iOS, Windows, Linux)*
*Replaces React 18 Design - January 17, 2026*
