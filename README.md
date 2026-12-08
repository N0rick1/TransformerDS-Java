# TransformerDS · Proyecto final en Java


Sistema que clasifica solicitudes de un asistente virtual en español (dataset MASSIVE es-ES) con un Transformer encoder, y que organiza todo el flujo con **estructuras de datos implementadas por el equipo**: lista enlazada, arreglo, matriz, cola, pila, ABB y AVL.

## Resultados

Corrida con las estructuras del equipo (`--ds alumno`), semilla 42, sobre las 280 muestras de prueba:

| Métrica | Valor |
|---|---:|
| Exactitud (test) | **91.79 %** (257 de 280) |
| Macro-F1 (test) | **0.9167** |
| Exactitud en validación (época 14) | 95.29 % |
| Estructuras verificadas | 7/7 |
| Pruebas de contrato | 24/24 · 68/68 · 21/21 |

La clase con mejor F1 fue `email_sendemail` (0.9895) y la de menor F1 fue `cooking_recipe` (0.8542). Las confusiones más frecuentes fueron `alarm_set` → `calendar_set` y `weather_query` → `cooking_recipe`. El análisis completo está en [Dataset y pipeline, sección 7](docs/dataset_pipeline.md#7-evaluación-del-modelo) y la evidencia en [`results/`](results/).

## Instalación y ejecución

El proyecto está hecho en Java puro: no necesita instalar librerías, ni conexión a internet, ni GPU. Funciona en Windows, macOS y Linux.

### 1. Requisitos

| Requisito | Detalle |
|---|---|
| **JDK 17 o superior** | Debe ser un **JDK completo** (con `javac`), no solo el JRE. Compruébalo con `java -version` y `javac -version`. |
| Entorno de escritorio | Solo para la interfaz gráfica. La consola y los comandos funcionan en cualquier terminal. |
| Maven (opcional) | Solo si prefieres compilar con `mvn package` o importar el proyecto en un IDE. |

Si instalaste el JDK en una carpeta personalizada, configura `JAVA_HOME` con la ruta del JDK o agrega su carpeta `bin` al `PATH`.

### 2. Obtener el proyecto

Con Git:

```text
git clone <ENLACE-DEL-REPOSITORIO>
cd TransformerDS-Java
```

O sin Git: en GitHub pulsa **Code → Download ZIP** y extrae todo el contenido. Abre la terminal dentro de la carpeta extraída, la que contiene `Compilar.java` y `src/`.

### 3. Compilar

```text
java Compilar.java
```

Genera `transformer-ds.jar` en la raíz del proyecto. Los comandos siguientes se ejecutan desde esa misma carpeta, porque las rutas del dataset y del modelo base (`data/massive-es`, `modelo/base.tds`) son relativas.

### 4. Verificar las estructuras

```text
java -jar transformer-ds.jar verificar
```

Debe terminar con `Estructuras aprobadas: 7/7`.

### 5. Entrenar el modelo

```text
java -jar transformer-ds.jar entrenar --ds alumno --semilla 42
```

Ajusta el Transformer con `train.csv` y `valid.csv`, usando las estructuras del equipo (`--ds alumno`), y guarda `resultados/modelo.tds`. Suele tardar pocos segundos en CPU. La semilla por defecto ya es 42, así que `--semilla 42` es opcional.

El repositorio **no incluye el modelo ajustado**: solo trae el encoder base (`modelo/base.tds`) y la evidencia versionada en `results/`. El modelo ajustado se genera con este comando en la carpeta `resultados/`, que Git ignora, así que no modifica `results/`. Es obligatorio para la interfaz, `predecir` y `consola`, que cargan `resultados/modelo.tds`; si falta, la interfaz avisa `Falta resultados/modelo.tds` y `predecir` y `consola` no pueden abrir el modelo.

### 6. Evaluar

```text
java -jar transformer-ds.jar evaluar --ds alumno
```

Abre `test.csv` y debe imprimir `TEST | 280 casos | exactitud 91.79% | macro-F1 0.9167`. Esos valores coinciden con los archivos de [`results/`](results/): con la semilla 42 la corrida es reproducible.

### 7. Usar el sistema

| Forma de uso | Comando |
|---|---|
| Interfaz gráfica en **Windows** (compila, entrena si falta el modelo y abre la ventana) | doble clic en `Abrir-Interfaz.cmd`, o `.\Abrir-Interfaz.cmd` en la terminal |
| Interfaz gráfica en **macOS o Linux** (después de los pasos 3 y 5) | `java -cp transformer-ds.jar utp.transformerds.app.Ventana` |
| Clasificar una frase desde la terminal | `java -jar transformer-ds.jar predecir --texto "pon una alarma para las siete"` |
| Consola de inferencia con cola, pila y árboles | `java -jar transformer-ds.jar consola --ds alumno` |
| Demostración completa (entrena, evalúa y procesa tres solicitudes) | `java -jar transformer-ds.jar demo --ds alumno --salida resultados/demo` |

Ejemplo rápido en la consola (escribe cada línea y pulsa Enter):

```text
agregar pon una alarma a las siete de la mañana
procesar
```

En la interfaz escribe una frase como «Pon una alarma para las siete» y pulsa **Detectar intención** o Enter. Los comandos de la consola están más abajo, en [Comandos de la consola](#comandos-de-la-consola-y-archivos-de-resultados). La demo guarda sus archivos en `resultados/demo` para no pisar el modelo de la interfaz.

#### Primer arranque en Windows

1. En VS Code, abre la carpeta que contiene directamente `Abrir-Interfaz.cmd` y `Compilar.java`.
2. Selecciona **Terminal → Nuevo terminal**.
3. Ejecuta `.\Abrir-Interfaz.cmd`.

### 8. Alternativa con Maven

Para abrirlo en IntelliJ, Eclipse o NetBeans, importa la carpeta como proyecto Maven. Desde la terminal, con Maven instalado:

```text
mvn package
java -jar target/transformer-ds.jar demo --ds alumno
```

Maven puede descargar sus plugins durante la primera compilación.

### Solución de problemas

| Problema | Qué hacer |
|---|---|
| `release version 17 not supported` o `javac` no se encuentra | Tienes un JRE o un JDK anterior. Instala un JDK 17 o superior y revisa `JAVA_HOME` y el `PATH`. |
| `Falta resultados/modelo.tds` | Aún no entrenaste el modelo: ejecuta el paso 5. |
| `Error: Comando desconocido` o rutas de datos que no se encuentran | Ejecuta los comandos desde la raíz del proyecto, donde están `Compilar.java` y `data/`. |
| La ventana no se abre (servidor o conexión remota sin pantalla) | Usa `predecir` o `consola`, que funcionan en terminal. |
| Los acentos se ven como `?` en la terminal de Windows | Ejecuta `chcp 65001` antes de los comandos. |

## Estructuras de datos del equipo

Las implementaciones están en `src/main/java/utp/transformerds/alumno/` y se conectan al pipeline con `--ds alumno`.

| Estructura | Clase | Para qué se usa | Costo principal |
|---|---|---|---|
| Lista enlazada | `RepositorioEnlazado` | Repositorio de muestras del dataset | buscar / eliminar O(n) |
| Arreglo unidimensional | `ArregloEtiquetas` | Codificación de etiquetas por clase | codificar O(m·K) |
| Matriz bidimensional | `MatrizConfusion` | Matriz de confusión (modo simple y multi) | registrar O(1) simple, O(K) multi |
| Cola FIFO | `ColaInferencia` | Solicitudes pendientes de procesar | O(1) |
| Pila LIFO | `PilaHistorial` | Historial de resultados | O(1) |
| ABB | `IndiceAbb` | Índice de resultados por ID | O(h), O(n) en el peor caso |
| AVL | `IndiceAvl` | Índice de resultados por ID | O(log n) siempre |

`Alumno.java` conecta estas clases con las interfaces de `ds/Estructuras.java`. La tabla completa de complejidad, con justificación por operación, está en [`docs/complejidad.md`](docs/complejidad.md).

### ABB vs AVL

Los IDs de las solicitudes son consecutivos y crecientes, que es el peor caso del ABB. El experimento `ExperimentoAbbVsAvl` inserta los mismos IDs en ambos árboles y compara alturas:

| n (IDs ascendentes) | Altura ABB | Altura AVL |
|---:|---:|---:|
| 10 | 10 | 4 |
| 100 | 100 | 7 |
| 1000 | 1000 | 10 |
| 5000 | 5000 | 13 |

El ABB se degenera en una lista (altura = n) y el AVL queda en la altura mínima posible. Por eso el AVL es la estructura adecuada para el índice. Con IDs aleatorios (control) el ABB se defiende mejor, pero el AVL sigue siendo más bajo. Los tiempos que imprime el programa dependen de la máquina; la comparación confiable es la de alturas. Más detalle en [`docs/complejidad.md`](docs/complejidad.md#experimento-abb-vs-avl).

```text
java -cp transformer-ds.jar src/test/java/utp/transformerds/alumno/ExperimentoAbbVsAvl.java
```

## Pruebas

`verificar` ejecuta una comprobación rápida de las siete estructuras. Además, hay pruebas de contrato más detalladas en `src/test/java/utp/transformerds/alumno/`. Son programas con `main`, así que se ejecutan con el JAR ya generado por `java Compilar.java`:

```text
java -cp transformer-ds.jar src/test/java/utp/transformerds/alumno/PruebasRepositorio.java
java -cp transformer-ds.jar src/test/java/utp/transformerds/alumno/PruebasEstructuras.java
java -cp transformer-ds.jar src/test/java/utp/transformerds/alumno/PruebasIndices.java
```

| Archivo | Qué cubre | Resultado |
|---|---|---|
| `PruebasRepositorio` | Lista enlazada: inserción, búsqueda, eliminación, casos límite | 21/21 |
| `PruebasEstructuras` | Arreglo, matriz (simple y multi), cola y pila | 24/24 |
| `PruebasIndices` | ABB y AVL, incluyendo 20 000 IDs ascendentes sin `StackOverflow` | 68/68 |

Para revisar una sola estructura con el verificador:

```text
java -jar transformer-ds.jar verificar --solo repo
java -jar transformer-ds.jar verificar --solo avl
```

## Estructura del repositorio

Las rutas Java se encuentran bajo `src/main/java/utp/transformerds/`.

| Carpeta o archivo | Contenido |
|---|---|
| `alumno/` | Implementaciones de las siete estructuras de datos del equipo. |
| `ds/Estructuras.java` | Interfaces que conectan las implementaciones con el pipeline. |
| `ds/Referencia.java` | Adaptadores de referencia de Java, útiles para comparar contra las del equipo. |
| `ai/` | Tokenizador, Transformer, preentrenamiento, ajuste, predicción y evaluación. |
| `data/` en el código Java | Lectura de CSV, validación de particiones y preparación de MASSIVE. |
| `app/` | Línea de comandos, consola de inferencia, interfaz gráfica y verificadores. |
| `src/test/java/` | Pruebas de contrato y experimento ABB vs AVL. |
| `data/massive-es/` en la raíz | Dataset preparado, corpus de preentrenamiento y licencia. |
| `modelo/` | Encoder base entrenado y curva del preentrenamiento. |
| `results/` | Evidencia de la corrida con semilla 42. |
| `docs/` | Documentación del proyecto (ver abajo). |

## Documentación

| Documento | Contenido |
|---|---|
| [Dataset y pipeline](docs/dataset_pipeline.md) | Dataset MASSIVE, justificación, encoder, pipeline, evaluación e interpretación de errores. |
| [TAD informal](docs/tad_informal.md) | Propósito, datos, operaciones y decisiones de diseño de `RepositorioMuestras`. |
| [TAD formal](docs/tad_formal.md) | Invariantes, especificación de operaciones y trazabilidad con las pruebas. |
| [Complejidad](docs/complejidad.md) | Big O de todas las estructuras y experimento ABB vs AVL. |
| [Complejidad de la lista](docs/complejidad_lista.md) | Costo en tiempo y memoria de `RepositorioEnlazado` y alternativas. |
| [Contratos y casos límite](docs/CONTRATOS.md) | Comportamiento esperado de cada estructura. |
| [Guía de entrega y sustentación](docs/ENTREGA.md) | Hitos, arquitectura a sustentar y criterios de evaluación. |

## Comandos de la consola y archivos de resultados

Los comandos `entrenar`, `evaluar`, `predecir` y `consola` se explican en [Instalación y ejecución](#instalación-y-ejecución). `java -jar transformer-ds.jar ayuda` lista todos los comandos y sus opciones.

Con `consola` en marcha, escribe una orden por línea. Las solicitudes se procesan en el orden en que entraron. Cada resultado se apila y se registra por ID en ambos árboles.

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

`entrenar` usa exclusivamente `train.csv` y `valid.csv`. Guarda la época con mayor macro-F1 de validación, con desempate por menor pérdida. `evaluar` comprueba que train y valid coincidan con el checkpoint y abre `test.csv`. Usa `--salida` para conservar corridas separadas.

Los CSV del dataset usan saltos de línea LF para que sus huellas SHA-256 sean iguales en el ZIP y en una copia de Git. Los archivos versionados en [`results/`](results/) son la evidencia de la corrida con las estructuras del equipo y semilla 42; los comandos para reproducirla están en [la documentación del pipeline](docs/dataset_pipeline.md#7-evaluación-del-modelo).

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

## Limitaciones

El encoder y el vocabulario están diseñados para clasificación de textos cortos con seis intenciones. Con una sola capa, dimensión 24 y 960 muestras de entrenamiento, el modelo falla sobre todo cuando la frase no contiene la palabra clave de su clase (por ejemplo, consultas del clima formuladas de forma indirecta). Es un punto de partida para medir el pipeline y justificar las estructuras del sistema, no un modelo de producción.

## Referencias

[Attention Is All You Need](https://arxiv.org/abs/1706.03762) · [BERT y modelado de lenguaje enmascarado](https://arxiv.org/abs/1810.04805) · [MASSIVE (Amazon)](https://github.com/alexa/massive) Need](https://arxiv.org/abs/1706.03762) · [BERT y modelado de lenguaje enmascarado](https://arxiv.org/abs/1810.04805) · [MASSIVE (Amazon)](https://github.com/alexa/massive)