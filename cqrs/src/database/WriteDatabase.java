package database;

import core.Product;
import java.util.HashMap;
import java.util.Map;

/**
 * DATABASE: WRITE (Command DB)
 * 
 * En CQRS, la base de datos de escritura guarda el modelo rico.
 * En un sistema real esto podría ser una base de datos Relacional (PostgreSQL)
 * configurada para alta consistencia tranasccional (ACID).
 */
public class WriteDatabase {
    private final Map<String, Product> store = new HashMap<>();

    public void save(Product product) {
        store.put(product.getId(), product);
        System.out.println("   [Write DB] Saved product " + product.getId());
    }

    public Product get(String id) {
        return store.get(id);
    }
}
