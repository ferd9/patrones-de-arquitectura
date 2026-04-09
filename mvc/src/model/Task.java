package model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * MODEL - Entidad del dominio.
 *
 * Representa una Tarea con sus datos y comportamiento básico.
 * Es un POJO: no sabe nada de cómo se muestra ni de cómo se recibe input.
 *
 * En MVC el Model es la fuente de verdad del estado de la aplicación.
 */
public class Task {

    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final int id;
    private String title;
    private String description;
    private TaskStatus status;
    private final LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Task(int id, String title, String description) {
        this.id          = id;
        this.title       = title;
        this.description = description;
        this.status      = TaskStatus.TODO;
        this.createdAt   = LocalDateTime.now();
        this.updatedAt   = this.createdAt;
    }

    // ─── Comportamiento del dominio ───────────────────────────────────────────

    public void advanceStatus() {
        switch (this.status) {
            case TODO        -> this.status = TaskStatus.IN_PROGRESS;
            case IN_PROGRESS -> this.status = TaskStatus.DONE;
            case DONE        -> throw new IllegalStateException("La tarea ya está completada.");
        }
        this.updatedAt = LocalDateTime.now();
    }

    public boolean isDone() {
        return this.status == TaskStatus.DONE;
    }

    // ─── Getters & Setters ────────────────────────────────────────────────────

    public int getId()                  { return id; }
    public String getTitle()            { return title; }
    public String getDescription()      { return description; }
    public TaskStatus getStatus()       { return status; }

    public void setTitle(String title)           { this.title = title;           this.updatedAt = LocalDateTime.now(); }
    public void setDescription(String desc)      { this.description = desc;      this.updatedAt = LocalDateTime.now(); }
    public void setStatus(TaskStatus status)     { this.status = status;         this.updatedAt = LocalDateTime.now(); }

    public String getCreatedAtFormatted()  { return createdAt.format(FORMATTER); }
    public String getUpdatedAtFormatted()  { return updatedAt.format(FORMATTER); }
}
