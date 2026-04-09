package filters;

import framework.Filter;

// Simulamos que importamos UserTask desde el mismo paquete
// En un sistema real usaríamos un DTO central o el Dominio.

/**
 * FILTRO 3: Procesamiento Final / Almacenamiento
 * Entra UserTask, Sale Boolean (Éxito o fracaso).
 */
public class FinalProcessingFilter implements Filter<UserTask, Boolean> {
    
    @Override
    public Boolean execute(UserTask input) {
        System.out.println("  [Filtro] Procesamiento: Mandando a guardar DB --> " + input);
        
        // Simulando que si es importante tarda más
        if (input.isImportant) {
            System.out.println("  [Filtro] ¡Alerta de urgencia disparada al Supervisor!");
        }

        System.out.println("  [Filtro] Operación concluida exitosamente.");
        return true;
    }
}
