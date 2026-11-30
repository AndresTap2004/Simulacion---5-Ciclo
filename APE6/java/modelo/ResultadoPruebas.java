package modelo;

public class ResultadoPruebas {
    public final int n;
    public final double chi2;
    public final int gradosLibertad;
    public final double chi2P;
    public final double ks;
    public final double ksP;
    public final double tiempoMs;
    public final boolean rechazaChi;
    public final boolean rechazaKs;

    public ResultadoPruebas(int n, double chi2, int gradosLibertad, double chi2P,
                            double ks, double ksP, double tiempoMs) {
        this.n = n;
        this.chi2 = chi2;
        this.gradosLibertad = gradosLibertad;
        this.chi2P = chi2P;
        this.ks = ks;
        this.ksP = ksP;
        this.tiempoMs = tiempoMs;
        this.rechazaChi = chi2P < 0.05;
        this.rechazaKs = ksP < 0.05;
    }
}
