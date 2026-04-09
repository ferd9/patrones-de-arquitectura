package persistence;

import model.Product;
import java.util.*;
import java.util.stream.Collectors;

/**
 * CAPA: Persistencia (Data Access Layer) - Implementación concreta
 *
 * Simula una base de datos usando un HashMap en memoria.
 * En un proyecto real, aquí iría JDBC, JPA/Hibernate, o cualquier ORM.
 *
 * La capa de negocio NUNCA debe conocer esta clase directamente,
 * solo la interfaz ProductRepository.
 */
public class InMemoryProductRepository implements ProductRepository {

    // Simula la base de datos
    private final Map<Integer, Product> database = new HashMap<>();
    private int nextId = 1;

    // ─── Datos de ejemplo precargados ────────────────────────────────────────

    public InMemoryProductRepository() {
        save(new Product(nextId++, "Laptop Pro 15",        "Electronics",  1299.99, 15));
        save(new Product(nextId++, "Wireless Mouse",       "Electronics",    29.99, 80));
        save(new Product(nextId++, "Standing Desk",        "Furniture",     449.99, 10));
        save(new Product(nextId++, "Ergonomic Chair",      "Furniture",     349.99, 20));
        save(new Product(nextId++, "USB-C Hub",            "Electronics",    49.99, 50));
        save(new Product(nextId++, "Notebook (A4, 200p)",  "Stationery",      4.99, 200));
    }

    // ─── Implementación del contrato ─────────────────────────────────────────

    @Override
    public void save(Product product) {
        if (product.getId() == 0) {
            product.setId(nextId++);
        }
        database.put(product.getId(), product);
        System.out.println("  [DB] Producto guardado con ID: " + product.getId());
    }

    @Override
    public Optional<Product> findById(int id) {
        System.out.println("  [DB] Buscando producto con ID: " + id);
        return Optional.ofNullable(database.get(id));
    }

    @Override
    public List<Product> findAll() {
        System.out.println("  [DB] Obteniendo todos los productos...");
        return new ArrayList<>(database.values());
    }

    @Override
    public List<Product> findByCategory(String category) {
        System.out.println("  [DB] Filtrando por categoría: " + category);
        return database.values().stream()
                .filter(p -> p.getCategory().equalsIgnoreCase(category))
                .collect(Collectors.toList());
    }

    @Override
    public void update(Product product) {
        if (!database.containsKey(product.getId())) {
            throw new IllegalArgumentException("Producto no encontrado: ID " + product.getId());
        }
        database.put(product.getId(), product);
        System.out.println("  [DB] Producto actualizado: ID " + product.getId());
    }

    @Override
    public boolean delete(int id) {
        boolean removed = database.remove(id) != null;
        System.out.println("  [DB] Eliminación de ID " + id + ": " + (removed ? "OK" : "No encontrado"));
        return removed;
    }
}
