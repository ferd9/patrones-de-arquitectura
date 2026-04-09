package handlers;

import eventbus.EventBus;
import eventbus.EventHandler;
import events.FraudAlertedEvent;
import events.MoneyWithdrawnEvent;
import events.TransferInitiatedEvent;

/**
 * HANDLER: Detección de Fraude.
 *
 * Analiza eventos financieros y publica NUEVOS EVENTOS si detecta sospecha.
 *
 * Puntos clave de EDA demostrados aquí:
 *   1. Un handler puede PUBLICAR nuevos eventos al bus (reactive chain).
 *   2. El handler de fraude NO bloquea la transacción original — solo reacciona.
 *   3. Ilustra el concepto de "Event Chain": MoneyWithdrawn → FraudAlerted → ...
 *
 * Reglas de detección:
 *   - Retiro > $5,000 en una sola operación
 *   - Transferencia > $10,000
 */
public class FraudDetectionHandler {

    private static final double WITHDRAWAL_THRESHOLD  = 5_000.0;
    private static final double TRANSFER_THRESHOLD    = 10_000.0;

    private final EventBus eventBus;
    private int alertsGenerated = 0;

    public FraudDetectionHandler(EventBus eventBus) {
        this.eventBus = eventBus;
    }

    // ─── Handler para MONEY_WITHDRAWN ────────────────────────────────────────

    public EventHandler<MoneyWithdrawnEvent> withdrawalHandler() {
        return new EventHandler<>() {
            @Override public Class<MoneyWithdrawnEvent> getEventType() { return MoneyWithdrawnEvent.class; }
            @Override public void handle(MoneyWithdrawnEvent event) {
                System.out.printf("  [FraudDetectionHandler] 🔍 Analizando retiro de $%.2f en cuenta #%d%n",
                    event.amount, event.accountId);
                if (event.amount > WITHDRAWAL_THRESHOLD) {
                    alertsGenerated++;
                    System.out.println("  [FraudDetectionHandler] 🚨 SOSPECHA DETECTADA — Publicando FraudAlertedEvent...");

                    // ⚡ El handler publica un NUEVO EVENTO al bus → Event Chain
                    eventBus.publish(new FraudAlertedEvent(
                        event.accountId,
                        event.ownerEmail,
                        event.amount,
                        "Retiro inusualmente alto supera umbral de $" + WITHDRAWAL_THRESHOLD
                    ));
                } else {
                    System.out.println("  [FraudDetectionHandler] ✅ Retiro dentro de rango normal.");
                }
            }
        };
    }

    // ─── Handler para TRANSFER_INITIATED ─────────────────────────────────────

    public EventHandler<TransferInitiatedEvent> transferHandler() {
        return new EventHandler<>() {
            @Override public Class<TransferInitiatedEvent> getEventType() { return TransferInitiatedEvent.class; }
            @Override public void handle(TransferInitiatedEvent event) {
                System.out.printf("  [FraudDetectionHandler] 🔍 Analizando transferencia de $%.2f%n", event.amount);
                if (event.amount > TRANSFER_THRESHOLD) {
                    alertsGenerated++;
                    System.out.println("  [FraudDetectionHandler] 🚨 TRANSFERENCIA SOSPECHOSA — Publicando alerta...");

                    eventBus.publish(new FraudAlertedEvent(
                        event.fromAccountId,
                        event.fromOwnerEmail,
                        event.amount,
                        "Transferencia supera umbral de $" + TRANSFER_THRESHOLD
                    ));
                } else {
                    System.out.println("  [FraudDetectionHandler] ✅ Transferencia dentro de rango normal.");
                }
            }
        };
    }

    public int getAlertsGenerated() { return alertsGenerated; }
}
