package model;

/**
 * CAPA: Modelo (Domain/Entity)
 *
 * Representa la entidad central del dominio.
 * No tiene dependencias con ninguna otra capa.
 * Es un POJO puro: solo datos y comportamiento básico.
 */
public class Product {

    private int id;
    private String name;
    private String category;
    private double price;
    private int stock;

    public Product(int id, String name, String category, double price, int stock) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.price = price;
        this.stock = stock;
    }

    // ─── Getters & Setters ────────────────────────────────────────────────────

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public int getStock() { return stock; }
    public void setStock(int stock) { this.stock = stock; }

    @Override
    public String toString() {
        return String.format("Product{id=%d, name='%s', category='%s', price=$%.2f, stock=%d}",
                id, name, category, price, stock);
    }
}
