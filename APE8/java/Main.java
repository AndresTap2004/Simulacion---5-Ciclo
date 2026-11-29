import controlador.TransformadaInversaController;
import modelo.TransformadaInversaModel;
import vista.TransformadaInversaView;

import java.io.IOException;
import java.nio.file.Paths;

public class Main {
    public static void main(String[] args) throws IOException {
        TransformadaInversaController controlador = new TransformadaInversaController();
        TransformadaInversaModel resultados = controlador.procesarSimulacion();

        TransformadaInversaView vista = new TransformadaInversaView();
        vista.mostrarResultados(resultados);
        vista.generarGraficas(resultados, Paths.get("..", "img"));
    }
}
