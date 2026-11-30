package modelo;

public class LCG {
    public static final long A = 1664525L;
    public static final long C = 1013904223L;
    public static final long M = 4294967296L;

    private final long seed;
    private long current;

    public LCG(long seed) {
        this.seed = seed;
        this.current = seed;
    }

    public double[] generarSecuencia(int n) {
        double[] datos = new double[n];
        for (int i = 0; i < n; i++) {
            current = (A * current + C) % M;
            datos[i] = (double) current / M;
        }
        return datos;
    }

    public long getSeed() {
        return seed;
    }
}
