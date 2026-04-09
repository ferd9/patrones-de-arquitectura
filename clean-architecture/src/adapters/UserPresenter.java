package adapters;

import core.entities.User;

/**
 * PRESENTER (Interface Adapters)
 * 
 * El Presentador tiene una sola responsabilidad: formatear la data
 * cruda (Output Data) de los Casos de Uso para que sea más conveniente
 * para el Framework o Interfaz de Usuario.
 */
public class UserPresenter {

    public UserResponseData present(User user) {
        System.out.println("   [Presenter] Formateando datos de usuario...");
        
        String formattedId = "USR-" + user.getId().toUpperCase();
        String displayName = "👤 " + user.getName();
        String badge = user.isPremium() ? "⭐ PREMIUM" : "STANDARD";
        
        return new UserResponseData(formattedId, displayName, badge);
    }
    
    public String presentError(Exception e) {
        return "❌ Tuvimos un problema: " + e.getMessage();
    }
}
