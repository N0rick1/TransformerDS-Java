# Arquitectura de TransformerDS

TransformerDS clasifica solicitudes de un asistente en español (MASSIVE es-ES, 6 intenciones). El motor de IA (`ai/`) viene provisto; el trabajo del equipo son las siete estructuras de `alumno/`, que el pipeline usa a través de las interfaces de `ds/Estructuras.java`.

## Pipeline

```mermaid
flowchart TD
    subgraph ENT["Entrenamiento y evaluación"]
        D["CSV train y valid"] --> R["RepositorioEnlazado<br/>lista enlazada"]
        R --> E["ArregloEtiquetas<br/>vector de etiquetas"]
        E --> T["Ajuste fino del Transformer<br/>Adam sobre encoder y cabeza"]
        T --> K["resultados/modelo.tds"]
        T --> X["Evaluación sobre test"]
        X --> M["MatrizConfusion<br/>matriz de confusión"]
    end
    subgraph INF["Inferencia"]
        S["agregar TEXTO"] --> C["ColaInferencia<br/>FIFO"]
        C -->|procesar| P["Clasificador.predecir"]
        K --> P
        P --> H["PilaHistorial<br/>LIFO"]
        P --> A["IndiceAbb<br/>clave: ID"]
        P --> V["IndiceAvl<br/>clave: ID"]
    end
```

## Qué estructura usa cada parte

| Estructura | Clase (`alumno/`) | Interfaz | Quién la usa | Para qué |
|---|---|---|---|---|
| Lista enlazada | `RepositorioEnlazado` | `Repositorio` | `data/Dataset` | Cargar y validar train y valid sin IDs repetidos |
| Vector | `ArregloEtiquetas` | `Etiquetas` | `ai/Ajuste`, `ai/Evaluacion` | Codificar etiquetas como índices de clase |
| Matriz | `MatrizConfusion` | `Matriz` | `ai/Evaluacion` | Matriz de confusión (simple o multietiqueta) |
| Cola | `ColaInferencia` | `Cola` | `app/ServicioInferencia` | Solicitudes pendientes en orden de llegada |
| Pila | `PilaHistorial` | `Pila` | `app/ServicioInferencia` | Historial de resultados, el último procesado arriba |
| ABB | `IndiceAbb` | `Indice` | `app/ServicioInferencia` | Búsqueda de resultados por ID |
| AVL | `IndiceAvl` | `Indice` | `app/ServicioInferencia` | Lo mismo, con altura acotada |

## Cómo se conectan

- `ds/Estructuras` define los contratos. `ds/Referencia` los implementa con la biblioteca estándar y `alumno/Alumno` con las clases del equipo.
- `--ds referencia` (valor por defecto) usa la biblioteca estándar. `--ds alumno` usa las del equipo.
- `demo --ds alumno` ejecuta antes `verificar` y se detiene si alguna estructura falla.
- El detalle de cada contrato y sus casos límite está en [CONTRATOS.md](CONTRATOS.md).

## Flujo de `procesar`

```mermaid
sequenceDiagram
    participant U as Consola
    participant S as ServicioInferencia
    participant C as Cola
    participant M as Clasificador
    participant B as ABB
    participant A as AVL
    participant P as Pila
    U->>S: procesar
    S->>C: frente()
    C-->>S: Solicitud
    S->>M: predecir(texto)
    M-->>S: Resultado
    S->>B: insertar(resultado)
    S->>A: insertar(resultado)
    S->>P: apilar(resultado)
    S->>C: desencolar()
    S-->>U: Resultado
```

Reglas de coherencia que fija `ServicioInferencia`:

- La solicitud sale de la cola solo después de registrar el resultado en ambos índices y en la pila. Si algo falla antes, la cola queda intacta.
- Si el AVL rechaza una inserción que el ABB aceptó, se deshace la inserción en el ABB.
- `buscar` consulta ambos índices y exige que devuelvan el mismo objeto.
- `eliminar` retira el ID de ambos índices. El historial conserva el registro: desapilar es una operación aparte.

## Decisiones de diseño del ABB

- **Borrado:** con dos hijos se promueve el sucesor inorden (el menor ID del subárbol derecho). Su contenido se copia en el nodo y se retira físicamente el sucesor, que no tiene hijo izquierdo.
- **Sin recursión:** insertar, buscar, eliminar, `enOrden` y `altura` son iterativos. Con IDs ascendentes el ABB se vuelve una cadena y la recursión desbordaría la pila en árboles grandes. Hay una prueba con 50 000 nodos.
- **Altura en nodos:** vacío = 0, hoja = 1, como exige el contrato.
- **Costos** (n = cantidad, h = altura): insertar, buscar y eliminar O(h); `enOrden` y `altura` O(n). Sin balanceo, h varía entre log₂(n) y n.

## ABB frente a AVL con IDs ascendentes

Es la secuencia que produce la consola, porque los IDs de las solicitudes crecen de uno en uno. Alturas medidas con `ExperimentoAbbVsAvl`:

| n | Altura ABB | Altura AVL | ⌈log₂(n+1)⌉ |
|---:|---:|---:|---:|
| 10 | 10 | 4 | 4 |
| 100 | 100 | 7 | 7 |
| 1 000 | 1 000 | 10 | 10 |
| 10 000 | 10 000 | 14 | 14 |

Buscar los 5 000 IDs de un ABB degenerado costó 12 502 500 comparaciones (n(n+1)/2). El AVL necesita unas log₂(n) por búsqueda. La diferencia es de O(n) frente a O(log n) por consulta.

## Reproducibilidad

```text
java Compilar.java
java -jar transformer-ds.jar verificar
java CorrerPruebas.java
java -jar transformer-ds.jar entrenar --ds alumno
java -jar transformer-ds.jar evaluar --ds alumno
```

Con la semilla 42 y `--ds alumno` la prueba sobre 280 casos da **91.79 % de exactitud** y **0.9167 de macro-F1**, igual que la corrida de referencia. La evidencia queda en `resultados/` (`metrics.json`, `confusion_matrix.csv`, `historial_validacion.csv`, `predicciones.csv`).

## Guion de la sustentación

Se ejecuta con `java -jar transformer-ds.jar consola --ds alumno`:

| Paso | Comando | Qué se debe ver |
|---|---|---|
| 1 | `agregar pon una alarma para mañana a las siete`<br>`agregar qué temperatura hará mañana en Madrid`<br>`agregar reproduce una canción de rock` | `Encolado #1`, `#2`, `#3` |
| 2 | `estado` | Pendientes 3, historial 0, ABB 0, AVL 0 |
| 3 | `procesar` (dos veces) | `#1 → alarm_set`, `#2 → weather_query` |
| 4 | `frente` | `#3 reproduce una canción de rock` |
| 5 | `ultimo` | Cima del historial: `#2` |
| 6 | `buscar 1` | `#1`, el mismo resultado desde ABB y AVL |
| 7 | `eliminar 1` | `Eliminado de ambos índices.` |
| 8 | `buscar 1` | `Sin resultado.` |
| 9 | `orden` | Recorrido inorden solo con `#2` |
| 10 | `estado` | Pendientes 1, historial 2, ABB 1, AVL 1 |

Para discutir el balanceo, encola e inserta una secuencia ascendente larga en ambos índices y compara alturas con `estado`. La tabla de arriba explica el resultado.
