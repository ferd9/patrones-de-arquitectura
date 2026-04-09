package queries;

import core.ProductView;
import database.ReadDatabase;

import java.util.List;

/**
 * QUERY HANDLER (Manejador de Consultas)
 * 
 * Es el responsable de leer datos a través de la Base de Datos de Lectura (ReadDB).
 * No contiene reglas de negocio.
 * Simplemente recibe una Query y retorna una Vista (DTO).
 */
public class ProductQueryHandler {

    private final ReadDatabase readDb;

    public ProductQueryHandler(ReadDatabase readDb) {
        this.readDb = readDb;
    }

    public List<ProductView> handleAll() {
        System.out.println("[Query Handler] Returning all product views.");
        return readDb.getAll();
    }

    public ProductView handle(GetProductByIdQuery query) {
        System.out.println("[Query Handler] Fetching view for ID: " + query.id);
        return readDb.getById(query.id);
    }
}
