# TransformerDS · Proyecto final en Java

**UTP · Algoritmos y Estructuras de Datos**

Clasifica solicitudes de un asistente en español. El motor de IA está listo para ejecutar y el equipo implementó las siete estructuras de datos que se conectan a él con los contratos del proyecto. Arquitectura y diagramas en [docs/arquitectura.md](docs/arquitectura.md).

## Requisitos y primer arranque

Necesitas un **JDK 17 o superior** (`java -version` y `javac -version`). El proyecto usa solo la biblioteca estándar. El repositorio no incluye el JAR: se genera con `Compilar.java`.

```text
java Compilar.java
java -jar transformer-ds.jar demo
```

La demo funciona sin conexión, en CPU. Carga el encoder preentrenado, ajusta sus pesos junto con la cabeza de clasificación, selecciona una época con validación y evalúa la prueba reservada. Luego pasa tres solicitudes por la cola y consulta el historial y los índices.

La corrida de referencia con semilla 42 obtuvo **91.79 % de exactitud** y **0.9167 de macro-F1** en los **280 casos** de prueba del subconjunto incluido. Con `--ds alumno` se obtiene el mismo resultado.

Para IntelliJ, Eclipse o NetBeans, importa la carpeta como proyecto Maven. Con Maven instalado:

```text
mvn package
java -jar target/transformer-ds.jar demo
```

## Comandos

Todos se ejecutan desde la raíz del repositorio. Añade `--ds alumno` para usar las estructuras del equipo (sin la opción se usa la biblioteca estándar).

| Qué quieres hacer | Comando |
|---|---|
| Compilar y generar el JAR | `java Compilar.java` |
| Verificar las siete estructuras | `java -jar transformer-ds.jar verificar` |
| Verificar una sola (`repo`, `cola`, `pila`, `abb`, `avl`, `arreglo`, `matriz`) | `java -jar transformer-ds.jar verificar --solo abb` |
| Pruebas extra de `src/test` | `java CorrerPruebas.java` |
| Experimento de alturas ABB frente a AVL | `java CorrerPruebas.java` y luego `java -cp "transformer-ds.jar;target/test-clases" ExperimentoAbbVsAvl` (en Linux y macOS usa `:` en lugar de `;`) |
| Demo completa | `java -jar transformer-ds.jar demo --ds alumno` |
| Entrenar | `java -jar transformer-ds.jar entrenar --ds alumno` |
| Evaluar sobre test | `java -jar transformer-ds.jar evaluar --ds alumno` |
| Predecir una frase | `java -jar transformer-ds.jar predecir --texto "pon una alarma para mañana a las siete"` |
| Consola interactiva | `java -jar transformer-ds.jar consola --ds alumno` |
| Verificar el motor de IA | `java -jar transformer-ds.jar verificar-motor` |
| Reproducir el encoder base | `java -jar transformer-ds.jar preentrenar --corpus data/massive-es/pretrain.txt --base resultados/base.tds --epocas 8 --semilla 2026` |
| Ayuda | `java -jar transformer-ds.jar ayuda` |

`verificar` devuelve código de salida 2 mientras alguna estructura falle. `demo --ds alumno` se detiene si `verificar` no pasa.

## Pruebas

`java CorrerPruebas.java` compila `src/test` contra el JAR y ejecuta tres grupos:

| Archivo | Qué cubre |
|---|---|
| `PruebasRepositorio` | Lista enlazada: vacía, duplicados, borrado de primero, medio y último |
| `PruebasAbb` | ABB: los tres casos de borrado, raíz con sucesor inmediato y profundo, altura lineal, 50 000 nodos sin desbordar la pila, 20 000 operaciones aleatorias contra `TreeMap` |
| `PruebasIntegracion` | Secuencia de sustentación con cola, pila, ABB y AVL, y coincidencia de ABB y AVL |

Las pruebas de contrato de las siete estructuras son las de `verificar` (`app/VerificarEstructuras.java`).

## Dónde trabaja el equipo

Las rutas Java se encuentran bajo `src/main/java/utp/transformerds/`.

| Carpeta o archivo | Contenido |
|---|---|
| `alumno/` | Las siete estructuras del equipo. |
| `ds/Estructuras.java` | Interfaces que conectan las implementaciones con el pipeline. |
| `ds/Referencia.java` | Adaptadores de Java para ejecutar la demo desde el primer día. |
| `ai/` | Tokenizador, Transformer, preentrenamiento, ajuste, predicción y evaluación provistos. |
| `data/` en el código Java | Lectura de CSV, validación de particiones y preparación de MASSIVE. |
| `data/massive-es/` en la raíz | Dataset preparado, corpus de preentrenamiento y licencia. |
| `modelo/` | Encoder base entrenado y curva del preentrenamiento. |

## Ejecutar el pipeline por partes

```text
java -jar transformer-ds.jar entrenar
java -jar transformer-ds.jar evaluar
java -jar transformer-ds.jar predecir --texto "pon una alarma para mañana a las siete"
java -jar transformer-ds.jar consola
```

En la consola escribe una orden por línea. Las solicitudes se procesan en el orden en que entraron. Cada resultado se apila y se registra por ID en ambos árboles.

```text
agregar qué temperatura hará mañana en Madrid
agregar reproduce una canción de rock
estado
procesar
frente
procesar
ultimo
buscar 1
orden
eliminar 1
desapilar
estado
salir
```

| Archivo de `resultados/` | Cómo se usa |
|---|---|
| `modelo.tds` | Checkpoint ajustado, con vocabulario, clases y pesos. |
| `historial_validacion.csv` | Pérdidas y métricas por época. La época 0 usa el encoder base con una cabeza recién inicializada. |
| `metrics.json` | Exactitud, macro-F1, métricas por clase, parámetros, huellas SHA-256 y cambio L2 del encoder. |
| `confusion_matrix.csv` | En modo simple, fila real y columna predicha. En modo multi, TN, FP, FN y TP por clase. |
| `predicciones.csv` | Etiquetas y puntuaciones por cada caso de prueba. |

`entrenar` usa exclusivamente `train.csv` y `valid.csv`. Guarda la época con mayor macro-F1 de validación, con desempate por menor pérdida. `evaluar` comprueba que train y valid coincidan con el checkpoint y abre `test.csv`. Usa `--salida` para conservar corridas separadas. El checkpoint `modelo.tds` no se versiona (se regenera con `entrenar`); el resto de `resultados/` sí se sube como evidencia de la entrega.

## Ensayo de la sustentación

Con el modelo ya entrenado (`entrenar --ds alumno`), abre `java -jar transformer-ds.jar consola --ds alumno` y escribe una orden por línea:

```text
agregar pon una alarma para mañana a las siete
agregar qué temperatura hará mañana en Madrid
agregar reproduce una canción de rock
estado
procesar
procesar
frente
ultimo
buscar 1
eliminar 1
buscar 1
orden
estado
salir
```

Resultado esperado: dos solicitudes procesadas, `frente` muestra `#3`, `ultimo` muestra `#2`, `buscar 1` encuentra el resultado, tras `eliminar 1` la búsqueda responde `Sin resultado.` y `orden` lista solo `#2`. La tabla paso a paso está en [docs/arquitectura.md](docs/arquitectura.md#guion-de-la-sustentación).

## Flujo de trabajo en Git

- `main` contiene la base estable. Solo se integra a `main` código que pasa `java -jar transformer-ds.jar verificar` y `java CorrerPruebas.java`.
- Cada integrante trabaja en su rama: `persona-1`, `persona-2` y `persona-3-abb-integracion`.
- Commits pequeños, con mensaje en el formato `tipo(ámbito): descripción` (`feat`, `test`, `docs`, `chore`, `fix`).
- Antes de integrar: `java Compilar.java`, `verificar` y `CorrerPruebas`.

## Documentación

[Arquitectura](docs/arquitectura.md) · [Contratos y casos límite](docs/CONTRATOS.md) · [Guía de entrega y sustentación](docs/ENTREGA.md) · [TAD informal](docs/tad_informal.md) · [TAD formal](docs/tad_formal.md) · [Complejidad](docs/complejidad.md) · [Complejidad de la lista](docs/complejidad_lista.md) · [Pipeline de datos](docs/dataset_pipeline.md)

## Usar otro track aprobado

Prepara los tres CSV UTF-8 descritos en [data/README.md](data/README.md). El proyecto incluye MASSIVE es-ES. Para los demás tracks se requiere el dataset preparado por el equipo o el docente.

```text
java -jar transformer-ds.jar entrenar --datos data/mi-track --base modelo/base.tds --salida resultados/mi-track
java -jar transformer-ds.jar evaluar --datos data/mi-track --modelo resultados/mi-track/modelo.tds --salida resultados/mi-track
```

Para GoEmotions u otro problema multietiqueta, agrega `--modo multi` al comando de entrenamiento. En ese modo cada clase tiene una probabilidad independiente y se selecciona con umbral fijo de 0.50. La exactitud exige coincidencia de todo el conjunto de etiquetas. Si tu corpus está en otro idioma, prepara un archivo de textos de entrenamiento en ese idioma, crea su encoder base y pasa la ruta con `--base`.

## Modelo y reproducción del encoder base

El motor incluye un Transformer encoder didáctico de una capa, dos cabezas de atención, dimensión 24 y hasta 23 tokens de texto más `[CLS]`. Tiene embeddings de tokens y posiciones, autoatención bidireccional, conexiones residuales, normalización y una red feed-forward. En preentrenamiento aprende a recuperar un token enmascarado por ejemplo. En el ajuste supervisado, Adam aplica gradientes al encoder y a la cabeza de clasificación.

La demo carga `modelo/base.tds`. Si necesitas reproducirlo, el siguiente comando lee el corpus provisto y guarda un nuevo checkpoint y su curva. El checkpoint incluido se generó con estos parámetros.

```text
java -jar transformer-ds.jar preentrenar --corpus data/massive-es/pretrain.txt --base resultados/base.tds --epocas 8 --semilla 2026
java -jar transformer-ds.jar verificar-motor
java -jar transformer-ds.jar ayuda
```

El encoder y el vocabulario están diseñados para clasificación de textos cortos. La demo es un punto de partida para medir el pipeline y justificar las estructuras del sistema.

Referencias del diseño [Attention Is All You Need](https://arxiv.org/abs/1706.03762) · [BERT y modelado de lenguaje enmascarado](https://arxiv.org/abs/1810.04805).
