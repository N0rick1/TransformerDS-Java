# TAD informal: RepositorioMuestras

> Responsable: Merma Larota Wilian Antony
> Implementación: `RepositorioEnlazado` (lista enlazada simple con nodos propios)

## 1. Propósito

El TAD **RepositorioMuestras** guarda, en memoria y de forma dinámica, las
muestras (`Muestra`) del dataset del track MASSIVE (intenciones en español:
música, clima, alarmas, IoT, etc.). Es la puerta de entrada del pipeline:
el dataset se carga en el repositorio y, desde él, se recorren las muestras
para tokenizarlas y entrenar el Transformer.

```
CSV del dataset -> RepositorioMuestras -> recorrer() -> Tokenizer -> Transformer -> métricas
```

Se eligió una lista enlazada porque el tamaño del dataset no se conoce de
antemano y las inserciones y eliminaciones no necesitan reservar ni mover un
bloque contiguo de memoria.

## 2. Qué se guarda (datos)

Una **colección dinámica de `Muestra`** que:

- conserva el **orden de inserción** (la primera muestra insertada es la
  primera al recorrer);
- no admite **dos muestras con el mismo ID**;
- puede estar **vacía**.

Cada `Muestra` tiene un `id` (texto, sin espacios en los extremos), un `texto`
y al menos una `etiqueta`. Es un objeto inmutable: el repositorio nunca la
modifica, solo la guarda y la devuelve.

## 3. Operaciones

| Operación | Qué hace (en palabras) |
|---|---|
| `insertar(m)` | Agrega la muestra al final si su ID todavía no existe. Devuelve `true` si la agregó y `false` si el ID ya estaba (en ese caso no cambia nada). |
| `buscar(id)` | Devuelve la muestra que tiene ese ID, o `null` si no existe. No modifica el repositorio. |
| `eliminar(id)` | Retira la muestra con ese ID. Devuelve `true` si la retiró y `false` si no existía. Las demás muestras conservan su orden. |
| `cantidad()` | Devuelve cuántas muestras hay guardadas. |
| `estaVacio()` | Indica si no hay ninguna muestra (`cantidad() == 0`). |
| `recorrer()` | Devuelve un arreglo **nuevo** con todas las muestras, en orden de inserción. Modificar ese arreglo no afecta al repositorio. |

## 4. Reglas y decisiones de diseño

- **Los IDs se comparan por valor**, no por referencia: dos textos distintos
  en memoria pero con el mismo contenido son el mismo ID. Se distinguen
  mayúsculas y minúsculas (`"a"` y `"A"` son IDs diferentes).
- **Insertar un ID repetido no es un error**: la operación termina normalmente
  devolviendo `false` y el repositorio queda igual (se conserva la muestra
  original, no se reemplaza).
- **Buscar o eliminar algo que no existe tampoco es un error**: se devuelve
  `null` o `false`.
- **`recorrer()` entrega una copia** del arreglo, de modo que el código que lo
  recibe no puede romper la lista por accidente.
- **El repositorio vacío es un estado válido**: `buscar` devuelve `null`,
  `eliminar` devuelve `false` y `recorrer` devuelve un arreglo de longitud 0.
- Se asume que las muestras y los IDs recibidos **no son nulos**.

## 5. Dónde se usa en el sistema

- `Dataset` lee `train.csv`, `valid.csv` y `test.csv`. Para cada fila crea una
  `Muestra` y la inserta en un repositorio nuevo. Los IDs repetidos entre
  particiones se detectan antes con un conjunto auxiliar; el valor de retorno
  de `insertar` se usa para comprobar que el repositorio acepte cada ID nuevo
  (si devolviera `false`, `Dataset` lanza un error).
- Después de insertar todas las filas, `Dataset` llama a `recorrer()` una vez
  por partición y exige que el arreglo traiga todas las muestras y que
  `cantidad()` coincida con su longitud. Esas muestras, en orden de inserción,
  son las que pasan al tokenizador y al entrenamiento.

## 6. Evidencia

- Pruebas de contrato del curso: `java -jar transformer-ds.jar verificar --solo repo`.
- Pruebas propias de casos límite:
  `src/test/java/utp/transformerds/alumno/PruebasRepositorio.java`.
