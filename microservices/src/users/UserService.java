package users;

import shared.dto.UserResponse;

import java.util.HashMap;
import java.util.Map;

/**
 * ╔══════════════════════════════════════════════════════════════╗
 * ║            MICROSERVICIO: USER SERVICE                       ║
 * ║                                                              ║
 * ║  Responsabilidad única: gestión de usuarios.                 ║
 * ║  Tiene su PROPIA base de datos (aquí simulada en memoria).   ║
 * ║  NO comparte su BD con ningún otro servicio.                 ║
 * ║                                                              ║
 * ║  Puerto simulado: :8081                                      ║
 * ║  Endpoints expuestos:                                        ║
 * ║    GET  /users/{id}          → findUser(id)                  ║
 * ║    POST /users               → registerUser(name, email)     ║
 * ╚══════════════════════════════════════════════════════════════╝
 *
 * En producción, este servicio sería un JAR/container independiente.
 * Los otros servicios lo llamarían via HTTP REST o gRPC.
 */
public class UserService {

    // ── Base de datos PROPIA del microservicio ────────────────────────────────
    // Ningún otro servicio puede acceder aquí directamente.
    // Solo se puede interactuar a través de los métodos públicos (API).

    private static class User {
        int id; String name; String email;
        User(int id, String name, String email) {
            this.id = id; this.name = name; this.email = email;
        }
    }

    private final Map<Integer, User> db = new HashMap<>();
    private int nextId = 1;

    public UserService() {
        System.out.println("  [UserService] ✅ Iniciado en puerto :8081");
        // Datos de prueba
        register("Ana García",   "ana@ejemplo.com");
        register("Luis Pérez",   "luis@ejemplo.com");
        register("María López",  "maria@ejemplo.com");
    }

    // ─── API pública del microservicio ────────────────────────────────────────

    /**
     * GET /users/{id}
     * Retorna un UserResponse (DTO) — nunca el objeto interno User.
     */
    public UserResponse findUser(int id) {
        System.out.println("  [UserService] GET /users/" + id);
        User user = db.get(id);
        if (user == null) return UserResponse.notFound();
        return UserResponse.of(user.id, user.name, user.email);
    }

    /**
     * POST /users
     * Registra un nuevo usuario y retorna su representación pública.
     */
    public UserResponse register(String name, String email) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Nombre requerido.");
        if (email == null || !email.contains("@")) throw new IllegalArgumentException("Email inválido.");

        User user = new User(nextId++, name.trim(), email.trim());
        db.put(user.id, user);
        System.out.println("  [UserService] POST /users → Usuario creado: " + user.name);
        return UserResponse.of(user.id, user.name, user.email);
    }
}
