package utp.transformerds.alumno;

import utp.transformerds.data.Muestra;

public final class PruebasRepositorio {

    private static int aprobadas = 0;
    private static int falladas = 0;

    public static void main(String[] args) {
        listaVacia();
        insertarYOrden();
        idDuplicado();
        eliminarPrimeroYMedio();
        eliminarUltimoYLuegoInsertar();
        eliminarUnicoYReutilizar();

        System.out.println();
        System.out.println("Pruebas aprobadas: " + aprobadas + "/" + (aprobadas + falladas));
        if (falladas > 0) {
            System.exit(1);
        }
    }

    static void listaVacia() {
        RepositorioEnlazado r = new RepositorioEnlazado();
        verificar("vacia: cantidad 0 y estaVacio", r.cantidad() == 0 && r.estaVacio());
        verificar("vacia: buscar devuelve null", r.buscar("A") == null);
        verificar("vacia: recorrer devuelve arreglo vacio", r.recorrer().length == 0);
        verificar("vacia: eliminar devuelve false", !r.eliminar("A"));
    }

    static void insertarYOrden() {
        RepositorioEnlazado r = repo("C", "A", "B");
        verificar("insertar: cantidad 3", r.cantidad() == 3 && !r.estaVacio());
        verificar("insertar: recorrer respeta el orden (CAB)", ids(r).equals("CAB"));
        verificar("insertar: buscar encuentra por ID", r.buscar("A") != null);
        verificar("insertar: buscar devuelve null si no existe", r.buscar("Z") == null);
    }

    static void idDuplicado() {
        RepositorioEnlazado r = new RepositorioEnlazado();
        Muestra original = new Muestra("A", "texto original", new String[] {"e"});
        r.insertar(original);
        boolean acepto = r.insertar(new Muestra("A", "texto distinto", new String[] {"e"}));
        verificar("duplicado: insertar devuelve false", !acepto);
        verificar("duplicado: cantidad sigue en 1", r.cantidad() == 1);
        verificar("duplicado: conserva la muestra original", r.buscar("A") == original);
    }

    static void eliminarPrimeroYMedio() {
        RepositorioEnlazado r = repo("A", "B", "C", "D");
        verificar("eliminar primero: true y quedan BCD", r.eliminar("A") && ids(r).equals("BCD"));
        verificar("eliminar medio: true y quedan BD", r.eliminar("C") && ids(r).equals("BD"));
        verificar("eliminar inexistente: false y no cambia", !r.eliminar("Z") && ids(r).equals("BD"));
        verificar("eliminar: cantidad 2", r.cantidad() == 2);
    }

    static void eliminarUltimoYLuegoInsertar() {
        RepositorioEnlazado r = repo("A", "B", "C");
        verificar("eliminar ultimo: true y quedan AB", r.eliminar("C") && ids(r).equals("AB"));
        // Si 'cola' no retrocediera, esta insercion se perderia.
        verificar("eliminar ultimo: insertar despues deja ABD",
                r.insertar(muestra("D")) && ids(r).equals("ABD"));
        verificar("eliminar ultimo: cantidad 3", r.cantidad() == 3);
    }

    static void eliminarUnicoYReutilizar() {
        RepositorioEnlazado r = repo("A");
        verificar("eliminar unico: true y queda vacia", r.eliminar("A") && r.estaVacio());
        verificar("eliminar unico: recorrer vacio", r.recorrer().length == 0);
        verificar("eliminar unico: se puede insertar de nuevo",
                r.insertar(muestra("X")) && ids(r).equals("X") && r.cantidad() == 1);
    }

    // ---------- ayudas ----------

    private static Muestra muestra(String id) {
        return new Muestra(id, "texto " + id, new String[] {"e"});
    }

    private static RepositorioEnlazado repo(String... ids) {
        RepositorioEnlazado r = new RepositorioEnlazado();
        for (String id : ids) {
            r.insertar(muestra(id));
        }
        return r;
    }

    private static String ids(RepositorioEnlazado r) {
        StringBuilder sb = new StringBuilder();
        for (Muestra m : r.recorrer()) {
            sb.append(m == null ? "?" : m.id()); // '?' = hueco: lista inconsistente
        }
        return sb.toString();
    }

    private static void verificar(String nombre, boolean condicion) {
        if (condicion) {
            aprobadas++;
            System.out.println("[OK]    " + nombre);
        } else {
            falladas++;
            System.out.println("[FALLO] " + nombre);
        }
    }
}
