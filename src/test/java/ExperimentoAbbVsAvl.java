import utp.transformerds.alumno.IndiceAvl;
import utp.transformerds.ds.Estructuras;
import utp.transformerds.ds.Resultado;
import utp.transformerds.ds.Solicitud;

/**
 * Experimento ABB vs AVL con IDs ascendentes.
 * El ABB es una versión mínima propia (solo insertar/altura/buscar) para que el experimento
 * no dependa de IndiceAbb. Cuando IndiceAbb esté listo, cambia a: new utp.transformerds.alumno.IndiceAbb().
 * Ejecutar: java -cp target/clases:target/test-clases ExperimentoAbbVsAvl
 */
public class ExperimentoAbbVsAvl {
    static final class AbbMinimo implements Estructuras.Indice {
        static final class N { long id; Resultado v; N i, d; N(Resultado v) { this.v = v; id = v.id(); } }
        N raiz; int n; long comparaciones;
        public boolean insertar(Resultado r) {
            if (raiz == null) { raiz = new N(r); n++; return true; }
            N a = raiz;
            while (true) {
                if (r.id() == a.id) return false;
                if (r.id() < a.id) { if (a.i == null) { a.i = new N(r); n++; return true; } a = a.i; }
                else { if (a.d == null) { a.d = new N(r); n++; return true; } a = a.d; }
            }
        }
        public Resultado buscar(long id) {
            N a = raiz;
            while (a != null) { comparaciones++; if (id == a.id) return a.v; a = id < a.id ? a.i : a.d; }
            return null;
        }
        public boolean eliminar(long id) { throw new UnsupportedOperationException(); }
        public Resultado[] enOrden() { throw new UnsupportedOperationException(); }
        public int cantidad() { return n; }
        public int altura() { return alt(raiz); }
        static int alt(N x) { return x == null ? 0 : 1 + Math.max(alt(x.i), alt(x.d)); }
    }

    static Resultado res(long id) {
        return new Resultado(new Solicitud(id, "t" + id), new String[]{"clima"}, new double[]{1}, new String[]{"clima"});
    }

    public static void main(String[] args) {
        System.out.println("n | altura ABB | altura AVL | ceil(log2(n+1)) | 1.44*log2(n+2)");
        for (int n : new int[]{10, 100, 1000, 10000}) {
            var abb = new AbbMinimo();
            var avl = new IndiceAvl();
            for (int i = 1; i <= n; i++) { abb.insertar(res(i)); avl.insertar(res(i)); }
            int minimo = 32 - Integer.numberOfLeadingZeros(n);
            double tope = 1.44 * Math.log(n + 2) / Math.log(2);
            System.out.printf("%d | %d | %d | %d | %.1f%n", n, abb.altura(), avl.altura(), minimo, tope);
        }
        int n = 5000;
        var abb = new AbbMinimo(); var avl = new IndiceAvl();
        for (int i = 1; i <= n; i++) { abb.insertar(res(i)); avl.insertar(res(i)); }
        long t0 = System.nanoTime(); for (int i = 1; i <= n; i++) abb.buscar(i); long t1 = System.nanoTime();
        for (int i = 1; i <= n; i++) avl.buscar(i); long t2 = System.nanoTime();
        System.out.printf("Buscar los %d IDs: ABB comparaciones=%d (%d us), AVL tiempo=%d us%n", n, abb.comparaciones, (t1 - t0) / 1000, (t2 - t1) / 1000);
    }
}
