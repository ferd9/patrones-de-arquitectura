package adapters;

import core.entities.User;
import core.usecases.RegisterUserUseCase;

/**
 * CONTROLLER (Interface Adapters)
 * 
 * Intercepta y mapea la entrada cruda del framework externo (Requests HTTPS, JSONs crudos)
 * y lo convierte en estructuras inteligibles para el Caso de Uso.
 * 
 * Llama al UseCase y finalmente le pasa el resultado al Presenter.
 */
public class UserController {

    private final RegisterUserUseCase useCase;
    private final UserPresenter presenter;

    public UserController(RegisterUserUseCase useCase, UserPresenter presenter) {
        this.useCase = useCase;
        this.presenter = presenter;
    }

    /**
     * Simula un endpoint POST /users
     */
    public String register(String rawJsonOrFormDataName, String rawJsonOrFormDataEmail) {
        System.out.println("\n[Controller] Recibiendo Request POST...");
        try {
            // Llama a la capa interior
            User resultEntity = useCase.execute(rawJsonOrFormDataName, rawJsonOrFormDataEmail);
            
            // Llama a la capa paralela (Presenter) para formatear
            UserResponseData viewModel = presenter.present(resultEntity);
            
            return "201 CREATED - " + viewModel.toString();
        } catch (Exception e) {
            return "400 BAD REQUEST - " + presenter.presentError(e);
        }
    }
}
