# Complejidad de las estructuras (Big O)

Notación: **n** = elementos almacenados, **h** = altura del árbol (en nodos), **K** = número de clases.
Los costos son del peor caso salvo que se indique otra cosa.

## Tabla consolidada

| Estructura | Operación | Costo | Justificación |
|---|---|---|---|
| `RepositorioEnlazado` (lista con cabeza y cola) | insertar (al final, ID nuevo) | O(n) | Hay que comprobar que el ID no exista recorriendo la lista; el enlace en la cola es O(1) |
| | buscar / eliminar por ID | O(n) | Recorrido secuencial; borrar solo reenlaza (O(1)) una vez hallado el nodo |
| | recorrer | O(n) | Copia a un arreglo nuevo |
| | cantidad / estaVacio | O(1) | Contador |
| `ColaInferencia` | encolar / frente / desencolar / cantidad | O(1) | Punteros a frente y final |
| `PilaHistorial` | apilar / cima / desapilar / cantidad | O(1) | Solo se toca la cima |
| `ArregloEtiquetas` | codificar | O(m·K) | m etiquetas; cada una se busca linealmente en las K clases (más la detección de repetidas) |
| `MatrizConfusion` | registrar (simple) | O(1) | Un incremento |
| | registrar (multi) | O(K) | Se actualizan las 4 columnas de cada una de las K clases |
| | copia | O(K²) simple, O(K) multi | Copia profunda de K×K o K×4 |
| `IndiceAbb` | insertar / buscar / eliminar | O(h) | h = O(log n) si está balanceado, **O(n) en el peor caso** (IDs ascendentes) |
| | enOrden | O(n) | Visita cada nodo una vez |
| | altura | **O(n)** | No se guarda: se calcula recorriendo todos los nodos por niveles (O(n) tiempo y espacio) |
| `IndiceAvl` | insertar / buscar / eliminar | **O(log n)** | h ≤ 1.44·log₂(n+2), siempre |
| | rotación simple o doble | O(1) | Cambio de un número fijo de punteros y alturas |
| | enOrden | O(n) | Una visita por nodo |
| | altura / cantidad | O(1) | Altura guardada en la raíz y contador |

## Por qué el AVL es O(log n)

- Un AVL con altura h tiene al menos N(h) = N(h-1) + N(h-2) + 1 nodos (parecido a Fibonacci), de modo que n crece exponencialmente con h y por tanto **h ≤ 1.44·log₂(n+2)**.
- Una inserción baja como máximo h niveles y, al volver, hace como mucho **una** rotación (simple o doble) para restaurar el balance.
- Una eliminación puede necesitar una rotación por nivel al subir, es decir O(h) = O(log n) rotaciones en el peor caso. Con el sucesor el costo total sigue siendo O(log n).
- Espacio: O(n) nodos, cada uno con un entero extra para la altura. La recursión usa O(h) = O(log n) de pila.

## Experimento: ABB vs AVL

Código: `src/test/java/utp/transformerds/alumno/ExperimentoAbbVsAvl.java`. Usa las clases reales `IndiceAbb` (Persona 3) e `IndiceAvl` (Persona 4) y les inserta los mismos IDs.

**Caso 1: IDs ascendentes (1, 2, 3, …), que es el caso real del proyecto.**

| n | altura ABB | altura AVL | mínimo posible ⌈log₂(n+1)⌉ |
|---|---|---|---|
| 10 | 10 | 4 | 4 |
| 100 | 100 | 7 | 7 |
| 1000 | 1000 | 10 | 10 |
| 5000 | 5000 | 13 | 13 |

**Caso 2: IDs en orden aleatorio (control, semilla 42).**

| n | altura ABB | altura AVL | mínimo posible |
|---|---|---|---|
| 10 | 5 | 4 | 4 |
| 100 | 14 | 8 | 7 |
| 1000 | 27 | 12 | 10 |
| 5000 | 26 | 15 | 13 |

- Con IDs ascendentes el ABB se degenera en una lista: altura = n y buscar cuesta O(n). El AVL queda en la altura mínima posible.
- Con IDs aleatorios el ABB se defiende (altura cercana a 2·log₂ n), pero el AVL sigue siendo más bajo y siempre cumple h ≤ 1.44·log₂(n+2).
- Como los IDs de la aplicación son consecutivos y crecientes, el ABB del proyecto trabaja en su peor caso. Por eso el AVL es la estructura adecuada para el índice.
- Los tiempos de búsqueda que imprime el programa (microsegundos) dependen de la máquina y varían entre corridas; la comparación confiable es la de alturas.
- Nota práctica: un ABB degenerado con n muy grande puede agotar la pila si el código es recursivo (`StackOverflowError`); el AVL no tiene ese problema.

Cómo ejecutarlo (desde la raíz, después de `java Compilar.java` y `java CorrerPruebas.java`):

```
java -cp transformer-ds.jar:target/test-clases utp.transformerds.alumno.ExperimentoAbbVsAvl
```

En Windows el separador del classpath es `;` en lugar de `:`.

## Relación con el número de clases K

El costo de la inferencia por solicitud depende de K (cabezas de clasificación, matriz de confusión), pero los índices ABB/AVL, la cola y la pila **no dependen de K**: guardan un `Resultado` por solicitud. K solo aparece en `ArregloEtiquetas.codificar` y en `MatrizConfusion` (O(K) por registro en modo multi, O(K²) de memoria en modo simple).