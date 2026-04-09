package core;

import events.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * ENTIDAD DE DOMINIO - EVENT SOURCING
 * 
 * En arquitecturas tradicionales, esta clase guardaría su "Estado"
 * (Las variables id, isActive, items) directamente en la Base de Datos.
 * 
 * En Event Sourcing, esta clase RECONSTRUYE su estado aplicando 
 * el historial de eventos desde cero. Y cuando hace una acción, 
 * NO muta la base de datos, sino que emite un nuevo evento.
 */
public class ShoppingCart {

    // ESTADO INTERNO
    private String id;
    private String customerId;
    private boolean isActive;
    private final Map<String, Integer> items = new HashMap<>();
    
    // Lista temporal de eventos nuevos que no han sido guardados
    private final List<Event> uncommittedEvents = new ArrayList<>();

    // ────────────────────────────────────────────────────────
    // 1. CONSTRUCTORES Y RECONSTRUCCIÓN (Load from History)
    // ────────────────────────────────────────────────────────

    /**
     * Constructor usado para RECONSTRUIR el estado a partir de eventos pasados.
     */
    public ShoppingCart(List<Event> history) {
        for (Event event : history) {
            apply(event);
        }
    }

    /**
     * Constructor usado para CREAR un carrito nuevo por primera vez.
     */
    public ShoppingCart(String id, String customerId) {
        // En vez de mutar directamente 'this.id = id', emitimos el evento.
        CartCreatedEvent event = new CartCreatedEvent(id, customerId);
        
        // Lo aplicamos a la memoria actual
        apply(event);
        
        // Lo guardamos como algo "Por guardar" en la DB de eventos
        uncommittedEvents.add(event);
    }

    // ────────────────────────────────────────────────────────
    // 2. COMANDOS / ACCIONES DEL USUARIO (Write Operations)
    // ────────────────────────────────────────────────────────

    public void addItem(String sku, int quantity, double price) {
        if (!isActive) throw new IllegalStateException("Cart is already checked out.");
        if (quantity <= 0) throw new IllegalArgumentException("Quantity must be positive.");

        ItemAddedEvent event = new ItemAddedEvent(this.id, sku, quantity, price);
        apply(event);
        uncommittedEvents.add(event);
    }

    public void removeItem(String sku) {
        if (!isActive) throw new IllegalStateException("Cart is already checked out.");
        if (!items.containsKey(sku)) throw new IllegalArgumentException("Item not in cart.");

        ItemRemovedEvent event = new ItemRemovedEvent(this.id, sku);
        apply(event);
        uncommittedEvents.add(event);
    }

    public void checkout() {
        if (!isActive) throw new IllegalStateException("Cart is already checked out.");
        if (items.isEmpty()) throw new IllegalStateException("Cannot checkout an empty cart.");

        CheckedOutEvent event = new CheckedOutEvent(this.id);
        apply(event);
        uncommittedEvents.add(event);
    }

    // ────────────────────────────────────────────────────────
    // 3. APLICADOR DE EVENTOS (State Mutator)
    // ────────────────────────────────────────────────────────
    
    /**
     * Este es el ÚNICO lugar donde el estado interno muta.
     * Toma un evento, decide de qué tipo es, y actualiza las variables.
     */
    private void apply(Event event) {
        if (event instanceof CartCreatedEvent) {
            CartCreatedEvent e = (CartCreatedEvent) event;
            this.id = e.entityId;
            this.customerId = e.customerId;
            this.isActive = true;
        } 
        else if (event instanceof ItemAddedEvent) {
            ItemAddedEvent e = (ItemAddedEvent) event;
            int currentQty = this.items.getOrDefault(e.sku, 0);
            this.items.put(e.sku, currentQty + e.quantity);
        } 
        else if (event instanceof ItemRemovedEvent) {
            ItemRemovedEvent e = (ItemRemovedEvent) event;
            this.items.remove(e.sku);
        } 
        else if (event instanceof CheckedOutEvent) {
            this.isActive = false;
        }
    }

    // ────────────────────────────────────────────────────────
    // 4. MÉTODOS DE INFRAESTRUCTURA
    // ────────────────────────────────────────────────────────

    public List<Event> getUncommittedEvents() {
        return new ArrayList<>(uncommittedEvents);
    }

    public void clearUncommittedEvents() {
        uncommittedEvents.clear();
    }

    // Getters
    public String getId() { return id; }
    public boolean isActive() { return isActive; }
    public int getTotalItems() { return items.values().stream().mapToInt(Integer::intValue).sum(); }
    
    @Override
    public String toString() {
        return String.format("Cart[ID=%s, Active=%s, ItemsCount=%d, UniqueItems=%s]", 
               id.substring(0, 8), isActive, getTotalItems(), items.keySet());
    }
}
