package view;

import model.Task;
import model.TaskModel;
import model.TaskStatus;

import java.util.List;

/**
 * VIEW - Responsabilidad: mostrar el estado del Model al usuario.
 *
 * La View:
 *   ✅ Lee datos del Model para mostrarlos.
 *   ✅ Implementa ModelObserver para actualizarse automáticamente.
 *   ❌ NUNCA modifica el Model directamente.
 *   ❌ NUNCA contiene lógica de negocio.
 *   ❌ NUNCA lee input del usuario (eso lo hace el Controller).
 *
 * En MVC clásico, la View es un OBSERVADOR del Model.
 * Cuando el Model cambia, la View se actualiza sola.
 *
 * Flujo:
 *   Model.notifyObservers() ──► View.onModelChanged() ──► View.renderAll()
 */
public class TaskView implements TaskModel.ModelObserver {

    private final TaskModel model;
    private boolean autoRefresh = true;

    public TaskView(TaskModel model) {
        this.model = model;
        // La View se registra como observadora del Model
        model.addObserver(this);
    }

    // ─── Observer: reacción automática a cambios del Model ───────────────────

    @Override
    public void onModelChanged(String event) {
        if (autoRefresh) {
            System.out.println("\n  [View] Modelo actualizado (" + event + "). Refrescando vista...");
        }
    }

    // ─── Renderizado del Menú ─────────────────────────────────────────────────

    public void renderMenu() {
        System.out.println("\n╔══════════════════════════════════════════╗");
        System.out.println("║         📋 Gestor de Tareas MVC          ║");
        System.out.println("╠══════════════════════════════════════════╣");
        System.out.printf ("║  ⬜ Por hacer:    %-5d                   ║%n",
                model.getTasksByStatus(TaskStatus.TODO).size());
        System.out.printf ("║  🔄 En progreso: %-5d                   ║%n",
                model.getTasksByStatus(TaskStatus.IN_PROGRESS).size());
        System.out.printf ("║  ✅ Completadas:  %-5d  [Total: %-4d]   ║%n",
                model.getDoneCount(), model.getTotalCount());
        System.out.println("╠══════════════════════════════════════════╣");
        System.out.println("║  1. Ver todas las tareas                 ║");
        System.out.println("║  2. Ver por estado                       ║");
        System.out.println("║  3. Ver detalle de una tarea             ║");
        System.out.println("║  4. Nueva tarea                          ║");
        System.out.println("║  5. Avanzar estado de tarea              ║");
        System.out.println("║  6. Editar tarea                         ║");
        System.out.println("║  7. Eliminar tarea                       ║");
        System.out.println("║  0. Salir                                ║");
        System.out.println("╚══════════════════════════════════════════╝");
    }

    // ─── Renderizado de listas ────────────────────────────────────────────────

    public void renderAllTasks() {
        List<Task> tasks = model.getAllTasks();
        System.out.println("\n── Todas las tareas (" + tasks.size() + ") ──────────────────────");
        if (tasks.isEmpty()) {
            System.out.println("  (No hay tareas registradas)");
            return;
        }
        printTaskTable(tasks);
    }

    public void renderTasksByStatus(TaskStatus status) {
        List<Task> tasks = model.getTasksByStatus(status);
        System.out.println("\n── " + status.getLabel() + " (" + tasks.size() + ") ──────────────────────");
        if (tasks.isEmpty()) {
            System.out.println("  (No hay tareas en este estado)");
            return;
        }
        printTaskTable(tasks);
    }

    public void renderTaskDetail(Task task) {
        System.out.println("\n┌─────────────────────────────────────────────┐");
        System.out.printf ("│  #%-4d  %s%n", task.getId(), task.getTitle());
        System.out.println("├─────────────────────────────────────────────┤");
        System.out.printf ("│  Estado:      %s%n", task.getStatus().getLabel());
        System.out.printf ("│  Descripción: %s%n", task.getDescription());
        System.out.printf ("│  Creada:      %s%n", task.getCreatedAtFormatted());
        System.out.printf ("│  Actualizada: %s%n", task.getUpdatedAtFormatted());
        System.out.println("└─────────────────────────────────────────────┘");
    }

    // ─── Mensajes de feedback ─────────────────────────────────────────────────

    public void renderSuccess(String message) {
        System.out.println("\n  ✅ " + message);
    }

    public void renderError(String message) {
        System.out.println("\n  ❌ Error: " + message);
    }

    public void renderWarning(String message) {
        System.out.println("\n  ⚠️  " + message);
    }

    public void renderStatusOptions() {
        System.out.println("  Opciones de estado:");
        for (TaskStatus s : TaskStatus.values()) {
            System.out.println("    " + (s.ordinal() + 1) + ". " + s.getLabel());
        }
    }

    // ─── Helpers de formato ───────────────────────────────────────────────────

    private void printTaskTable(List<Task> tasks) {
        System.out.println("  ┌────┬──────────────────────────────────┬──────────────────┐");
        System.out.println("  │ ID │ Título                           │ Estado           │");
        System.out.println("  ├────┼──────────────────────────────────┼──────────────────┤");
        for (Task t : tasks) {
            System.out.printf("  │ %-2d │ %-32s │ %-16s │%n",
                    t.getId(),
                    truncate(t.getTitle(), 32),
                    t.getStatus().getLabel());
        }
        System.out.println("  └────┴──────────────────────────────────┴──────────────────┘");
    }

    private String truncate(String text, int maxLen) {
        return text.length() > maxLen ? text.substring(0, maxLen - 3) + "..." : text;
    }

    public void setAutoRefresh(boolean autoRefresh) {
        this.autoRefresh = autoRefresh;
    }
}
