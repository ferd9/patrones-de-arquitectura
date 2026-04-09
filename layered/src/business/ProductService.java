package business;

import model.Product;
import java.util.List;
import java.util.Optional;

/**
 * CAPA: Negocio (Business Logic Layer)
 *
 * Define el CONTRATO de la lógica de negocio.
 * La capa de presentación solo conoce esta interfaz.
 * Aquí se declaran las operaciones del sistema desde el punto de vista del negocio.
 */
public interface ProductService {

    /**
     * Registra un nuevo producto en el sistema.
     * Aplica validaciones de negocio antes de persistir.
     */
    Product registerProduct(String name, String category, double price, int stock);

    /**
     * Busca un producto por su ID.
     * @throws IllegalArgumentException si no existe.
     */
    Product getProductById(int id);

    /**
     * Retorna todos los productos disponibles (stock > 0).
     */
    List<Product> getAvailableProducts();

    /**
     * Retorna todos los productos de una categoría.
     */
    List<Product> getProductsByCategory(String category);

    /**
     * Aplica un descuento porcentual al precio de un producto.
     * Regla de negocio: el descuento no puede superar el 50%.
     */
    Product applyDiscount(int productId, double discountPercent);

    /**
     * Actualiza el stock de un producto.
     * Regla de negocio: el stock no puede ser negativo.
     */
    Product restockProduct(int productId, int quantity);

    /**
     * Elimina un producto del catálogo.
     */
    boolean removeProduct(int productId);
}
