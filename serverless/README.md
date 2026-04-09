# ☁️ Patrón Serverless (FaaS - Function as a Service)

## ¿Qué problema resuelve?
Imagina que tienes una tienda online de ropa. Todo el año tienes 100 visitas diarias, pero el "Black Friday" tienes 50,000 visitas por minuto. 
En una arquitectura tradicional (incluso con microservicios en Kubernetes), tienes que pagar por servidores gigantes que estarán ociosos el 99% del año, solo para soportar ese pico. Además, tú y tu equipo tienen que mantener el sistema operativo, los parches de seguridad, el escalado de memoria y pagar aunque nadie use el sistema de madrugada.

**Serverless** (Ej: AWS Lambda, Google Cloud Functions) elimina por completo la gestión de infraestructrua. 
*   No hay servidores (que tú puedas ver).
*   Despliegas únicamente el **código** (una sola función o archivo).
*   **Solo pagas por los milisegundos exactos que tu código estuvo en ejecución**. Si nadie entra a la tienda hoy, la factura hoy es $0.00.

---

## Estructura del ejemplo (AWS Lambda Simulator)

```
serverless/src/
│
├── Main.java                                  ← SIMULADOR DEL CLOUD. No es código tuyo. Representa a AWS invocando tu función.
│
├── lambda/                                    ← Librerías nativas del proveedor cloud.
│   ├── APIGatewayProxyRequest.java            ← El JSON de entrada ya parseado por AWS.
│   ├── APIGatewayProxyResponse.java           ← Lo que AWS espera que devuelvas.
│   ├── Context.java                           ← Info del sistema.
│   └── RequestHandler.java                    ← La Interfaz obligatoria que debes usar.
│
└── functions/                                 
    └── ProcessImageFunction.java              ← ESTE ES TU CÓDIGO. Es todo lo que te toca programar y mantener.
```

---

## Conceptos Clave demostrados

### 1. Inversión de Control del "Main"
En Serverless tú no decides cuándo empieza la app, no defines un bucle `while(true)`, ni abres un puerto `8080`. Escribes una clase que implementa una Interfaz, y el proveedor de la nube invoca el método `handleRequest` cuando un evento ocurre (una llamada HTTP, un archivo que se sube a un S3, un cronjob).

### 2. Cold Starts vs Warm Starts
Mira la consola al ejecutar el `Main.java`:
*   **Cold Start:** Es el primerísimo request. AWS tiene que bootear un contenedor Linux diminuto (microVM), instalar Java, descargar tu código, ejecutar el Constructor y lanzar el handler. ¡Esto toma segundos!
*   **Warm Start:** Para los siguientes requests, AWS congela el contenedor en memoria. El request llega directo al `handleRequest` obviando el constructor y contestando en milisegundos.

### 3. Concurrencia Pura Horizontal
Si llegan 10,000 llamadas concurrentes, AWS levanta 10,000 copias de `ProcessImageFunction` en paralelo. A diferencia de un Tomcat usando threads, estas funciones están **físicamente separadas**. Tu escalabilidad es infinita por defecto.

---

## Cuándo Usarlo
✅ Tareas esporádicas y asíncronas (Ej: Un usuario cambia su foto de perfil, un Lambda la recorta).  
✅ APIs con tráfico extremadamente variable e impredecible (o bajísimo tráfico para ahorrar dinero).  
✅ *Cron Jobs* o automatizaciones (Ej: Generar reportes cada fin de mes).  
✅ Equipos pequeños que no quieren contratar a un DevOps para gestionar Kubernetes.

## Cuándo NO Usarlo
❌ Sistemas de baja latencia estricta (High-Frequency Trading, Videojuegos Multiplayer). Los *Cold Starts* destruirían la fluidez.  
❌ Tareas que tarden mucho tiempo. AWS Lambda, por ejemplo, te desconecta forzosamente a los 15 minutos exactos de ejecución.  
❌ Procesos contínuos predecibles de alto uso (Si tu Lambda se ejecuta ininterrumpidamente 24/7, te saldrá mucho más caro que haber alquilado un servidor pequeño regular).  
❌ Bases de datos SQL monolíticas sin connection pooling preparado para serverless (10,000 Lambdas tratando de conectarse a MySQL al mismo tiempo tirarán la DB de inmediato).

---

## Cómo compilar y ejecutar

```bash
# Desde serverless/src/
javac -d ../out lambda/*.java functions/*.java Main.java
java -cp ../out Main
```
