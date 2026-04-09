package filters;

import framework.Filter;

// Simulamos una clase de negocio compleja
class UserTask {
    public final String taskName;
    public final boolean isImportant;

    public UserTask(String rawInput) {
        this.isImportant = rawInput.contains("URGENT");
        this.taskName = rawInput.replace("URGENT", "").trim().toUpperCase();
    }
    
    @Override
    public String toString() {
        return (isImportant ? "!!! " : "") + taskName + (isImportant ? " !!!" : "");
    }
}

/**
 * FILTRO 2: Transformador (Parser)
 * 
 * Fíjate en los tipos Genéricos.
 * Entra String, Sale UserTask.
 * El tubo de nuestra cañería acaba de cambiar su forma interna.
 */
public class TaskParsingFilter implements Filter<String, UserTask> {
    
    @Override
    public UserTask execute(String input) {
        System.out.println("  [Filtro] Transformación: Convirtiendo texto plano a Objeto UserTask.");
        return new UserTask(input);
    }
}
