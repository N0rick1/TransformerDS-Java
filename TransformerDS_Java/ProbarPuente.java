
import java.nio.charset.StandardCharsets;

public class ProbarPuente {

    public static void main(String[] args)
            throws Exception {

        String texto = "Thank you for helping me!";

        ProcessBuilder proceso = new ProcessBuilder(
            "python",
            "TransformerDS_Java/predecir_json.py",
            texto
        );

        Process python = proceso.start();

        String respuesta = new String(
            python.getInputStream().readAllBytes(),
            StandardCharsets.UTF_8
        );

        String errores = new String(
            python.getErrorStream().readAllBytes(),
            StandardCharsets.UTF_8
        );

        int codigo = python.waitFor();

        if (codigo != 0) {
            System.err.println("Error de Python: " + errores);
            return;
        }

        System.out.println("CONEXION EXITOSA");
        System.out.println("JSON recibido desde Python:");
        System.out.println(respuesta);
    }
}
