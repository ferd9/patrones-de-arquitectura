package orders;

import broker.MessageBroker;
import products.ProductService;
import shared.dto.OrderItemRequest;
import shared.dto.OrderResponse;
import shared.dto.ProductResponse;
import shared.dto.UserResponse;
import shared.events.OrderPlacedEvent;
import users.UserService;

import java.util.*;
import java.util.stream.Collectors;

/**
 * ╔══════════════════════════════════════════════════════════════╗
 * ║          MICROSERVICIO: ORDER SERVICE                        ║
 * ║                                                              ║
 * ║  Responsabilidad única: gestión de órdenes de compra.        ║
 * ║                                                              ║
 * ║  Comunicación SÍNCRONA (simula llamadas HTTP REST):          ║
 * ║    → llama a UserService    para validar el usuario          ║
 * ║    → llama a ProductService para reservar stock              ║
 * ║                                                              ║
 * ║  Comunicación ASÍNCRONA (vía Message Broker):                ║
 * ║    → publica evento ORDER_PLACED al crear una orden          ║
 * ║                                                              ║
 * ║  Puerto simulado: :8083                                      ║
 * ╚══════════════════════════════════════════════════════════════╝
 *
 * IMPORTANTE: OrderService NO accede a la BD de UserService ni a la
 * de ProductService. Solo se comunica vía sus APIs públicas.
 */
public class OrderService {

    // ── Base de datos PROPIA ──────────────────────────────────────────────────

    private static class Order {
        int id; int userId; String userName; String userEmail;
        List<String> itemDescriptions; double total; String status;

        Order(int id, int userId, String userName, String userEmail,
              List<String> itemDescriptions, double total) {
            this.id               = id;
            this.userId           = userId;
            this.userName         = userName;
            this.userEmail        = userEmail;
            this.itemDescriptions = itemDescriptions;
            this.total            = total;
            this.status           = "CONFIRMED";
        }
    }

    private final Map<Integer, Order> db = new HashMap<>();
    private int nextId = 1;

    // ── Clientes de otros microservicios (simula HTTP clients) ────────────────
    // En producción: RestTemplate, WebClient, Feign Client, gRPC stub, etc.

    private final UserService    userClient;     // → llama a :8081
    private final ProductService productClient;  // → llama a :8082
    private final MessageBroker  broker;

    public OrderService(UserService userClient, ProductService productClient, MessageBroker broker) {
        this.userClient    = userClient;
        this.productClient = productClient;
        this.broker        = broker;
        System.out.println("  [OrderService] ✅ Iniciado en puerto :8083");
    }

    // ─── API pública ──────────────────────────────────────────────────────────

    /**
     * POST /orders
     * Crea una nueva orden. Orquesta llamadas a UserService y ProductService.
     */
    public OrderResponse placeOrder(int userId, List<OrderItemRequest> items) {
        System.out.println("\n  [OrderService] POST /orders ─────────────────────────");

        // 1. Validar usuario (llamada HTTP al UserService)
        UserResponse user = userClient.findUser(userId);
        if (!user.found) {
            return OrderResponse.error("Usuario no encontrado: ID " + userId);
        }
        System.out.println("  [OrderService] ✅ Usuario validado: " + user.name);

        // 2. Validar productos y reservar stock (llamadas HTTP al ProductService)
        List<String> descriptions = new ArrayList<>();
        double total = 0;

        for (OrderItemRequest item : items) {
            ProductResponse product = productClient.findProduct(item.productId);
            if (!product.found) {
                return OrderResponse.error("Producto no encontrado: ID " + item.productId);
            }
            if (!productClient.reserveStock(item.productId, item.quantity)) {
                return OrderResponse.error("Stock insuficiente para: " + product.name);
            }
            double subtotal = product.price * item.quantity;
            total += subtotal;
            descriptions.add(String.format("%dx %s @ $%.2f = $%.2f",
                    item.quantity, product.name, product.price, subtotal));
        }

        // 3. Crear la orden en la BD propia del servicio
        Order order = new Order(nextId++, userId, user.name, user.email, descriptions, total);
        db.put(order.id, order);
        System.out.printf("  [OrderService] ✅ Orden #%d creada. Total: $%.2f%n", order.id, total);

        // 4. Publicar evento asíncrono al broker (fire-and-forget)
        broker.publishOrderPlaced(
            new OrderPlacedEvent(order.id, userId, user.name, user.email, total, descriptions)
        );

        return OrderResponse.of(order.id, userId, user.name, descriptions, total, "CONFIRMED");
    }

    /** GET /orders/{id} */
    public OrderResponse getOrder(int orderId) {
        System.out.println("  [OrderService] GET /orders/" + orderId);
        Order order = db.get(orderId);
        if (order == null) return OrderResponse.error("Orden no encontrada: ID " + orderId);
        return OrderResponse.of(order.id, order.userId, order.userName,
                order.itemDescriptions, order.total, order.status);
    }

    /** GET /orders?userId={userId} */
    public List<OrderResponse> getOrdersByUser(int userId) {
        System.out.println("  [OrderService] GET /orders?userId=" + userId);
        return db.values().stream()
                .filter(o -> o.userId == userId)
                .map(o -> OrderResponse.of(o.id, o.userId, o.userName,
                        o.itemDescriptions, o.total, o.status))
                .collect(Collectors.toList());
    }
}
