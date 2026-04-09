package infrastructure.adapter.out;

import application.port.out.TicketRepositoryPort;
import domain.model.Ticket;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * OUTGOING ADAPTER (Adaptador de Salida) / Secondary Adapter
 * 
 * Implementa el Puerto de Salida definido por la Aplicación.
 * Esta clase es la encargada de los detalles técnicos de infraestructura
 * (SQL, NoSQL, APIs externas, o un mapa en memoria como este caso).
 *
 * REGLA DE DEPENDENCIA:
 * Adapters --dependen de--> Ports --implementados por--> Service --depende de--> Domain
 * 
 * Este adaptador "apunta hacia adentro".
 */
public class InMemoryTicketRepository implements TicketRepositoryPort {

    private final Map<String, Ticket> database = new HashMap<>();

    @Override
    public void save(Ticket ticket) {
        database.put(ticket.getId(), ticket);
        System.out.println("    [DB Adapter] Saved ticket " + ticket.getId() + " into memory database.");
    }

    @Override
    public Optional<Ticket> findById(String id) {
        System.out.println("    [DB Adapter] Querying ticket " + id);
        return Optional.ofNullable(database.get(id));
    }
}
