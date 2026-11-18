package utp.transformerds.alumno;

import utp.transformerds.ds.Estructuras;
import utp.transformerds.ds.Resultado;

public final class IndiceAvl implements Estructuras.Indice {
    // TODO: implementa nodos por ID, búsqueda, inserción, borrado y recorrido inorden.
    // Mantén las alturas y restaura el balance tras insertar y eliminar.
    public boolean insertar(Resultado resultado) { throw pendiente(); }
    public Resultado buscar(long id) { throw pendiente(); }
    public boolean eliminar(long id) { throw pendiente(); }
    public Resultado[] enOrden() { throw pendiente(); }
    public int cantidad() { throw pendiente(); }
    public int altura() { throw pendiente(); }

    private static UnsupportedOperationException pendiente() {
        return new UnsupportedOperationException("Completa IndiceAvl.java");
    }
}
