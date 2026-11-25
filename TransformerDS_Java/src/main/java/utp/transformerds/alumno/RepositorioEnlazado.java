
package utp.transformerds.alumno;

import utp.transformerds.data.Muestra;
import utp.transformerds.ds.Estructuras;

public final class RepositorioEnlazado implements Estructuras.Repositorio {

    private static class Nodo {
        Muestra muestra;
        Nodo siguiente;

        Nodo(Muestra muestra) {
            this.muestra = muestra;
            this.siguiente = null;
        }
    }

    private Nodo cabeza;
    private Nodo cola;
    private int total;

    @Override
    public boolean insertar(Muestra muestra) {
        if (muestra == null || buscar(muestra.id()) != null) {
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

        total++;
        return true;
    }

    @Override
    public Muestra buscar(String id) {
        Nodo actual = cabeza;

        while (actual != null) {
            if (actual.muestra.id().equals(id)) {
                return actual.muestra;
            }

            actual = actual.siguiente;
        }

        return null;
    }

    @Override
    public boolean eliminar(String id) {
        Nodo actual = cabeza;
        Nodo anterior = null;

        while (actual != null) {
            if (actual.muestra.id().equals(id)) {

                if (anterior == null) {
                    cabeza = actual.siguiente;
                } else {
                    anterior.siguiente = actual.siguiente;
                }

                if (actual == cola) {
                    cola = anterior;
                }

                total--;
                return true;
            }

            anterior = actual;
            actual = actual.siguiente;
        }

        return false;
    }

    @Override
    public int cantidad() {
        return total;
    }

    @Override
    public Muestra[] recorrer() {
        Muestra[] muestras = new Muestra[total];
        Nodo actual = cabeza;
        int i = 0;

        while (actual != null) {
            muestras[i] = actual.muestra;
            actual = actual.siguiente;
            i++;
        }

        return muestras;
    }
}
