# 🔄 Patrón Event Sourcing

## ¿Qué problema resuelve?
En las bases de datos tradicionales, casi siempre aplicamos operaciones CRUD (Create, Read, Update, Delete). Si actualizas el carrito de compras quitando un ítem, el estado anterior *desaparece para siempre*. 

Si en algún momento el área legal, de auditoría, o inteligencia de negocios pregunta: *"¿Podemos ver en qué momento exacto los usuarios que compraron Laptops metieron un Mouse y luego se arrepintieron?"*... En un sistema CRUD tradicional, la respuesta es no, a menos que hubieras construido tediosas tablas de bitácoras manuales en cada rincón del sistema.

**Event Sourcing** transforma cómo pensamos el guardado de datos. En vez de guardar "el estado actual", **se guardan como una bitácora TODOS los sucesos inmutables (Eventos) a lo largo del tiempo**. El "Estado Actual" de cualquier cosa simplemente se calcula haciendo un *replay* (reproducción) de la historia completa.

---

## Estructura del ejemplo (Shopping Cart)

```
event-sourcing/src/
│
├── Main.java                                  ← Simulador de días y reconstrucción del carrito
│
├── events/                                    ← Los EVENTOS. Son los verdaderos datos a persistir.
│   ├── Event.java                             ← Abstract, inmutable, con Timestamp.
│   ├── CartCreatedEvent.java
│   ├── ItemAddedEvent.java
│   ├── ItemRemovedEvent.java
│   └── CheckedOutEvent.java
│
├── core/                                      
│   └── ShoppingCart.java                      ← El Agregado. Es peculiar: Aplica eventos para cambiar 
│                                                sus propias propiedades (id, items) en lugar de hacerlo directamente.
│
└── store/
    └── EventStore.java                        ← La Base de Datos. Solo permite APPEND (Insertar al final). 
                                                 No sabe de "UPDATEs" ni "DELETEs".
```

---

## El Secreto del Funcionamiento

Mira atentamente la entidad `ShoppingCart`.
Cuando alguien llama a `addItem(sku, qty)`, no hacemos `this.items.add(...)`.

En su lugar:
1. Creamos el `ItemAddedEvent`.
2. Lo pasamos al método `apply(evento)`. Este método es el que **realmente** mutea el diccionario y actualiza el conteo de items.
3. Lo añadimos a una lista temporal `uncommittedEvents` (Sucesos por reportar a la BD). 

¿Para qué dar tanta vuelta?
Porque **el constructor que carga desde base de datos** hace exactamente lo mismo:
```java
public ShoppingCart(List<Event> history) {
    for (Event event : history) {
        apply(event); // Reproducimos el pasado a velocidad luz.
    }
}
```
Con eso, la máquina recrea mágicamente en qué estado quedó el carrito exactamente hoy a las 5:00 PM sin necesidad de haber tenido un registro en la tabla SQL `carritos`.

---

## Relación con CQRS
Ojo: Recuperar información mediante Event Sourcing puede ser lento (Imagínate reconstruir una cuenta bancaria con 2 millones de transacciones). 
Por ello, Event Sourcing **casi siempre** se implementa junto con **CQRS**.

*   El **Write Model** usa el Event Store (este proyecto).
*   El **Read Model** escucha estos eventos a medida que ocurren y guarda Proyecciones listas y directas (Tablas SQL normales o documentos Elasticsearch) para que el FronEnd consulte rápidamente sin reconstruir historiales.

## Cuándo Usarlo
✅ En sistemas puramente transaccionales donde la auditoría es 100% vital (Bancos, Sistemas Médicos).  
✅ Si los datos a futuro para BI o Machine Learning valen más que el costo de almacenarlos hoy (E-Commerce complejos).  
✅ Sistemas fuertemente colaborativos.

## Cuándo NO Usarlo
❌ CRUDS simples o páginas administrativas de Backoffice.  
❌ Proyectos con bases de datos cuyo espacio es limitado o caro (Los historiales de ES crecen infinitamente).  
❌ Equipos sin experiencia en Eventual Consistency y CQRS.

---

## Cómo compilar y ejecutar

```bash
# Desde event-sourcing/src/
javac -d ../out \
  events/*.java \
  core/*.java \
  store/*.java \
  Main.java

java -cp ../out Main
```
