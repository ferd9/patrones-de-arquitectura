# 🏛️ Clean Architecture (Arquitectura Limpia)

## ¿Qué problema resuelve?
Inspirada en la **Arquitectura Hexagonal**, la Arquitectura Limpia (propuesta por Robert C. Martin, "Uncle Bob") busca separar el código en capas con una regla de oro inquebrantable: **La Regla de Dependencia**.

Las dependencias de código solo pueden apuntar **hacia adentro**, hacia los círculos superiores de abstracción. Nada en un círculo interno puede saber nada en absoluto sobre algo en un círculo externo.

Esto resuelve el problema de que tu lógica de negocio dependa de:
1.  **Frameworks** (Spring, Hibernate, etc.).
2.  **La Interfaz de Usuario** (Web, Móvil, Consola).
3.  **La Base de Datos** (SQL, NoSQL).

---

## La Estructura de los Círculos

```
clean-architecture/src/
│
├── Main.java                                  ← El "Cableado": Enlaza todas las capas.
│
├── core/                                      
│   ├── entities/                              ← CIRCULO 1: Enterprise Business Rules
│   │   └── User.java                          ← Reglas puras que no cambian aunque cambie la app.
│   └── usecases/                              ← CIRCULO 2: Application Business Rules
│       ├── UserRepository.java                ← Interfaz (Gateway).
│       └── RegisterUserUseCase.java           ← Coordina el flujo del negocio.
│
├── adapters/                                  ← CIRCULO 3: Interface Adapters
│   ├── UserController.java                    ← Traduce la entrada del exterior (HTTP/UI).
│   ├── UserPresenter.java                     ← Traduce la salida para la UI.
│   └── UserResponseData.java                  ← View Model / DTO.
│
└── infrastructure/                            ← CIRCULO 4: Frameworks & Drivers
    └── InMemoryUserRepository.java            ← Implementación real de la BD.
```

---

## Diferencias con la Arquitectura Hexagonal

Aunque son muy similares, Clean Architecture introduce conceptos más específicos:
1.  **Entidades (Entities):** No son necesariamente objetos de base de datos. Son objetos que contienen lógica que podría ser usada por múltiples aplicaciones diferentes en la misma empresa.
2.  **Casos de Uso (Use Cases):** Contienen la lógica específica de *esta* aplicación.
3.  **Presentadores (Presenters):** A diferencia de Hexagonal, Clean Architecture pone mucho énfasis en que el Caso de Uso no debe devolver datos en un formato que la UI entienda directamente. El Presentador se encarga de esa transformación final.

---

## Los 5 Beneficios Principales
1.  **Independiente de Frameworks:** No estás casado con Spring. El Framework es una herramienta, no la base.
2.  **Testeable:** Puedes probar la lógica de negocio sin base de datos, sin servidor web y sin UI.
3.  **Independiente de la UI:** Puedes pasar de una consola a una web sin tocar un solo Use Case.
4.  **Independiente de la BD:** Puedes cambiar Oracle por MongoDB y la lógica de negocio ni se entera.
5.  **Independiente de cualquier agente externo:** Tu negocio no sabe nada del mundo exterior.

---

## Cómo compilar y ejecutar

```bash
# Desde clean-architecture/src/
javac -d ../out \
  core/entities/*.java \
  core/usecases/*.java \
  adapters/*.java \
  infrastructure/*.java \
  Main.java

java -cp ../out Main
```
