
package utp.transformerds.puente;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.nio.charset.StandardCharsets;

public class ProbarPuenteJson {

    public static void main(String[] args) throws Exception {

        String texto = "Thank you for helping me!";

        // Java ejecuta el programa Python
        ProcessBuilder proceso = new ProcessBuilder(
                "python",
                "predecir_json.py",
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

        // Convertir la respuesta JSON en datos Java
        JsonObject resultado =
                JsonParser.parseString(respuesta).getAsJsonObject();

        String textoRecibido =
                resultado.get("texto").getAsString();

        String modo =
                resultado.get("modo").getAsString();

        JsonArray emociones =
                resultado.getAsJsonArray("emociones");

        System.out.println("CONEXION EXITOSA");
        System.out.println("Texto: " + textoRecibido);
        System.out.println("Modo: " + modo);

        for (int i = 0; i < emociones.size(); i++) {

            JsonObject emocion =
                    emociones.get(i).getAsJsonObject();

            String nombre =
                    emocion.get("nombre").getAsString();

            double probabilidad =
                    emocion.get("probabilidad").getAsDouble();

            System.out.println("Emocion: " + nombre);
            System.out.println(
                    "Probabilidad: " + probabilidad
            );
        }
    }
}
