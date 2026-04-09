package events;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * BASE DE TODOS LOS EVENTOS DE DOMINIO.
 *
 * Un evento de dominio es un registro INMUTABLE de algo que ya ocurrió.
 * Siempre se nombra en TIEMPO PASADO.
 *
 * Propiedades esenciales de un evento:
 *   - eventId:    identificador único del evento (no del agregado)
 *   - occurredAt: momento exacto en que ocurrió
 *   - eventType:  tipo de evento como string (útil para serialización)
 *
 * En producción estos eventos se serializan a JSON y viajan por
 * Kafka, RabbitMQ, AWS EventBridge, etc.
 */
public abstract class DomainEvent {

    public final String        eventId;
    public final String        eventType;
    public final LocalDateTime occurredAt;

    protected DomainEvent(String eventType) {
        this.eventId    = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        this.eventType  = eventType;
        this.occurredAt = LocalDateTime.now();
    }

    @Override
    public String toString() {
        return String.format("[%s] %s @ %s", eventId, eventType, occurredAt.toLocalTime());
    }
}
