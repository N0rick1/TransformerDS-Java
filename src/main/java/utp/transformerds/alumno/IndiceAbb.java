package utp.transformerds.alumno;

import java.util.Objects;
import utp.transformerds.ds.Estructuras;
import utp.transformerds.ds.Resultado;

/**
 * Índice ABB (árbol binario de búsqueda) por ID de resultado.
 *
 * <p>Invariantes: IDs únicos; en cada nodo, todo el subárbol izquierdo tiene IDs menores y todo
 * el derecho IDs mayores; {@code cantidad} es igual al número de nodos alcanzables desde la raíz.
 * La altura se cuenta en nodos: árbol vacío = 0, hoja = 1.
 *
 * <p>Costos (h = altura, n = cantidad): insertar, buscar y eliminar son O(h); enOrden y altura
 * son O(n). Sin balanceo, h va de log2(n) (caso balanceado) hasta n (IDs ascendentes). Todas las
 * operaciones son iterativas para que un árbol degenerado no desborde la pila de llamadas.
 */
public final class IndiceAbb implements Estructuras.Indice {

    private static final class Nodo {
        long id;
        Resultado valor;
        Nodo izq;
        Nodo der;

        Nodo(Resultado valor) {
            this.valor = valor;
            this.id = valor.id();
        }
    }

    private Nodo raiz;
    private int cantidad;

    @Override
    public boolean insertar(Resultado resultado) {
        Objects.requireNonNull(resultado);
        Nodo nuevo = new Nodo(resultado);
        if (raiz == null) {
            raiz = nuevo;
            cantidad++;
            return true;
        }
        Nodo actual = raiz;
        while (true) {
            if (nuevo.id == actual.id) {
                return false; // duplicado: se conserva el resultado original
            }
            if (nuevo.id < actual.id) {
                if (actual.izq == null) {
                    actual.izq = nuevo;
                    break;
                }
                actual = actual.izq;
            } else {
                if (actual.der == null) {
                    actual.der = nuevo;
                    break;
                }
                actual = actual.der;
            }
        }
        cantidad++;
        return true;
    }

    @Override
    public Resultado buscar(long id) {
        Nodo actual = raiz;
        while (actual != null) {
            if (id == actual.id) {
                return actual.valor;
            }
            actual = id < actual.id ? actual.izq : actual.der;
        }
        return null;
    }

    /**
     * Casos: hoja, un hijo o dos hijos. Con dos hijos se copia en el nodo el contenido de su
     * sucesor inorden (el menor ID del subárbol derecho) y se retira físicamente ese sucesor,
     * que por construcción no tiene hijo izquierdo.
     */
    @Override
    public boolean eliminar(long id) {
        Nodo padre = null;
        Nodo actual = raiz;
        while (actual != null && actual.id != id) {
            padre = actual;
            actual = id < actual.id ? actual.izq : actual.der;
        }
        if (actual == null) {
            return false;
        }
        if (actual.izq != null && actual.der != null) {
            Nodo padreSucesor = actual;
            Nodo sucesor = actual.der;
            while (sucesor.izq != null) {
                padreSucesor = sucesor;
                sucesor = sucesor.izq;
            }
            actual.id = sucesor.id;
            actual.valor = sucesor.valor;
            padre = padreSucesor;
            actual = sucesor; // ahora se retira el sucesor, que tiene a lo sumo un hijo
        }
        Nodo hijo = actual.izq != null ? actual.izq : actual.der;
        if (padre == null) {
            raiz = hijo;
        } else if (padre.izq == actual) {
            padre.izq = hijo;
        } else {
            padre.der = hijo;
        }
        cantidad--;
        return true;
    }

    /** Recorrido inorden con pila propia: devuelve los resultados con IDs ascendentes. */
    @Override
    public Resultado[] enOrden() {
        Resultado[] salida = new Resultado[cantidad];
        Nodo[] pila = new Nodo[16];
        int tope = 0;
        int escritos = 0;
        Nodo actual = raiz;
        while (actual != null || tope > 0) {
            while (actual != null) {
                if (tope == pila.length) {
                    pila = java.util.Arrays.copyOf(pila, tope * 2);
                }
                pila[tope++] = actual;
                actual = actual.izq;
            }
            actual = pila[--tope];
            pila[tope] = null;
            salida[escritos++] = actual.valor;
            actual = actual.der;
        }
        return salida;
    }

    @Override
    public int cantidad() {
        return cantidad;
    }

    /** Altura en nodos, calculada por niveles con una cola de arreglo. */
    @Override
    public int altura() {
        if (raiz == null) {
            return 0;
        }
        Nodo[] cola = new Nodo[cantidad];
        int inicio = 0;
        int fin = 0;
        cola[fin++] = raiz;
        int niveles = 0;
        while (inicio < fin) {
            int ancho = fin - inicio;
            for (int i = 0; i < ancho; i++) {
                Nodo nodo = cola[inicio++];
                if (nodo.izq != null) {
                    cola[fin++] = nodo.izq;
                }
                if (nodo.der != null) {
                    cola[fin++] = nodo.der;
                }
            }
            niveles++;
        }
        return niveles;
    }
}
