package lambda;

/**
 * SIMULACIÓN: Interfaz oficial de AWS Lambda (com.amazonaws.services.lambda.runtime.RequestHandler)
 * 
 * Todo codigo Serverless en Java debe implementar una interfaz provista por el proveedor de Cloud.
 */
public interface RequestHandler<I, O> {
    O handleRequest(I input, Context context);
}
