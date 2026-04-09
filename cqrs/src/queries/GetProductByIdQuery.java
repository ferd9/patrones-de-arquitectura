package queries;

/**
 * QUERY: GET PRODUCT BY ID
 * 
 * Los Queries comunican la INTENCIÓN de leer datos.
 * A diferencia de los Commands, los Queries NO mutan el estado del sistema.
 */
public class GetProductByIdQuery {
    public final String id;

    public GetProductByIdQuery(String id) {
        this.id = id;
    }
}
