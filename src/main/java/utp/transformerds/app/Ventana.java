package utp.transformerds.app;
import java.awt.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import javax.swing.*;
import utp.transformerds.ai.Ajuste;
import utp.transformerds.ai.Clasificador;
import utp.transformerds.ds.Solicitud;

public class Ventana {
    private static final Path MODELO = Path.of("resultados", "modelo.tds");
    static final Map<String,String> nombres = Map.of("alarm_set","Programar una alarma","calendar_set","Agendar un evento","play_music","Reproducir música","cooking_recipe","Consultar una receta","email_sendemail","Enviar un correo","weather_query","Consultar el clima");

    static String clasificar(Clasificador modelo, String texto) {
        var resultado = ServicioInferencia.predecir(modelo, new Solicitud(1, texto));
        String[] etiquetas = resultado.etiquetas();
        if (etiquetas.length == 0) {
            return "No se detectó ninguna intención.";
        }
        String etiqueta = etiquetas[0];
        return nombres.getOrDefault(etiqueta, etiqueta) + "  ·  " + etiqueta;
    }

    static void abrir(Clasificador modelo) {
        JFrame ventana = new JFrame("TransformerDS");
        JPanel panel = new JPanel(new GridLayout(0,1,0,12));
        panel.setBackground(new Color(245,249,247));
        panel.setBorder(BorderFactory.createEmptyBorder(24,28,24,28));
        JLabel titulo = new JLabel("¿Qué quieres hacer?");
        titulo.setFont(new Font("SansSerif", Font.BOLD,28));
        JTextField frase = new JTextField("Pon una canción de mi lista de música");
        JButton detectar = new JButton("Detectar intención");
        JLabel salida = new JLabel("Escribe una frase y pulsa Enter.");
        detectar.addActionListener(e -> {
            String texto = frase.getText().strip();
            salida.setText(texto.isEmpty() ? "Escribe una frase para continuar." : clasificar(modelo,texto));
        });
        panel.add(titulo); panel.add(new JLabel("Solicitud en español")); panel.add(frase); panel.add(detectar);
        panel.add(new JLabel("Intención predicha")); panel.add(salida);
        ventana.setContentPane(panel);
        ventana.getRootPane().setDefaultButton(detectar);
        ventana.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        ventana.setMinimumSize(new Dimension(510,340));
        ventana.pack(); ventana.setLocationRelativeTo(null); ventana.setVisible(true);
        frase.selectAll(); frase.requestFocusInWindow();
    }

    public static void main(String[] args) throws Exception {
        if (!Files.isRegularFile(MODELO)) {
            System.err.println("Falta resultados/modelo.tds. Sigue los pasos de entrenamiento del README.");
            System.exit(1);
        }
        var modelo = Ajuste.cargar(MODELO);
        if (args.length > 0) { System.out.println(clasificar(modelo,args[0])); return; }
        SwingUtilities.invokeLater(() -> abrir(modelo));
    }
}
