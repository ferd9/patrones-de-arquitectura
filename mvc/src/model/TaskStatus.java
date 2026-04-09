package model;

/**
 * Enum que representa los estados posibles de una tarea.
 * Es parte del MODELO: define datos del dominio.
 */
public enum TaskStatus {
    TODO        ("⬜ Por hacer"),
    IN_PROGRESS ("🔄 En progreso"),
    DONE        ("✅ Completada");

    private final String label;

    TaskStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
