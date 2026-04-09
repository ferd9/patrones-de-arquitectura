package database;

import core.Product;
import core.ProductView;

/**
 * SINCRONIZADOR (Eventual Consistency)
 * 
 * En una arquitectura real de CQRS orientada a eventos (Event Sourcing), 
 * esto se haría escuchando mensajes asíncronos en RabbitMQ/Kafka.
 * Aquí lo simplificamos: el WriteDatabase avisa al Sincronizador para
 * construir la proyección (Vista) y guardarla en la Base de Datos de Lectura.
 */
public class Synchronizer {
    
    private final ReadDatabase readDb;

    public Synchronizer(ReadDatabase readDb) {
        this.readDb = readDb;
    }

    public void projectAndSync(Product product) {
        // PROYECCIÓN: Transformamos la entidad compleja del Write Model
        // en un DTO plano listo para la UI del Read Model.
        String displayName = product.getName().toUpperCase();
        String formattedPrice = String.format("$%.2f", product.getPrice());
        
        ProductView view = new ProductView(product.getId(), displayName, formattedPrice);
        readDb.insertOrUpdateView(view);
    }
}
