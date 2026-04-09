package events;

public class FraudAlertedEvent extends DomainEvent {
    public final int    accountId;
    public final String ownerEmail;
    public final double suspiciousAmount;
    public final String reason;

    public FraudAlertedEvent(int accountId, String ownerEmail, double suspiciousAmount, String reason) {
        super("FRAUD_ALERTED");
        this.accountId        = accountId;
        this.ownerEmail       = ownerEmail;
        this.suspiciousAmount = suspiciousAmount;
        this.reason           = reason;
    }
}
