package store;

import events.Event;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * BASE DE DATOS DE EVENTOS (Event Store)
 * 
 * Un Event Store tiene dos características vitales:
 * 1. Es APPEND-ONLY (Solo Añadir). Jamás se puede hacer un UPDATE o DELETE
 *    de un evento pasado. El historial es sagrado y legalmente auditable.
 * 2. Guarda listas de eventos vinculadas a un "Entity ID" (En este caso, CartId).
 */
public class EventStore {

    // Simula una base de datos.
    // Key: Cart ID -> Value: Lista de Eventos que le han ocurrido en orden cronológico.
    private final Map<String, List<Event>> database = new HashMap<>();

    /**
     * Guarda nuevos eventos que generó un objeto.
     */
    public void saveEvents(String entityId, List<Event> uncommittedEvents) {
        if (uncommittedEvents.isEmpty()) return;

        List<Event> existingEvents = database.computeIfAbsent(entityId, k -> new ArrayList<>());
        
        System.out.println("   [EventStore] Appending " + uncommittedEvents.size() + " new event(s) for Entity " + entityId.substring(0,8));
        
        existingEvents.addAll(uncommittedEvents);
    }

    /**
     * Recupera TODO el historial de una entidad desde el día cero.
     * En casos extremos de millones de eventos se usan "Snapshots" (Fotografías).
     */
    public List<Event> getEventsForEntity(String entityId) {
        List<Event> history = database.get(entityId);
        if (history == null) {
            throw new IllegalArgumentException("No history found for entity: " + entityId);
        }
        return history;
    }
}
