import application.port.in.TicketUseCase;
import application.port.out.TicketRepositoryPort;
import application.service.TicketService;
import infrastructure.adapter.in.ConsoleAdapter;
import infrastructure.adapter.out.InMemoryTicketRepository;

/**
 * PUNTO DE ENTRADA / COMPOSITION ROOT
 * 
 * Aquí ensamblamos las partes del hexágono.
 * Conectamos los adaptadores externos a los puertos internos
 * a través de inyección de dependencias manual.
 * 
 * En proyectos grandes, este rol lo hace un framework como Spring Boot.
 */
public class Main {
    public static void main(String[] args) {
        
        // 1. Instanciamos los Adaptadores de Salida (Infrastructure)
        TicketRepositoryPort repositoryAdapter = new InMemoryTicketRepository();
        
        // 2. Instanciamos los Servicios de Dominio/Aplicación, Inyectando dependencias externas (Application)
        TicketUseCase ticketService = new TicketService(repositoryAdapter);
        
        // 3. Instanciamos los Adaptadores de Entrada conectando hacia los Servicios de Aplicación (UI)
        ConsoleAdapter primaryAdapter = new ConsoleAdapter(ticketService);
        
        // 4. Arrancamos
        primaryAdapter.simulateUserInteraction();
    }
}
