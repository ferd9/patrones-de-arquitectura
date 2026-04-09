import filters.FinalProcessingFilter;
import filters.TaskParsingFilter;
import filters.ValidationFilter;
import framework.Filter;
import framework.Pipeline;

/**
 * PUNTO DE ENTRADA: Patrón Pipeline (Pipes and Filters)
 * 
 * Se construye una tubería de operaciones altamente desacoplada.
 * Si el día de mañana queremos añadir un Filtro de "Traducción de idioma"
 * o "Filtro anti groserías", solo lo insertamos en la tubería sin tocar 
 * el código de los demás filtros.
 */
public class Main {
    public static void main(String[] args) {
        System.out.println("====== INICIANDO PATRÓN PIPELINE ======\n");

        // 1. Instanciamos los filtros
        ValidationFilter valFilter = new ValidationFilter();
        TaskParsingFilter parseFilter = new TaskParsingFilter();
        FinalProcessingFilter procFilter = new FinalProcessingFilter();

        // 2. CONSTRUIMOS EL PIPELINE (La cañería)
        // Empieza con String -> Termina con Boolean
        Pipeline<String, Boolean> myDataPipeline = new Pipeline<>(valFilter)
                                                            .pipe(parseFilter)
                                                            .pipe(procFilter);

        System.out.println("--- PRUEBA 1: Flujo Normal ---");
        try {
             boolean result = myDataPipeline.execute("  comprar pan para la cena  ");
             System.out.println("Resultado Final del sistema: " + result);
        } catch (Exception e) {
             System.err.println(e.getMessage());
        }

        System.out.println("\n--- PRUEBA 2: Urgencia detectada ---");
        try {
             boolean result = myDataPipeline.execute("URGENT Reiniciar el servidor de Base de Datos");
             System.out.println("Resultado Final del sistema: " + result);
        } catch (Exception e) {
             System.err.println(e.getMessage());
        }
        
        System.out.println("\n--- PRUEBA 3: Detenido por el Validador ---");
        try {
             boolean result = myDataPipeline.execute(" DROP TABLE usuarios; ");
             System.out.println("Resultado Final del sistema: " + result);
        } catch (Exception e) {
             System.err.println(e.getMessage());
        }
    }
}
