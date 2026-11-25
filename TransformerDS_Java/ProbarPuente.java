
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class ProbarPuente {

    public static void main(String[] args) throws Exception {

        String texto = "Pon una alarma a las siete";

        // Permite probar el programa sin entrenar el modelo.
        boolean simulacion = args.length == 0
                || !args[0].equals("--real");

        if (simulacion) {

            String respuesta = """
                    {
                      "texto": "Pon una alarma a las siete",
                      "intencion": "alarm_set",
                      "confianza": 0.95
                    }
                    """;

            System.out.println("MODO SIMULACION");
            System.out.println("Resultado de ejemplo:");
            System.out.println(respuesta);
            System.out.println("No se ejecuto Python.");

            return;
        }

        // Buscar el archivo Python.
        Path archivo = Path.of("predecir_json.py");

        if (!Files.exists(archivo)) {
            archivo = Path.of(
                    "TransformerDS_Java",
                    "predecir_json.py"
            );
        }

        if (!Files.exists(archivo)) {
            System.err.println(
                    "No se encontro predecir_json.py"
            );
            return;
        }

        // Ejecutar Python y enviar el texto.
        ProcessBuilder proceso = new ProcessBuilder(
                "python",
                archivo.toString(),
                texto
        );

        proceso.redirectErrorStream(true);

        Process python = proceso.start();

        String respuesta = new String(
                python.getInputStream().readAllBytes(),
                StandardCharsets.UTF_8
        );

        int codigo = python.waitFor();

        if (codigo != 0) {
            System.err.println("Error de Python:");
            System.err.println(respuesta);
            return;
        }

        System.out.println("CONEXION JAVA-PYTHON EXITOSA");
        System.out.println("Respuesta recibida:");
        System.out.println(respuesta);
    }
}
