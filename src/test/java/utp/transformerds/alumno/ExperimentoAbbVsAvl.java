package utp.transformerds.alumno;

import java.util.Random;
import utp.transformerds.ds.Estructuras;
import utp.transformerds.ds.Resultado;
import utp.transformerds.ds.Solicitud;

/**
 * Experimento ABB vs AVL: compara la altura de IndiceAbb e IndiceAvl al insertar los mismos IDs.
 * Caso 1: IDs ascendentes (el ABB se degenera en lista). Caso 2: IDs en orden aleatorio (control).
 * Uso (desde la raíz, después de java Compilar.java y java CorrerPruebas.java):
 *   java -cp transformer-ds.jar:target/test-clases utp.transformerds.alumno.ExperimentoAbbVsAvl
 * (en Windows el separador del classpath es ; en lugar de :)
 */
public final class ExperimentoAbbVsAvl {

    private static Resultado resultado(long id) {
        return new Resultado(new Solicitud(id, "t" + id), new String[] {"clima"}, new double[] {1}, new String[] {"clima"});
    }

    private static void cargar(Estructuras.Indice indice, long[] ids) {
        for (long id : ids) {
            indice.insertar(resultado(id));
        }
    }

    private static long tiempoBuscarUs(Estructuras.Indice indice, long[] ids) {
        long inicio = System.nanoTime();
        for (long id : ids) {
            if (indice.buscar(id) == null) {
                throw new IllegalStateException("No se encontró el ID " + id);
            }
        }
        return (System.nanoTime() - inicio) / 1000;
    }

    private static void comparar(String titulo, long[] ids) {
        int n = ids.length;
        var abb = new IndiceAbb();
        var avl = new IndiceAvl();
        cargar(abb, ids);
        cargar(avl, ids);
        int minimo = 32 - Integer.numberOfLeadingZeros(n);
        double tope = 1.44 * Math.log(n + 2) / Math.log(2);
        System.out.printf("%s | n=%d | altura ABB=%d | altura AVL=%d | minimo=%d | tope AVL=%.1f | buscar todos: ABB=%d us, AVL=%d us%n",
                titulo, n, abb.altura(), avl.altura(), minimo, tope, tiempoBuscarUs(abb, ids), tiempoBuscarUs(avl, ids));
    }

    public static void main(String[] args) {
        System.out.println("== IDs ascendentes (caso real del proyecto: 1, 2, 3, ...) ==");
        for (int n : new int[] {10, 100, 1000, 5000}) {
            long[] ids = new long[n];
            for (int i = 0; i < n; i++) {
                ids[i] = i + 1;
            }
            comparar("ascendente", ids);
        }
        System.out.println("== IDs en orden aleatorio (control) ==");
        for (int n : new int[] {10, 100, 1000, 5000}) {
            long[] ids = new long[n];
            for (int i = 0; i < n; i++) {
                ids[i] = i + 1;
            }
            Random azar = new Random(42);
            for (int i = n - 1; i > 0; i--) {
                int j = azar.nextInt(i + 1);
                long t = ids[i];
                ids[i] = ids[j];
                ids[j] = t;
            }
            comparar("aleatorio ", ids);
        }
    }
}
