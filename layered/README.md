# 🏗️ Patrón Layered (N-Tier)

## ¿Qué problema resuelve?

Cuando una aplicación crece sin estructura, el código de la UI termina haciendo consultas SQL,
la lógica de negocio está mezclada con el HTML, y cambiar la base de datos rompe todo.
El patrón Layered **separa responsabilidades** en capas claramente definidas.

---

## Estructura del ejemplo

```
layered/src/
│
├── Main.java                              ← Punto de entrada y composición
│
├── model/
│   └── Product.java                       ← Entidad del dominio (POJO puro)
│
├── persistence/                           ← CAPA 3: Acceso a datos
│   ├── ProductRepository.java             ← Interfaz (contrato)
│   └── InMemoryProductRepository.java     ← Implementación concreta (simula DB)
│
├── business/                              ← CAPA 2: Lógica de negocio
│   ├── ProductService.java                ← Interfaz (contrato)
│   └── ProductServiceImpl.java            ← Implementación con reglas de negocio
│
└── presentation/                          ← CAPA 1: Interfaz de usuario
    └── ProductUI.java                     ← Menú interactivo en consola
```

---

## Las Capas

```
┌────────────────────────────────────────────────────────────┐
│  CAPA 1: Presentación                                      │
│  ProductUI.java                                            │
│  → Recibe input del usuario                                │
│  → Muestra resultados                                      │
│  → NO contiene lógica de negocio                           │
│  → NO accede a la base de datos                            │
├────────────────────────────────────────────────────────────┤
│  CAPA 2: Negocio (Business Logic)                          │
│  ProductServiceImpl.java                                   │
│  → Contiene las reglas de negocio                          │
│  → Descuento máximo del 50%                                │
│  → Precio debe ser mayor a cero                            │
│  → Solo conoce ProductRepository (interfaz)                │
├────────────────────────────────────────────────────────────┤
│  CAPA 3: Persistencia (Data Access)                        │
│  InMemoryProductRepository.java                            │
│  → Guarda y recupera datos                                 │
│  → Simula una DB con HashMap                               │
│  → Intercambiable: podría ser JDBC, JPA, MongoDB           │
├────────────────────────────────────────────────────────────┤
│  BASE DE DATOS (simulada en memoria)                       │
└────────────────────────────────────────────────────────────┘
```

---

## Regla de dependencia

> **Cada capa solo puede comunicarse con la capa inmediatamente inferior.**

```
Presentación  ──depende de──►  ProductService     (interfaz)
Negocio       ──depende de──►  ProductRepository  (interfaz)
Persistencia  ──depende de──►  HashMap / JDBC / JPA
```

Las capas se comunican **SOLO A TRAVÉS DE INTERFACES**, nunca de implementaciones concretas.
Esto permite cambiar la implementación sin afectar las capas superiores.

---

## Reglas de negocio implementadas

| Regla | Dónde | Descripción |
|-------|-------|-------------|
| Nombre no vacío | `ProductServiceImpl` | Validación al crear producto |
| Precio > 0 | `ProductServiceImpl` | Validación al crear producto |
| Stock ≥ 0 | `ProductServiceImpl` | Validación al crear/reponer |
| Descuento: 1%-50% | `ProductServiceImpl` | Límite de descuento permitido |
| Solo disponibles | `ProductServiceImpl` | `getAvailableProducts` filtra stock > 0 |

---

## ¿Qué pasaría si quisiéramos cambiar de "BD en memoria" a MySQL?

Solo tendríamos que:

1. Crear `MySQLProductRepository implements ProductRepository`
2. Cambiar **1 línea** en `Main.java`:

```java
// Antes:
ProductRepository repository = new InMemoryProductRepository();

// Después:
ProductRepository repository = new MySQLProductRepository("jdbc:mysql://...");
```

Las capas de Negocio y Presentación **no se tocan**.

---

## Cómo compilar y ejecutar

```bash
# Desde la carpeta layered/src/
javac -d ../out model/*.java persistence/*.java business/*.java presentation/*.java Main.java

# Ejecutar
java -cp ../out Main
```

---

## Cuándo usar este patrón

✅ Aplicaciones empresariales tradicionales  
✅ APIs REST con lógica de negocio moderada  
✅ Proyectos con equipos pequeños o medianos  
✅ Sistemas CRUD con reglas de negocio claras  

## Cuándo NO usarlo

❌ Sistemas que necesitan escalar partes independientemente (→ Microservicios)  
❌ Aplicaciones con lógica de negocio muy compleja y cambiante (→ Hexagonal / Clean)  
❌ Sistemas reactivos en tiempo real (→ Event-Driven)
