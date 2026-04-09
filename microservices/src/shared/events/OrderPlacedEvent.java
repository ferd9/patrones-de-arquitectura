package shared.events;

import java.time.LocalDateTime;
import java.util.List;

/**
 * EVENTO de dominio: "Una orden fue creada".
 *
 * Los eventos son mensajes INMUTABLES que describen algo que ya ocurrió.
 * Se publican en el broker y cualquier servicio suscrito puede reaccionar.
 *
 * Convención de nombres: siempre en PASADO (OrderPlaced, UserRegistered, PaymentFailed).
 *
 * En producción este evento viajaría como JSON a través de Kafka o RabbitMQ.
 */
public class OrderPlacedEvent {

    public final String        eventType  = "ORDER_PLACED";
    public final LocalDateTime occurredAt = LocalDateTime.now();

    public final int          orderId;
    public final int          userId;
    public final String       userName;
    public final String       userEmail;
    public final double       total;
    public final List<String> itemDescriptions;

    public OrderPlacedEvent(int orderId, int userId, String userName,
                            String userEmail, double total, List<String> itemDescriptions) {
        this.orderId          = orderId;
        this.userId           = userId;
        this.userName         = userName;
        this.userEmail        = userEmail;
        this.total            = total;
        this.itemDescriptions = itemDescriptions;
    }
}
