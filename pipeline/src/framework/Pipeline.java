package framework;

/**
 * LA TUBERÍA (The Pipe / The Pipeline)
 * 
 * Es el encargado de enlazar los filtros y coordinar el flujo.
 * El output de un filtro se convierte mediante invocación síncrona 
 * en el imput del siguiente filtro.
 */
public class Pipeline<I, O> {

    // Nos apoyamos en la propia interfaz Filter para encadenar
    private final Filter<I, O> currentFilter;

    public Pipeline(Filter<I, O> currentFilter) {
        this.currentFilter = currentFilter;
    }

    /**
     * MAGIA DEL PATRÓN: Encadenamiento.
     * Toma el pipeline actual, y le añade una nueva manguera al final.
     * Retorna una NUEVA Pipeline conectada.
     * 
     * @param <NewO> El nuevo tipo de dato que saldrá del próximo filtro
     * @param nextFilter El siguiente filtro en la cadena
     */
    public <NewO> Pipeline<I, NewO> pipe(Filter<O, NewO> nextFilter) {
        
        // Creamos un Filtro "Anónimo" en vivo, cuyo trabajo es llamar 
        // al filtro actual, y su resultado pasárselo al siguiente.
        Filter<I, NewO> chainedFilter = input -> {
            O tempResult = currentFilter.execute(input);
            return nextFilter.execute(tempResult);
        };
        
        return new Pipeline<>(chainedFilter);
    }

    /**
     * Arranca la ejecución de toda la cadena
     */
    public O execute(I input) {
        return currentFilter.execute(input);
    }
}
