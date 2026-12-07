
# Dataset y pipeline Transformer

## 1. Dataset seleccionado

Para el proyecto TransformerDS se utiliza el Track D,
correspondiente al dataset MASSIVE 1.1 en español (es-ES),
desarrollado por Amazon.

Este dataset permite clasificar las intenciones de los
usuarios a partir de solicitudes escritas en lenguaje
natural, como establecer alarmas, reproducir música o
consultar el clima.

## 2. Justificación del dataset

Se seleccionó MASSIVE porque contiene solicitudes
relacionadas con asistentes virtuales y permite trabajar
con textos cortos en español.

Cada solicitud pertenece a una intención, lo que permite
utilizar una clasificación simple y evaluar el rendimiento
del Transformer mediante diferentes métricas.

## 3. Distribución de los datos

El proyecto utiliza un subconjunto de seis intenciones.

| Intención | Train | Valid | Test |
|---|---:|---:|---:|
| alarm_set | 160 | 31 | 40 |
| calendar_set | 160 | 32 | 48 |
| cooking_recipe | 160 | 32 | 48 |
| email_sendemail | 160 | 32 | 48 |
| play_music | 160 | 32 | 48 |
| weather_query | 160 | 32 | 48 |
| Total | 960 | 191 | 280 |

En total se utilizan 1431 muestras para la clasificación.

Se conservan las particiones oficiales del dataset y se
eliminan los textos normalizados repetidos.

- Train: permite ajustar los pesos del modelo.
- Valid: permite seleccionar la mejor época de entrenamiento.
- Test: permite evaluar el rendimiento final del modelo
  con datos reservados.

También se dispone de un corpus de 6000 textos sin
etiquetas para el preentrenamiento, provenientes de la
partición oficial de entrenamiento.

## 4. Encoder Transformer

El proyecto utiliza un encoder didáctico implementado
en Java con las siguientes características:

- Una capa de encoder.
- Dos cabezas de atención.
- Dimensión de representación de 24.
- Hasta 23 tokens de texto más el token [CLS].
- Embeddings de tokens y posiciones.
- Autoatención bidireccional.
- Conexiones residuales.
- Normalización.
- Red feed-forward.
- Optimizador Adam para el ajuste supervisado.

Esta arquitectura reducida facilita la comprensión del
funcionamiento del Transformer y permite realizar pruebas
en CPU sin depender de una tarjeta gráfica dedicada.

Las dos cabezas de atención permiten aprender diferentes
relaciones entre los tokens, mientras que la dimensión 24
mantiene reducido el tamaño de las representaciones.

## 5. Pipeline del sistema

El funcionamiento del sistema se divide en las siguientes
etapas:

1. Lectura de los archivos CSV.
2. Almacenamiento de las muestras en la lista enlazada.
3. Conversión de etiquetas a índices mediante un arreglo.
4. Tokenización de los textos.
5. Ajuste supervisado del Transformer.
6. Validación y selección de la mejor época.
7. Evaluación con los datos de prueba.
8. Generación de métricas y matriz de confusión.

Durante la inferencia, las solicitudes ingresan mediante
una cola FIFO y los resultados se almacenan en una pila
LIFO y en los índices ABB y AVL.

## 6. Estructuras de datos implementadas

### Arreglo unidimensional

Convierte las etiquetas de texto en índices numéricos,
conservando su orden y rechazando etiquetas desconocidas
o repetidas.

### Matriz bidimensional

Registra las coincidencias y diferencias entre las clases
reales y las predichas. Admite clasificación simple y
multietiqueta.

### Cola FIFO

Almacena las solicitudes pendientes y permite procesarlas
en el mismo orden en que ingresaron.

### Pila LIFO

Almacena los resultados de las predicciones y permite
consultar o retirar el resultado más reciente.

Estas cuatro estructuras fueron implementadas utilizando
arreglos y nodos propios, sin recurrir a colecciones
prefabricadas para su almacenamiento.

## 7. Evaluación del modelo

El rendimiento del modelo se evalúa mediante:

- Exactitud (Accuracy).
- Precisión.
- Recall.
- Macro-F1.
- Matriz de confusión.
- Historial de validación.

El README del proyecto reporta como referencia una
exactitud de 91.79 % y un macro-F1 de 0.9167, utilizando
la semilla 42 sobre 280 muestras de prueba.

Estos valores corresponden a la ejecución de referencia.
Los resultados de nuestra propia implementación se
registrarán después de ejecutar el entrenamiento y la
evaluación con las estructuras del equipo.

## 8. Referencias

- Amazon. MASSIVE Dataset.
  https://github.com/alexa/massive

- Amazon Science. MASSIVE.
  https://www.amazon.science/code-and-datasets/massive

- Vaswani et al. (2017). Attention Is All You Need.
  https://arxiv.org/abs/1706.03762

- Devlin et al. (2019). BERT: Pre-training of Deep
  Bidirectional Transformers for Language Understanding.
  https://arxiv.org/abs/1810.04805

El dataset MASSIVE se distribuye bajo la licencia CC BY 4.0.
