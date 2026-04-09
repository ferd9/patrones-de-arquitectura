package model;

import java.util.*;
import java.util.stream.Collectors;

/**
 * MODEL - Gestión del estado de la aplicación.
 *
 * El TaskModel es el NÚCLEO del patrón MVC:
 *   - Almacena el estado completo de la aplicación (la lista de tareas).
 *   - Expone métodos para leer y modificar ese estado.
 *   - Implementa el patrón OBSERVER para notificar a las Views cuando cambia.
 *
 * El Model NO sabe NADA sobre:
 *   - Cómo se muestra la información (responsabilidad de la View).
 *   - De dónde viene la entrada del usuario (responsabilidad del Controller).
 *
 * ┌─────────────────────────────────────────────────────┐
 * │  Observer Pattern integrado:                        │
 * │  TaskModel (Subject) ──notifica──► TaskView (Observer) │
 * └─────────────────────────────────────────────────────┘
 */
public class TaskModel {

    // ─── Estado del modelo ────────────────────────────────────────────────────

    private final Map<Integer, Task> tasks = new LinkedHashMap<>();
    private int nextId = 1;

    // ─── Observer Pattern: lista de observadores (Views) ─────────────────────

    private final List<ModelObserver> observers = new ArrayList<>();

    public void addObserver(ModelObserver observer) {
        observers.add(observer);
    }

    /** Notifica a todas las Views que el estado del Model ha cambiado. */
    private void notifyObservers(String event) {
        for (ModelObserver observer : observers) {
            observer.onModelChanged(event);
        }
    }

    // ─── Interfaz para Observers (normalmente sería un archivo aparte) ────────

    public interface ModelObserver {
        void onModelChanged(String event);
    }

    // ─── Operaciones del modelo ───────────────────────────────────────────────

    public Task addTask(String title, String description) {
        Task task = new Task(nextId++, title, description);
        tasks.put(task.getId(), task);
        notifyObservers("TASK_ADDED");
        return task;
    }

    public Optional<Task> findById(int id) {
        return Optional.ofNullable(tasks.get(id));
    }

    public List<Task> getAllTasks() {
        return new ArrayList<>(tasks.values());
    }

    public List<Task> getTasksByStatus(TaskStatus status) {
        return tasks.values().stream()
                .filter(t -> t.getStatus() == status)
                .collect(Collectors.toList());
    }

    public boolean advanceTaskStatus(int id) {
        Task task = tasks.get(id);
        if (task == null) return false;
        task.advanceStatus();
        notifyObservers("TASK_UPDATED");
        return true;
    }

    public boolean updateTask(int id, String newTitle, String newDescription) {
        Task task = tasks.get(id);
        if (task == null) return false;
        task.setTitle(newTitle);
        task.setDescription(newDescription);
        notifyObservers("TASK_UPDATED");
        return true;
    }

    public boolean deleteTask(int id) {
        boolean removed = tasks.remove(id) != null;
        if (removed) notifyObservers("TASK_DELETED");
        return removed;
    }

    public int getTotalCount()    { return tasks.size(); }
    public long getPendingCount() { return tasks.values().stream().filter(t -> !t.isDone()).count(); }
    public long getDoneCount()    { return tasks.values().stream().filter(Task::isDone).count(); }

    // ─── Datos de ejemplo ─────────────────────────────────────────────────────

    public void loadSampleData() {
        Task t1 = addTask("Diseñar base de datos", "Crear el esquema ERD para el nuevo módulo");
        Task t2 = addTask("Implementar API REST", "Endpoints CRUD para la entidad Usuario");
        Task t3 = addTask("Escribir pruebas unitarias", "Cobertura mínima del 80% en la capa de servicio");
        Task t4 = addTask("Configurar CI/CD", "Pipeline con GitHub Actions y despliegue en Docker");
        Task t5 = addTask("Documentar endpoints", "Swagger/OpenAPI para todos los controladores");

        // Simular progreso
        t1.advanceStatus(); // TODO → IN_PROGRESS
        t1.advanceStatus(); // IN_PROGRESS → DONE
        t2.advanceStatus(); // TODO → IN_PROGRESS
    }
}
