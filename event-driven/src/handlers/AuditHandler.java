package handlers;

import eventbus.EventHandler;
import events.AccountOpenedEvent;
import events.FraudAlertedEvent;
import events.MoneyDepositedEvent;
import events.MoneyWithdrawnEvent;
import events.TransferInitiatedEvent;

/**
 * HANDLER: Servicio de Auditoría.
 *
 * Registra un historial inmutable de TODO lo que ocurre en el sistema financiero.
 * Si en el futuro surge un requerimiento legal de auditoría, este handler
 * ya tiene toda la información, y haberlo agregado NUNCA modificó la
 * lógica core de las cuentas bancarias.
 */
public class AuditHandler {

    // Guarda los logs simulando una BD de solo lectura
    private final java.util.List<String> auditLogs = new java.util.ArrayList<>();

    // ─── Handler para ACCOUNT_OPENED ─────────────────────────────────────────
    public EventHandler<AccountOpenedEvent> accountOpenedHandler() {
        return new EventHandler<>() {
            @Override public Class<AccountOpenedEvent> getEventType() { return AccountOpenedEvent.class; }
            @Override public void handle(AccountOpenedEvent event) {
                logAction(event.eventId, "NEW_ACCOUNT", "Account ID: " + event.accountId + ", Owner: " + event.ownerEmail);
            }
        };
    }

    // ─── Handler para MONEY_DEPOSITED ────────────────────────────────────────
    public EventHandler<MoneyDepositedEvent> depositHandler() {
        return new EventHandler<>() {
            @Override public Class<MoneyDepositedEvent> getEventType() { return MoneyDepositedEvent.class; }
            @Override public void handle(MoneyDepositedEvent event) {
                logAction(event.eventId, "DEPOSIT", String.format("Account %d: +$%.2f (New Balance: $%.2f)",
                    event.accountId, event.amount, event.balanceAfter));
            }
        };
    }

    // ─── Handler para MONEY_WITHDRAWN ────────────────────────────────────────
    public EventHandler<MoneyWithdrawnEvent> withdrawHandler() {
        return new EventHandler<>() {
            @Override public Class<MoneyWithdrawnEvent> getEventType() { return MoneyWithdrawnEvent.class; }
            @Override public void handle(MoneyWithdrawnEvent event) {
                logAction(event.eventId, "WITHDRAW", String.format("Account %d: -$%.2f (New Balance: $%.2f)",
                    event.accountId, event.amount, event.balanceAfter));
            }
        };
    }

    // ─── Handler para TRANSFER_INITIATED ─────────────────────────────────────
    public EventHandler<TransferInitiatedEvent> transferHandler() {
        return new EventHandler<>() {
            @Override public Class<TransferInitiatedEvent> getEventType() { return TransferInitiatedEvent.class; }
            @Override public void handle(TransferInitiatedEvent event) {
                logAction(event.eventId, "TRANSFER", String.format("From Account %d to Account %d: $%.2f",
                    event.fromAccountId, event.toAccountId, event.amount));
            }
        };
    }

    // ─── Handler para FRAUD_ALERTED ──────────────────────────────────────────
    public EventHandler<FraudAlertedEvent> fraudAlertHandler() {
        return new EventHandler<>() {
            @Override public Class<FraudAlertedEvent> getEventType() { return FraudAlertedEvent.class; }
            @Override public void handle(FraudAlertedEvent event) {
                logAction(event.eventId, "FRAUD", String.format("Account %d: Suspicous amount $%.2f. Reason: %s",
                    event.accountId, event.suspiciousAmount, event.reason));
            }
        };
    }

    private void logAction(String eventId, String action, String details) {
        String entry = String.format("[AUDIT] | Event: %s | Action: %-12s | Details: %s", eventId, action, details);
        System.out.println("  " + entry);
        auditLogs.add(entry);
    }
}
