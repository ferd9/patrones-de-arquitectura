# 📐 Patrones de Arquitectura de Software

Los **patrones de arquitectura** son soluciones de alto nivel, reutilizables y probadas para problemas recurrentes en el diseño de sistemas de software. A diferencia de los patrones de diseño (Factory, Singleton, etc.), los patrones de arquitectura operan a nivel macro, definiendo cómo se organiza y comunica todo un sistema.

---

## 📋 Índice

1. [Layered (N-Tier)](#1-layered-n-tier)
2. [MVC (Model-View-Controller)](#2-mvc-model-view-controller)
3. [Microservicios](#3-microservicios)
4. [Event-Driven](#4-event-driven-architecture-eda)
5. [Hexagonal (Ports & Adapters)](#5-hexagonal-ports--adapters)
6. [CQRS](#6-cqrs)
7. [Event Sourcing](#7-event-sourcing)
8. [Serverless](#8-serverless)
9. [Pipeline (Pipes & Filters)](#9-pipeline-pipes--filters)
10. [Clean Architecture](#10-clean-architecture)

---

## 1. Layered (N-Tier)

### ¿Qué es?
Organiza la aplicación en **capas horizontales**, donde cada capa tiene una responsabilidad específica y solo puede comunicarse con la capa adyacente.

### Capas típicas
```
┌─────────────────────────┐
│    Presentación (UI)    │
├─────────────────────────┤
│   Lógica de Negocio     │
├─────────────────────────┤
│    Acceso a Datos       │
├─────────────────────────┤
│     Base de Datos       │
└─────────────────────────┘
```

### Ventajas
- Fácil de entender y mantener
- Separación clara de responsabilidades
- Ideal para equipos pequeños o medianos

### Desventajas
- Puede volverse monolítico y difícil de escalar
- Cambios en una capa pueden impactar otras

### Casos de uso
Aplicaciones empresariales tradicionales, backends REST simples, sistemas CRUD.

---

## 2. MVC (Model-View-Controller)

### ¿Qué es?
Divide la aplicación en tres componentes que colaboran entre sí: el **Model** (datos y lógica de negocio), la **View** (interfaz de usuario) y el **Controller** (intermediario que procesa la entrada del usuario).

### Flujo
```
Usuario → Controller → Model → View → Usuario
```

### Variantes
| Variante | Diferencia clave |
|----------|-----------------|
| **MVC**  | El Controller actualiza el Model y selecciona la View |
| **MVP**  | El Presenter toma todo el control; la View es pasiva |
| **MVVM** | La View se enlaza directamente al ViewModel (data binding) |

### Ventajas
- Gran separación entre UI y lógica
- Fácil de testear la lógica de negocio
- Amplio soporte en frameworks (Spring MVC, Angular, Laravel)

### Desventajas
- El Controller puede volverse muy grande ("Fat Controller")
- MVVM puede ser complejo de depurar

### Casos de uso
Aplicaciones web, aplicaciones móviles, frameworks como Spring, Rails, Django.

---

## 3. Microservicios

### ¿Qué es?
Divide la aplicación en **servicios pequeños, autónomos e independientes**, cada uno con su propia base de datos y responsabilidad de negocio, comunicándose entre sí via APIs o mensajería.

### Estructura
```
┌──────────┐   ┌──────────┐   ┌──────────┐
│ Servicio │   │ Servicio │   │ Servicio │
│ Usuarios │   │ Pedidos  │   │  Pagos   │
│  [DB]    │   │  [DB]    │   │  [DB]    │
└────┬─────┘   └────┬─────┘   └────┬─────┘
     └──────────────┴──────────────┘
                API Gateway
```

### Ventajas
- Escalabilidad independiente por servicio
- Despliegue independiente (CI/CD por servicio)
- Equipos autónomos por dominio

### Desventajas
- Mayor complejidad operacional
- Problemas de consistencia de datos distribuidos
- Requiere infraestructura robusta (Kubernetes, service mesh)

### Casos de uso
Netflix, Amazon, Uber. Sistemas que necesitan escalar partes específicas de forma independiente.

---

## 4. Event-Driven Architecture (EDA)

### ¿Qué es?
Los componentes del sistema se comunican de forma **asíncrona a través de eventos**. Un productor emite un evento, y uno o múltiples consumidores reaccionan a él sin conocerse entre sí.

### Flujo
```
Productor → [Event Broker] → Consumidor(es)
              (Kafka / RabbitMQ)
```

### Tipos de eventos
- **Event Notification**: Solo informa que algo ocurrió.
- **Event-Carried State Transfer**: Incluye el estado actual del objeto.
- **Event Sourcing**: Usa los eventos como fuente de verdad (ver patrón #7).

### Ventajas
- Desacoplamiento total entre componentes
- Alta escalabilidad y resiliencia
- Ideal para sistemas reactivos en tiempo real

### Desventajas
- Difícil de depurar y rastrear flujos
- Garantías de orden y entrega son complejas
- Consistencia eventual (no inmediata)

### Casos de uso
Sistemas de notificaciones, procesamiento de pagos, plataformas de streaming, IoT.

---

## 5. Hexagonal (Ports & Adapters)

### ¿Qué es?
El **núcleo de la aplicación (dominio)** está completamente aislado del mundo exterior. La comunicación ocurre a través de *puertos* (interfaces definidas por el dominio) y *adaptadores* (implementaciones concretas).

### Estructura
```
        [REST API]   [CLI]
             ↓         ↓
         [Adaptadores de Entrada]
                  ↓
    ┌─────────────────────────┐
    │    DOMINIO / NÚCLEO     │
    │  (Casos de Uso, Lógica) │
    └─────────────────────────┘
                  ↓
         [Adaptadores de Salida]
             ↓         ↓
           [DB]   [Servicios externos]
```

### Ventajas
- El dominio no depende de frameworks ni infraestructura
- Altamente testeable (se pueden usar adaptadores mock fácilmente)
- Fácil de cambiar tecnologías (de MySQL a PostgreSQL, de REST a gRPC)

### Desventajas
- Requiere más clases/interfaces inicialmente
- Curva de aprendizaje mayor

### Casos de uso
Aplicaciones empresariales complejas donde la lógica de negocio es crítica y debe ser duradera.

---

## 6. CQRS

### ¿Qué es?
**Command Query Responsibility Segregation**. Separa las operaciones de **escritura** (Commands) de las operaciones de **lectura** (Queries) en modelos y canales distintos.

### Flujo
```
                ┌─── Command → Modelo de Escritura → DB Escritura
Usuario ────────┤
                └─── Query   → Modelo de Lectura  → DB Lectura
```

### Ventajas
- Optimización independiente de lecturas y escrituras
- Escalabilidad asimétrica (más réplicas de lectura)
- Modelos de lectura simplificados (vistas desnormalizadas)

### Desventajas
- Mayor complejidad del sistema
- Sincronización entre DB de lectura y escritura
- Consistencia eventual

### Casos de uso
Sistemas con alta carga de lectura vs. escritura, dashboards analíticos, e-commerce. Suele combinarse con **Event Sourcing**.

---

## 7. Event Sourcing

### ¿Qué es?
En lugar de guardar el **estado actual** de una entidad, se guarda la **secuencia completa de eventos** que llevó a ese estado. El estado se reconstruye reproduciendo los eventos.

### Ejemplo
```
Cuenta Bancaria:
  → Evento: DepositoRealizado(+$1000)
  → Evento: RetiroRealizado(-$200)
  → Evento: DepositoRealizado(+$500)
  
  Estado actual = $1000 - $200 + $500 = $1300
```

### Ventajas
- Auditoría completa e historial inmutable
- Posibilidad de reconstruir el estado en cualquier punto del tiempo
- Base natural para sistemas distribuidos y CQRS

### Desventajas
- El almacenamiento crece con el tiempo
- Recuperar el estado actual puede ser lento (se mitiga con *snapshots*)
- Cambios en la lógica de eventos es complejo

### Casos de uso
Sistemas financieros, auditorías, carritos de compra, sistemas de reservas.

---

## 8. Serverless

### ¿Qué es?
La lógica de la aplicación se despliega como **funciones independientes** que se ejecutan bajo demanda. El proveedor cloud gestiona toda la infraestructura (servidores, escalado, disponibilidad).

### Flujo
```
HTTP Request → [API Gateway] → [Función Lambda] → [DB / Servicio]
                                  (ejecuta y muere)
```

### Proveedores principales
| Proveedor | Servicio |
|-----------|---------|
| AWS       | Lambda  |
| Azure     | Azure Functions |
| GCP       | Cloud Functions |

### Ventajas
- Sin gestión de servidores
- Pago por uso real (no por capacidad reservada)
- Escalado automático e ilimitado

### Desventajas
- *Cold starts* (latencia en el primer arranque)
- Límites de tiempo de ejecución
- Difícil de depurar localmente
- Vendor lock-in

### Casos de uso
APIs de bajo tráfico, procesamiento de imágenes/archivos, webhooks, automatizaciones.

---

## 9. Pipeline (Pipes & Filters)

### ¿Qué es?
Los datos fluyen a través de una **cadena de etapas de procesamiento** (filtros), donde la salida de una etapa es la entrada de la siguiente.

### Flujo
```
Entrada → [Filtro 1] → [Filtro 2] → [Filtro 3] → Salida
           Validar      Transformar    Enriquecer
```

### Ventajas
- Cada filtro es independiente y reutilizable
- Fácil de agregar, eliminar o reordenar etapas
- Procesamiento paralelo posible

### Desventajas
- Difícil de manejar errores en medio del pipeline
- Latencia acumulada si hay muchos filtros
- No apto para procesos no lineales

### Casos de uso
Compiladores, ETL (Extract-Transform-Load), procesamiento de imágenes/video, CI/CD pipelines.

---

## 10. Clean Architecture

### ¿Qué es?
Propuesta por **Robert C. Martin (Uncle Bob)**. Organiza el sistema en **capas concéntricas**, donde las dependencias siempre apuntan hacia adentro. El núcleo (Entidades) no conoce nada del exterior.

### Capas (de adentro hacia afuera)
```
      ┌──────────────────────────────────┐
      │           Frameworks             │  (DB, Web, UI)
      │   ┌──────────────────────────┐   │
      │   │       Interface          │   │  (Controllers, Gateways)
      │   │   ┌──────────────────┐   │   │
      │   │   │   Application    │   │   │  (Casos de Uso)
      │   │   │  ┌────────────┐  │   │   │
      │   │   │  │  Entities  │  │   │   │  (Reglas de Negocio)
      │   │   │  └────────────┘  │   │   │
      │   │   └──────────────────┘   │   │
      │   └──────────────────────────┘   │
      └──────────────────────────────────┘
```

### Regla de Dependencia
> *"El código fuente solo puede apuntar hacia adentro. Nada en un círculo interior puede saber algo sobre algo en un círculo exterior."*

### Ventajas
- Independencia total de frameworks, UI y bases de datos
- Altamente testeable
- Cambios de tecnología no afectan el núcleo

### Desventajas
- Mucho boilerplate inicial
- Curva de aprendizaje pronunciada
- Puede ser excesivo para proyectos pequeños

### Casos de uso
Aplicaciones empresariales de larga vida útil donde la lógica de negocio es el activo principal.

---

## 🔀 Comparativa General

| Patrón | Escalabilidad | Complejidad | Testeabilidad | Ideal para |
|--------|:---:|:---:|:---:|---|
| Layered | Media | Baja | Media | Apps tradicionales |
| MVC | Media | Baja | Alta | Web / Mobile |
| Microservicios | Muy Alta | Muy Alta | Alta | Sistemas grandes |
| Event-Driven | Alta | Alta | Media | Sistemas reactivos |
| Hexagonal | Media | Media | Muy Alta | Dominio complejo |
| CQRS | Alta | Alta | Alta | Alta carga lectura |
| Event Sourcing | Alta | Alta | Media | Auditoría / Finanzas |
| Serverless | Muy Alta | Media | Media | Funciones bajo demanda |
| Pipeline | Media | Baja | Alta | Procesamiento de datos |
| Clean Architecture | Media | Alta | Muy Alta | Larga vida útil |

---

## 📚 Referencias
- Martin, Robert C. — *Clean Architecture: A Craftsman's Guide to Software Structure and Design*
- Newman, Sam — *Building Microservices*
- Fowler, Martin — [martinfowler.com](https://martinfowler.com) (Microservices, Event Sourcing, CQRS)
- Richards, Mark — *Software Architecture Patterns*
