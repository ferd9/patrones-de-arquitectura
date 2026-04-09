package eventbus;

import events.DomainEvent;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * EVENT BUS - El sistema nervioso central de la arquitectura EDA.
 *
 * El EventBus es el componente que desacopla COMPLETAMENTE a los productores
 * de los consumidores de eventos.
 *
 * ┌──────────────────────────────────────────────────────────────────────┐
 * │  Productor              EventBus               Consumidores          │
 * │                                                                      │
 * │  BankAccount ──publica──► [EVENT BUS] ──entrega──► NotificationHandler│
 * │   (no sabe quién        (enruta por tipo)         AuditHandler       │
 * │    va a recibir)                                  FraudHandler       │
 * │                                                   BalanceHandler     │
 * └──────────────────────────────────────────────────────────────────────┘
 *
 * Características:
 *   - Un evento puede tener MÚLTIPLES handlers.
 *   - Un handler puede suscribirse a MÚLTIPLES tipos de eventos.
 *   - El productor no necesita saber cuántos o cuáles handlers existen.
 *   - Agregar un nuevo handler NO requiere modificar el productor.
 *
 * En producción:
 *   - Kafka: topics, particiones, consumer groups.
 *   - RabbitMQ: exchanges, queues, routing keys.
 *   - AWS EventBridge: event buses, rules, targets.
 */
@SuppressWarnings({"unchecked", "rawtypes"})
public class EventBus {

    private static final EventBus INSTANCE = new EventBus();

    // Mapa: tipo de evento → lista de handlers suscritos
    private final Map<Class<?>, List<EventHandler>> handlers = new HashMap<>();

    // Log de todos los eventos publicados (Event Store ligero)
    private final List<DomainEvent> eventLog = new ArrayList<>();

    private EventBus() {}

    public static EventBus getInstance() {
        return INSTANCE;
    }

    // ─── Suscripción ──────────────────────────────────────────────────────────

    /**
     * Registra un handler para un tipo específico de evento.
     * Equivale a "suscribirse a un topic" en Kafka.
     */
    public <T extends DomainEvent> void subscribe(EventHandler<T> handler) {
        handlers
            .computeIfAbsent(handler.getEventType(), k -> new ArrayList<>())
            .add(handler);
        System.out.printf("  [EventBus] %-30s suscrito a: %s%n",
            handler.getClass().getSimpleName(),
            handler.getEventType().getSimpleName());
    }

    // ─── Publicación ──────────────────────────────────────────────────────────

    /**
     * Publica un evento en el bus.
     * El bus lo entrega a TODOS los handlers suscritos a ese tipo de evento.
     *
     * El productor llama publish() y NO espera respuesta de nadie.
     * Cada handler se ejecuta de forma independiente.
     */
    public <T extends DomainEvent> void publish(T event) {
        eventLog.add(event);

        System.out.println("\n  ╔══════════════════════════════════════════════════════════╗");
        System.out.printf ("  ║  [EventBus] 📢 EVENTO PUBLICADO: %-23s ║%n", event.eventType);
        System.out.printf ("  ║  ID: %-8s  Hora: %-35s ║%n", event.eventId, event.occurredAt.toLocalTime());
        System.out.println("  ╚══════════════════════════════════════════════════════════╝");

        List<EventHandler> eventHandlers = handlers.get(event.getClass());
        if (eventHandlers == null || eventHandlers.isEmpty()) {
            System.out.println("  [EventBus] ⚠ No hay handlers suscritos para: " + event.eventType);
            return;
        }

        System.out.printf("  [EventBus] Entregando a %d handler(s)...%n", eventHandlers.size());
        for (EventHandler handler : eventHandlers) {
            System.out.printf("  [EventBus]   → %s%n", handler.getClass().getSimpleName());
            handler.handle(event);
        }
    }

    // ─── Event Log (Event Store básico) ──────────────────────────────────────

    /** Retorna el historial completo de eventos publicados. */
    public List<DomainEvent> getEventLog() {
        return new ArrayList<>(eventLog);
    }

    public void printEventLog() {
        System.out.println("\n  📜 EVENT LOG (" + eventLog.size() + " eventos):");
        System.out.println("  ┌────────────┬──────────────────────────┬──────────┐");
        System.out.println("  │ ID         │ Tipo                     │ Hora     │");
        System.out.println("  ├────────────┼──────────────────────────┼──────────┤");
        for (DomainEvent e : eventLog) {
            System.out.printf("  │ %-10s │ %-24s │ %s │%n",
                e.eventId,
                e.eventType,
                e.occurredAt.toLocalTime().toString().substring(0, 8));
        }
        System.out.println("  └────────────┴──────────────────────────┴──────────┘");
    }
}
