package infrastructure;

import core.entities.User;
import core.usecases.UserRepository;

import java.util.HashMap;
import java.util.Map;

/**
 * REPOSITORY IMPL / DB DRIVER (Frameworks & Drivers)
 * 
 * Es el círculo más externo. Aquí viven los frameworks de bases de datos
 * como Hibernate, JDBC, o SDKs de Firebase.
 * 
 * Implementa la interfaz definida en la capa interna (Inversión de Dependencia).
 */
public class InMemoryUserRepository implements UserRepository {

    private final Map<String, User> database = new HashMap<>();

    @Override
    public void saveUser(User user) {
        System.out.println("      [DB Driver] Ejecutando INSERT INTO users...");
        database.put(user.getEmail(), user);
    }

    @Override
    public boolean existsByEmail(String email) {
        System.out.println("      [DB Driver] Ejecutando SELECT count(*) FROM users WHERE email...");
        return database.containsKey(email);
    }
}
