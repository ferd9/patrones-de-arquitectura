package products;

import shared.dto.ProductResponse;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * ╔══════════════════════════════════════════════════════════════╗
 * ║          MICROSERVICIO: PRODUCT SERVICE                      ║
 * ║                                                              ║
 * ║  Responsabilidad única: catálogo y stock de productos.       ║
 * ║  Base de datos: independiente (NO compartida).               ║
 * ║                                                              ║
 * ║  Puerto simulado: :8082                                      ║
 * ║  Endpoints expuestos:                                        ║
 * ║    GET  /products            → getAllProducts()              ║
 * ║    GET  /products/{id}       → findProduct(id)              ║
 * ║    POST /products/{id}/reserve → reserveStock(id, qty)      ║
 * ╚══════════════════════════════════════════════════════════════╝
 */
public class ProductService {

    // ── Base de datos PROPIA del microservicio ────────────────────────────────

    private static class Product {
        int id; String name; double price; int stock;
        Product(int id, String name, double price, int stock) {
            this.id = id; this.name = name; this.price = price; this.stock = stock;
        }
    }

    private final Map<Integer, Product> db = new HashMap<>();
    private int nextId = 1;

    public ProductService() {
        System.out.println("  [ProductService] ✅ Iniciado en puerto :8082");
        addProduct("Laptop Pro 15",    1299.99, 10);
        addProduct("Wireless Mouse",     29.99, 50);
        addProduct("Mechanical Keyboard",89.99, 30);
        addProduct("USB-C Hub",          49.99, 40);
        addProduct("Monitor 27\"",      399.99, 15);
    }

    // ─── API pública del microservicio ────────────────────────────────────────

    /** GET /products */
    public List<ProductResponse> getAllProducts() {
        System.out.println("  [ProductService] GET /products");
        return db.values().stream()
                .map(p -> ProductResponse.of(p.id, p.name, p.price, p.stock))
                .collect(Collectors.toList());
    }

    /** GET /products/{id} */
    public ProductResponse findProduct(int id) {
        System.out.println("  [ProductService] GET /products/" + id);
        Product p = db.get(id);
        return p != null ? ProductResponse.of(p.id, p.name, p.price, p.stock) : ProductResponse.notFound();
    }

    /**
     * POST /products/{id}/reserve
     * Reserva (descuenta) stock para una orden.
     * Retorna true si hay suficiente stock, false si no.
     */
    public boolean reserveStock(int productId, int quantity) {
        System.out.printf("  [ProductService] POST /products/%d/reserve (qty=%d)%n", productId, quantity);
        Product p = db.get(productId);
        if (p == null || p.stock < quantity) {
            System.out.println("  [ProductService] ❌ Stock insuficiente.");
            return false;
        }
        p.stock -= quantity;
        System.out.printf("  [ProductService] ✅ Stock reservado. Restante: %d%n", p.stock);
        return true;
    }

    private void addProduct(String name, double price, int stock) {
        Product p = new Product(nextId++, name, price, stock);
        db.put(p.id, p);
    }
}
