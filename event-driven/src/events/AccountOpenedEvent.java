package events;

public class AccountOpenedEvent extends DomainEvent {
    public final int    accountId;
    public final String ownerName;
    public final String ownerEmail;
    public final double initialDeposit;

    public AccountOpenedEvent(int accountId, String ownerName, String ownerEmail, double initialDeposit) {
        super("ACCOUNT_OPENED");
        this.accountId      = accountId;
        this.ownerName      = ownerName;
        this.ownerEmail     = ownerEmail;
        this.initialDeposit = initialDeposit;
    }
}
