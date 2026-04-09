package controller;

import model.Task;
import model.TaskModel;
import model.TaskStatus;
import view.TaskView;

import java.util.Optional;
import java.util.Scanner;

/**
 * CONTROLLER - El coordinador central del patrón MVC.
 *
 * El Controller es el ÚNICO componente que:
 *   1. Recibe la entrada del usuario.
 *   2. Decide qué operación ejecutar en el MODEL.
 *   3. Decide qué renderizar en la VIEW.
 *
 * El Controller:
 *   ✅ Lee el input del usuario (Scanner).
 *   ✅ Llama métodos del Model para cambiar el estado.
 *   ✅ Llama métodos de la View para mostrar resultados.
 *   ❌ NUNCA contiene lógica de negocio (eso es del Model).
 *   ❌ NUNCA hace rendering directo (eso es de la View).
 *
 * ┌──────────────────────────────────────────────────────────────┐
 * │  Flujo MVC:                                                  │
 * │                                                              │
 * │  Usuario ──input──► Controller ──actualiza──► Model          │
 * │                          │                     │            │
 * │                          └────selecciona───► View ◄─observa─┘│
 * └──────────────────────────────────────────────────────────────┘
 */
public class TaskController {

    // El Controller conoce tanto al Model como a la View
    private final TaskModel model;
    private final TaskView view;
    private final Scanner scanner;

    public TaskController(TaskModel model, TaskView view) {
        this.model   = model;
        this.view    = view;
        this.scanner = new Scanner(System.in);
    }

    // ─── Bucle principal ──────────────────────────────────────────────────────

    public void run() {
        boolean running = true;
        while (running) {
            view.renderMenu();
            int option = readInt("➤ Opción: ");

            switch (option) {
                case 1 -> handleShowAll();
                case 2 -> handleShowByStatus();
                case 3 -> handleShowDetail();
                case 4 -> handleAddTask();
                case 5 -> handleAdvanceStatus();
                case 6 -> handleEditTask();
                case 7 -> handleDeleteTask();
                case 0 -> running = false;
                default -> view.renderWarning("Opción no válida. Elige entre 0 y 7.");
            }
        }
        System.out.println("\n👋 ¡Hasta luego!");
    }

    // ─── Manejadores de acciones ──────────────────────────────────────────────

    /** Acción 1: Mostrar todas las tareas */
    private void handleShowAll() {
        // El Controller le dice a la View qué renderizar
        view.renderAllTasks();
    }

    /** Acción 2: Filtrar por estado */
    private void handleShowByStatus() {
        view.renderStatusOptions();
        int choice = readInt("➤ Estado (1-3): ");
        TaskStatus[] statuses = TaskStatus.values();

        if (choice < 1 || choice > statuses.length) {
            view.renderError("Opción de estado inválida.");
            return;
        }

        // El Controller obtiene el filtro del usuario y lo pasa a la View
        TaskStatus chosen = statuses[choice - 1];
        view.renderTasksByStatus(chosen);
    }

    /** Acción 3: Ver detalle de una tarea */
    private void handleShowDetail() {
        int id = readInt("➤ ID de la tarea: ");

        // El Controller consulta el Model
        Optional<Task> found = model.findById(id);

        // El Controller decide qué renderizar según el resultado
        if (found.isPresent()) {
            view.renderTaskDetail(found.get());
        } else {
            view.renderError("No existe ninguna tarea con ID " + id);
        }
    }

    /** Acción 4: Agregar nueva tarea */
    private void handleAddTask() {
        System.out.println("\n── Nueva Tarea ──────────────────────");
        String title = readString("➤ Título:       ");
        String desc  = readString("➤ Descripción:  ");

        if (title.isBlank()) {
            view.renderError("El título no puede estar vacío.");
            return;
        }

        // El Controller manda actualizar el Model
        Task newTask = model.addTask(title, desc);

        // El Controller manda a la View que muestre confirmación
        view.renderSuccess("Tarea #" + newTask.getId() + " creada: \"" + newTask.getTitle() + "\"");
    }

    /** Acción 5: Avanzar estado de una tarea (TODO→IN_PROGRESS→DONE) */
    private void handleAdvanceStatus() {
        int id = readInt("➤ ID de la tarea a avanzar: ");

        Optional<Task> found = model.findById(id);
        if (found.isEmpty()) {
            view.renderError("No existe ninguna tarea con ID " + id);
            return;
        }

        Task task = found.get();
        if (task.isDone()) {
            view.renderWarning("La tarea #" + id + " ya está completada. No se puede avanzar más.");
            return;
        }

        TaskStatus before = task.getStatus();
        model.advanceTaskStatus(id);
        TaskStatus after = model.findById(id).get().getStatus();

        view.renderSuccess("Tarea #" + id + " avanzada: " + before.getLabel() + " → " + after.getLabel());
        view.renderTaskDetail(model.findById(id).get());
    }

    /** Acción 6: Editar título y descripción */
    private void handleEditTask() {
        int id = readInt("➤ ID de la tarea a editar: ");

        Optional<Task> found = model.findById(id);
        if (found.isEmpty()) {
            view.renderError("No existe ninguna tarea con ID " + id);
            return;
        }

        Task task = found.get();
        System.out.println("  Tarea actual: \"" + task.getTitle() + "\"");
        System.out.println("  (Presiona Enter para conservar el valor actual)");

        String newTitle = readString("➤ Nuevo título (" + task.getTitle() + "): ");
        String newDesc  = readString("➤ Nueva descripción: ");

        if (newTitle.isBlank()) newTitle = task.getTitle();
        if (newDesc.isBlank())  newDesc  = task.getDescription();

        model.updateTask(id, newTitle, newDesc);
        view.renderSuccess("Tarea #" + id + " actualizada correctamente.");
    }

    /** Acción 7: Eliminar tarea */
    private void handleDeleteTask() {
        int id = readInt("➤ ID de la tarea a eliminar: ");

        Optional<Task> found = model.findById(id);
        if (found.isEmpty()) {
            view.renderError("No existe ninguna tarea con ID " + id);
            return;
        }

        System.out.println("  Vas a eliminar: \"" + found.get().getTitle() + "\"");
        String confirm = readString("  ¿Confirmas? (s/n): ");

        if (!confirm.equalsIgnoreCase("s")) {
            view.renderWarning("Operación cancelada.");
            return;
        }

        model.deleteTask(id);
        view.renderSuccess("Tarea #" + id + " eliminada.");
    }

    // ─── Helpers de input ─────────────────────────────────────────────────────

    private int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                view.renderWarning("Ingresa un número entero válido.");
            }
        }
    }

    private String readString(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine();
    }
}
