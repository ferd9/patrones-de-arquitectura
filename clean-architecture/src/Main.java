import adapters.UserController;
import adapters.UserPresenter;
import core.usecases.RegisterUserUseCase;
import core.usecases.UserRepository;
import infrastructure.InMemoryUserRepository;

/**
 * PUNTO DE ENTRADA - CLEAN ARCHITECTURE
 * 
 * Aquí ensamblamos las capas. 
 * La regla de dependencia dice que las dependencias deben apuntar HACIA ADENTRO.
 * 
 * [Infrastructure] -> [Adapters] -> [Use Cases] -> [Entities]
 */
public class Main {
    public static void main(String[] args) {
        System.out.println("====== INICIANDO SISTEMA CLEAN ARCHITECTURE ======\n");

        // 1. Capa Externa (Infrastructure)
        UserRepository userRepository = new InMemoryUserRepository();

        // 2. Capa de Casos de Uso (Core)
        RegisterUserUseCase registerUserUseCase = new RegisterUserUseCase(userRepository);

        // 3. Capa de Adaptadores (Adapters)
        UserPresenter userPresenter = new UserPresenter();
        UserController userController = new UserController(registerUserUseCase, userPresenter);

        // --- SIMULACIÓN DE FLUJO ---

        // Intento 1: Registro válido
        System.out.println("--- INTENTO 1: Registro Exitoso ---");
        String result1 = userController.register("Fernando", "fernando@example.com");
        System.out.println("Respuesta del Sistema: " + result1);

        // Intento 2: Registro duplicado (Regla de Caso de Uso)
        System.out.println("\n--- INTENTO 2: Registro Duplicado ---");
        String result2 = userController.register("Fer Dos", "fernando@example.com");
        System.out.println("Respuesta del Sistema: " + result2);

        // Intento 3: Datos inválidos (Regla de Entidad)
        System.out.println("\n--- INTENTO 3: Datos Inválidos ---");
        String result3 = userController.register("", "email-sin-arroba");
        System.out.println("Respuesta del Sistema: " + result3);

        System.out.println("\n====== FIN DE LA SIMULACIÓN ======");
    }
}
