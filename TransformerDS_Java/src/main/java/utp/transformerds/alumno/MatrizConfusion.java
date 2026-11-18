package utp.transformerds.alumno;

import utp.transformerds.ds.Estructuras;

public final class MatrizConfusion implements Estructuras.Matriz {
    private final int[][] celdas;
    private final boolean multi;

    public MatrizConfusion(int clases, boolean multi) {
        this.celdas = new int[clases][multi ? 4 : clases];
        this.multi = multi;
    }

    // TODO: acumula recuentos y devuelve una copia profunda cuando se consulta la matriz.
    public void registrar(int[] reales, int[] predichas) { throw pendiente(); }
    public int[][] copia() { throw pendiente(); }

    private static UnsupportedOperationException pendiente() {
        return new UnsupportedOperationException("Completa MatrizConfusion.java");
    }
}
