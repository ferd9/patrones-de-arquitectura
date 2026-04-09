import functions.ProcessImageFunction;
import lambda.APIGatewayProxyRequest;
import lambda.APIGatewayProxyResponse;
import lambda.Context;

import java.util.HashMap;
import java.util.Map;

/**
 * SIMULADOR DE INFRAESTRUCTURA AWS
 * 
 * En una arquitectura Serverless (FaaS - Function as a Service), tú NO escribes el método main().
 * El proveedor (AWS, Google Cloud, Azure) es el dueño del método main.
 * Ellos deciden cuándo instanciar tu clase, cuántas instancias levantar en paralelo,
 * y cuándo apagarlas.
 */
public class Main {

    public static void main(String[] args) throws InterruptedException {
        System.out.println("====== AWS INFRASTRUCTURE SIMULATOR ======\n");

        // 1. Simulación de un Pico de Tráfico Repentino
        System.out.println(">> LLEGA REQUEST 1 (Usuario sube foto al API Gateway)");
        APIGatewayProxyRequest req1 = createMockRequest("base64_image_data...");
        
        // AWS levanta un contenedor nuevo porque no había ninguno corriendo
        ProcessImageFunction lambdaContainer1 = new ProcessImageFunction(); // ESTO ES UN COLD START
        APIGatewayProxyResponse res1 = lambdaContainer1.handleRequest(req1, new Context());
        System.out.println(">> RESPONSE A USUARIO: " + res1.statusCode + "\n");
        

        // 2. Simulación de Ráfaga Inmediata
        System.out.println(">> LLEGA REQUEST 2 (5 milisegundos después)");
        APIGatewayProxyRequest req2 = createMockRequest("base64_other_image...");
        
        // AWS reutiliza la instancia que ya estaba caliente. ¡No pasa por el constructor!
        APIGatewayProxyResponse res2 = lambdaContainer1.handleRequest(req2, new Context()); // WARM START
        System.out.println(">> RESPONSE A USUARIO: " + res2.statusCode + "\n");


        // 3. Simulación de Carga Paralela Masiva
        System.out.println(">> LLEGAN REQUEST 3 Y 4 AL MISMO TIEMPO (Concurrencia Horizontal)");
        // AWS clona contenedores. Te cobra exactamente por 2 ejecuciones.
        // Si llegaron 10,000, AWS levanta 10,000 lambdaContainerX en 2 segundos.
        ProcessImageFunction lambdaContainer2 = new ProcessImageFunction(); // COLD START PARA EL CLON
        lambdaContainer1.handleRequest(createMockRequest("req3..."), new Context());
        lambdaContainer2.handleRequest(createMockRequest("req4..."), new Context());

        System.out.println("\n<< AWS API GATEWAY TERMINA EJECUCIÓN DEL SIMULADOR >>");
    }

    private static APIGatewayProxyRequest createMockRequest(String body) {
        Map<String, String> queryParams = new HashMap<>();
        queryParams.put("type", "jpg");
        return new APIGatewayProxyRequest("POST", "/images/process", queryParams, body);
    }
}
