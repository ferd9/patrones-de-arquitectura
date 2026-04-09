package core.usecases;

import core.entities.User;

import java.util.UUID;

/**
 * USE CASE / INTERACTOR (Reglas de Negocio de Aplicación / Application Business Rules)
 * 
 * Orquesta el flujo de un caso de uso específico.
 * Llama a la Entidad (User) para aplicar reglas empresariales, y llama
 * a Gateways (UserRepository) para persistencia.
 * 
 * Fíjate cómo no sabe NADA sobre Controladores HTTP ni UI. Devuelve 
 * objetos nativos o DTOs planos.
 */
public class RegisterUserUseCase {

    private final UserRepository repository;

    public RegisterUserUseCase(UserRepository repository) {
        this.repository = repository;
    }

    /**
     * El Input Data. Usualmente se usa un DTO o argumentos simples.
     */
    public User execute(String name, String email) {
        System.out.println("   [UseCase] Iniciando registro para: " + email);
        
        // 1. Regla de Aplicación: Correo único
        if (repository.existsByEmail(email)) {
            throw new IllegalStateException("El correo ya está registrado.");
        }

        String generatedId = UUID.randomUUID().toString().substring(0, 8);
        
        // 2. Regla Empresarial: Creación de Entidad
        User newUser = new User(generatedId, name, email);

        // 3. Regla de Aplicación: Persistencia
        repository.saveUser(newUser);
        
        System.out.println("   [UseCase] Registro exitoso: " + generatedId);
        
        // El Output Data. (Para Clean Arch estricta, devolveríamos un ResponseDTO)
        return newUser;
    }
}
