package shared.dto;

/** Representa un ítem dentro de una orden (request hacia OrderService). */
public class OrderItemRequest {
    public final int productId;
    public final int quantity;

    public OrderItemRequest(int productId, int quantity) {
        this.productId = productId;
        this.quantity  = quantity;
    }
}
