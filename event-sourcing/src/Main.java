import core.ShoppingCart;
import events.Event;
import store.EventStore;

import java.util.List;
import java.util.UUID;

/**
 * PUNTO DE ENTRADA - EVENT SOURCING
 * 
 * Demuestra cómo una entidad NUNCA se guarda a sí misma (ni a sus variables)
 * en la base de datos de verdad, sino que se reconstruye leyendo la base
 * de datos de "sucesos ocurridos".
 */
public class Main {
    public static void main(String[] args) {
        System.out.println("====== INICIANDO SISTEMA EVENT SOURCING ======\n");

        EventStore db = new EventStore();
        
        // El ID será generado y usado como llave universal
        String cartId = UUID.randomUUID().toString();

        System.out.println("--- FASE 1: Cliente interactúa con el sistema (Día 1) ---");
        
        // 1. Un cliente entra a la tienda y consigue un carrito
        ShoppingCart miCarrito = new ShoppingCart(cartId, "USER-123");
        
        // Añade Cosas
        miCarrito.addItem("LAPTOP-MAC", 1, 1500.00);
        miCarrito.addItem("MOUSE-LOGI", 2, 25.00);
        System.out.println("Estado Carrito Actual: " + miCarrito);

        // Termina su sesión, pero NO guardamos "miCarrito" con "Hibernate/JPA".
        // Guardamos los RESULTADOS de sus acciones (Los Eventos Generados).
        db.saveEvents(cartId, miCarrito.getUncommittedEvents());
        miCarrito.clearUncommittedEvents();
        
        
        System.out.println("\n--- FASE 2: Cliente regresa (Día 2) ---");
        System.out.println("El objeto 'ShoppingCart' de ayer fue destruido de memoria.");
        System.out.println("Vamos a reconstruirlo a partir del historial de la base de datos.");
        
        // Conseguimos todo lo que ha pasado con el carrito 'cartId' desde que la empresa existe
        List<Event> historialSucesos = db.getEventsForEntity(cartId);
        
        // ¡RECONSTRUIMOS el estado desde cero!
        ShoppingCart carritoReconstruido = new ShoppingCart(historialSucesos);
        System.out.println("Estado Carrito Recuperado: " + carritoReconstruido);

        // El cliente quita el mouse
        carritoReconstruido.removeItem("MOUSE-LOGI");
        // El cliente paga
        carritoReconstruido.checkout();
        
        System.out.println("Estado Carrito Final: " + carritoReconstruido);

        // Volvemos a guardar SOLO los eventos nuevos que acaban de ocurrir
        db.saveEvents(cartId, carritoReconstruido.getUncommittedEvents());
        carritoReconstruido.clearUncommittedEvents();
        
        System.out.println("\n--- FOTO FINAL DE LA BASE DE DATOS ---");
        System.out.println("No hay tablas de Carritos, ni de Items. Solo un montón de EVENTOS inmutables.");
        for(Event e : db.getEventsForEntity(cartId)) {
            System.out.println("  LOG: " + e.getClass().getSimpleName() + " at " + e.timestamp);
        }
    }
}
