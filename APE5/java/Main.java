import controlador.LcgController;
import modelo.LinearCongruentialGenerator;
import vista.LcgView;

import java.io.IOException;

public class Main {
    public static void main(String[] args) throws IOException {
        long seed = args.length == 0 ? 12345L : Long.parseLong(args[0]);
        if (args.length > 1) {
            throw new IllegalArgumentException("Uso: java Main [semilla]");
        }

        LcgController controlador = new LcgController();
        LinearCongruentialGenerator modelo = controlador.procesar(seed);
        LcgView vista = new LcgView();
        vista.mostrar(modelo);
    }
}
