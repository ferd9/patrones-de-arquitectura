package gateway;

import notifications.NotificationService;
import orders.OrderService;
import products.ProductService;
import shared.dto.OrderItemRequest;
import shared.dto.OrderResponse;
import shared.dto.ProductResponse;
import shared.dto.UserResponse;
import users.UserService;

import java.util.List;
import java.util.Scanner;

/**
 * API GATEWAY - Punto de entrada único al ecosistema de microservicios.
 *
 * El API Gateway actúa como un reverse proxy: recibe todas las peticiones
 * externas y las enruta al microservicio correcto.
 *
 * Responsabilidades del API Gateway:
 *   ✅ Enrutamiento de requests a los servicios correctos.
 *   ✅ Autenticación/autorización (aquí simplificada).
 *   ✅ Rate limiting (no implementado en este ejemplo).
 *   ✅ Logging centralizado de requests.
 *   ✅ Transformación de requests/responses si es necesario.
 *
 * ┌──────────────────────────────────────────────────────────────────┐
 * │                                                                  │
 * │   Cliente ──► [API GATEWAY :8080]                                │
 * │                    │                                             │
 * │         ┌──────────┼──────────┐                                  │
 * │         ▼          ▼          ▼                                  │
 * │    :8081        :8082       :8083                                │
 * │  UserSvc    ProductSvc   OrderSvc ──►[BROKER]──► NotifSvc       │
 * │                                                                  │
 * └──────────────────────────────────────────────────────────────────┘
 *
 * En producción: Kong, AWS API Gateway, Nginx, Spring Cloud Gateway.
 */
public class ApiGateway {

    private final UserService         userService;
    private final ProductService      productService;
    private final OrderService        orderService;
    private final NotificationService notificationService;
    private final Scanner             scanner;

    public ApiGateway(UserService userService, ProductService productService,
                      OrderService orderService, NotificationService notificationService) {
        this.userService         = userService;
        this.productService      = productService;
        this.orderService        = orderService;
        this.notificationService = notificationService;
        this.scanner             = new Scanner(System.in);
    }

    // ─── Bucle principal ──────────────────────────────────────────────────────

    public void start() {
        System.out.println("\n╔══════════════════════════════════════════════════╗");
        System.out.println("║      🛒 E-Commerce Microservices Demo            ║");
        System.out.println("║      API Gateway  →  :8080                       ║");
        System.out.println("╚══════════════════════════════════════════════════╝");

        boolean running = true;
        while (running) {
            printMenu();
            int option = readInt("➤ Opción: ");

            switch (option) {
                case 1 -> routeGetProducts();
                case 2 -> routeGetUser();
                case 3 -> routePlaceOrder();
                case 4 -> routeGetOrder();
                case 5 -> routeGetUserOrders();
                case 6 -> routeRegisterUser();
                case 7 -> showNotifications();
                case 0 -> running = false;
                default -> System.out.println("⚠ Opción inválida.");
            }
        }
        System.out.println("\n👋 API Gateway detenido.");
    }

    // ─── Handlers de rutas ────────────────────────────────────────────────────

    /** GET /products → enruta a ProductService */
    private void routeGetProducts() {
        log("GET /products → ProductService :8082");
        List<ProductResponse> products = productService.getAllProducts();
        System.out.println("\n📦 Catálogo de productos:");
        products.forEach(p -> System.out.printf(
                "  [%d] %-25s $%7.2f  (stock: %d)%n",
                p.id, p.name, p.price, p.availableStock));
    }

    /** GET /users/{id} → enruta a UserService */
    private void routeGetUser() {
        int id = readInt("ID de usuario: ");
        log("GET /users/" + id + " → UserService :8081");
        UserResponse user = userService.findUser(id);
        System.out.println(user.found ? "\n👤 " + user : "\n❌ Usuario no encontrado.");
    }

    /** POST /orders → enruta a OrderService */
    private void routePlaceOrder() {
        int userId = readInt("ID de usuario: ");
        int numItems = readInt("¿Cuántos productos? ");

        List<OrderItemRequest> items = new java.util.ArrayList<>();
        for (int i = 0; i < numItems; i++) {
            int productId = readInt("  Producto ID #" + (i + 1) + ": ");
            int qty       = readInt("  Cantidad:      ");
            items.add(new OrderItemRequest(productId, qty));
        }

        log("POST /orders → OrderService :8083");
        OrderResponse result = orderService.placeOrder(userId, items);

        if (result.success) {
            System.out.println("\n✅ Orden creada exitosamente:");
            System.out.println("  Orden #" + result.orderId + " | " + result.userName);
            System.out.println("  Items:");
            result.items.forEach(item -> System.out.println("    • " + item));
            System.out.printf("  Total: $%.2f | Estado: %s%n", result.total, result.status);
        } else {
            System.out.println("\n❌ Error al crear orden: " + result.errorMessage);
        }
    }

    /** GET /orders/{id} → enruta a OrderService */
    private void routeGetOrder() {
        int id = readInt("ID de orden: ");
        log("GET /orders/" + id + " → OrderService :8083");
        OrderResponse order = orderService.getOrder(id);
        if (order.success) {
            System.out.println("\n📋 " + order);
            order.items.forEach(item -> System.out.println("  • " + item));
        } else {
            System.out.println("\n❌ " + order.errorMessage);
        }
    }

    /** GET /orders?userId={id} → enruta a OrderService */
    private void routeGetUserOrders() {
        int userId = readInt("ID de usuario: ");
        log("GET /orders?userId=" + userId + " → OrderService :8083");
        List<OrderResponse> orders = orderService.getOrdersByUser(userId);
        if (orders.isEmpty()) {
            System.out.println("\n⚠ No hay órdenes para este usuario.");
        } else {
            System.out.println("\n📋 Órdenes del usuario " + userId + ":");
            orders.forEach(o -> System.out.println("  " + o));
        }
    }

    /** POST /users → enruta a UserService */
    private void routeRegisterUser() {
        System.out.print("Nombre: "); String name  = scanner.nextLine();
        System.out.print("Email:  "); String email = scanner.nextLine();
        log("POST /users → UserService :8081");
        try {
            UserResponse user = userService.register(name, email);
            System.out.println("\n✅ Usuario registrado: " + user);
        } catch (IllegalArgumentException e) {
            System.out.println("\n❌ " + e.getMessage());
        }
    }

    /** Muestra el historial de notificaciones enviadas */
    private void showNotifications() {
        List<String> notifications = notificationService.getSentNotifications();
        System.out.println("\n📬 Notificaciones enviadas (" + notifications.size() + "):");
        if (notifications.isEmpty()) {
            System.out.println("  (Ninguna aún. Crea una orden primero.)");
        } else {
            notifications.forEach(n -> System.out.println("  " + n));
        }
    }

    // ─── Helpers ──────────────────────────────────────────────────────────────

    private void log(String route) {
        System.out.println("\n  [Gateway :8080] Enrutando → " + route);
    }

    private void printMenu() {
        System.out.println("\n┌──────────────────────────────────────────────┐");
        System.out.println("│  API GATEWAY - Rutas disponibles             │");
        System.out.println("├──────────────────────────────────────────────┤");
        System.out.println("│  1. GET  /products        (ProductService)   │");
        System.out.println("│  2. GET  /users/{id}      (UserService)      │");
        System.out.println("│  3. POST /orders          (OrderService)     │");
        System.out.println("│  4. GET  /orders/{id}     (OrderService)     │");
        System.out.println("│  5. GET  /orders?userId=X (OrderService)     │");
        System.out.println("│  6. POST /users           (UserService)      │");
        System.out.println("│  7. Ver notificaciones enviadas              │");
        System.out.println("│  0. Salir                                    │");
        System.out.println("└──────────────────────────────────────────────┘");
    }

    private int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            try { return Integer.parseInt(scanner.nextLine().trim()); }
            catch (NumberFormatException e) { System.out.println("  ⚠ Número inválido."); }
        }
    }
}
