package persistence;

import model.Product;
import java.util.List;
import java.util.Optional;

/**
 * CAPA: Persistencia (Data Access Layer)
 *
 * Define el CONTRATO de acceso a datos.
 * La capa de negocio solo conoce esta interfaz, nunca la implementación concreta.
 * Esto permite cambiar de base de datos sin tocar la lógica de negocio.
 */
public interface ProductRepository {

    void save(Product product);

    Optional<Product> findById(int id);

    List<Product> findAll();

    List<Product> findByCategory(String category);

    void update(Product product);

    boolean delete(int id);
}
