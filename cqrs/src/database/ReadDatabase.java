package database;

import core.ProductView;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * DATABASE: READ (Query DB)
 * 
 * En CQRS, la base de datos de lectura guarda las proyecciones (Views).
 * En un sistema real esto podría ser Elasticsearch, Redis o MongoDB,
 * diseñado específicamente para que las consultas sean lo más rápidas posibles.
 * La data aquí está totalmete desnormalizada.
 */
public class ReadDatabase {
    private final List<ProductView> views = new ArrayList<>();

    public void insertOrUpdateView(ProductView view) {
        // En una DB de verdad haríamos Upsert (Update or Insert) por ID.
        views.removeIf(v -> v.id.equals(view.id));
        views.add(view);
        System.out.println("   [Read DB]  Updated projection for " + view.id);
    }

    public List<ProductView> getAll() {
        return new ArrayList<>(views);
    }

    public ProductView getById(String id) {
        return views.stream().filter(v -> v.id.equals(id)).findFirst().orElse(null);
    }
}
