import domain.BankAccount;
import eventbus.EventBus;
import handlers.AuditHandler;
import handlers.FraudDetectionHandler;
import handlers.NotificationHandler;

/**
 * PUNTO DE ENTRADA: Event-Driven Architecture.
 *
 * Configura el sistema inicializando el EventBus y registrando (suscribiendo)
 * a los diferentes Handlers que reaccionarán a los eventos.
 * Luego, interactúa con el dominio (BankAccount), el cual emitirá eventos.
 */
public class Main {

    public static void main(String[] args) {
        System.out.println("═══════════════════════════════════════════════════");
        System.out.println("          EVENT-DRIVEN ARCHITECTURE (EDA)          ");
        System.out.println("═══════════════════════════════════════════════════\n");

        // 1. Inicializar el EventBus (Core de EDA)
        EventBus bus = EventBus.getInstance();

        // 2. Crear los Handlers (Consumidores de eventos)
        NotificationHandler notificationHandler = new NotificationHandler();
        AuditHandler auditHandler = new AuditHandler();
        FraudDetectionHandler fraudHandler = new FraudDetectionHandler(bus); // Le pasamos el bus para que pueda emitir nuevos eventos

        System.out.println("  Configurando suscripciones (Topics) en el EventBus...");
        
        // 3. Suscribir Handlers a los flujos de eventos
        // Notas del modelo PUB/SUB: Múltiples consumidores para un mismo evento.
        bus.subscribe(notificationHandler.depositHandler());
        bus.subscribe(notificationHandler.withdrawalHandler());
        bus.subscribe(notificationHandler.transferHandler());
        bus.subscribe(notificationHandler.fraudAlertHandler());
        bus.subscribe(notificationHandler); // Suscripción directa al impl principal AccountOpenedEvent

        bus.subscribe(auditHandler.accountOpenedHandler());
        bus.subscribe(auditHandler.depositHandler());
        bus.subscribe(auditHandler.withdrawHandler());
        bus.subscribe(auditHandler.transferHandler());
        bus.subscribe(auditHandler.fraudAlertHandler());

        bus.subscribe(fraudHandler.withdrawalHandler());
        bus.subscribe(fraudHandler.transferHandler());

        System.out.println("\n═══════════════════════════════════════════════════");
        System.out.println("  🎬 Ejecutando operaciones de negocio (Productor)");
        System.out.println("═══════════════════════════════════════════════════");

        try {
            // Operación 1: Abrir cuenta -> Emite AccountOpenedEvent -> Reacciona Notification, Audit
            BankAccount aliceAccount = new BankAccount(101, "Alice Smith", "alice@example.com", 1500.0, bus);
            
            // Operación 2: Abrir segunda cuenta -> Emite AccountOpenedEvent
            BankAccount bobAccount = new BankAccount(102, "Bob Jones", "bob@example.com", 500.0, bus);

            // Operación 3: Depósito normal -> Emite MoneyDepositedEvent -> Notification, Audit
            aliceAccount.deposit(300.0);

            // Operación 4: Retiro normal -> Emite MoneyWithdrawnEvent -> Notification, Audit, Fraud (No activa fraude)
            bobAccount.withdraw(50.0);

            // Operación 5: Retiro alto (Alerta balance bajo) -> Emite MoneyWithdrawnEvent -> Notification manda push extra
            bobAccount.withdraw(400.0); // Queda con $50, lanza notificación de alerta

            // Operación 6: Retiro SOSPECHOSO (Dispara FraudEvent) -> MoneyWithdrawnEvent 
            // -> FraudHandler lo detecta y emite FraudAlertedEvent -> Notification, Audit reaccionan al fraude
            aliceAccount.deposit(20000.0); // Fondear primero 
            aliceAccount.withdraw(8000.0); // Retiro malicioso > $5000

            // Operación 7: Transferencia -> TransferInitiatedEvent -> MoneyWithdrawnEvent -> MoneyDepositedEvent
            aliceAccount.transferTo(bobAccount, 100.0);

        } catch (Exception e) {
            System.err.println("❌ Error en operación: " + e.getMessage());
        }

        // Resumen Final
        System.out.println("\n═══════════════════════════════════════════════════");
        System.out.println("  📊 Resumen Final del Sistema");
        System.out.println("═══════════════════════════════════════════════════");
        
        bus.printEventLog(); // Event Sourcing base - Podemos ver todo lo que pasó

        System.out.println("\nAlertas de Fraude generadas: " + fraudHandler.getAlertsGenerated());
        System.out.println("Notificaciones enviadas en total: " + notificationHandler.getSentNotifications().size());
    }
}
