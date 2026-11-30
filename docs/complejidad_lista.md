## Lista enlazada: `RepositorioEnlazado`

> Notación: **n** = número de muestras guardadas en el repositorio.
> Una "operación básica" es una comparación de IDs o un cambio de referencia.

### 1. Estructura y por qué importa para el costo

Lista enlazada **simple** con referencias a `cabeza` y a `cola`, más un
contador `tamano`. Cada nodo guarda la muestra y la referencia al siguiente.

- Tener `cola` permite enlazar al final **sin recorrer** la lista.
- Tener `tamano` permite responder `cantidad()` **sin recorrer** la lista.
- No hay acceso directo por posición ni por ID: para encontrar algo hay que
  **recorrer desde la cabeza**, y de ahí sale casi todo el costo.
- Al ser simple (sin referencia al nodo anterior), para eliminar un nodo hay
  que ir recordando el anterior durante el recorrido.

### 2. Costo en tiempo por operación

| Operación | Mejor caso | Peor caso | Promedio | Qué lo determina |
|---|---|---|---|---|
| `insertar(m)` | O(1) | O(n) | O(n) | Antes de enlazar se recorre la lista para comprobar que el ID no exista. Enlazar al final es O(1) gracias a `cola`. |
| `buscar(id)` | O(1) | O(n) | O(n) | Recorrido desde la cabeza hasta encontrar el ID. |
| `eliminar(id)` | O(1) | O(n) | O(n) | Recorrido para localizar el nodo y su anterior; reenlazar es O(1). |
| `cantidad()` | O(1) | O(1) | O(1) | Devuelve el contador. |
| `estaVacio()` | O(1) | O(1) | O(1) | Compara el contador con 0. |
| `recorrer()` | Θ(n) | Θ(n) | Θ(n) | Visita todos los nodos y copia cada referencia al arreglo. |

**Cuándo ocurre cada caso**

- `insertar`: el **mejor caso** es la lista vacía (no hay nada que comparar) o
  un ID repetido que está en la cabeza. El **peor caso** y el caso típico es un
  ID nuevo: hay que compararlo con **las n muestras** antes de poder agregarlo,
  por lo que en ese caso el costo es exactamente n comparaciones.
- `buscar`: mejor caso si el ID está en la cabeza; peor caso si está al final
  o no existe (se recorren las n). Si el ID está en una posición cualquiera con
  igual probabilidad, se hacen en promedio unas n/2 comparaciones, que sigue
  siendo O(n).
- `eliminar`: mejor caso si el ID está en la cabeza. Eliminar el **último**
  nodo cuesta O(n), porque aunque se tenga `cola`, la lista simple no permite
  retroceder: hay que recorrer hasta el penúltimo para actualizar `cola`.
  Eliminar un ID que no existe también recorre las n muestras.
- `recorrer`: no tiene mejor ni peor caso distinto, siempre se visitan los n
  nodos, por eso se expresa con Θ.

### 3. Costo en memoria

| Concepto | Costo |
|---|---|
| Almacenamiento de la lista | Θ(n): un nodo por muestra, cada uno con dos referencias (la muestra y `siguiente`). |
| Memoria extra de `insertar`, `buscar`, `eliminar` | O(1): un nodo nuevo o unas pocas referencias auxiliares. |
| Memoria extra de `recorrer` | Θ(n): se crea un arreglo nuevo de n posiciones (la copia que exige el contrato). |

Las muestras en sí no se duplican: la lista y el arreglo de `recorrer` guardan
referencias a los mismos objetos `Muestra`, que son inmutables.

### 4. Impacto en el sistema: cargar el dataset

`Dataset` inserta una a una las muestras de cada partición. La inserción número
*k* (con k−1 muestras ya guardadas) cuesta k−1 comparaciones, así que cargar n
muestras cuesta:

```
0 + 1 + 2 + ... + (n-1)  =  n(n-1)/2   comparaciones   ->   O(n²)
```

Con los tamaños reales del subconjunto MASSIVE incluido:

| Partición | Muestras (n) | Comparaciones al cargar: n(n−1)/2 |
|---|---|---|
| `train.csv` | 960 | 460 320 |
| `valid.csv` | 191 | 18 145 |
| `test.csv` | 280 | 39 060 |

Son cantidades pequeñas para un computador, por lo que la carga no es un
problema con este tamaño. Pero el crecimiento es **cuadrático**: si el dataset
tuviera 10 veces más muestras, la carga costaría unas 100 veces más. Duplicar n
multiplica el costo de la carga por 4.

### 5. Comparación con otras alternativas (para la discusión)

| Alternativa | `insertar` con ID único | `buscar` por ID | Comentario |
|---|---|---|---|
| Lista enlazada (esta) | O(n) | O(n) | Sin reasignaciones de memoria; el costo está en comprobar la unicidad. |
| Arreglo dinámico | O(n) | O(n) | Agregar al final es O(1) amortizado, pero la comprobación de ID repetido sigue siendo O(n); además requiere copiar al crecer. |
| Tabla hash (no evaluada) | O(1) promedio | O(1) promedio | Sería más rápida, pero no es una de las estructuras del curso y no conserva el orden de inserción por sí sola. |

La lista enlazada es una elección razonable aquí porque el repositorio se usa
sobre todo para **cargar y recorrer** (operaciones que se hacen pocas veces y
en bloque), no para búsquedas repetidas por ID. Las búsquedas frecuentes del
sistema se hacen sobre los resultados de inferencia, que se indexan en el ABB
y el AVL.

### 6. Resumen para `complejidad.md`

```
insertar: O(n)    buscar: O(n)    eliminar: O(n)
cantidad: O(1)    estaVacio: O(1) recorrer: Θ(n)
Espacio: Θ(n)
Carga completa de n muestras: O(n²)
```
