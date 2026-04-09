package notifications;

import broker.MessageBroker;
import shared.events.OrderPlacedEvent;

import java.util.ArrayList;
import java.util.List;

/**
 * ╔══════════════════════════════════════════════════════════════╗
 * ║       MICROSERVICIO: NOTIFICATION SERVICE                    ║
 * ║                                                              ║
 * ║  Responsabilidad única: enviar notificaciones.               ║
 * ║                                                              ║
 * ║  Comunicación: SOLO ASÍNCRONA (consume eventos del broker)   ║
 * ║    ← suscribe a topic 'order.placed'                         ║
 * ║                                                              ║
 * ║  NO tiene endpoints HTTP propios.                            ║
 * ║  NO conoce a OrderService, UserService, ni ProductService.   ║
 * ║  Solo conoce el contrato del evento: OrderPlacedEvent.       ║
 * ╚══════════════════════════════════════════════════════════════╝
 *
 * Este es el ejemplo más puro de desacoplamiento via eventos:
 * OrderService y NotificationService no se conocen entre sí.
 * Solo se comunican a través del contrato del evento.
 */
public class NotificationService {

    // Historial de notificaciones enviadas (BD propia)
    private final List<String> sentNotifications = new ArrayList<>();

    public NotificationService(MessageBroker broker) {
        System.out.println("  [NotificationService] ✅ Iniciado. Suscribiéndose a eventos...");

        // Se suscribe al topic 'order.placed' en el broker
        broker.subscribeToOrderPlaced(this::handleOrderPlaced);
    }

    // ─── Manejador del evento ─────────────────────────────────────────────────

    /**
     * Reacciona al evento ORDER_PLACED.
     * Este método es llamado automáticamente por el broker cuando
     * se publica un evento en el topic 'order.placed'.
     */
    private void handleOrderPlaced(OrderPlacedEvent event) {
        System.out.println("\n  [NotificationService] 📬 Evento recibido: ORDER_PLACED #" + event.orderId);

        // Simula envío de email de confirmación
        String emailContent = buildConfirmationEmail(event);
        sendEmail(event.userEmail, "✅ Confirmación de tu orden #" + event.orderId, emailContent);

        // Simula envío de notificación push
        sendPushNotification(event.userId,
            "Tu orden #" + event.orderId + " fue confirmada. Total: $" + String.format("%.2f", event.total));
    }

    // ─── Métodos de envío (simulados) ─────────────────────────────────────────

    private void sendEmail(String to, String subject, String body) {
        String log = String.format("[EMAIL] Para: %s | Asunto: %s", to, subject);
        System.out.println("  [NotificationService] " + log);
        System.out.println("  [NotificationService] " + body);
        sentNotifications.add(log);
    }

    private void sendPushNotification(int userId, String message) {
        String log = String.format("[PUSH]  UserId: %d | Mensaje: %s", userId, message);
        System.out.println("  [NotificationService] " + log);
        sentNotifications.add(log);
    }

    private String buildConfirmationEmail(OrderPlacedEvent event) {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("  ┌─ Hola %s,%n", event.userName));
        sb.append( "  │  Tu orden ha sido confirmada:%n");
        if (event.itemDescriptions != null) {
            for (String item : event.itemDescriptions) {
                sb.append("  │    • ").append(item).append("%n");
            }
        }
        sb.append(String.format("  │  Total: $%.2f%n", event.total));
        sb.append("  └─ ¡Gracias por tu compra!");
        return sb.toString().replace("%n", "\n");
    }

    public List<String> getSentNotifications() {
        return new ArrayList<>(sentNotifications);
    }
}
