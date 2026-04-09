package adapters;

/**
 * VIEW MODEL / DTO
 * 
 * Es la estructura de datos puramente enfocada en lo que necesita la UI.
 * Pertenece a la capa de "Interface Adapters".
 */
public class UserResponseData {
    public final String formattedId;
    public final String displayName;
    public final String badge;

    public UserResponseData(String formattedId, String displayName, String badge) {
        this.formattedId = formattedId;
        this.displayName = displayName;
        this.badge = badge;
    }
    
    @Override
    public String toString() {
        return displayName + " " + badge + " (" + formattedId + ")";
    }
}
