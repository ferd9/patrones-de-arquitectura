# 🧩 Patrón Microservicios

## ¿Qué problema resuelve?

En una arquitectura monolítica, un cambio pequeño en el módulo de pagos requiere desplegar
toda la aplicación. Escalar el módulo de búsqueda significa escalar todo el sistema.
Los Microservicios resuelven esto haciendo que **cada funcionalidad sea un servicio autónomo,
independientemente desplegable y escalable**.

---

## Estructura del ejemplo

```
microservices/src/
│
├── Main.java                          ← Bootstrap: inicia todos los servicios
│
├── shared/                            ← Contratos públicos compartidos (DTOs y Eventos)
│   ├── dto/
│   │   ├── UserResponse.java
│   │   ├── ProductResponse.java
│   │   ├── OrderItemRequest.java
│   │   └── OrderResponse.java
│   └── events/
│       └── OrderPlacedEvent.java
│
├── broker/
│   └── MessageBroker.java             ← Broker de mensajes (simula Kafka/RabbitMQ)
│
├── gateway/
│   └── ApiGateway.java                ← Punto de entrada único (:8080)
│
├── users/
│   └── UserService.java               ← Microservicio de Usuarios (:8081)
│
├── products/
│   └── ProductService.java            ← Microservicio de Productos (:8082)
│
├── orders/
│   └── OrderService.java              ← Microservicio de Órdenes (:8083)
│
└── notifications/
    └── NotificationService.java       ← Microservicio de Notificaciones (solo eventos)
```

---

## Arquitectura del sistema

```
[Cliente / Navegador]
         │
         ▼
[API Gateway  :8080]  ←── punto de entrada único, enruta requests
         │
         ├──────────────────────────────────────┐
         │                                      │
         ▼                                      ▼
[UserService :8081]              [ProductService :8082]
  BD: users (propia)               BD: products (propia)
         │                                      │
         └──────────────┬───────────────────────┘
                        ▼
               [OrderService :8083]
                 BD: orders (propia)
                        │
              (sync REST calls ↑↑↑)
                        │
                        ▼ publica evento
               [Message Broker]
                (Kafka simulado)
                        │
                        ▼ entrega evento
              [NotificationService]
               Email / Push / SMS
```

---

## Tipos de comunicación demostrados

### 1. Comunicación Síncrona (REST HTTP)
OrderService llama directamente a UserService y ProductService para completar una orden:

```
POST /orders
    │
    ├── GET /users/{id}          → valida que el usuario existe
    ├── GET /products/{id}       → verifica el producto
    └── POST /products/{id}/reserve → descuenta stock
```

### 2. Comunicación Asíncrona (Message Broker)
Una vez creada la orden, OrderService publica un evento. No espera respuesta.

```
OrderService ──publica──► [Broker 'order.placed'] ──entrega──► NotificationService
   (producer)                                                    (consumer)
```

**Ventaja clave**: OrderService no sabe ni le importa que exista NotificationService.
Si se agrega un nuevo servicio de Analytics, solo tiene que suscribirse al mismo topic.

---

## Principios fundamentales aplicados

| Principio | Implementación en el ejemplo |
|-----------|------------------------------|
| **BD por servicio** | Cada service tiene su propio `Map<>` privado, inaccesible desde fuera |
| **API como contrato** | Se comunican solo vía DTOs (`UserResponse`, `ProductResponse`, etc.) |
| **Dominio interno aislado** | Las clases `User` y `Product` internas son `private static class` |
| **Acoplamiento mínimo** | `NotificationService` no conoce a `OrderService`, solo el evento |
| **Single Responsibility** | Cada servicio hace UNA cosa y la hace bien |
| **Gateway único** | Toda comunicación externa pasa por `ApiGateway` |

---

## Desafíos reales de Microservicios (y cómo se resuelven)

| Desafío | Solución en producción |
|---------|----------------------|
| Servicio caído | Circuit Breaker (Resilience4j, Hystrix) |
| ¿Dónde está cada servicio? | Service Discovery (Consul, Eureka) |
| Consistencia de datos | Saga Pattern, Eventual Consistency |
| Rastrear un request entre servicios | Distributed Tracing (Jaeger, Zipkin) |
| Múltiples logs | Centralized Logging (ELK Stack) |
| Despliegue orquestado | Kubernetes, Docker Compose |
| Autenticación entre servicios | JWT, mTLS, OAuth2 |

---

## Comparativa: Monolito vs Microservicios

| Aspecto | Monolito (Layered) | Microservicios |
|---------|-------------------|----------------|
| Despliegue | Todo junto | Servicio por servicio |
| Escalado | Todo o nada | Solo lo que necesitas |
| Complejidad inicial | Baja | Alta |
| Autonomía de equipos | Poca | Alta (un equipo por servicio) |
| Consistencia de datos | Fuerte (una BD) | Eventual (BD por servicio) |
| Latencia interna | Muy baja (in-process) | Mayor (red) |
| Punto de fallo | Único (el monolito) | Distribuido |

---

## Cómo compilar y ejecutar

```bash
# Desde microservices/src/
javac -d ../out \
  shared/dto/*.java \
  shared/events/*.java \
  broker/*.java \
  users/*.java \
  products/*.java \
  orders/*.java \
  notifications/*.java \
  gateway/*.java \
  Main.java

java -cp ../out Main
```

### Flujo de prueba sugerido
1. Opción **1** → Ver catálogo de productos (nota los IDs)
2. Opción **3** → Crear una orden (usa userId=1, productId=1, qty=2)
3. Observa cómo el **OrderService** llama a UserService y ProductService
4. Observa cómo el **Broker** entrega el evento al NotificationService
5. Opción **7** → Ver el historial de notificaciones enviadas

---

## Cuándo usar Microservicios

✅ Equipos grandes que necesitan trabajar de forma autónoma  
✅ Partes del sistema tienen requisitos de escalado muy diferentes  
✅ Diferentes servicios necesitan tecnologías distintas  
✅ Alta disponibilidad: una parte puede fallar sin tumbar todo  

## Cuándo NO usarlo

❌ Proyectos pequeños o startups en fase inicial (→ empieza con Monolito)  
❌ Equipos sin experiencia en sistemas distribuidos  
❌ Cuando la consistencia de datos fuerte es crítica en todo el sistema  
❌ Sin infraestructura DevOps madura (CI/CD, contenedores, monitoreo)
