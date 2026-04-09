import broker.MessageBroker;
import gateway.ApiGateway;
import notifications.NotificationService;
import orders.OrderService;
import products.ProductService;
import users.UserService;

/**
 * BOOTSTRAP DEL ECOSISTEMA DE MICROSERVICIOS
 *
 * En producción, cada servicio se iniciaría en un proceso/container separado.
 * Aquí los instanciamos juntos solo para demostrar el patrón.
 *
 * Orden de inicio típico en un entorno real:
 *   1. Infraestructura (Kafka, bases de datos)
 *   2. Servicios sin dependencias (UserService, ProductService)
 *   3. Servicios con dependencias (OrderService)
 *   4. Suscriptores de eventos (NotificationService)
 *   5. API Gateway (último en arrancar)
 *
 * ┌─────────────────────────────────────────────────────────────────┐
 * │  Arquitectura del sistema:                                      │
 * │                                                                 │
 * │  [Cliente]                                                      │
 * │      │                                                          │
 * │      ▼                                                          │
 * │  [API Gateway :8080]  ←── punto de entrada único               │
 * │      │                                                          │
 * │      ├──► [UserService    :8081]  ──► [DB Users]               │
 * │      │                                                          │
 * │      ├──► [ProductService :8082]  ──► [DB Products]            │
 * │      │                                                          │
 * │      └──► [OrderService   :8083]  ──► [DB Orders]              │
 * │               │         ▲                                       │
 * │               │         │ (sync REST calls)                     │
 * │               ▼         │                                       │
 * │          [Message Broker (Kafka)]                               │
 * │               │                                                 │
 * │               └──► [NotificationService]  ──► Email/Push       │
 * │                                                                 │
 * └─────────────────────────────────────────────────────────────────┘
 */
public class Main {

    public static void main(String[] args) {
        System.out.println("═══════════════════════════════════════════════════");
        System.out.println("          Iniciando servicios...                   ");
        System.out.println("═══════════════════════════════════════════════════");

        // 1. Infraestructura compartida: Message Broker
        MessageBroker broker = MessageBroker.getInstance();

        // 2. Servicios independientes (sin dependencias entre sí)
        UserService    userService    = new UserService();
        ProductService productService = new ProductService();

        // 3. NotificationService se suscribe al broker ANTES de que OrderService publique
        NotificationService notificationService = new NotificationService(broker);

        // 4. OrderService depende de UserService, ProductService y el Broker
        OrderService orderService = new OrderService(userService, productService, broker);

        // 5. API Gateway: punto de entrada único al ecosistema
        ApiGateway gateway = new ApiGateway(userService, productService, orderService, notificationService);

        System.out.println("═══════════════════════════════════════════════════");
        System.out.println("    ✅ Todos los servicios iniciados correctamente ");
        System.out.println("═══════════════════════════════════════════════════");

        gateway.start();
    }
}
