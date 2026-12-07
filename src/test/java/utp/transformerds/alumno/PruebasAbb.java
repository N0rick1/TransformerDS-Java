package utp.transformerds.alumno;

import java.util.Arrays;
import java.util.Random;
import java.util.TreeMap;
import utp.transformerds.ds.Estructuras;
import utp.transformerds.ds.Resultado;
import utp.transformerds.ds.Solicitud;

/** Pruebas extra del ABB: casos límite de borrado, degeneración y comparación contra TreeMap. */
public final class PruebasAbb {

    private static int aprobadas = 0;
    private static int falladas = 0;

    public static void main(String[] args) {
        arbolVacio();
        duplicadoConservaOriginal();
        borrarHojaUnHijoYDosHijos();
        borrarRaizConSucesorInmediato();
        borrarRaizConSucesorProfundo();
        borrarRaizUnicaYReutilizar();
        borrarRaizConUnSoloHijo();
        alturaAscendenteEsLineal();
        arbolDegeneradoGrandeNoDesbordaLaPila();
        enOrdenDevuelveCopia();
        insertarNuloLanzaExcepcion();
        operacionesAleatoriasContraTreeMap();

        System.out.println();
        System.out.println("Pruebas ABB aprobadas: " + aprobadas + "/" + (aprobadas + falladas));
        if (falladas > 0) {
            System.exit(1);
        }
    }

    static void arbolVacio() {
        var a = new IndiceAbb();
        verificar("vacío: cantidad 0, altura 0, enOrden vacío",
                a.cantidad() == 0 && a.altura() == 0 && a.enOrden().length == 0);
        verificar("vacío: buscar devuelve null y eliminar false", a.buscar(1) == null && !a.eliminar(1));
    }

    static void duplicadoConservaOriginal() {
        var a = new IndiceAbb();
        Resultado original = res(5);
        a.insertar(original);
        verificar("duplicado: insertar devuelve false", !a.insertar(res(5)));
        verificar("duplicado: conserva el original y cantidad 1", a.buscar(5) == original && a.cantidad() == 1);
    }

    static void borrarHojaUnHijoYDosHijos() {
        var a = arbol(50, 30, 70, 20, 40, 60, 80, 35);
        verificar("borrar hoja (20)", a.eliminar(20) && ids(a).equals("[30, 35, 40, 50, 60, 70, 80]"));
        verificar("borrar nodo con un hijo (40 tiene a 35)", a.eliminar(40) && ids(a).equals("[30, 35, 50, 60, 70, 80]"));
        verificar("borrar nodo con dos hijos (70)", a.eliminar(70) && ids(a).equals("[30, 35, 50, 60, 80]"));
        verificar("cantidad coherente tras borrados", a.cantidad() == 5 && a.enOrden().length == 5);
    }

    static void borrarRaizConSucesorInmediato() {
        // El sucesor de 4 es 5 y es hijo derecho directo de la raíz.
        var a = arbol(4, 2, 6, 5);
        verificar("raíz con dos hijos, sucesor = hijo derecho directo", a.eliminar(4));
        verificar("raíz con sucesor inmediato: recorrido y búsqueda",
                ids(a).equals("[2, 5, 6]") && a.buscar(4) == null && a.buscar(5) != null);
    }

    static void borrarRaizConSucesorProfundo() {
        // El sucesor de 10 es 12, que cuelga a la izquierda de 15 y tiene hijo derecho 13.
        var a = arbol(10, 5, 20, 15, 30, 12, 13);
        verificar("raíz con sucesor profundo (12 con hijo derecho 13)", a.eliminar(10));
        verificar("sucesor profundo: recorrido ordenado", ids(a).equals("[5, 12, 13, 15, 20, 30]"));
        verificar("sucesor profundo: cantidad 6", a.cantidad() == 6);
    }

    static void borrarRaizUnicaYReutilizar() {
        var a = arbol(1);
        verificar("borrar única raíz", a.eliminar(1) && a.cantidad() == 0 && a.altura() == 0);
        verificar("reutilizar tras vaciar", a.insertar(res(9)) && a.buscar(9) != null && a.altura() == 1);
    }

    static void borrarRaizConUnSoloHijo() {
        var izquierdo = arbol(5, 3, 1);
        verificar("raíz con solo hijo izquierdo", izquierdo.eliminar(5) && ids(izquierdo).equals("[1, 3]")
                && izquierdo.altura() == 2);
        var derecho = arbol(5, 7, 9);
        verificar("raíz con solo hijo derecho", derecho.eliminar(5) && ids(derecho).equals("[7, 9]")
                && derecho.altura() == 2);
    }

    static void alturaAscendenteEsLineal() {
        var a = new IndiceAbb();
        for (int i = 1; i <= 100; i++) {
            a.insertar(res(i));
        }
        verificar("IDs ascendentes: altura = n (100)", a.altura() == 100);
        verificar("IDs ascendentes: borrar la raíz baja la altura a 99", a.eliminar(1) && a.altura() == 99);
    }

    static void arbolDegeneradoGrandeNoDesbordaLaPila() {
        var a = new IndiceAbb();
        int n = 50_000;
        for (int i = 1; i <= n; i++) {
            a.insertar(res(i));
        }
        boolean ok;
        try {
            ok = a.altura() == n && a.enOrden().length == n && a.buscar(n) != null && a.eliminar(1);
        } catch (StackOverflowError e) {
            ok = false;
        }
        verificar("degenerado de 50 000 nodos sin StackOverflow", ok);
    }

    static void enOrdenDevuelveCopia() {
        var a = arbol(2, 1, 3);
        Resultado[] copia = a.enOrden();
        copia[0] = null;
        verificar("enOrden devuelve un arreglo nuevo", a.enOrden()[0] != null && a.enOrden()[0].id() == 1);
    }

    static void insertarNuloLanzaExcepcion() {
        boolean lanzo = false;
        try {
            new IndiceAbb().insertar(null);
        } catch (NullPointerException esperada) {
            lanzo = true;
        }
        verificar("insertar(null) lanza NullPointerException", lanzo);
    }

    /** Oráculo: TreeMap del JDK recibe las mismas operaciones y debe coincidir siempre. */
    static void operacionesAleatoriasContraTreeMap() {
        Random azar = new Random(2026);
        var a = new IndiceAbb();
        var oraculo = new TreeMap<Long, Resultado>();
        boolean ok = true;
        for (int paso = 0; paso < 20_000 && ok; paso++) {
            long id = 1 + azar.nextInt(500);
            switch (azar.nextInt(3)) {
                case 0 -> {
                    Resultado r = res(id);
                    ok = a.insertar(r) == (oraculo.putIfAbsent(id, r) == null);
                }
                case 1 -> ok = a.eliminar(id) == (oraculo.remove(id) != null);
                default -> ok = a.buscar(id) == oraculo.get(id);
            }
            ok = ok && a.cantidad() == oraculo.size();
        }
        ok = ok && Arrays.equals(Arrays.stream(a.enOrden()).mapToLong(Resultado::id).toArray(),
                oraculo.keySet().stream().mapToLong(Long::longValue).toArray());
        verificar("20 000 operaciones aleatorias coinciden con TreeMap", ok);
    }

    private static Estructuras.Indice arbol(long... idsInsertados) {
        var a = new IndiceAbb();
        for (long id : idsInsertados) {
            a.insertar(res(id));
        }
        return a;
    }

    private static Resultado res(long id) {
        return new Resultado(new Solicitud(id, "texto " + id), new String[]{"clima"},
                new double[]{1}, new String[]{"clima"});
    }

    private static String ids(Estructuras.Indice a) {
        return Arrays.toString(Arrays.stream(a.enOrden()).mapToLong(Resultado::id).toArray());
    }

    private static void verificar(String nombre, boolean condicion) {
        if (condicion) {
            aprobadas++;
            System.out.println("[OK] " + nombre);
        } else {
            falladas++;
            System.out.println("[FALLA] " + nombre);
        }
    }
}
