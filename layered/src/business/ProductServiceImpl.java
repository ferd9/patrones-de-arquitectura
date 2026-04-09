package business;

import model.Product;
import persistence.ProductRepository;

import java.util.List;
import java.util.stream.Collectors;

/**
 * CAPA: Negocio (Business Logic Layer) - Implementación
 *
 * Contiene todas las REGLAS DE NEGOCIO del sistema.
 * Depende de ProductRepository (interfaz), NUNCA de la implementación concreta.
 * No sabe si los datos vienen de MySQL, MongoDB, o memoria.
 *
 * Principio clave: Solo se comunica con la capa de persistencia hacia abajo
 *                  y es llamado por la capa de presentación hacia arriba.
 */
public class ProductServiceImpl implements ProductService {

    // Dependencia inyectada: solo conoce la INTERFAZ, no la implementación
    private final ProductRepository repository;

    public ProductServiceImpl(ProductRepository repository) {
        this.repository = repository;
    }

    // ─── Implementación con reglas de negocio ─────────────────────────────────

    @Override
    public Product registerProduct(String name, String category, double price, int stock) {
        System.out.println("\n[BusinessLayer] Registrando producto: " + name);

        // ── Reglas de negocio ──
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("El nombre del producto no puede estar vacío.");
        }
        if (price <= 0) {
            throw new IllegalArgumentException("El precio debe ser mayor a cero.");
        }
        if (stock < 0) {
            throw new IllegalArgumentException("El stock no puede ser negativo.");
        }

        Product product = new Product(0, name.trim(), category, price, stock);
        repository.save(product);
        return product;
    }

    @Override
    public Product getProductById(int id) {
        System.out.println("\n[BusinessLayer] Buscando producto ID: " + id);
        return repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Producto no encontrado con ID: " + id));
    }

    @Override
    public List<Product> getAvailableProducts() {
        System.out.println("\n[BusinessLayer] Obteniendo productos disponibles...");
        // Regla de negocio: solo productos con stock > 0 son "disponibles"
        return repository.findAll().stream()
                .filter(p -> p.getStock() > 0)
                .sorted((a, b) -> a.getName().compareToIgnoreCase(b.getName()))
                .collect(Collectors.toList());
    }

    @Override
    public List<Product> getProductsByCategory(String category) {
        System.out.println("\n[BusinessLayer] Obteniendo productos de categoría: " + category);
        if (category == null || category.isBlank()) {
            throw new IllegalArgumentException("La categoría no puede estar vacía.");
        }
        return repository.findByCategory(category);
    }

    @Override
    public Product applyDiscount(int productId, double discountPercent) {
        System.out.println("\n[BusinessLayer] Aplicando descuento de " + discountPercent + "% al ID: " + productId);

        // ── Regla de negocio: descuento máximo del 50% ──
        if (discountPercent <= 0 || discountPercent > 50) {
            throw new IllegalArgumentException("El descuento debe estar entre 1% y 50%.");
        }

        Product product = getProductById(productId);
        double newPrice = product.getPrice() * (1 - discountPercent / 100);
        product.setPrice(Math.round(newPrice * 100.0) / 100.0); // Redondeo a 2 decimales
        repository.update(product);
        return product;
    }

    @Override
    public Product restockProduct(int productId, int quantity) {
        System.out.println("\n[BusinessLayer] Reponiendo stock del producto ID: " + productId);

        // ── Regla de negocio: cantidad debe ser positiva ──
        if (quantity <= 0) {
            throw new IllegalArgumentException("La cantidad de reposición debe ser mayor a cero.");
        }

        Product product = getProductById(productId);
        product.setStock(product.getStock() + quantity);
        repository.update(product);
        return product;
    }

    @Override
    public boolean removeProduct(int productId) {
        System.out.println("\n[BusinessLayer] Eliminando producto ID: " + productId);
        // Verificar que existe antes de eliminar
        getProductById(productId);
        return repository.delete(productId);
    }
}
