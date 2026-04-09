package application.port.in;

import domain.model.Ticket;

/**
 * INCOMING PORT (Puerto de Entrada) / Primary Port
 * 
 * Este puerto define los CASOS DE USO que el mundo exterior
 * (UI, Controladores REST, CLI) puede solicitarle a la aplicación.
 * 
 * Quien llame a esta interfaz es el "Driver" (adaptador primario).
 */
public interface TicketUseCase {
    
    Ticket createTicket(String title, String description);
    
    Ticket resolveTicket(String ticketId);
    
    Ticket getTicket(String ticketId);
}
