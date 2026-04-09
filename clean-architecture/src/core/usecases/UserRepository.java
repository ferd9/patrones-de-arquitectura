package core.usecases;

import core.entities.User;

/**
 * USE CASE GATEWAY / INTERFACE
 * 
 * Pertenece a la capa de Casos de Uso. 
 * ¡OJO A LA REGLA DE DEPENDENCIA!
 * El Caso de Uso necesita persistir datos, pero no puede depender de 
 * SQL ni frameworks externos. Por lo tanto, define una interfaz.
 * El exterior (la base de datos) será quien se adapte a esta interfaz.
 */
public interface UserRepository {
    
    void saveUser(User user);
    
    boolean existsByEmail(String email);
}
