package utp.transformerds.alumno;

import utp.transformerds.data.Muestra;
import utp.transformerds.ds.Estructuras;

public final class RepositorioEnlazado implements Estructuras.Repositorio {

    private static final class Nodo {
        final Muestra muestra;
        Nodo siguiente;

        Nodo(Muestra muestra) {
            this.muestra = muestra;
        }
    }

    private Nodo cabeza;
    private Nodo cola;
    private int tamano;
    public int cantidad() {
        return tamano;
    }

    public boolean insertar(Muestra muestra) {
        if (buscarNodo(muestra.id()) != null) {
            return false;
        }
        Nodo nuevo = new Nodo(muestra);
        if (cabeza == null) {
            cabeza = nuevo;
            cola = nuevo;
        } else {
            cola.siguiente = nuevo;
            cola = nuevo;
        }
        tamano++;
        return true;
    }

    private Nodo buscarNodo(String id) {
        for (Nodo actual = cabeza; actual != null; actual = actual.siguiente) {
            if (actual.muestra.id().equals(id)) {
                return actual;
            }
        }
        return null;
    }

    public Muestra buscar(String id) {
        Nodo nodo = buscarNodo(id);
        return nodo == null ? null : nodo.muestra;
    }

    public boolean eliminar(String id) {
        Nodo anterior = null;
        Nodo actual = cabeza;
        while (actual != null && !actual.muestra.id().equals(id)) {
            anterior = actual;
            actual = actual.siguiente;
        }
        if (actual == null) {
            return false;
        }
        if (anterior == null) {
            cabeza = actual.siguiente;
        } else {
            anterior.siguiente = actual.siguiente;
        }
        if (actual == cola) {
            cola = anterior;
        }
        tamano--;
        return true;
    }

    public Muestra[] recorrer() {
        Muestra[] copia = new Muestra[tamano];
        int i = 0;
        for (Nodo actual = cabeza; actual != null; actual = actual.siguiente) {
            copia[i++] = actual.muestra;
        }
        return copia;
    }

    private static UnsupportedOperationException pendiente() {
        return new UnsupportedOperationException("Completa RepositorioEnlazado.java");
    }
}