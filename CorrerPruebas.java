import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import javax.tools.ToolProvider;

/**
 * Compila src/test contra transformer-ds.jar y ejecuta las pruebas extra.
 * Uso (desde la raíz, después de java Compilar.java): java CorrerPruebas.java
 */
public class CorrerPruebas {
    private static final List<String> PRUEBAS = List.of(
            "utp.transformerds.alumno.PruebasRepositorio",
            "utp.transformerds.alumno.PruebasAbb",
            "utp.transformerds.alumno.PruebasIntegracion");

    public static void main(String[] args) throws IOException, InterruptedException {
        Path jar = Path.of("transformer-ds.jar");
        if (!Files.isRegularFile(jar)) {
            throw new IllegalStateException("Falta transformer-ds.jar. Ejecuta primero: java Compilar.java");
        }
        var compilador = ToolProvider.getSystemJavaCompiler();
        if (compilador == null) {
            throw new IllegalStateException("Se necesita un JDK para compilar las pruebas.");
        }
        Path salida = Files.createDirectories(Path.of("target", "test-clases"));
        List<String> opciones = new ArrayList<>(List.of("-encoding", "UTF-8", "-cp", jar.toString(), "-d", salida.toString()));
        try (var archivos = Files.walk(Path.of("src", "test", "java"))) {
            archivos.filter(p -> p.toString().endsWith(".java")).sorted().forEach(p -> opciones.add(p.toString()));
        }
        if (compilador.run(null, System.out, System.err, opciones.toArray(String[]::new)) != 0) {
            throw new IllegalStateException("Revisa los errores de compilación de las pruebas.");
        }
        String java = Path.of(System.getProperty("java.home"), "bin", "java").toString();
        String classpath = jar + System.getProperty("path.separator") + salida;
        int fallos = 0;
        for (String prueba : PRUEBAS) {
            System.out.println("\n=== " + prueba + " ===");
            int estado = new ProcessBuilder(java, "-cp", classpath, prueba).inheritIO().start().waitFor();
            if (estado != 0) {
                fallos++;
            }
        }
        System.out.println(fallos == 0 ? "\nTodas las pruebas extra pasaron." : "\nPruebas con fallos: " + fallos);
        if (fallos > 0) {
            System.exit(1);
        }
    }
}
