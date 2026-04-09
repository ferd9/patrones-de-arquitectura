import commands.ChangeProductPriceCommand;
import commands.CreateProductCommand;
import commands.ProductCommandHandler;
import core.ProductView;
import database.ReadDatabase;
import database.Synchronizer;
import database.WriteDatabase;
import queries.GetProductByIdQuery;
import queries.ProductQueryHandler;

/**
 * PUNTO DE ENTRADA - CQRS (Command Query Responsibility Segregation)
 * 
 * CQRS separa completamente la lógica de ESCRITURA (Comandos) 
 * de la lógica de LECTURA (Consultas).
 */
public class Main {
    public static void main(String[] args) {
        System.out.println("====== INICIANDO SISTEMA CQRS ======\n");

        // 1. Setup de Infraestructura
        WriteDatabase writeDb = new WriteDatabase(); // Optimizada para consistencia/transacciones
        ReadDatabase readDb = new ReadDatabase();    // Optimizada para velocidad de lectura
        
        // Simulamos la sincronización eventual (normalmente sería asíncrona via un Broker como Kafka)
        Synchronizer synchronizer = new Synchronizer(readDb);

        // 2. Setup de Handlers
        ProductCommandHandler commandHandler = new ProductCommandHandler(writeDb, synchronizer);
        ProductQueryHandler queryHandler = new ProductQueryHandler(readDb);


        System.out.println("--- FASE 1: ESCRITURA (Commands) ---");
        
        // El usuario quiere crear un producto. Enviamos un COMANDO.
        String newProductId = commandHandler.handle(
            new CreateProductCommand("Laptop Pro", 1200.00)
        );

        // El usuario quiere cambiar el precio. Enviamos otro COMANDO.
        commandHandler.handle(
            new ChangeProductPriceCommand(newProductId, 1150.00)
        );


        System.out.println("\n--- FASE 2: LECTURA (Queries) ---");
        
        // En otra parte de la UI (o por otro usuario), se necesita LEER el producto.
        // No consultamos la Base de Datos Transaccional (Write DB).
        // Consultamos la Base de Datos de Lectura mediante un QUERY.
        ProductView view = queryHandler.handle(
            new GetProductByIdQuery(newProductId)
        );
        
        System.out.println("Vista obtenida desde la ReadDB -> " + view);
        
        System.out.println("\nResumen general catálogo:");
        queryHandler.handleAll().forEach(v -> System.out.println("  " + v));
    }
}
