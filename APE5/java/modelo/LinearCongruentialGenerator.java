package modelo;

import java.util.Arrays;

public class LinearCongruentialGenerator {
    public static final long A = 1664525L;
    public static final long C = 1013904223L;
    public static final long M = 4294967296L;

    private final long seed;
    private long current;

    public LinearCongruentialGenerator(long seed) {
        this.seed = seed;
        this.current = seed;
    }

    public long nextState() {
        current = (A * current + C) % M;
        return current;
    }

    public long[] generateStates(int n) {
        long[] states = new long[n];
        for (int i = 0; i < n; i++) {
            states[i] = nextState();
        }
        return states;
    }

    public double[] generateSequence(int n) {
        long[] states = generateStates(n);
        double[] sequence = new double[n];
        for (int i = 0; i < n; i++) {
            sequence[i] = (double) states[i] / M;
        }
        return sequence;
    }

    public long[] generateStatesAndReset(int n) {
        return generateStates(n);
    }

    public long getSeed() {
        return seed;
    }

    public void reset() {
        current = seed;
    }

    public boolean hasFullPeriod() {
        long cMcd = mcd(C, M);
        if (cMcd != 1) return false;
        if (M % 4 == 0 && (A - 1) % 4 != 0) return false;

        long remaining = M;
        for (long divisor = 2; divisor * divisor <= remaining; divisor++) {
            if (remaining % divisor == 0) {
                if ((A - 1) % divisor != 0) return false;
                while (remaining % divisor == 0) remaining /= divisor;
            }
        }
        return remaining <= 1 || (A - 1) % remaining == 0;
    }

    private static long mcd(long a, long b) {
        while (b != 0) {
            long remainder = a % b;
            a = b;
            b = remainder;
        }
        return a;
    }
}
