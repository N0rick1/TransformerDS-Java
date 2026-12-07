
package utp.transformerds.alumno;

import utp.transformerds.ds.Estructuras;

public final class ArregloEtiquetas implements Estructuras.Etiquetas {

    @Override
    public int[] codificar(String[] clases, String[] etiquetas) {

        int[] salida = new int[etiquetas.length];
        boolean[] usados = new boolean[clases.length];

        for (int i = 0; i < etiquetas.length; i++) {

            int indice = -1;

            // Buscar la posicion de la etiqueta
            for (int j = 0; j < clases.length; j++) {
                if (java.util.Objects.equals(clases[j], etiquetas[i])) {
                    indice = j;
                }
            }

            // Validar etiquetas desconocidas o repetidas
            if (indice == -1 || usados[indice]) {
                throw new IllegalArgumentException(
                    "Etiqueta desconocida o repetida: " + etiquetas[i]
                );
            }

            salida[i] = indice;
            usados[indice] = true;
        }

        return salida;
    }
}
