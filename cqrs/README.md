# 🔀 Patrón CQRS (Command Query Responsibility Segregation)

## ¿Qué problema resuelve?
En una arquitectura tradicional (CRUD), usamos el *mismo modelo de datos* (la misma entidad o tabla de base de datos) tanto para actualizar como para leer información. 

Esto trae problemas a medida que el sistema escala:
1. **Asimetría de Carga**: Usualmente un sistema tiene 100 veces más lecturas que escrituras. Escalar la base de datos para manejar tantas lecturas afecta el rendimiento de las escrituras transaccionales.
2. **Modelos Incompatibles**: La interfaz de usuario a menudo necesita ver la información de forma muy diferente a cómo el negocio necesita validarla. (Ej: La UI necesita un reporte sumarizado de ventas, pero el negocio necesita registros individuales exactos).

**CQRS** resuelve esto implementando una regla estricta: **Separar completamente las operaciones que leen datos de las operaciones que alteran el estado.**

---

## Estructura del ejemplo (Product Catalog)

```
cqrs/src/
│
├── Main.java                                  ← Ejecución secuencial del sistema
│
├── core/                                      ← El núcleo del dominio está separado!
│   ├── Product.java                           ← MODELO ESCRITURA: Lógica rica, validaciones.
│   └── ProductView.java                       ← MODELO LECTURA (DTO): Plano, formateado, sin lógica.
│
├── database/                                  ← Las fuentes de datos separadas
│   ├── WriteDatabase.java                     ← DB Escritura (Ej: PostgreSQL / Transaccional)
│   ├── ReadDatabase.java                      ← DB Lectura (Ej: Redis, Elasticsearch, MongoDB)
│   └── Synchronizer.java                      ← "El Puente": Convierte el Write Model al Read Model.
│
├── commands/                                  ← LADO DE ESCRITURA (Comandos)
│   ├── CreateProductCommand.java              
│   ├── ChangeProductPriceCommand.java         
│   └── ProductCommandHandler.java             ← Ejecuta el comando, altera el WriteModel y sincroniza.
│
└── queries/                                   ← LADO DE LECTURA (Consultas)
    ├── GetProductByIdQuery.java
    └── ProductQueryHandler.java               ← Consulta la ReadDB de forma ultrarrápida.
```

---

## Las Dos Caras de CQRS

### 1. El modelo de Escritura (Commands)
*   **Comandos**: Representan la intención de cambiar algo (Ej: `ChangeProductPriceCommand`).
*   **Write DB**: Optimizado para asegurar que las reglas del negocio no se rompan (Normalizado, ACID).
*   **Resultado**: Un comando **jamás** devuelve datos del sistema (a lo mucho un ID o un *Acknowledgment*).

### 2. El modelo de Lectura (Queries)
*   **Queries**: Representan una pregunta al sistema (Ej: `GetProductByIdQuery`).
*   **Read DB**: Optimizado para velocidad bruta. (Totalmente desnormalizado). Si la UI requiere el estado formateado (ej. Precio como string "$10.50"), la ReadDB lo guarda *ya formateado*.
*   **Resultado**: Una consulta **jamás** altera el estado del sistema.

---

## El Desafío: Eventual Consistency (Consistencia Eventual)
Como ahora tienes dos bases de datos separadas, surge un problema fundamental: **¿Cómo mantengo la DB de Lectura actualizada cuando cambia la de Escritura?**

En nuestro ejemplo esto está representado por la clase `Synchronizer.java`. 
En el mundo real, esto rara vez se hace de forma síncrona, ya que anularía los beneficios de rendimiento. Lo común es:
1. El `CommandHandler` guarda en la DB de Escritura.
2. Emite un **Evento** a un Message Broker (Kafka).
3. Un worker independiente (`Synchronizer`) escucha el evento, construye la Vista y actualiza la DB de Lectura.

Por unos milisegundos, la DB de Lectura no mostrará el cambio (Consistencia Eventual).

---

## Cómo compilar y ejecutar

```bash
# Desde cqrs/src/
javac -d ../out \
  core/*.java \
  database/*.java \
  commands/*.java \
  queries/*.java \
  Main.java

java -cp ../out Main
```
