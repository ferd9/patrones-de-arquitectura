package events;

/**
 * Evento: El carrito ha sido creado.
 */
public class CartCreatedEvent extends Event {
    public final String customerId;

    public CartCreatedEvent(String cartId, String customerId) {
        super(cartId);
        this.customerId = customerId;
    }
}
