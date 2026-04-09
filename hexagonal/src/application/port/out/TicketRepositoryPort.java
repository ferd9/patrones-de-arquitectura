package application.port.out;

import domain.model.Ticket;
import java.util.Optional;

/**
 * OUTGOING PORT (Puerto de Salida) / Secondary Port
 * 
 * Este puerto define los contratos que la Aplicación necesita que el
 * mundo exterior cumpla (ej: Guardar en base de datos).
 * 
 * Es importante notar que la Aplicación (y el Dominio) definen esta interfaz.
 * El adaptador de base de datos la *implementará* invirtiendo la dependencia.
 */
public interface TicketRepositoryPort {
    
    void save(Ticket ticket);
    
    Optional<Ticket> findById(String id);
}
