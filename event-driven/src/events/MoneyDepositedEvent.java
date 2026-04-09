package events;

public class MoneyDepositedEvent extends DomainEvent {
    public final int    accountId;
    public final String ownerName;
    public final String ownerEmail;
    public final double amount;
    public final double balanceAfter;

    public MoneyDepositedEvent(int accountId, String ownerName, String ownerEmail,
                               double amount, double balanceAfter) {
        super("MONEY_DEPOSITED");
        this.accountId    = accountId;
        this.ownerName    = ownerName;
        this.ownerEmail   = ownerEmail;
        this.amount       = amount;
        this.balanceAfter = balanceAfter;
    }
}
