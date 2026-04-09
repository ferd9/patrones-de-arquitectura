# 🚰 Patrón Pipeline (Pipes and Filters)

## ¿Qué problema resuelve?
Muchas veces en programación recibimos una pieza de data en "bruto" (por ejemplo, el request de un cliente Web, un texto sin formato, o las líneas de un archivo CSV) y debemos hacerle muchas operaciones estandarizadas antes de usarla realmente en el negocio: Validar que no tenga virus, borrarle los espacios extra, convertirla de JSON a Objeto, verificar la autenticación del usuario, etc.

Hacer todo esto en un solo método enorme (o llamando metodos uno por uno `validate(x); parse(x); format(x);`) acopla el código fuertemente. Si quieres cambiar el orden de las verificaciones o añadir una nueva condición para ciertos casos, tienes que modificar ese gran bloque de código.

El patrón **Pipes and Filters** rompe este proceso paso-por-paso en trozos sueltos de código interconectables como tuberías conectadas con partes de manguera. 

---

## Estructura del ejemplo (Procesador de Tareas)

```
pipeline/src/
│
├── Main.java                                  ← Orquesta conectar la tubería
│
├── framework/                                 
│   ├── Filter.java                            ← Interfaz base. Exige que haya Input -> Output.
│   └── Pipeline.java                          ← Ensamblador. Guarda la cadena e inyecta la magia genérica.
│
└── filters/                                 
    ├── ValidationFilter.java                  ← (String -> String) Valida que no haya inyecciones SQL.
    ├── TaskParsingFilter.java                 ← (String -> UserTask) Cambia el tipo de dato de texto a objeto.
    └── FinalProcessingFilter.java             ← (UserTask -> Boolean) Usa el objeto, lo guarda y contesta.
```

---

## Conceptos Clave demostrados

### 1. El Filtro (Filter)
Es completamente ciego a sus alrededores. El `ValidationFilter` no sabe quién genera la información de entrada ni le interesa quién recibirá su resultado. Esto fomenta el principio de Responsabilidad Única (*Single Responsibility Principle*). 

### 2. El Tubo (Pipe)
Esencialmente es el mecanismo que pasa la data del Output de un filtro al Input de otro. En implementaciones de alto rendimiento (como en sistemas de Audio/Video o Big Data con Apache Kafka) el *"Tubo"* puede ser una memoria intermedia o una cola de mensajes que avanza en paralelo. Aquí en Java estándar lo logramos mediante encadenamiento de funciones genéricas (Muy parecido al `.map().filter()` de los Java Streams).

### 3. Falla Controlada o "Short-Circuiting"
Observa cómo en la Prueba #3 de `Main.java` tratamos de pasar un Drop Table. El `ValidationFilter` escupió una excepción, deteniendo el Pipeline inmediatamente. El sistema nunca llegó a instanciar `TaskParsingFilter`, dándote seguridad inmediata.

---

## Ejemplos en el Mundo Real
* **Compiladores:** Primero quitan los comentarios, construyen un árbol sintáctico, luego revisan tipos, y por último generan binario.
* **Procesamiento multimedia:** (GStreamer / FFmpeg): Tomar video de webcam -> Aplicar compresión Mpeg4 -> Aplicar filtro de escala de grises -> Escupirlo a archivo mp4.
* **APIs Web Modernas:** Todos los middlewares de Express JS, o la Cadena de Filtros de Spring Security en Java (Autenticador -> Verificador de Cookies -> Verificador CSRF -> Endpoint).
* **Terminal Unix:** Cuando usas `cat access.log | grep ERROR | awk '{print $1}'` estás usando literalmente Pipes (`|`) and Filters.

## Cuándo Usarlo
✅ Procesamiento de textos secuenciales, pipelines de datos ETL (Extract, Transform, Load).  
✅ Requerimientos donde quieres desactivar o reordenar validaciones dinámicamente según la necesidad comercial del día.  
✅ Middlewares de red.

## Cuándo NO Usarlo
❌ Interfaces gráficas de usuario interactivas (donde los eventos llegan al azar y no de forma lineal).  
❌ Lógica de negocio altamente relacional donde el paso 5 necesita consultar información del paso 1 que mutó en el paso 3.  
❌ Procesos que requieren transaccionalidad total estilo `Rollback()`.

---

## Cómo compilar y ejecutar

```bash
# Desde pipeline/src/
javac -d ../out framework/*.java filters/*.java Main.java
java -cp ../out Main
```
