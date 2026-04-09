package framework;

/**
 * EL FILTRO (Filter)
 * 
 * Interfaz fundamental del patrón Pipes & Filters.
 * Un Filtro es una unidad de procesamiento totalmente independiente.
 * 
 * Todo filtro cumple con dos funciones:
 * 1. Recibe un INPUT (dato de entrada)
 * 2. Devuelve un OUTPUT (dato procesado que será la entrada del siguiente filtro)
 * 
 * NOTA: En este ejemplo usamos Genéricos (I, O) para que los filtros puedan
 * cambiar el TIPO de dato que pasa a través de la tubería. Un filtro podría 
 * recibir un String y escupir un JSON, el siguiente recibe el JSON y escupe un Objeto.
 */
public interface Filter<I, O> {
    
    /**
     * Ejecuta la lógica del filtro.
     * @param input El dato proveniente del filtro anterior (o de origen)
     * @return El dato procesado, listo para el siguiente filtro.
     */
    O execute(I input);
}
