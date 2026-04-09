package commands;

import core.Product;
import database.Synchronizer;
import database.WriteDatabase;

/**
 * COMMAND HANDLER (Manejador de Comandos)
 * 
 * Es el responsable de orquestar la ejecución de los comandos.
 * Flujo:
 * 1. Carga la entidad de la Base de Datos de Escritura (WriteDB)
 * 2. Ejecuta la lógica de la entidad
 * 3. Guarda el nuevo estado
 * 4. Avisa al sincronizador para actualizar el Read Model
 * 
 * IMPORTANTE: Un Command Handler NUNCA retorna datos de lectura.
 * Podría retornar solo un ID, o un ACK (Acknowledgment), o lanzar una Excepción si falla.
 */
public class ProductCommandHandler {

    private final WriteDatabase writeDb;
    private final Synchronizer synchronizer;

    public ProductCommandHandler(WriteDatabase writeDb, Synchronizer synchronizer) {
        this.writeDb = writeDb;
        this.synchronizer = synchronizer;
    }

    public String handle(CreateProductCommand command) {
        System.out.println("[Command Handler] Handling CreateProductCommand: " + command.name);
        
        Product product = new Product(command.name, command.initialPrice);
        
        // 1. Guarda en el modelo rico (Write DB)
        writeDb.save(product);
        
        // 2. Avisa al resto del sistema que el estado cambió (sincroniza BD Lectura)
        synchronizer.projectAndSync(product);
        
        return product.getId();
    }

    public void handle(ChangeProductPriceCommand command) {
        System.out.println("[Command Handler] Handling ChangeProductPriceCommand for: " + command.productId);
        
        Product product = writeDb.get(command.productId);
        if (product == null) {
            throw new IllegalArgumentException("Product not found");
        }

        // Lógica de negocio dentro del modelo
        product.changePrice(command.newPrice);
        
        // Guarda en Write DB
        writeDb.save(product);
        
        // Sincroniza Proyección
        synchronizer.projectAndSync(product);
    }
}
