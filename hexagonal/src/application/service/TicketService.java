package application.service;

import application.port.in.TicketUseCase;
import application.port.out.TicketRepositoryPort;
import domain.model.Ticket;

import java.util.UUID;

/**
 * SERVICIO DE APLICACIÓN (Use Case interactor)
 *
 * Implementa el Puerto de Entrada (TicketUseCase)
 * Y usa el Puerto de Salida (TicketRepositoryPort).
 *
 * Esta clase orquesta el flujo:
 * 1. Recibe el input (del puerto in)
 * 2. Carga datos (via puerto out)
 * 3. Ejecuta la lógica del DOMINIO (Llama a Ticket.resolve())
 * 4. Guarda resultados (via puerto out)
 */
public class TicketService implements TicketUseCase {

    private final TicketRepositoryPort repository;

    // INYECCIÓN DE DEPENDENCIAS a través del constructor
    // Aquí el servicio recibe una INTERFAZ, no sabe de MySQL o Mongo
    public TicketService(TicketRepositoryPort repository) {
        this.repository = repository;
    }

    @Override
    public Ticket createTicket(String title, String description) {
        String id = UUID.randomUUID().toString().substring(0, 8);
        Ticket ticket = new Ticket(id, title, description);
        
        repository.save(ticket);
        System.out.println("  [Application] Created ticket: " + ticket.getId());
        
        return ticket;
    }

    @Override
    public Ticket resolveTicket(String ticketId) {
        // En un mundo real mandaríamos excepciones específicas del negocio
        Ticket ticket = repository.findById(ticketId)
                .orElseThrow(() -> new IllegalArgumentException("Ticket not found: " + ticketId));

        // Pura lógica de Dominio
        ticket.resolve();

        // Pura persistencia
        repository.save(ticket);
        System.out.println("  [Application] Resolved ticket: " + ticket.getId());

        return ticket;
    }

    @Override
    public Ticket getTicket(String ticketId) {
        return repository.findById(ticketId)
                .orElseThrow(() -> new IllegalArgumentException("Ticket not found: " + ticketId));
    }
}
