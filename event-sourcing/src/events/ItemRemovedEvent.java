package events;

/**
 * Evento: Un item fue retirado del carrito.
 */
public class ItemRemovedEvent extends Event {
    public final String sku;

    public ItemRemovedEvent(String cartId, String sku) {
        super(cartId);
        this.sku = sku;
    }
}
