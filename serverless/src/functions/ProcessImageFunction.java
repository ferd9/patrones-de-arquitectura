package functions;

import lambda.APIGatewayProxyRequest;
import lambda.APIGatewayProxyResponse;
import lambda.Context;
import lambda.RequestHandler;

import java.util.HashMap;

/**
 * AWS LAMBDA FUNCTION (Serverless Function)
 * 
 * Este es TODO el código que necesitas mantener. No hay un servidor Tomcat,
 * no hay Spring Boot arrancando, no hay puertos abiertos.
 * Solo esta clase y este método.
 * 
 * AWS levanta un contenedor microVM (Firecracker), ejecuta handleRequest, y lo apaga
 * (o lo pausa) en milisegundos. Cobran SOLO por los milisegundos que tomó ejecutar esto.
 */
public class ProcessImageFunction implements RequestHandler<APIGatewayProxyRequest, APIGatewayProxyResponse> {

    // En Serverless, el scope global (variables fuera del handler) se mantiene "vivo"  
    // entre invocaciones si el contenedor está caliente (Warm Start).
    // Es el lugar ideal para iniciar conexiones a DB.
    private final String dbConnection;

    public ProcessImageFunction() {
        System.out.println("  [COLD START] Inicializando ProcessImageFunction (Tarda 1-3 segundos reales)...");
        this.dbConnection = "Conectado a DynamoDB";
    }

    @Override
    public APIGatewayProxyResponse handleRequest(APIGatewayProxyRequest request, Context context) {
        System.out.println("\n  [" + context.requestId + "] Iniciando Ejecución de Lambda...");
        System.out.println("  Method: " + request.httpMethod + " | Path: " + request.path);

        if (!request.httpMethod.equals("POST")) {
            return new APIGatewayProxyResponse(405, new HashMap<>(), "Method Not Allowed");
        }

        System.out.println("  Simulando procesamiento de imagen (Size: " + request.body.length() + " chars)");
        System.out.println("  Guardando metadata usando: " + this.dbConnection);

        String responseBody = "{ \"status\": \"success\", \"message\": \"Image processed successfully.\" }";

        System.out.println("  [" + context.requestId + "] Ejecución terminada en 45ms.");
        
        return new APIGatewayProxyResponse(200, new HashMap<>(), responseBody);
    }
}
