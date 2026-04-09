package filters;

import framework.Filter;

/**
 * FILTRO 1: Validador
 * Entra String, Sale String.
 * Si algo va mal, puede detener el pipeline lanzando una excepción.
 */
public class ValidationFilter implements Filter<String, String> {
    
    @Override
    public String execute(String input) {
        System.out.println("  [Filtro] Validación   : Revisando '" + input + "'");
        if (input == null || input.isBlank()) {
            throw new IllegalArgumentException("Error de validación: Input está vacío.");
        }
        if (input.contains("DROP TABLE")) {
            throw new SecurityException("Error de validación: Posible SQL Injection detectado.");
        }
        return input;
    }
}
