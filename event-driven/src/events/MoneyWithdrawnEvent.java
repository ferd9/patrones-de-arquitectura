package events;

public class MoneyWithdrawnEvent extends DomainEvent {
    public final int    accountId;
    public final String ownerName;
    public final String ownerEmail;
    public final double amount;
    public final double balanceAfter;

    public MoneyWithdrawnEvent(int accountId, String ownerName, String ownerEmail,
                               double amount, double balanceAfter) {
        super("MONEY_WITHDRAWN");
        this.accountId    = accountId;
        this.ownerName    = ownerName;
        this.ownerEmail   = ownerEmail;
        this.amount       = amount;
        this.balanceAfter = balanceAfter;
    }
}
