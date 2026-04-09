package core;

/**
 * ENTIDAD DEL MODELO DE LECTURA (Read Model / DTO).
 * 
 * Es una representación plana (DTO - Data Transfer Object) optimizada para
 * la búsqueda y la muestra de información en la interfaz de usuario.
 * NO contiene lógica de negocio, es inmutable y suele estar desnormalizada.
 */
public class ProductView {
    public final String id;
    public final String displayName;
    public final String formattedPrice;

    public ProductView(String id, String displayName, String formattedPrice) {
        this.id = id;
        this.displayName = displayName;
        this.formattedPrice = formattedPrice;
    }

    @Override
    public String toString() {
        return String.format("[%s] %s : %s", id.substring(0,8), displayName, formattedPrice);
    }
}
