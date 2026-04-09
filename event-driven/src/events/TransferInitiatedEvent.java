package events;

public class TransferInitiatedEvent extends DomainEvent {
    public final int    fromAccountId;
    public final int    toAccountId;
    public final String fromOwnerName;
    public final String fromOwnerEmail;
    public final double amount;

    public TransferInitiatedEvent(int fromAccountId, int toAccountId,
                                  String fromOwnerName, String fromOwnerEmail, double amount) {
        super("TRANSFER_INITIATED");
        this.fromAccountId  = fromAccountId;
        this.toAccountId    = toAccountId;
        this.fromOwnerName  = fromOwnerName;
        this.fromOwnerEmail = fromOwnerEmail;
        this.amount         = amount;
    }
}
