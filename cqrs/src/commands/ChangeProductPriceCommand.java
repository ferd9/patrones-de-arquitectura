package commands;

public class ChangeProductPriceCommand {
    public final String productId;
    public final double newPrice;

    public ChangeProductPriceCommand(String productId, double newPrice) {
        this.productId = productId;
        this.newPrice = newPrice;
    }
}
