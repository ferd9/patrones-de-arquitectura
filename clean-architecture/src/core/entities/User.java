package core.entities;

/**
 * ENTITY (Reglas de Negocio Empresariales / Enterprise Business Rules)
 * 
 * Es el círculo más interno de la Clean Architecture.
 * Según Uncle Bob, una Entidad encapsula las reglas de negocio más 
 * generales y de alto nivel.
 * 
 * NO tiene ninguna dependencia sobre Casos de Uso, Controladores ni Bases de Datos.
 */
public class User {
    private String id;
    private String name;
    private String email;
    private boolean isPremium;

    public User(String id, String name, String email) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("User name cannot be empty.");
        }
        if (email == null || !email.contains("@")) {
            throw new IllegalArgumentException("Invalid email format.");
        }

        this.id = id;
        this.name = name;
        this.email = email;
        this.isPremium = false;
    }

    public void upgradeToPremium() {
        this.isPremium = true;
    }

    // Getters
    public String getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public boolean isPremium() { return isPremium; }
}
