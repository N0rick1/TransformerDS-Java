package utp.transformerds.alumno;

import utp.transformerds.ds.Estructuras;
import utp.transformerds.ds.Resultado;

public final class PilaHistorial implements Estructuras.Pila {
    // TODO: implementa LIFO con nodos y una referencia a la cima.
    public void apilar(Resultado resultado) { throw pendiente(); }
    public Resultado cima() { throw pendiente(); }
    public Resultado desapilar() { throw pendiente(); }
    public int cantidad() { throw pendiente(); }

    private static UnsupportedOperationException pendiente() {
        return new UnsupportedOperationException("Completa PilaHistorial.java");
    }
}
