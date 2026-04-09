package domain.model;

/**
 * ENTIDAD CORE DEL DOMINIO: Ticket
 *
 * En la Arquitectura Hexagonal, el Dominio está en el centro.
 * Esta clase no tiene anotaciones JPA (como @Entity, @Table),
 * ni anotaciones JSON. Es código Java puro enfocado en la
 * lógica del negocio.
 */
public class Ticket {

    private String id;
    private String title;
    private String description;
    private TicketStatus status;

    public Ticket(String id, String title, String description) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.status = TicketStatus.OPEN; // Regla de negocio inicial
    }

    // Comportamiento de dominio (Reglas de negocio)
    public void resolve() {
        if (this.status == TicketStatus.CLOSED) {
            throw new IllegalStateException("Ticket is already closed.");
        }
        this.status = TicketStatus.RESOLVED;
    }

    public void close() {
        this.status = TicketStatus.CLOSED;
    }

    public void reopen() {
        if (this.status != TicketStatus.CLOSED && this.status != TicketStatus.RESOLVED) {
             throw new IllegalStateException("Only closed or resolved tickets can be reopened.");
        }
        this.status = TicketStatus.OPEN;
    }

    // Getters
    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public TicketStatus getStatus() { return status; }
}
