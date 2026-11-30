# TAD formal: RepositorioMuestras

> Implementación: `RepositorioEnlazado` (lista enlazada simple con `cabeza`, `cola` y contador)

## 1. Notación

El estado abstracto del repositorio es una **secuencia** de muestras:

```
R = <m1, m2, ..., mn>        con n >= 0
```

Funciones auxiliares (solo para especificar, no son operaciones del TAD):

```
existe(R, id)  <=>  existe i en 1..n tal que mi.id = id
obtener(R, id) =    la muestra mi tal que mi.id = id        (definida si existe(R, id))
quitar(R, id)  =    R sin la muestra con ese id, conservando el orden de las demás
R + m          =    <m1, ..., mn, m>                        (m agregada al final)
```

Una variable con apóstrofe (`R'`, `cantidad'`) indica el valor **después** de
ejecutar la operación. Las comparaciones de IDs son por valor (`equals`) y
distinguen mayúsculas y minúsculas.

## 2. Estado concreto (implementación)

```
cabeza   : Nodo | null      primer nodo de la lista
cola     : Nodo | null      último nodo de la lista
tamano   : entero           contador de muestras
Nodo     = (muestra: Muestra, siguiente: Nodo | null)
```

## 3. Invariantes

Se cumplen **antes y después** de cada operación.

| # | Invariante | Significado |
|---|---|---|
| I1 | `cantidad >= 0` | El tamaño nunca es negativo. |
| I2 | Para todo `i ≠ j`: `mi.id ≠ mj.id` | Los IDs son únicos. |
| I3 | `cantidad` = número de nodos alcanzables desde `cabeza` siguiendo `siguiente` | El contador coincide con la lista real. |
| I4 | `cantidad = 0  <=>  cabeza = null  y  cola = null` | La lista vacía tiene ambos extremos nulos. |
| I5 | Si `cantidad > 0`: `cola` es el último nodo alcanzable desde `cabeza` y `cola.siguiente = null` | `cola` apunta realmente al final. |
| I6 | El orden de los nodos desde `cabeza` es el orden de inserción | Eliminar no reordena las demás muestras. |

## 4. Especificación de las operaciones

Todas las operaciones son **totales** sobre entradas válidas (no nulas): un ID
repetido al insertar o un ID ausente al buscar o eliminar no son errores, son
casos con resultado definido.

### Constructor

```
RepositorioEnlazado()
Pre:   ninguna
Post:  R' = <>   y   cantidad' = 0   y   cabeza' = null   y   cola' = null
```

### insertar

```
boolean insertar(Muestra m)
Pre:   m != null
Caso A (el ID es nuevo, es decir, no existe(R, m.id)):
  Post: R' = R + m
        cantidad' = cantidad + 1
        existe(R', m.id)
        cola'.muestra = m
        resultado = true
Caso B (el ID ya existe, es decir, existe(R, m.id)):
  Post: R' = R   y   cantidad' = cantidad
        resultado = false
```

> Nota de diseño: el esquema de la consigna plantea "no existe m.id" como
> precondición. Aquí se trata como el **caso A** y el ID repetido como el
> **caso B**, de modo que la operación nunca falla: devuelve `false` y deja
> el estado intacto. Es el comportamiento que exige el contrato del proyecto.

### buscar

```
Muestra buscar(String id)
Pre:   id != null
Post:  R' = R                                   (no modifica el estado)
       si existe(R, id):  resultado = obtener(R, id)
       si no:             resultado = null
```

### eliminar

```
boolean eliminar(String id)
Pre:   id != null
Caso A (existe(R, id)):
  Post: R' = quitar(R, id)
        cantidad' = cantidad - 1
        no existe(R', id)
        resultado = true
Caso B (no existe(R, id)):
  Post: R' = R   y   cantidad' = cantidad
        resultado = false
```

Casos de borde que la implementación debe resolver (y que se prueban):

| Posición eliminada | Efecto sobre los extremos |
|---|---|
| Primera (con más de un elemento) | `cabeza' = cabeza.siguiente`; `cola` no cambia |
| Intermedia | El nodo anterior salta al eliminado; los extremos no cambian |
| Última (con más de un elemento) | `cola'` pasa a ser el nodo anterior |
| Única (`cantidad = 1`) | `cabeza' = null` y `cola' = null` (se cumple I4) |

### cantidad

```
int cantidad()
Pre:   ninguna
Post:  R' = R   y   resultado = n = |R|
```

### estaVacio

```
boolean estaVacio()
Pre:   ninguna
Post:  R' = R   y   resultado = (cantidad() = 0)
```

### recorrer

```
Muestra[] recorrer()
Pre:   ninguna
Post:  R' = R                                    (no modifica el estado)
       resultado es un arreglo NUEVO de longitud n
       resultado[i-1] = mi   para i en 1..n      (orden de inserción)
       modificar resultado no altera R
```

## 5. Ecuaciones útiles (razonamiento)

Sea `vacio` el repositorio recién creado, y `m` una muestra con ID `x`:

```
cantidad(vacio) = 0
estaVacio(vacio) = verdadero
buscar(vacio, x) = null
eliminar(vacio, x) = falso
recorrer(vacio) = <>

si no existe(R, x):   buscar(insertar(R, m), x) = m
si no existe(R, x):   cantidad(insertar(R, m)) = cantidad(R) + 1
si existe(R, x):      insertar(R, m) deja R sin cambios
si existe(R, x):      existe(eliminar(R, x), x) = falso
si no existe(R, x):   eliminar(insertar(R, m), x) deja R igual que antes de insertar
```

## 6. Trazabilidad: invariantes y operaciones frente a las pruebas

Las pruebas propias están en
`src/test/java/utp/transformerds/alumno/PruebasRepositorio.java`.

| Se verifica | Prueba |
|---|---|
| Estado inicial y operaciones sobre repositorio vacío (I1, I4) | `listaVacia` |
| Orden de inserción (I6), `buscar` y `cantidad` | `insertarYOrden` |
| IDs únicos (I2), `insertar` caso B | `idDuplicado` |
| `eliminar` caso A en primera y media posición, caso B | `eliminarPrimeroYMedio` |
| `cola` correcta tras eliminar el último (I5) | `eliminarUltimoYLuegoInsertar` |
| Lista que vuelve a quedar vacía (I4) y se reutiliza | `eliminarUnicoYReutilizar` |

Además, las pruebas de contrato del curso se ejecutan con
`java -jar transformer-ds.jar verificar --solo repo`.
