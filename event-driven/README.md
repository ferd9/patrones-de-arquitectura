# 📨 Patrón Event-Driven Architecture (EDA)

## ¿Qué problema resuelve?
En sistemas tradicionales (acoplados), cuando un componente cambia, a menudo tiene que llamar directamente a otros componentes para que reaccionen. Por ejemplo, la clase `CuentaBancaria` llamaría a `ServicioEmail.enviarCorreo()` y a `ServicioAuditoria.guardarLog()` después de un retiro. Si el servicio de email falla, el retiro falla. Si queremos agregar un nuevo sistema de alertas antifraude, tenemos que modificar la clase `CuentaBancaria`.

**Event-Driven Architecture (EDA)** resuelve esto invirtiendo el control: el componente que cambia solo grita "¡HA OCURRIDO ESTO!" (emite un evento). Los componentes interesados escuchan y reaccionan de forma independiente.

---

## Estructura del ejemplo (Sistema Bancario)

```
event-driven/src/
│
├── Main.java                          ← Configura el EventBus y ejecuta operaciones
│
├── eventbus/
│   ├── EventBus.java                  ← Bus central de eventos (Simulación de Kafka/RabbitMQ)
│   └── EventHandler.java              ← Interfaz común para consmidores de eventos
│
├── events/                            ← Los EVeNTOS (Inmutables, verbo en pasado)
│   ├── DomainEvent.java               ← Clase base fundamental
│   ├── AccountOpenedEvent.java
│   ├── FraudAlertedEvent.java
│   ├── MoneyDepositedEvent.java
│   ├── MoneyWithdrawnEvent.java
│   └── TransferInitiatedEvent.java
│
├── domain/
│   └── BankAccount.java               ← PRODUCTOR. Contiene estado y emite eventos tras operar.
│
└── handlers/                          ← CONSUMIDORES. Escuchan eventos y reaccionan.
    ├── AuditHandler.java              ← Suscrito a TODO. Guarda un historial completo.
    ├── FraudDetectionHandler.java     ← Evalúa montos y PUBLICA nuevos eventos si hay sospecha.
    └── NotificationHandler.java       ← Envía correos/SMS según el caso.
```

---

## Patrones derivados demostrados

### Pub/Sub (Publish/Subscribe)
A diferencia del patrón *Observer* puro (donde el Sujeto conoce a sus Observadores), en EDA existe un intermediario: el `EventBus` (Topic, Exchange, etc.). `BankAccount` no sabe que `AuditHandler` o `NotificationHandler` existen. Solo envía el mensaje al Bus.

### Event Chain (Coreografía)
Los eventos pueden causar un efecto dominó:
1. `BankAccount` emite `MoneyWithdrawnEvent` (retiro de $8,000)
2. `NotificationHandler` envía correo de retiro (reactivo estándar)
3. `FraudDetectionHandler` analiza el monto, detecta anomalía, y **EMITE NUEVO EVENTO**: `FraudAlertedEvent`.
4. `NotificationHandler` atrapa el `FraudAlertedEvent` y envía alerta de bloqueo.
5. `AuditHandler` registra el fraude en la bitácora legal.

Ningún componente orquestó esta cadena. Se dio naturalmente por las reacciones sucesivas.

### Event Log Base (Primer paso hacia Event Sourcing)
El `EventBus` de este ejemplo mantiene un log secuencial de cada `DomainEvent`. En un patrón de *Event Sourcing* puro, el estado de `BankAccount` no se guardaría en variables `balance`, sino que se calcularía leyendo todo este log de eventos desde cero.

---

## Comparativa con patrón Microservicios / Layered

| Aspecto | Monolito Layered | Microservicios (Sync) | EDA (Event-Driven) |
| --- | --- | --- | --- |
| **Flujo** | Secuencial | Petición/Respuesta (HTTP) | Asíncrono (Publicar y Olvidar) |
| **Acoplamiento** | Alto (Dependen de interfaces) | Medio (conocen endpoints/DTOs) | Mínimo (Solo conocen el Evento) |
| **Manejo de Errores** | Se propaga el Throw hacia arriba | Circuit breakers/Reintentos | Dead Letter Queues (Cola de mensajes muertos) |
| **Tiempo de respuesta** | Síncrono (Inmediato) | Síncrono (Red) | Asíncrono (Consistencia Eventual) |
| **Casos ideales** | CRUDs simples | Flujos aislables y transaccionales | Alta escalabilidad, reacciones en tiempo real, múltiples side-effects |

---

## Cómo compilar y ejecutar

```bash
# Desde event-driven/src/
javac -d ../out events/*.java eventbus/*.java handlers/*.java domain/*.java Main.java
java -cp ../out Main
```

Observa detenidamente la salida de la consola. Vas a ver cómo una única llamada a `withdraw(8000.0)` genera una cascada de mensajes y correos electrónicos manejados por piezas de código que el banco ni siquiera sabía que se estaban ejecutando.
