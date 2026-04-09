import controller.TaskController;
import model.TaskModel;
import view.TaskView;

/**
 * PUNTO DE ENTRADA - Composición MVC
 *
 * Aquí se ensamblan los tres componentes del patrón:
 *
 *   ┌──────────┐       ┌──────────┐       ┌──────────┐
 *   │  MODEL   │◄──────│CONTROLLER│──────►│   VIEW   │
 *   │TaskModel │       │TaskCtrl  │       │ TaskView │
 *   └──────────┘       └──────────┘       └────┬─────┘
 *        │                                      │
 *        └──────────── Observer ────────────────┘
 *            (Model notifica a View directamente)
 *
 * Diferencia clave con Layered:
 *   - En LAYERED: la comunicación es lineal (UI→Servicio→Repositorio)
 *   - En MVC: el Controller coordina Model y View; el Model puede
 *             notificar a la View directamente via Observer pattern.
 */
public class Main {

    public static void main(String[] args) {

        // 1. Crear el Model (fuente de verdad del estado)
        TaskModel model = new TaskModel();

        // 2. Crear la View (se registra automáticamente como observer del Model)
        TaskView view = new TaskView(model);

        // 3. Crear el Controller (recibe Model y View para coordinarlos)
        TaskController controller = new TaskController(model, view);

        // 4. Cargar datos de ejemplo en el Model
        view.setAutoRefresh(false); // Silenciar notificaciones durante la carga
        model.loadSampleData();
        view.setAutoRefresh(true);

        // 5. Iniciar el bucle de la aplicación
        controller.run();
    }
}
