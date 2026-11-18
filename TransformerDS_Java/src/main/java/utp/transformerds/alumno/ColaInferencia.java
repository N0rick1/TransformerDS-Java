package utp.transformerds.alumno;

import utp.transformerds.ds.Estructuras;
import utp.transformerds.ds.Solicitud;

public final class ColaInferencia implements Estructuras.Cola {
    // TODO: implementa FIFO con nodos y referencias al frente y al final.
    public void encolar(Solicitud solicitud) { throw pendiente(); }
    public Solicitud frente() { throw pendiente(); }
    public Solicitud desencolar() { throw pendiente(); }
    public int cantidad() { throw pendiente(); }

    private static UnsupportedOperationException pendiente() {
        return new UnsupportedOperationException("Completa ColaInferencia.java");
    }
}
