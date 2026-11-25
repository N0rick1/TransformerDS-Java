
package utp.transformerds.alumno;

import utp.transformerds.ds.Estructuras;
import utp.transformerds.ds.Solicitud;

public final class ColaInferencia implements Estructuras.Cola {

    private static class Nodo {
        Solicitud solicitud;
        Nodo siguiente;

        Nodo(Solicitud solicitud) {
            this.solicitud = solicitud;
        }
    }

    private Nodo frente;
    private Nodo fin;
    private int total;

    @Override
    public void encolar(Solicitud solicitud) {
        java.util.Objects.requireNonNull(solicitud);

        Nodo nuevo = new Nodo(solicitud);

        if (frente == null) {
            frente = nuevo;
            fin = nuevo;
        } else {
            fin.siguiente = nuevo;
            fin = nuevo;
        }

        total++;
    }

    @Override
    public Solicitud frente() {
        if (frente == null) {
            return null;
        }

        return frente.solicitud;
    }

    @Override
    public Solicitud desencolar() {
        if (frente == null) {
            return null;
        }

        Solicitud solicitud = frente.solicitud;
        frente = frente.siguiente;
        total--;

        if (frente == null) {
            fin = null;
        }

        return solicitud;
    }

    @Override
    public int cantidad() {
        return total;
    }
}
