package events;

/**
 * Evento: El carrito fue pagado y cerrado.
 */
public class CheckedOutEvent extends Event {
    
    public CheckedOutEvent(String cartId) {
        super(cartId);
    }
}
