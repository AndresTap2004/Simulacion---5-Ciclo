import controlador.PruebasController;
import vista.PruebasView;

public class Main {
    public static void main(String[] args) {
        long seed = args.length == 0 ? 12345L : Long.parseLong(args[0]);
        if (args.length > 1) {
            throw new IllegalArgumentException("Uso: java Main [semilla]");
        }

        PruebasController controlador = new PruebasController(seed);
        PruebasView vista = new PruebasView();
        vista.mostrarResultados(controlador.ejecutar(), seed);
    }
}
