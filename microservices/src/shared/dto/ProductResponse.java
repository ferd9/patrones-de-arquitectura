package shared.dto;

public class ProductResponse {
    public final int    id;
    public final String name;
    public final double price;
    public final int    availableStock;
    public final boolean found;

    private ProductResponse(int id, String name, double price, int stock, boolean found) {
        this.id             = id;
        this.name           = name;
        this.price          = price;
        this.availableStock = stock;
        this.found          = found;
    }

    public static ProductResponse of(int id, String name, double price, int stock) {
        return new ProductResponse(id, name, price, stock, true);
    }

    public static ProductResponse notFound() {
        return new ProductResponse(-1, null, 0, 0, false);
    }

    @Override
    public String toString() {
        return found
            ? String.format("Product{id=%d, name='%s', price=$%.2f, stock=%d}", id, name, price, availableStock)
            : "Product{NOT FOUND}";
    }
}
