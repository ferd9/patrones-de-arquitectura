import business.ProductService;
import business.ProductServiceImpl;
import persistence.InMemoryProductRepository;
import persistence.ProductRepository;
import presentation.ProductUI;

/**
 * PUNTO DE ENTRADA de la aplicación.
 *
 * Aquí se realiza la COMPOSICIÓN (Dependency Injection manual):
 *
 *   ProductRepository ──► ProductServiceImpl ──► ProductUI
 *        (capa 3)              (capa 2)             (capa 1)
 *
 * Cada capa recibe su dependencia inyectada hacia abajo.
 * Ninguna capa crea sus propias dependencias (no usa "new" hacia abajo).
 *
 * ┌─────────────────────────────────────────────────────────────────┐
 * │  Flujo de comunicación:                                         │
 * │                                                                 │
 * │  Usuario → [Presentación] → [Negocio] → [Persistencia] → [DB]  │
 * │                                                                 │
 * │  Las dependencias apuntan HACIA ABAJO (hacia los datos).        │
 * │  Los datos fluyen HACIA ARRIBA (hacia el usuario).              │
 * └─────────────────────────────────────────────────────────────────┘
 */
public class Main {

    public static void main(String[] args) {

        // 1. Capa de Persistencia (más baja)
        ProductRepository repository = new InMemoryProductRepository();

        // 2. Capa de Negocio (inyecta el repositorio)
        ProductService service = new ProductServiceImpl(repository);

        // 3. Capa de Presentación (inyecta el servicio)
        ProductUI ui = new ProductUI(service);

        // 4. Iniciar la aplicación
        ui.start();
    }
}
