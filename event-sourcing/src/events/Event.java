package events;

import java.util.Date;
import java.util.UUID;

/**
 * INTERFAZ BASE PARA EVENTOS
 * 
 * En Event Sourcing, los eventos son la fuente única de la verdad.
 * Son inmutables (no pueden cambiar una vez creados) y representan
 * algo que ya ocurrió en el pasado.
 */
public abstract class Event {
    public final String eventId;
    public final String entityId;
    public final Date timestamp;

    public Event(String entityId) {
        this.eventId = UUID.randomUUID().toString();
        this.entityId = entityId;
        this.timestamp = new Date();
    }
}
