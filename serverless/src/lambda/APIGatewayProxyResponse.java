package lambda;

import java.util.Map;

/**
 * SIMULACIÓN: Objeto Response de AWS API Gateway.
 */
public class APIGatewayProxyResponse {
    public final int statusCode;
    public final Map<String, String> headers;
    public final String body;

    public APIGatewayProxyResponse(int statusCode, Map<String, String> headers, String body) {
        this.statusCode = statusCode;
        this.headers = headers;
        this.body = body;
    }
    
    @Override
    public String toString() {
        return "HTTP " + statusCode + "\nBody: " + body;
    }
}
