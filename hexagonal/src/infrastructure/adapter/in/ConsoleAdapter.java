package infrastructure.adapter.in;

import application.port.in.TicketUseCase;
import domain.model.Ticket;

/**
 * INCOMING ADAPTER (Adaptador de Entrada) / Primary Adapter
 * 
 * Este adaptador traduce las interacciones del "mundo real"
 * (en este caso, llamadas por consola) en llamadas a los Casos de Uso
 * (TicketUseCase).
 * 
 * En una aplicación web, este adaptador sería un Controlador REST
 * (@RestController en Spring) que mapea JSONs hacia los puertos internos.
 */
public class ConsoleAdapter {

    private final TicketUseCase ticketUseCase;

    public ConsoleAdapter(TicketUseCase ticketUseCase) {
        this.ticketUseCase = ticketUseCase;
    }

    public void simulateUserInteraction() {
        System.out.println("====== SYSTEM BOOT (Console Primary Adapter) ======");
        
        System.out.println("\n[UI] User clicked 'Create Ticket'");
        Ticket ticket = ticketUseCase.createTicket("Login issue", "I can't log in with my credentials.");
        System.out.println("[UI] Screen shows: Ticket " + ticket.getId() + " created. Status: " + ticket.getStatus());

        System.out.println("\n[UI] Support agent clicked 'Resolve'");
        Ticket resolvedTicket = ticketUseCase.resolveTicket(ticket.getId());
        System.out.println("[UI] Screen shows: Ticket updated. Status: " + resolvedTicket.getStatus());
        
        System.out.println("\n====== SYSTEM SHUTDOWN ======");
    }
}
