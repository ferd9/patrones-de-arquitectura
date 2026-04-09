package core;

import java.util.UUID;

/**
 * ENTIDAD DEL MODELO DE ESCRITURA (Write Model).
 * 
 * En CQRS, este modelo es rico en lógica de negocio.
 * Se encarga de validar reglas y cambiar el estado.
 * Está optimizado para la consistencia y transaccionalidad, NO para la lectura.
 */
public class Product {
    private final String id;
    private String name;
    private double price;

    public Product(String name, double price) {
        if (price < 0) throw new IllegalArgumentException("Price cannot be negative");
        this.id = UUID.randomUUID().toString();
        this.name = name;
        this.price = price;
    }

    public void changePrice(double newPrice) {
        if (newPrice < 0) throw new IllegalArgumentException("Price cannot be negative");
        this.price = newPrice;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public double getPrice() { return price; }
}
