package broker;

import shared.events.OrderPlacedEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * MESSAGE BROKER - Simula Kafka / RabbitMQ en memoria.
 *
 * El broker es el componente central de la comunicación ASÍNCRONA entre microservicios.
 * Permite que los servicios se comuniquen sin conocerse entre sí directamente.
 *
 * Principio de desacoplamiento:
 *   - El PRODUCTOR publica un evento y NO sabe quién lo va a consumir.
 *   - El CONSUMIDOR se suscribe a un topic y NO sabe quién lo publicó.
 *
 * ┌────────────────────────────────────────────────────────────────┐
 * │  OrderService ──publica──► [BROKER] ──entrega──► NotifService  │
 * │                              topic:               (subscriber) │
 * │                           "order.placed"                       │
 * └────────────────────────────────────────────────────────────────┘
 *
 * En producción:
 *   - Kafka: garantiza orden, alta throughput, persiste mensajes.
 *   - RabbitMQ: más simple, ideal para colas de trabajo y routing.
 */
public class MessageBroker {

    private static final MessageBroker INSTANCE = new MessageBroker();

    // Simula los canales (topics) del broker
    private final List<Consumer<OrderPlacedEvent>> orderPlacedSubscribers = new ArrayList<>();

    private MessageBroker() {}

    public static MessageBroker getInstance() {
        return INSTANCE;
    }

    // ─── Subscripción a topics ────────────────────────────────────────────────

    /**
     * Un servicio se suscribe al topic "order.placed".
     * Será notificado cada vez que se publique un evento en ese topic.
     */
    public void subscribeToOrderPlaced(Consumer<OrderPlacedEvent> handler) {
        orderPlacedSubscribers.add(handler);
        System.out.println("  [BROKER] Nuevo suscriptor registrado en topic 'order.placed'.");
    }

    // ─── Publicación de eventos ───────────────────────────────────────────────

    /**
     * Un servicio publica un evento en el topic "order.placed".
     * El broker entrega el evento a todos los suscriptores de forma asíncrona.
     * (Aquí lo hacemos síncrono por simplicidad, pero en producción sería async.)
     */
    public void publishOrderPlaced(OrderPlacedEvent event) {
        System.out.println("\n  ╔═══════════════════════════════════════════════════════╗");
        System.out.println("  ║  [BROKER] Evento publicado: ORDER_PLACED              ║");
        System.out.printf ("  ║  topic: 'order.placed' │ orderId: %-5d              ║%n", event.orderId);
        System.out.println("  ╚═══════════════════════════════════════════════════════╝");

        // Entrega el evento a todos los suscriptores
        for (Consumer<OrderPlacedEvent> subscriber : orderPlacedSubscribers) {
            System.out.println("  [BROKER] Entregando evento a suscriptor...");
            subscriber.accept(event);
        }
    }
}
