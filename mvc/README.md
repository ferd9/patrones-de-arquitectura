# 🎮 Patrón MVC (Model-View-Controller)

## ¿Qué problema resuelve?

Sin MVC, el código de la interfaz mezcla lógica de negocio, manejo de datos y presentación.
Cambiar la UI rompe la lógica. MVC **separa estas tres responsabilidades** en componentes
que colaboran con roles bien definidos.

---

## Estructura del ejemplo

```
mvc/src/
│
├── Main.java                          ← Composición del trío MVC
│
├── model/                             ← MODEL: fuente de verdad
│   ├── TaskStatus.java                ← Enum de estados
│   ├── Task.java                      ← Entidad del dominio
│   └── TaskModel.java                 ← Estado + Observer para notificar Views
│
├── view/                              ← VIEW: solo renderiza
│   └── TaskView.java                  ← Implementa ModelObserver (auto-refresh)
│
└── controller/                        ← CONTROLLER: coordina Model y View
    └── TaskController.java            ← Recibe input, decide qué hacer
```

---

## Los tres componentes

```
┌──────────────────────────────────────────────────────────────────┐
│ MODEL (TaskModel)                                                │
│ • Contiene el estado de la aplicación (lista de tareas)          │
│ • Expone métodos para leer y modificar ese estado                │
│ • Notifica a la View cuando cambia (patrón Observer)             │
│ • NO sabe nada de cómo se muestra ni de cómo llega el input      │
├──────────────────────────────────────────────────────────────────┤
│ VIEW (TaskView)                                                  │
│ • Lee datos del Model para renderizarlos                         │
│ • Implementa ModelObserver: reacciona automáticamente a cambios  │
│ • NUNCA modifica el Model directamente                           │
│ • NUNCA lee input del usuario                                    │
├──────────────────────────────────────────────────────────────────┤
│ CONTROLLER (TaskController)                                      │
│ • Recibe y valida el input del usuario                           │
│ • Decide qué operación ejecutar en el Model                      │
│ • Decide qué método de la View llamar para mostrar resultados    │
│ • NO contiene lógica de negocio (eso va en el Model)             │
│ • NO hace rendering (eso va en la View)                          │
└──────────────────────────────────────────────────────────────────┘
```

---

## Flujo de comunicación

```
                  ┌─────────────────┐
    Input ───────►│   CONTROLLER    │───── llama ──────►┐
                  └────────┬────────┘                   │
                           │                            ▼
                           │ actualiza          ┌───────────────┐
                           ▼                   │     VIEW      │
                  ┌─────────────────┐          │  (renderiza)  │
                  │     MODEL       │          └───────────────┘
                  │  (estado/datos) │                  ▲
                  └─────────────────┘                  │
                           │                           │
                           └─── Observer notifica ─────┘
                                  (automático)
```

---

## Observer Pattern integrado

El `TaskModel` implementa el patrón Observer para notificar a la View:

```java
// TaskModel actúa como Subject (Observable)
public interface ModelObserver {
    void onModelChanged(String event);
}

// Cuando el Model cambia...
private void notifyObservers(String event) {
    for (ModelObserver observer : observers) {
        observer.onModelChanged(event); // Notifica a la View
    }
}

// TaskView actúa como Observer
public class TaskView implements TaskModel.ModelObserver {
    @Override
    public void onModelChanged(String event) {
        // View reacciona automáticamente al cambio
        System.out.println("Modelo actualizado: " + event);
    }
}
```

---

## MVC vs Layered: diferencias clave

| Aspecto | Layered | MVC |
|---------|---------|-----|
| Comunicación | Lineal: UI → Servicio → Repo | Triangular: Controller ↔ Model ↔ View |
| Input | La capa Presentación lo maneja | El Controller lo maneja exclusivamente |
| Actualización de UI | La capa Presentación se renderiza a sí misma | La View puede actualizarse via Observer |
| Foco | Separación por responsabilidad técnica | Separación del flujo de interacción usuario |
| Típico en | APIs REST, apps empresariales | Apps web, UI desktop, frameworks frontend |

---

## Variantes del patrón

| Variante | Diferencia |
|----------|-----------|
| **MVC**  | Controller actualiza Model, selecciona View. View puede observar Model. |
| **MVP**  | Presenter reemplaza Controller. La View es completamente pasiva (no observa Model). |
| **MVVM** | ViewModel expone datos observables. La View se enlaza directamente (data binding). |

---

## Cómo compilar y ejecutar

```bash
# Desde mvc/src/
javac -d ../out model/*.java view/*.java controller/*.java Main.java

# Ejecutar
java -cp ../out Main
```

---

## Cuándo usar MVC

✅ Aplicaciones con interfaz de usuario interactiva  
✅ Frameworks web (Spring MVC, Rails, Django, Laravel)  
✅ Aplicaciones desktop con múltiples vistas  
✅ Cuando diferentes Views necesitan mostrar el mismo Model  

## Cuándo NO usarlo

❌ Aplicaciones sin interfaz de usuario (procesos batch, microservicios headless)  
❌ Lógica de negocio muy compleja (→ Hexagonal, Clean Architecture)  
❌ Cuando el Controller tiende a crecer demasiado ("Fat Controller" → MVP o MVVM)
