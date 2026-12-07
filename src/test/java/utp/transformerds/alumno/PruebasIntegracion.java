package utp.transformerds.alumno;

import java.util.Arrays;
import utp.transformerds.ds.Estructuras;
import utp.transformerds.ds.Resultado;
import utp.transformerds.ds.Solicitud;

/**
 * Integración de cola, pila, ABB y AVL con la secuencia de la sustentación, sin cargar el modelo:
 * encolar 3, procesar 2, consultar frente y cima, buscar el ID 1, borrarlo y verificar el recorrido.
 */
public final class PruebasIntegracion {

    private static int aprobadas = 0;
    private static int falladas = 0;

    public static void main(String[] args) {
        secuenciaDeSustentacion();
        abbYAvlSiempreCoinciden();

        System.out.println();
        System.out.println("Pruebas de integración aprobadas: " + aprobadas + "/" + (aprobadas + falladas));
        if (falladas > 0) {
            System.exit(1);
        }
    }

    static void secuenciaDeSustentacion() {
        Estructuras ds = new Alumno();
        var cola = ds.cola();
        var pila = ds.pila();
        var abb = ds.abb();
        var avl = ds.avl();

        for (long id = 1; id <= 3; id++) {
            cola.encolar(new Solicitud(id, "solicitud " + id));
        }
        verificar("encolar 3: cantidad 3 y frente #1", cola.cantidad() == 3 && cola.frente().id() == 1);

        for (int i = 0; i < 2; i++) {
            Solicitud s = cola.frente();
            Resultado r = resultado(s);
            abb.insertar(r);
            avl.insertar(r);
            pila.apilar(r);
            cola.desencolar();
        }
        verificar("procesar 2: queda 1 pendiente y el frente es #3", cola.cantidad() == 1 && cola.frente().id() == 3);
        verificar("procesar 2: la cima del historial es #2 y hay 2 apilados",
                pila.cima().id() == 2 && pila.cantidad() == 2);
        verificar("procesar 2: ABB y AVL tienen 2 resultados", abb.cantidad() == 2 && avl.cantidad() == 2);

        Resultado porAbb = abb.buscar(1);
        Resultado porAvl = avl.buscar(1);
        verificar("buscar ID 1: ABB y AVL devuelven el mismo objeto", porAbb != null && porAbb == porAvl);

        verificar("borrar ID 1 de ambos índices", abb.eliminar(1) && avl.eliminar(1));
        verificar("tras borrar: recorrido [2] en ambos", ids(abb).equals("[2]") && ids(avl).equals("[2]"));
        verificar("tras borrar: buscar 1 devuelve null en ambos", abb.buscar(1) == null && avl.buscar(1) == null);
        verificar("el historial conserva el registro (cima #2, 2 apilados)",
                pila.cima().id() == 2 && pila.cantidad() == 2);
        verificar("la cola no cambió (frente #3)", cola.frente().id() == 3 && cola.cantidad() == 1);
    }

    static void abbYAvlSiempreCoinciden() {
        Estructuras ds = new Alumno();
        var abb = ds.abb();
        var avl = ds.avl();
        for (long id = 1; id <= 200; id++) {
            Resultado r = resultado(new Solicitud(id, "t" + id));
            abb.insertar(r);
            avl.insertar(r);
        }
        for (long id = 1; id <= 200; id += 3) {
            abb.eliminar(id);
            avl.eliminar(id);
        }
        verificar("200 inserciones ascendentes y borrado de cada tercero: mismo recorrido",
                ids(abb).equals(ids(avl)) && abb.cantidad() == avl.cantidad());
        verificar("con la misma secuencia ascendente el AVL queda más bajo que el ABB",
                avl.altura() < abb.altura());
    }

    private static Resultado resultado(Solicitud s) {
        return new Resultado(s, new String[]{"clima"}, new double[]{1}, new String[]{"clima"});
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
