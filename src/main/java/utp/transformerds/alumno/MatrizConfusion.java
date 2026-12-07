
package utp.transformerds.alumno;

import utp.transformerds.ds.Estructuras;

public final class MatrizConfusion implements Estructuras.Matriz {

    private final int[][] celdas;
    private final boolean multi;

    public MatrizConfusion(int clases, boolean multi) {
        this.celdas = new int[clases][multi ? 4 : clases];
        this.multi = multi;
    }

    @Override
    public void registrar(int[] reales, int[] predichas) {

        // Modo simple
        if (!multi) {
            celdas[reales[0]][predichas[0]]++;
            return;
        }

        // Modo multietiqueta
        boolean[] real = new boolean[celdas.length];
        boolean[] predicha = new boolean[celdas.length];

        for (int indice : reales) {
            real[indice] = true;
        }

        for (int indice : predichas) {
            predicha[indice] = true;
        }

        for (int i = 0; i < celdas.length; i++) {
            if (!real[i] && !predicha[i]) {
                celdas[i][0]++;
            } else if (!real[i] && predicha[i]) {
                celdas[i][1]++;
            } else if (real[i] && !predicha[i]) {
                celdas[i][2]++;
            } else {
                celdas[i][3]++;
            }
        }
    }

    @Override
    public int[][] copia() {
        int[][] resultado = new int[celdas.length][];

        for (int i = 0; i < celdas.length; i++) {
            resultado[i] = new int[celdas[i].length];

            for (int j = 0; j < celdas[i].length; j++) {
                resultado[i][j] = celdas[i][j];
            }
        }

        return resultado;
    }
}
