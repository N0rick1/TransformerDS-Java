package utp.transformerds.alumno;

import utp.transformerds.ds.Resultado;
import utp.transformerds.ds.Solicitud;

/** Pruebas de contrato de ColaInferencia, PilaHistorial, ArregloEtiquetas y MatrizConfusion. */
public final class PruebasEstructuras {

    private static int aprobadas = 0;
    private static int falladas = 0;

    public static void main(String[] args) {
        cola();
        pila();
        etiquetas();
        matrizSimple();
        matrizMulti();
        System.out.println();
        System.out.println("Pruebas aprobadas: " + aprobadas + "/" + (aprobadas + falladas));
        if (falladas > 0) {
            System.exit(1);
        }
    }

    static void cola() {
        var c = new ColaInferencia();
        verificar("cola vacía: frente y desencolar devuelven null, cantidad 0",
                c.frente() == null && c.desencolar() == null && c.cantidad() == 0);
        Solicitud s1 = sol(1), s2 = sol(2), s3 = sol(3);
        c.encolar(s1);
        c.encolar(s2);
        c.encolar(s3);
        verificar("cola: frente consulta sin retirar", c.frente() == s1 && c.cantidad() == 3);
        verificar("cola: sale en orden FIFO", c.desencolar() == s1 && c.desencolar() == s2 && c.frente() == s3);
        verificar("cola: último desencolar la deja vacía", c.desencolar() == s3 && c.cantidad() == 0 && c.frente() == null);
        c.encolar(sol(4));
        verificar("cola: se reutiliza tras vaciarla", c.cantidad() == 1 && c.frente().id() == 4);
    }

    static void pila() {
        var p = new PilaHistorial();
        verificar("pila vacía: cima y desapilar devuelven null, cantidad 0",
                p.cima() == null && p.desapilar() == null && p.cantidad() == 0);
        Resultado r1 = res(1), r2 = res(2), r3 = res(3);
        p.apilar(r1);
        p.apilar(r2);
        p.apilar(r3);
        verificar("pila: cima consulta sin retirar", p.cima() == r3 && p.cantidad() == 3);
        verificar("pila: sale en orden LIFO", p.desapilar() == r3 && p.desapilar() == r2 && p.cima() == r1);
        verificar("pila: último desapilar la deja vacía", p.desapilar() == r1 && p.cantidad() == 0 && p.cima() == null);
        p.apilar(res(9));
        verificar("pila: se reutiliza tras vaciarla", p.cantidad() == 1 && p.cima().id() == 9);
    }

    static void etiquetas() {
        var e = new ArregloEtiquetas();
        String[] clases = {"alarma", "clima", "musica"};
        int[] cod = e.codificar(clases, new String[] {"musica", "alarma"});
        verificar("etiquetas: índices en el orden recibido", cod.length == 2 && cod[0] == 2 && cod[1] == 0);
        verificar("etiquetas: sin etiquetas devuelve arreglo vacío", e.codificar(clases, new String[0]).length == 0);
        verificar("etiquetas: devuelve un arreglo nuevo", e.codificar(clases, new String[] {"clima"}) != e.codificar(clases, new String[] {"clima"}));
        verificar("etiquetas: desconocida lanza IllegalArgumentException",
                lanza(() -> e.codificar(clases, new String[] {"cocina"})));
        verificar("etiquetas: repetida lanza IllegalArgumentException",
                lanza(() -> e.codificar(clases, new String[] {"clima", "clima"})));
    }

    static void matrizSimple() {
        var m = new MatrizConfusion(3, false);
        m.registrar(new int[] {0}, new int[] {0});
        m.registrar(new int[] {0}, new int[] {2});
        m.registrar(new int[] {2}, new int[] {2});
        m.registrar(new int[] {2}, new int[] {2});
        int[][] c = m.copia();
        verificar("matriz simple: es K×K", c.length == 3 && c[0].length == 3);
        verificar("matriz simple: acumula [real][predicha]", c[0][0] == 1 && c[0][2] == 1 && c[2][2] == 2 && c[1][1] == 0);
        c[2][2] = 99;
        verificar("matriz simple: la copia es profunda", m.copia()[2][2] == 2);
    }

    static void matrizMulti() {
        var m = new MatrizConfusion(3, true);
        // reales {0,1}, predichas {1,2}: clase 0 FN, clase 1 TP, clase 2 FP.
        m.registrar(new int[] {0, 1}, new int[] {1, 2});
        int[][] c = m.copia();
        verificar("matriz multi: es K×4 (TN, FP, FN, TP)", c.length == 3 && c[0].length == 4);
        verificar("matriz multi: clase 0 = FN", c[0][2] == 1 && c[0][0] + c[0][1] + c[0][3] == 0);
        verificar("matriz multi: clase 1 = TP", c[1][3] == 1 && c[1][0] + c[1][1] + c[1][2] == 0);
        verificar("matriz multi: clase 2 = FP", c[2][1] == 1 && c[2][0] + c[2][2] + c[2][3] == 0);
        m.registrar(new int[] {0}, new int[0]); // predicción vacía
        c = m.copia();
        verificar("matriz multi: predicción vacía cuenta FN y TN", c[0][2] == 2 && c[1][0] == 1 && c[2][0] == 1);
        verificar("matriz multi: cada caso suma 1 por clase", suma(c[0]) == 2 && suma(c[1]) == 2 && suma(c[2]) == 2);
    }

    // ---------- utilidades ----------

    private static Solicitud sol(long id) {
        return new Solicitud(id, "texto " + id);
    }

    private static Resultado res(long id) {
        return new Resultado(sol(id), new String[] {"clima"}, new double[] {1}, new String[] {"clima"});
    }

    private static int suma(int[] fila) {
        int s = 0;
        for (int v : fila) {
            s += v;
        }
        return s;
    }

    private static boolean lanza(Runnable accion) {
        try {
            accion.run();
            return false;
        } catch (IllegalArgumentException e) {
            return true;
        }
    }

    private static void verificar(String nombre, boolean condicion) {
        if (condicion) {
            aprobadas++;
            System.out.println("[OK] " + nombre);
        } else {
            falladas++;
            System.out.println("[FALLO] " + nombre);
        }
    }
}
