package controlador;

import modelo.AceptacionRechazoModel;

public class AceptacionRechazoController {
    private static final int[] TAMANIOS = {1000, 5000, 10000};

    private final long semilla;
    private final boolean complementaria;

    public AceptacionRechazoController(long semilla, boolean complementaria) {
        this.semilla = semilla;
        this.complementaria = complementaria;
    }

    public AceptacionRechazoModel[] procesar() {
        AceptacionRechazoModel[] resultados = new AceptacionRechazoModel[TAMANIOS.length];
        for (int i = 0; i < TAMANIOS.length; i++) {
            AceptacionRechazoModel modelo;
            if (complementaria) {
                modelo = new AceptacionRechazoModel(
                        "f(x) = 3x²", 3.0, "U <= X²", 100.0 / 3.0, true);
            } else {
                modelo = new AceptacionRechazoModel(
                        "f(x) = 2x", 2.0, "U <= X", 50.0, false);
            }
            modelo.ejecutar(TAMANIOS[i], semilla);
            resultados[i] = modelo;
        }
        return resultados;
    }
}
