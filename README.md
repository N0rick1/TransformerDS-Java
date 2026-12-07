# TransformerDS · Proyecto final en Java

**UTP · Algoritmos y Estructuras de Datos**

Clasifica solicitudes de un asistente en español con un Transformer y las estructuras de datos del equipo.

## Primer arranque en Windows

1. Instala un **JDK 17 o superior**. Si lo instalaste en una carpeta personalizada, configura `JAVA_HOME` con la ruta del JDK o agrega su carpeta `bin` al `PATH`.
2. En GitHub, descarga el proyecto con **Code → Download ZIP** y extrae todo el contenido.
3. Abre la carpeta extraída y haz doble clic en **`Abrir-Interfaz.cmd`**. Desde la terminal de VS Code, puedes ejecutar `.\Abrir-Interfaz.cmd` en esa misma carpeta.
4. Cuando aparezca la ventana, escribe «Pon una alarma para las siete» y pulsa **Detectar intención** o Enter. Puedes escribir otra frase en la misma ventana.

El lanzador genera `transformer-ds.jar` a partir del código fuente. En el primer arranque prepara `resultados/modelo.tds` con el encoder y el dataset incluidos, usando `--ds alumno --semilla 42`. Los siguientes arranques reutilizan ese archivo. El proceso funciona sin conexión y en CPU.

## Verificar las estructuras y ejecutar la demo

Abre una terminal en la raíz del proyecto con el JDK 17 o superior en el `PATH`.

```text
java Compilar.java
java -jar transformer-ds.jar verificar
java -jar transformer-ds.jar demo --ds alumno --salida resultados/demo
```

El verificador debe mostrar `Estructuras aprobadas: 7/7`. La demo entrena y evalúa el modelo, procesa tres solicitudes en la cola y consulta el historial y los índices. Guarda sus archivos en `resultados/demo` para conservar el modelo de la interfaz.

Para abrirlo en IntelliJ, Eclipse o NetBeans, importa la carpeta como proyecto Maven. Con Maven instalado puedes empaquetar y ejecutar así. Maven puede descargar sus plugins durante la primera compilación.

```text
mvn package
java -jar target/transformer-ds.jar demo
```

## Dónde trabaja el equipo

Las rutas Java se encuentran bajo `src/main/java/utp/transformerds/`.

| Carpeta o archivo | Contenido |
|---|---|
| `alumno/` | Implementaciones de las siete estructuras de datos del equipo. |
| `ds/Estructuras.java` | Interfaces que conectan las implementaciones con el pipeline. |
| `ds/Referencia.java` | Adaptadores de Java para ejecutar la demo desde el primer día. |
| `ai/` | Tokenizador, Transformer, preentrenamiento, ajuste, predicción y evaluación provistos. |
| `data/` en el código Java | Lectura de CSV, validación de particiones y preparación de MASSIVE. |
| `data/massive-es/` en la raíz | Dataset preparado, corpus de preentrenamiento y licencia. |
| `modelo/` | Encoder base entrenado y curva del preentrenamiento. |

`--ds alumno` conecta las implementaciones del equipo. Usa `verificar --solo` para revisar una estructura por separado.

```text
java -jar transformer-ds.jar verificar --solo repo
java -jar transformer-ds.jar verificar --solo avl
```

[Contratos y casos límite](docs/CONTRATOS.md)  
[Guía de entrega y sustentación](docs/ENTREGA.md)

## Ejecutar el pipeline por partes

```text
java -jar transformer-ds.jar entrenar --ds alumno --semilla 42
java -jar transformer-ds.jar evaluar --ds alumno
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

`entrenar` usa exclusivamente `train.csv` y `valid.csv`. Guarda la época con mayor macro-F1 de validación, con desempate por menor pérdida. `evaluar` comprueba que train y valid coincidan con el checkpoint y abre `test.csv`. Usa `--salida` para conservar corridas separadas.

Los CSV del dataset usan saltos de línea LF para que sus huellas SHA-256 sean iguales en el ZIP y en una copia de Git. La corrida con las estructuras del equipo y semilla 42 obtuvo **91.79 % de exactitud** y **0.9167 de macro-F1** en **280 casos**. Consulta la evidencia en [`results/`](results/) y los comandos de reproducción en [la documentación del pipeline](docs/dataset_pipeline.md#7-evaluación-del-modelo).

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
