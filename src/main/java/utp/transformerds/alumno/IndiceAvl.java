package utp.transformerds.alumno;

import utp.transformerds.ds.Estructuras;
import utp.transformerds.ds.Resultado;

/**
 * Índice AVL por ID de resultado.
 * Invariantes: orden de ABB (menores a la izquierda, mayores a la derecha), IDs únicos,
 * altura de cada nodo = 1 + max(alturas de hijos) y |balance| <= 1 en todos los nodos.
 * La altura se cuenta en nodos: árbol vacío = 0, hoja = 1.
 */
public final class IndiceAvl implements Estructuras.Indice {

    private static final class Nodo {
        final long id;
        Resultado valor;
        Nodo izq;
        Nodo der;
        int altura = 1;

        Nodo(Resultado valor) {
            this.valor = valor;
            this.id = valor.id();
        }
    }

    private Nodo raiz;
    private int cantidad;
    // Bandera de apoyo para saber si la última operación recursiva cambió el árbol.
    private boolean cambio;

    @Override
    public boolean insertar(Resultado resultado) {
        cambio = false;
        raiz = insertar(raiz, resultado);
        if (cambio) {
            cantidad++;
        }
        return cambio;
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

    @Override
    public boolean eliminar(long id) {
        cambio = false;
        raiz = eliminar(raiz, id);
        if (cambio) {
            cantidad--;
        }
        return cambio;
    }

    @Override
    public Resultado[] enOrden() {
        Resultado[] salida = new Resultado[cantidad];
        llenar(raiz, salida, 0);
        return salida;
    }

    @Override
    public int cantidad() {
        return cantidad;
    }

    @Override
    public int altura() {
        return altura(raiz);
    }

    // ---------- inserción ----------

    private Nodo insertar(Nodo nodo, Resultado resultado) {
        if (nodo == null) {
            cambio = true;
            return new Nodo(resultado);
        }
        long id = resultado.id();
        if (id < nodo.id) {
            nodo.izq = insertar(nodo.izq, resultado);
        } else if (id > nodo.id) {
            nodo.der = insertar(nodo.der, resultado);
        } else {
            return nodo; // duplicado: se conserva el resultado original
        }
        return rebalancear(nodo);
    }

    // ---------- eliminación ----------

    private Nodo eliminar(Nodo nodo, long id) {
        if (nodo == null) {
            return null;
        }
        if (id < nodo.id) {
            nodo.izq = eliminar(nodo.izq, id);
        } else if (id > nodo.id) {
            nodo.der = eliminar(nodo.der, id);
        } else {
            cambio = true;
            if (nodo.izq == null) {
                return nodo.der;
            }
            if (nodo.der == null) {
                return nodo.izq;
            }
            // Dos hijos: el sucesor (mínimo del subárbol derecho) ocupa el lugar del nodo.
            Nodo sucesor = nodo.der;
            while (sucesor.izq != null) {
                sucesor = sucesor.izq;
            }
            sucesor.der = quitarMinimo(nodo.der);
            sucesor.izq = nodo.izq;
            nodo = sucesor;
        }
        return rebalancear(nodo);
    }

    private Nodo quitarMinimo(Nodo nodo) {
        if (nodo.izq == null) {
            return nodo.der;
        }
        nodo.izq = quitarMinimo(nodo.izq);
        return rebalancear(nodo);
    }

    // ---------- balance y rotaciones ----------

    private static int altura(Nodo nodo) {
        return nodo == null ? 0 : nodo.altura;
    }

    private static void actualizar(Nodo nodo) {
        nodo.altura = 1 + Math.max(altura(nodo.izq), altura(nodo.der));
    }

    private static int balance(Nodo nodo) {
        return altura(nodo.izq) - altura(nodo.der);
    }

    private static Nodo rebalancear(Nodo nodo) {
        actualizar(nodo);
        int b = balance(nodo);
        if (b > 1) {
            if (balance(nodo.izq) < 0) {          // caso LR
                nodo.izq = rotarIzquierda(nodo.izq);
            }
            return rotarDerecha(nodo);             // caso LL (o segundo paso de LR)
        }
        if (b < -1) {
            if (balance(nodo.der) > 0) {          // caso RL
                nodo.der = rotarDerecha(nodo.der);
            }
            return rotarIzquierda(nodo);           // caso RR (o segundo paso de RL)
        }
        return nodo;
    }

    private static Nodo rotarDerecha(Nodo y) {
        Nodo x = y.izq;
        y.izq = x.der;
        x.der = y;
        actualizar(y);
        actualizar(x);
        return x;
    }

    private static Nodo rotarIzquierda(Nodo x) {
        Nodo y = x.der;
        x.der = y.izq;
        y.izq = x;
        actualizar(x);
        actualizar(y);
        return y;
    }

    // ---------- recorrido ----------

    private static int llenar(Nodo nodo, Resultado[] salida, int pos) {
        if (nodo == null) {
            return pos;
        }
        pos = llenar(nodo.izq, salida, pos);
        salida[pos++] = nodo.valor;
        return llenar(nodo.der, salida, pos);
    }
}
