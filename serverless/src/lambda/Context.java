package lambda;

import java.util.UUID;

/**
 * SIMULACIÓN: Contexto de AWS Lambda
 * Proveedor de información sobre el entorno de ejecución (Tiempo restante, RequestID, Memory Limit)
 */
public class Context {
    public final String requestId;
    public final int memoryLimitInMB;

    public Context() {
        this.requestId = UUID.randomUUID().toString();
        this.memoryLimitInMB = 512;
    }
}
