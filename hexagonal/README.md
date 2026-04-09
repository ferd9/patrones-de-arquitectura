# ⬢ Arquitectura Hexagonal (Ports & Adapters)

## ¿Qué problema resuelve?
En las arquitecturas tradicionales (Layered/N-Tier), usualmente la capa de Negocio depende de la capa de Acceso a Datos. Esto provoca dos problemas:
1. La lógica de negocio termina acoplada a detalles de SQL, ORMs (como JPA/Hibernate) o bases de datos específicas.
2. Es muy difícil probar la lógica de negocio sin levantar una base de datos.
3. La interfaz (UI/REST) también acopla directamente al caso de uso con tecnologías de red.

La **Arquitectura Hexagonal (Puertos y Adaptadores)** invierte esta dependencia. El Dominio (la lógica de negocio) y los Casos de Uso (Applicación) viven en el centro. El mundo exterior (Web, Base de Datos, Consola, APIs Externas) debe conectar hacia adentro mediante contratos estrictos llamados **Puertos**.

---

## Estructura del ejemplo (Sistema de Tickets)

```
hexagonal/src/
│
├── Main.java                                      ← Inyección de Dependencias
│
├── domain/                                        ← EL CENTRO (Ni dependencias de frameworks, ni de BD)
│   └── model/
│       ├── Ticket.java                            ← Entidad pura con reglas de negocio.
│       └── TicketStatus.java                      
│
├── application/                                   ← CASOS DE USO (Solo interactúa con los puertos)
│   ├── port/in/                                   
│   │   └── TicketUseCase.java                     ← Puerto de Entrada (Qué hace el sistema)
│   ├── port/out/
│   │   └── TicketRepositoryPort.java              ← Puerto de Salida  (Qué necesita el sistema)
│   └── service/
│       └── TicketService.java                     ← Implementación del PUERTO DE ENTRADA, usa PUERTO DE SALIDA.
│
└── infrastructure/adapter/                        ← EL EXTERIOR (Conecta el mundo real con la App)
    ├── in/
    │   └── ConsoleAdapter.java                    ← Usa a TicketUseCase. (Podría ser un RestController)
    └── out/
        └── InMemoryTicketRepository.java          ← Implementa a TicketRepositoryPort. (Podría ser JpaRepository)
```

---

## Diferencias Clave

### 1. Puertos (Ports)
Los puertos son simple interfaces Java (`interface`).
*   **Inbound Ports** (Puertos de Entrada): Definidos en `application.port.in`. Son los Casos de Uso. Permiten que los adaptadores de entrada envíen comandos.
*   **Outbound Ports** (Puertos de Salida): Definidos en `application.port.out`. Es lo que la aplicación necesita para hacer su trabajo (Por ejemplo, una interfaz para buscar a base de datos).

### 2. Adaptadores (Adapters)
Los adaptadores son clases de infraestructura.
*   **Primary Adapters** (Adaptadores de Entrada/Primarios): Implementan la UI, CLI o APIs REST. Llaman *hacia*. Usan los `Inbound Ports`.
*   **Secondary Adapters** (Adaptadores de Salida/Secundarios): Implementaciones concretas de la base de datos o APIs Externas. **Implementan** la interfaz de `Outbound Ports`.

### 3. Inversión de Dependencia
El truco de magia aquí está en `TicketRepositoryPort` y `InMemoryTicketRepository`.  
La aplicación declara su necesidad con un Interface, pero **NO provee** la implementación. La implementación vive en infraestructura, apuntando hacia adentro.

```
[Adapter: InMemoryRepository] ----implementa----> [Port: TicketRepositoryPort]
```

## Beneficios Prácticos
1. **El Dominio es agnóstico del Framework**: Puede cambiar de Spring a Quarkus, e incluso de Java a Kotlin, sin que las partes centrales cambien.
2. **Altamente testeable**: Testear el `TicketService` es trivial pasando mocks de `TicketRepositoryPort`. No hace falta la base de datos real.
3. **Múltiples adaptadores para la misma aplicación**: Puedes tener simultáneamente un `RestAdapter` (REST API) y un `GraphQLAdapter` apuntando al mismo `TicketUseCase`.

---

## Cómo compilar y ejecutar

```bash
# Desde hexagonal/src/
javac -d ../out \
  domain/model/*.java \
  application/port/in/*.java \
  application/port/out/*.java \
  application/service/*.java \
  infrastructure/adapter/in/*.java \
  infrastructure/adapter/out/*.java \
  Main.java

java -cp ../out Main
```
