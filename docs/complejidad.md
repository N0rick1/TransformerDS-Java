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
| | altura | O(n) o O(1) | Depende de si se calcula o se guarda |
| `IndiceAvl` | insertar / buscar / eliminar | **O(log n)** | h ≤ 1.44·log₂(n+2), siempre |
| | rotación simple o doble | O(1) | Cambio de un número fijo de punteros y alturas |
| | enOrden | O(n) | Una visita por nodo |
| | altura / cantidad | O(1) | Altura guardada en la raíz y contador |

## Por qué el AVL es O(log n)

- Un AVL con altura h tiene al menos N(h) = N(h-1) + N(h-2) + 1 nodos (parecido a Fibonacci), de modo que n crece exponencialmente con h y por tanto **h ≤ 1.44·log₂(n+2)**.
- Una inserción baja como máximo h niveles y, al volver, hace como mucho **una** rotación (simple o doble) para restaurar el balance.
- Una eliminación puede necesitar una rotación por nivel al subir, es decir O(h) = O(log n) rotaciones en el peor caso. Con el sucesor el costo total sigue siendo O(log n).
- Espacio: O(n) nodos, cada uno con un entero extra para la altura. La recursión usa O(h) = O(log n) de pila.

## Experimento: ABB vs AVL con IDs ascendentes

Código: `src/test/java/ExperimentoAbbVsAvl.java`. Se insertan los IDs 1..n en orden ascendente.

| n | altura ABB | altura AVL | ⌈log₂(n+1)⌉ (mínimo posible) |
|---|---|---|---|
| 10 | 10 | 4 | 4 |
| 100 | 100 | 7 | 7 |
| 1000 | 1000 | 10 | 10 |
| 10000 | 10000 | 14 | 14 |

- Con IDs ascendentes el ABB se degenera en una lista: altura = n, y buscar cuesta O(n).
- El AVL queda con la altura mínima posible en estos casos (árbol casi completo).
- Buscar los 5000 IDs en el ABB degenerado hizo 12 502 500 comparaciones (n(n+1)/2), frente a unas 5000·log₂(5000) ≈ 60 000 en el AVL (medido en un equipo concreto: ~30 ms contra ~2 ms; el tiempo varía según la máquina).
- Los IDs de la aplicación son consecutivos y crecientes (1, 2, 3…), así que **este es el caso real del proyecto**, no un caso artificial.
- Nota práctica: el ABB degenerado con n muy grande puede agotar la pila si el código es recursivo (StackOverflowError); el AVL no tiene ese problema.

## Relación con el número de clases K

El costo de la inferencia por solicitud depende de K (cabezas de clasificación, matriz de confusión), pero los índices ABB/AVL, la cola y la pila **no dependen de K**: guardan un `Resultado` por solicitud. K solo aparece en `ArregloEtiquetas.codificar` y en `MatrizConfusion` (O(K) por registro en modo multi, O(K²) de memoria en modo simple).
