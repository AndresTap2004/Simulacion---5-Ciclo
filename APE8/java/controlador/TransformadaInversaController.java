package controlador;

import modelo.TransformadaInversaModel;

public class TransformadaInversaController {
    private static final int TAMANIO_MUESTRA = 10_000;
    private static final double[] TASAS_LAMBDA = {0.5, 1.0, 2.0};

    public TransformadaInversaModel procesarSimulacion() {
        TransformadaInversaModel modelo =
                new TransformadaInversaModel(TAMANIO_MUESTRA, TASAS_LAMBDA);
        modelo.generarMuestraUniforme();
        modelo.aplicarTransformadaInversa();
        return modelo;
    }
}
