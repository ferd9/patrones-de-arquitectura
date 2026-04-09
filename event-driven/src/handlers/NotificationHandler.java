package handlers;

import eventbus.EventHandler;
import events.AccountOpenedEvent;
import events.MoneyDepositedEvent;
import events.MoneyWithdrawnEvent;
import events.TransferInitiatedEvent;
import events.FraudAlertedEvent;

import java.util.ArrayList;
import java.util.List;

/**
 * HANDLER: Servicio de Notificaciones.
 *
 * Reacciona a eventos bancarios enviando mensajes al cliente.
 * NO sabe de dónde vienen los eventos, solo reacciona a ellos.
 *
 * Suscrito a: ACCOUNT_OPENED, MONEY_DEPOSITED, MONEY_WITHDRAWN,
 *             TRANSFER_INITIATED, FRAUD_ALERTED
 *
 * Patrón de comportamiento:
 *   Choreography (coreografía) — este handler decide por sí mismo
 *   qué hacer cuando recibe un evento, sin que nadie lo coordine.
 */
public class NotificationHandler
        implements EventHandler<AccountOpenedEvent> {

    // Simulamos múltiples suscripciones como handlers separados por tipo.
    // En producción, un servicio de notificaciones consumiría de múltiples topics.

    private final List<String> sentNotifications = new ArrayList<>();

    // ─── Handler para ACCOUNT_OPENED ─────────────────────────────────────────
    @Override
    public Class<AccountOpenedEvent> getEventType() {
        return AccountOpenedEvent.class;
    }

    @Override
    public void handle(AccountOpenedEvent event) {
        String msg = String.format(
            "  [NotificationHandler] 📧 Email → %s: \"Bienvenido! Tu cuenta #%d fue abierta con $%.2f\"",
            event.ownerEmail, event.accountId, event.initialDeposit);
        System.out.println(msg);
        sentNotifications.add(msg);
    }

    // ─── Handler para MONEY_DEPOSITED (inner class para reutilizar el servicio) ─

    public EventHandler<MoneyDepositedEvent> depositHandler() {
        return new EventHandler<>() {
            @Override public Class<MoneyDepositedEvent> getEventType() { return MoneyDepositedEvent.class; }
            @Override public void handle(MoneyDepositedEvent event) {
                String msg = String.format(
                    "  [NotificationHandler] 📧 Email → %s: \"Depósito de $%.2f recibido. Saldo: $%.2f\"",
                    event.ownerEmail, event.amount, event.balanceAfter);
                System.out.println(msg);
                sentNotifications.add(msg);
            }
        };
    }

    // ─── Handler para MONEY_WITHDRAWN ────────────────────────────────────────

    public EventHandler<MoneyWithdrawnEvent> withdrawalHandler() {
        return new EventHandler<>() {
            @Override public Class<MoneyWithdrawnEvent> getEventType() { return MoneyWithdrawnEvent.class; }
            @Override public void handle(MoneyWithdrawnEvent event) {
                String msg = String.format(
                    "  [NotificationHandler] 📱 Push → Cuenta #%d: \"Retiro de $%.2f. Saldo: $%.2f\"",
                    event.accountId, event.amount, event.balanceAfter);
                System.out.println(msg);
                sentNotifications.add(msg);

                // Alerta adicional si saldo es bajo
                if (event.balanceAfter < 100) {
                    String alert = String.format(
                        "  [NotificationHandler] ⚠️  Email → %s: \"ALERTA: Saldo bajo ($%.2f)\"",
                        event.ownerEmail, event.balanceAfter);
                    System.out.println(alert);
                    sentNotifications.add(alert);
                }
            }
        };
    }

    // ─── Handler para TRANSFER_INITIATED ─────────────────────────────────────

    public EventHandler<TransferInitiatedEvent> transferHandler() {
        return new EventHandler<>() {
            @Override public Class<TransferInitiatedEvent> getEventType() { return TransferInitiatedEvent.class; }
            @Override public void handle(TransferInitiatedEvent event) {
                String msg = String.format(
                    "  [NotificationHandler] 📧 Email → %s: \"Transferencia de $%.2f a cuenta #%d iniciada.\"",
                    event.fromOwnerEmail, event.amount, event.toAccountId);
                System.out.println(msg);
                sentNotifications.add(msg);
            }
        };
    }

    // ─── Handler para FRAUD_ALERTED ──────────────────────────────────────────

    public EventHandler<FraudAlertedEvent> fraudAlertHandler() {
        return new EventHandler<>() {
            @Override public Class<FraudAlertedEvent> getEventType() { return FraudAlertedEvent.class; }
            @Override public void handle(FraudAlertedEvent event) {
                String msg = String.format(
                    "  [NotificationHandler] 🚨 SMS+Email → %s: \"ALERTA DE FRAUDE: %s ($%.2f). Cuenta #%d BLOQUEADA.\"",
                    event.ownerEmail, event.reason, event.suspiciousAmount, event.accountId);
                System.out.println(msg);
                sentNotifications.add(msg);
            }
        };
    }

    public List<String> getSentNotifications() { return new ArrayList<>(sentNotifications); }
}
