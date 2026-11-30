package controlador;

import modelo.LCG;
import modelo.ResultadoPruebas;

import java.util.Arrays;

public class PruebasController {
    private static final int[] TAMANIOS = {1000, 10_000, 100_000, 1_000_000};
    private final long seed;

    public PruebasController(long seed) {
        this.seed = seed;
    }

    public ResultadoPruebas[] ejecutar() {
        ResultadoPruebas[] resultados = new ResultadoPruebas[TAMANIOS.length];
        for (int i = 0; i < TAMANIOS.length; i++) {
            LCG lcg = new LCG(seed);
            long inicio = System.nanoTime();
            double[] datos = lcg.generarSecuencia(TAMANIOS[i]);
            double tiempoMs = (System.nanoTime() - inicio) / 1_000_000.0;

            double[] chi = chiCuadrado(datos, 10);
            double[] ks = kolmogorovSmirnov(datos);
            resultados[i] = new ResultadoPruebas(
                    TAMANIOS[i], chi[0], 9, chi[1], ks[0], ks[1], tiempoMs);
        }
        return resultados;
    }

    private double[] chiCuadrado(double[] datos, int k) {
        int[] observadas = new int[k];
        double esperada = (double) datos.length / k;
        for (double dato : datos) {
            int indice = (int) (dato * k);
            if (indice >= k) indice = k - 1;
            observadas[indice]++;
        }
        double chi2 = 0.0;
        for (int frecuencia : observadas) {
            double diferencia = frecuencia - esperada;
            chi2 += diferencia * diferencia / esperada;
        }
        int gl = k - 1;
        double p = gammaQ(gl / 2.0, chi2 / 2.0);
        return new double[]{chi2, p};
    }

    private double[] kolmogorovSmirnov(double[] datos) {
        double[] ordenados = datos.clone();
        Arrays.sort(ordenados);
        int n = ordenados.length;
        double d = 0.0;
        for (int i = 0; i < n; i++) {
            double fn = (double) (i + 1) / n;
            double fnAnterior = (double) i / n;
            d = Math.max(d, Math.max(Math.abs(fn - ordenados[i]),
                                      Math.abs(ordenados[i] - fnAnterior)));
        }
        double p = kSApproximation(d, n);
        return new double[]{d, p};
    }

    private double gammaQ(double s, double x) {
        if (x < s + 1.0) {
            double sum = 1.0 / s;
            double term = 1.0 / s;
            for (int n = 1; n < 200; n++) {
                term *= x / (s + n);
                sum += term;
                if (Math.abs(term) < Math.abs(sum) * 1e-14) break;
            }
            double logValue = -x + s * Math.log(x) - logGamma(s) + Math.log(sum);
            return 1.0 - Math.exp(logValue);
        }

        double b = x + 1.0 - s;
        double c = 1e300;
        double d = 1.0 / b;
        double h = d;
        for (int i = 1; i < 200; i++) {
            double an = -i * (i - s);
            b += 2.0;
            d = an * d + b;
            if (Math.abs(d) < 1e-300) d = 1e-300;
            c = b + an / c;
            if (Math.abs(c) < 1e-300) c = 1e-300;
            d = 1.0 / d;
            double delta = d * c;
            h *= delta;
            if (Math.abs(delta - 1.0) < 1e-14) break;
        }
        double logValue = -x + s * Math.log(x) - logGamma(s) + Math.log(h);
        return Math.exp(logValue);
    }

    private double logGamma(double z) {
        double[] coef = {676.5203681218851, -1259.1392167224028,
                771.3234287776531, -176.61502916214059, 12.507343278686905,
                -0.13857109526572012, 9.9843695780195716e-6, 1.5056327351493116e-7};
        if (z < 0.5) {
            return Math.log(Math.PI) - Math.log(Math.sin(Math.PI * z)) - logGamma(1.0 - z);
        }
        z--;
        double x = 0.99999999999980993;
        for (int i = 0; i < coef.length; i++) x += coef[i] / (z + i + 1);
        double t = z + coef.length - 0.5;
        return 0.5 * Math.log(2 * Math.PI) + (z + 0.5) * Math.log(t) - t + Math.log(x);
    }

    private double kSApproximation(double d, int n) {
        double effectiveD = d * Math.sqrt(n);
        double sum = 0.0;
        for (int k = 1; k <= 100; k++) {
            double sign = (k % 2 == 1) ? 1.0 : -1.0;
            double term = sign * Math.exp(-2.0 * k * k * effectiveD * effectiveD);
            sum += term;
            if (Math.abs(term) < 1e-12) break;
        }
        return Math.max(0.0, Math.min(1.0, 2.0 * sum));
    }

}
