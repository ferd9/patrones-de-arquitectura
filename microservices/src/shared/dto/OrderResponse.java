package shared.dto;

import java.util.List;

/** Respuesta del OrderService: contrato público de una Orden. */
public class OrderResponse {
    public final int          orderId;
    public final int          userId;
    public final String       userName;
    public final List<String> items;      // descripción de cada ítem
    public final double       total;
    public final String       status;
    public final boolean      success;
    public final String       errorMessage;

    private OrderResponse(int orderId, int userId, String userName,
                          List<String> items, double total,
                          String status, boolean success, String errorMessage) {
        this.orderId      = orderId;
        this.userId       = userId;
        this.userName     = userName;
        this.items        = items;
        this.total        = total;
        this.status       = status;
        this.success      = success;
        this.errorMessage = errorMessage;
    }

    public static OrderResponse of(int orderId, int userId, String userName,
                                   List<String> items, double total, String status) {
        return new OrderResponse(orderId, userId, userName, items, total, status, true, null);
    }

    public static OrderResponse error(String message) {
        return new OrderResponse(-1, -1, null, null, 0, "ERROR", false, message);
    }

    @Override
    public String toString() {
        if (!success) return "Order{ERROR: " + errorMessage + "}";
        return String.format("Order{id=%d, user='%s', total=$%.2f, status='%s', items=%d}",
                orderId, userName, total, status, items != null ? items.size() : 0);
    }
}
