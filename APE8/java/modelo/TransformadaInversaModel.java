package modelo;

import java.util.Arrays;
import java.util.Random;

public class TransformadaInversaModel {
    private final int tamanioMuestra;
    private final double[] tasasLambda;
    private final double[] muestraUniforme;
    private final double[][] muestrasExponenciales;
    private boolean muestraUniformeGenerada;
    private boolean transformadaAplicada;

    public TransformadaInversaModel(int tamanioMuestra, double[] tasasLambda) {
        if (tamanioMuestra < 2) {
            throw new IllegalArgumentException("El tamaño de muestra debe ser al menos 2.");
        }
        if (tasasLambda == null || tasasLambda.length == 0) {
            throw new IllegalArgumentException("Se requiere al menos una tasa lambda.");
        }
        for (double tasa : tasasLambda) {
            if (!Double.isFinite(tasa) || tasa <= 0.0) {
                throw new IllegalArgumentException("Todas las tasas lambda deben ser mayores que cero.");
            }
        }

        this.tamanioMuestra = tamanioMuestra;
        this.tasasLambda = tasasLambda.clone();
        this.muestraUniforme = new double[tamanioMuestra];
        this.muestrasExponenciales = new double[tasasLambda.length][tamanioMuestra];
    }

    public void generarMuestraUniforme() {
        Random generador = new Random();
        for (int i = 0; i < tamanioMuestra; i++) {
            double valor = generador.nextDouble();
            if (valor == 0.0) {
                valor = Math.nextUp(0.0);
            }
            muestraUniforme[i] = valor;
        }
        muestraUniformeGenerada = true;
    }

    public void aplicarTransformadaInversa() {
        if (!muestraUniformeGenerada) {
            throw new IllegalStateException("Primero debe generarse la muestra uniforme.");
        }

        for (int indiceTasa = 0; indiceTasa < tasasLambda.length; indiceTasa++) {
            double tasa = tasasLambda[indiceTasa];
            for (int i = 0; i < tamanioMuestra; i++) {
                muestrasExponenciales[indiceTasa][i] =
                        -Math.log1p(-muestraUniforme[i]) / tasa;
            }
        }
        transformadaAplicada = true;
    }

    public int getTamanioMuestra() {
        return tamanioMuestra;
    }

    public double[] getTasasLambda() {
        return tasasLambda.clone();
    }

    public double[] getMuestraUniforme() {
        return muestraUniforme.clone();
    }

    public double[] getMuestraExponencial(int indiceTasa) {
        comprobarTransformada();
        return muestrasExponenciales[indiceTasa].clone();
    }

    public double getMediaUniforme() {
        comprobarMuestraUniforme();
        return calcularMedia(muestraUniforme);
    }

    public double getVarianzaUniforme() {
        comprobarMuestraUniforme();
        return calcularVarianzaMuestral(muestraUniforme);
    }

    public double getMediaExponencial(int indiceTasa) {
        comprobarTransformada();
        return calcularMedia(muestrasExponenciales[indiceTasa]);
    }

    public double getVarianzaExponencial(int indiceTasa) {
        comprobarTransformada();
        return calcularVarianzaMuestral(muestrasExponenciales[indiceTasa]);
    }

    public double getMediaTeorica(int indiceTasa) {
        return 1.0 / tasasLambda[indiceTasa];
    }

    public double getVarianzaTeorica(int indiceTasa) {
        double tasa = tasasLambda[indiceTasa];
        return 1.0 / (tasa * tasa);
    }

    public double getErrorMediaPorcentual(int indiceTasa) {
        return calcularErrorPorcentual(
                getMediaExponencial(indiceTasa),
                getMediaTeorica(indiceTasa));
    }

    public double getErrorVarianzaPorcentual(int indiceTasa) {
        return calcularErrorPorcentual(
                getVarianzaExponencial(indiceTasa),
                getVarianzaTeorica(indiceTasa));
    }

    public double getCuantilExponencial(int indiceTasa, double probabilidad) {
        comprobarTransformada();
        if (probabilidad < 0.0 || probabilidad > 1.0) {
            throw new IllegalArgumentException("La probabilidad del cuantil debe estar entre 0 y 1.");
        }
        double[] ordenada = muestrasExponenciales[indiceTasa].clone();
        Arrays.sort(ordenada);
        double posicion = probabilidad * (ordenada.length - 1);
        int inferior = (int) Math.floor(posicion);
        int superior = (int) Math.ceil(posicion);
        double fraccion = posicion - inferior;
        return ordenada[inferior] * (1.0 - fraccion) + ordenada[superior] * fraccion;
    }

    private void comprobarMuestraUniforme() {
        if (!muestraUniformeGenerada) {
            throw new IllegalStateException("Primero debe generarse la muestra uniforme.");
        }
    }

    private void comprobarTransformada() {
        if (!transformadaAplicada) {
            throw new IllegalStateException("Primero debe aplicarse la transformada inversa.");
        }
    }

    private static double calcularMedia(double[] muestra) {
        double suma = 0.0;
        for (double valor : muestra) {
            suma += valor;
        }
        return suma / muestra.length;
    }

    private static double calcularVarianzaMuestral(double[] muestra) {
        double media = calcularMedia(muestra);
        double sumaCuadrados = 0.0;
        for (double valor : muestra) {
            double diferencia = valor - media;
            sumaCuadrados += diferencia * diferencia;
        }
        return sumaCuadrados / (muestra.length - 1);
    }

    private static double calcularErrorPorcentual(double experimental, double teorico) {
        return Math.abs(experimental - teorico) / teorico * 100.0;
    }
}
