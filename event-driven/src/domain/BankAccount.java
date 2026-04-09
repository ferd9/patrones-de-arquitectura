package domain;

import eventbus.EventBus;
import events.AccountOpenedEvent;
import events.MoneyDepositedEvent;
import events.MoneyWithdrawnEvent;
import events.TransferInitiatedEvent;

/**
 * DOMAIN: Entidad central del sistema bancario.
 *
 * El Banco Actúa como el PRODUCTOR principal de eventos.
 * Las operaciones (retiros, transferencias) cambian el estado y, si son exitosas,
 * de inmediato PUBLICAN un evento en el EventBus.
 *
 * Observa el desacoplamiento: El método 'withdraw' NO envía correos, NO guarda
 * históricos de auditoría ni verifica fraudes. SOLO descuenta el saldo y avisa "Hubo un retiro".
 */
public class BankAccount {

    private final int    id;
    private final String ownerName;
    private final String ownerEmail;
    private double       balance;
    private boolean      frozen;

    private final EventBus eventBus;

    public BankAccount(int id, String ownerName, String ownerEmail, double initialDeposit, EventBus eventBus) {
        this.id         = id;
        this.ownerName  = ownerName;
        this.ownerEmail = ownerEmail;
        this.balance    = initialDeposit;
        this.eventBus   = eventBus;
        this.frozen     = false;

        // PUBLICACIÓN DE EVENTO: La cuenta fue abierta
        eventBus.publish(new AccountOpenedEvent(id, ownerName, ownerEmail, initialDeposit));
    }

    // ─── Operaciones Core de la Cuenta ───────────────────────────────────────

    public void deposit(double amount) {
        if (frozen) throw new IllegalStateException("Account is frozen. Cannot deposit.");
        if (amount <= 0) throw new IllegalArgumentException("Deposit amount must be positive.");

        this.balance += amount;

        // PUBLICACIÓN DE EVENTO: Depósito exitoso
        eventBus.publish(new MoneyDepositedEvent(id, ownerName, ownerEmail, amount, balance));
    }

    public void withdraw(double amount) {
        if (frozen) throw new IllegalStateException("Account is frozen. Cannot withdraw.");
        if (amount <= 0) throw new IllegalArgumentException("Withdrawal amount must be positive.");
        if (amount > balance) throw new IllegalArgumentException("Insufficient funds.");

        this.balance -= amount;

        // PUBLICACIÓN DE EVENTO: Retiro exitoso
        eventBus.publish(new MoneyWithdrawnEvent(id, ownerName, ownerEmail, amount, balance));
    }

    public void transferTo(BankAccount targetAccount, double amount) {
        if (frozen || targetAccount.frozen) throw new IllegalStateException("One of the accounts is frozen.");
        if (amount <= 0) throw new IllegalArgumentException("Transfer amount must be positive.");

        // Primero avisamos que inicia la transferencia
        eventBus.publish(new TransferInitiatedEvent(this.id, targetAccount.id, this.ownerName, this.ownerEmail, amount));

        // Realizamos la operación
        this.withdraw(amount); // Esto emitirá un MoneyWithdrawnEvent
        targetAccount.deposit(amount); // Esto emitirá un MoneyDepositedEvent
    }

    public void freeze() {
        this.frozen = true;
        System.out.printf("  [BankAccount] Cuenta %d ha sido CONGELADA.%n", this.id);
    }

    // ─── Getters ─────────────────────────────────────────────────────────────
    public int getId() { return id; }
    public String getOwnerEmail() { return ownerEmail; }
    public double getBalance() { return balance; }
    public boolean isFrozen() { return frozen; }
}
