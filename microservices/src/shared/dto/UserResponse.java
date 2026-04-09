package shared.dto;

/**
 * SHARED DTO - Contrato de comunicación entre servicios.
 *
 * En microservicios reales, estos DTOs se publican como una librería
 * compartida (ej: un artefacto Maven) o se definen via OpenAPI/Swagger.
 *
 * NUNCA se comparten las clases de dominio internas entre servicios,
 * solo los contratos de comunicación (DTOs).
 */
public class UserResponse {
    public final int    id;
    public final String name;
    public final String email;
    public final boolean found;

    private UserResponse(int id, String name, String email, boolean found) {
        this.id    = id;
        this.name  = name;
        this.email = email;
        this.found = found;
    }

    public static UserResponse of(int id, String name, String email) {
        return new UserResponse(id, name, email, true);
    }

    public static UserResponse notFound() {
        return new UserResponse(-1, null, null, false);
    }

    @Override
    public String toString() {
        return found
            ? String.format("User{id=%d, name='%s', email='%s'}", id, name, email)
            : "User{NOT FOUND}";
    }
}
