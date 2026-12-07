package utp.transformerds.alumno;

import java.util.Random;
import java.util.TreeMap;
import java.util.function.Supplier;
import utp.transformerds.ds.Estructuras;
import utp.transformerds.ds.Resultado;
import utp.transformerds.ds.Solicitud;

/**
 * Pruebas de contrato de IndiceAbb e IndiceAvl. Las dos estructuras cumplen el mismo contrato
 * público, así que se prueban con los mismos casos. TreeMap se usa solo aquí, como oráculo.
 * Uso: java -cp transformer-ds.jar:target/test-clases utp.transformerds.alumno.PruebasIndices
 */
public final class PruebasIndices {

    private static int aprobadas = 0;
    private static int falladas = 0;

    public static void main(String[] args) {
        probar("ABB", IndiceAbb::new, false);
        probar("AVL", IndiceAvl::new, true);
        abbAscendenteGrande();

        System.out.println();
        System.out.println("Pruebas aprobadas: " + aprobadas + "/" + (aprobadas + falladas));
        if (falladas > 0) {
            System.exit(1);
        }
    }

    private static void probar(String n, Supplier<Estructuras.Indice> fabrica, boolean balanceado) {
        vacio(n, fabrica.get());
        insertarYBuscar(n, fabrica.get());
        duplicado(n, fabrica.get());
        recorridoInorden(n, fabrica.get());
        eliminarHoja(n, fabrica.get());
        eliminarUnHijo(n, fabrica.get());
        eliminarRaizDosHijos(n, fabrica.get());
        eliminarRaizUnica(n, fabrica.get());
        eliminarAusente(n, fabrica.get());
        enOrdenEsCopia(n, fabrica.get());
        reutilizarTrasVaciar(n, fabrica.get());
        alturas(n, fabrica.get(), balanceado);
        contraOraculo(n, fabrica.get());
    }

    // ---------- casos ----------

    static void vacio(String n, Estructuras.Indice t) {
        verificar(n + " vacío: cantidad 0 y altura 0", t.cantidad() == 0 && t.altura() == 0);
        verificar(n + " vacío: buscar devuelve null", t.buscar(1) == null);
        verificar(n + " vacío: eliminar devuelve false", !t.eliminar(1));
        verificar(n + " vacío: enOrden devuelve arreglo vacío", t.enOrden().length == 0);
    }

    static void insertarYBuscar(String n, Estructuras.Indice t) {
        Resultado r = res(7);
        verificar(n + " insertar: devuelve true", t.insertar(r));
        verificar(n + " insertar: cantidad 1 y altura 1", t.cantidad() == 1 && t.altura() == 1);
        verificar(n + " buscar: devuelve el mismo objeto guardado", t.buscar(7) == r);
        verificar(n + " buscar: ID ausente devuelve null", t.buscar(8) == null);
    }

    static void duplicado(String n, Estructuras.Indice t) {
        Resultado original = res(5);
        t.insertar(original);
        boolean acepto = t.insertar(res(5));
        verificar(n + " duplicado: insertar devuelve false", !acepto);
        verificar(n + " duplicado: cantidad sigue en 1", t.cantidad() == 1);
        verificar(n + " duplicado: conserva el resultado original", t.buscar(5) == original);
    }

    static void recorridoInorden(String n, Estructuras.Indice t) {
        cargar(t, 50, 30, 70, 20, 40, 60, 80);
        verificar(n + " enOrden: IDs ascendentes", ids(t).equals("20,30,40,50,60,70,80"));
        verificar(n + " enOrden: cantidad 7", t.cantidad() == 7);
    }

    static void eliminarHoja(String n, Estructuras.Indice t) {
        cargar(t, 50, 30, 70, 20, 40);
        verificar(n + " eliminar hoja: true y se retira", t.eliminar(20) && ids(t).equals("30,40,50,70"));
        verificar(n + " eliminar hoja: buscar devuelve null", t.buscar(20) == null && t.cantidad() == 4);
    }

    static void eliminarUnHijo(String n, Estructuras.Indice t) {
        // 30 tiene solo hijo izquierdo (20); 70 tiene solo hijo derecho (80).
        cargar(t, 50, 30, 70, 20, 80);
        verificar(n + " eliminar con hijo izquierdo", t.eliminar(30) && ids(t).equals("20,50,70,80"));
        verificar(n + " eliminar con hijo derecho", t.eliminar(70) && ids(t).equals("20,50,80"));
        verificar(n + " eliminar un hijo: el resto sigue buscable",
                t.buscar(20) != null && t.buscar(50) != null && t.buscar(80) != null);
    }

    static void eliminarRaizDosHijos(String n, Estructuras.Indice t) {
        cargar(t, 50, 30, 70, 20, 40, 60, 80, 65);
        verificar(n + " eliminar raíz con dos hijos: true", t.eliminar(50));
        verificar(n + " eliminar raíz: el orden se mantiene", ids(t).equals("20,30,40,60,65,70,80"));
        verificar(n + " eliminar raíz: 50 ya no existe y el resto sí",
                t.buscar(50) == null && t.buscar(60) != null && t.buscar(65) != null && t.cantidad() == 7);
        verificar(n + " eliminar raíz: se puede seguir insertando", t.insertar(res(55)) && t.buscar(55) != null);
    }

    static void eliminarRaizUnica(String n, Estructuras.Indice t) {
        t.insertar(res(1));
        verificar(n + " eliminar único: true", t.eliminar(1));
        verificar(n + " eliminar único: queda vacío", t.cantidad() == 0 && t.altura() == 0 && t.enOrden().length == 0);
    }

    static void eliminarAusente(String n, Estructuras.Indice t) {
        cargar(t, 2, 1, 3);
        verificar(n + " eliminar ausente: false y no cambia", !t.eliminar(99) && ids(t).equals("1,2,3"));
    }

    static void enOrdenEsCopia(String n, Estructuras.Indice t) {
        cargar(t, 2, 1, 3);
        Resultado[] a = t.enOrden();
        a[0] = null;
        verificar(n + " enOrden: devuelve un arreglo nuevo cada vez", t.enOrden()[0] != null && ids(t).equals("1,2,3"));
    }

    static void reutilizarTrasVaciar(String n, Estructuras.Indice t) {
        cargar(t, 4, 2, 6);
        t.eliminar(4);
        t.eliminar(2);
        t.eliminar(6);
        verificar(n + " reutilizar: queda vacío", t.cantidad() == 0 && t.altura() == 0);
        verificar(n + " reutilizar: acepta inserciones nuevas", t.insertar(res(9)) && ids(t).equals("9"));
    }

    static void alturas(String n, Estructuras.Indice t, boolean balanceado) {
        for (long id = 1; id <= 10; id++) {
            t.insertar(res(id));
        }
        if (balanceado) {
            verificar(n + " altura con IDs 1..10: 4 (logarítmica)", t.altura() == 4);
        } else {
            verificar(n + " altura con IDs 1..10: 10 (degenerado en lista)", t.altura() == 10);
        }
        verificar(n + " altura: no cambia el contenido", ids(t).equals("1,2,3,4,5,6,7,8,9,10"));
    }

    /** Mezcla aleatoria de inserciones y borrados comparada con TreeMap en cada paso. */
    static void contraOraculo(String n, Estructuras.Indice t) {
        Random azar = new Random(42);
        TreeMap<Long, Resultado> oraculo = new TreeMap<>();
        boolean todoIgual = true;
        for (int i = 0; i < 6000 && todoIgual; i++) {
            long id = 1 + azar.nextInt(400);
            if (azar.nextInt(100) < 55) {
                Resultado r = res(id);
                boolean esperado = !oraculo.containsKey(id);
                if (esperado) {
                    oraculo.put(id, r);
                }
                todoIgual = t.insertar(r) == esperado;
            } else {
                todoIgual = t.eliminar(id) == (oraculo.remove(id) != null);
            }
            todoIgual = todoIgual && t.cantidad() == oraculo.size() && (t.buscar(id) != null) == oraculo.containsKey(id);
        }
        verificar(n + " aleatorio vs TreeMap: cantidades y resultados coinciden", todoIgual);
        Resultado[] enOrden = t.enOrden();
        boolean mismoOrden = enOrden.length == oraculo.size();
        int i = 0;
        for (long id : oraculo.keySet()) {
            mismoOrden = mismoOrden && i < enOrden.length && enOrden[i++].id() == id;
        }
        verificar(n + " aleatorio vs TreeMap: enOrden coincide al final", mismoOrden);
    }

    /** Solo ABB: n grande con IDs crecientes (peor caso) no debe agotar la pila. */
    static void abbAscendenteGrande() {
        final int n = 20_000;
        var abb = new IndiceAbb();
        boolean ok = true;
        for (long id = 1; id <= n; id++) {
            ok = ok && abb.insertar(res(id));
        }
        verificar("ABB n=" + n + " ascendente: inserta todo", ok && abb.cantidad() == n);
        verificar("ABB n=" + n + " ascendente: altura == n", abb.altura() == n);
        verificar("ABB n=" + n + " ascendente: enOrden y buscar sin StackOverflow",
                abb.enOrden().length == n && abb.buscar(n) != null);
        boolean borrado = true;
        for (long id = 1; id <= n; id++) {
            borrado = borrado && abb.eliminar(id);
        }
        verificar("ABB n=" + n + " ascendente: elimina todo y queda vacío", borrado && abb.cantidad() == 0);
    }

    // ---------- utilidades ----------

    private static Resultado res(long id) {
        return new Resultado(new Solicitud(id, "texto " + id),
                new String[] {"clima"}, new double[] {1}, new String[] {"clima"});
    }

    private static void cargar(Estructuras.Indice t, long... ids) {
        for (long id : ids) {
            t.insertar(res(id));
        }
    }

    private static String ids(Estructuras.Indice t) {
        StringBuilder sb = new StringBuilder();
        for (Resultado r : t.enOrden()) {
            if (sb.length() > 0) {
                sb.append(',');
            }
            sb.append(r.id());
        }
        return sb.toString();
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