package lambda;

import java.util.Map;

/**
 * SIMULACIÓN: Objeto Request de AWS API Gateway.
 * 
 * En AWS Lambda, tus funciones no lidian con Sockets HTTP o frameworks pesados
 * como Spring Boot. Reciben un JSON que la nube ya parseó y lo mapean a un objeto.
 */
public class APIGatewayProxyRequest {
    public final String httpMethod;
    public final String path;
    public final Map<String, String> queryStringParameters;
    public final String body;

    public APIGatewayProxyRequest(String httpMethod, String path, Map<String, String> queryStringParameters, String body) {
        this.httpMethod = httpMethod;
        this.path = path;
        this.queryStringParameters = queryStringParameters;
        this.body = body;
    }
}
