
package utp.transformerds.alumno;

import utp.transformerds.ds.Estructuras;
import utp.transformerds.ds.Resultado;

public final class PilaHistorial implements Estructuras.Pila {

    private static class Nodo {
        Resultado resultado;
        Nodo siguiente;

        Nodo(Resultado resultado) {
            this.resultado = resultado;
        }
    }

    private Nodo cima;
    private int total;

    @Override
    public void apilar(Resultado resultado) {
        java.util.Objects.requireNonNull(resultado);

        Nodo nuevo = new Nodo(resultado);
        nuevo.siguiente = cima;
        cima = nuevo;
        total++;
    }

    @Override
    public Resultado cima() {
        if (cima == null) {
            return null;
        }

        return cima.resultado;
    }

    @Override
    public Resultado desapilar() {
        if (cima == null) {
            return null;
        }

        Resultado resultado = cima.resultado;
        cima = cima.siguiente;
        total--;

        return resultado;
    }

    @Override
    public int cantidad() {
        return total;
    }
}
