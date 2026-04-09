package events;

/**
 * Evento: Un item fue agregado al carrito.
 */
public class ItemAddedEvent extends Event {
    public final String sku;
    public final int quantity;
    public final double price;

    public ItemAddedEvent(String cartId, String sku, int quantity, double price) {
        super(cartId);
        this.sku = sku;
        this.quantity = quantity;
        this.price = price;
    }
}
