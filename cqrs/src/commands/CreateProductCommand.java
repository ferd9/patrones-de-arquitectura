package commands;

/**
 * COMMAND: CREATE PRODUCT
 * 
 * Los Comandos (Commands) comunican la INTENCIÓN de cambiar el estado 
 * del sistema. Siempre deben estar nombrados con verbos imperativos.
 * Solo contienen la información necesaria para ejecutar la acción.
 */
public class CreateProductCommand {
    public final String name;
    public final double initialPrice;

    public CreateProductCommand(String name, double initialPrice) {
        this.name = name;
        this.initialPrice = initialPrice;
    }
}
