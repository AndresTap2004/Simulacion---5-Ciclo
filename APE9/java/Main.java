import controlador.AceptacionRechazoController;
import modelo.AceptacionRechazoModel;
import vista.AceptacionRechazoView;

public class Main {
    public static void main(String[] args) {
        long semilla = 12345L;
        boolean semillaDefinida = false;
        boolean complementaria = false;
        for (String argumento : args) {
            if (argumento.equalsIgnoreCase("--complementaria")) {
                if (complementaria) {
                    throw new IllegalArgumentException(
                            "La opción --complementaria solo puede indicarse una vez.");
                }
                complementaria = true;
            } else if (!semillaDefinida) {
                try {
                    semilla = Long.parseLong(argumento);
                    semillaDefinida = true;
                } catch (NumberFormatException e) {
                    throw new IllegalArgumentException(
                            "Uso: java Main [semilla] [--complementaria]", e);
                }
            } else {
                throw new IllegalArgumentException(
                        "Uso: java Main [semilla] [--complementaria]");
            }
        }

        AceptacionRechazoController controlador =
                new AceptacionRechazoController(semilla, complementaria);
        AceptacionRechazoModel[] resultados = controlador.procesar();
        AceptacionRechazoView vista = new AceptacionRechazoView();
        vista.mostrarResultados(resultados);
    }
}
