package vista;

import modelo.ResultadoPruebas;

import javax.imageio.ImageIO;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Locale;

public class PruebasView {
    public void mostrarResultados(ResultadoPruebas[] resultados, long seed) {
        System.out.println("--- VALIDACION ESTADISTICA DE NUMEROS PSEUDOALEATORIOS ---");
        System.out.println("Semilla: " + seed + " | Alpha: 0.05 | Chi2 intervalos: 10");
        System.out.printf(Locale.ROOT,
                "%-10s | %-12s | %-12s | %-12s | %-12s | %-12s | %-12s%n",
                "N", "Chi2", "Chi2 p", "KS", "KS p", "Tiempo ms", "Decision");
        System.out.println("------------------------------------------------------------------------------------------------");

        for (ResultadoPruebas r : resultados) {
            String decision = r.rechazaChi || r.rechazaKs ? "Rechaza H0" : "No rechaza H0";
            System.out.printf(Locale.ROOT,
                    "%-10d | %-12.6f | %-12.6f | %-12.6f | %-12.6f | %-12.3f | %-12s%n",
                    r.n, r.chi2, r.chi2P, r.ks, r.ksP, r.tiempoMs, decision);
        }

        ResultadoPruebas r10000 = resultados[1];
        System.out.println("\nDetalle N = 10000:");
        System.out.println("Chi-cuadrado: estadistico=" + r10000.chi2 +
                ", gl=" + r10000.gradosLibertad +
                ", p=" + r10000.chi2P +
                ", " + (r10000.rechazaChi ? "Se rechaza H0" : "No se rechaza H0"));
        System.out.println("Kolmogorov-Smirnov: D=" + r10000.ks +
                ", p=" + r10000.ksP +
                ", " + (r10000.rechazaKs ? "Se rechaza H0" : "No se rechaza H0"));

        try {
            generarGraficaKS(Paths.get("..", "img", "grafica_ks_10000_java.png"), 10_000, seed);
            System.out.println("Grafica KS guardada en: " +
                    Paths.get("..", "img", "grafica_ks_10000_java.png").toAbsolutePath().normalize());
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo guardar la grafica KS", e);
        }
    }

    private void generarGraficaKS(Path path, int n, long seed) throws IOException {
        double[] datos = new modelo.LCG(seed).generarSecuencia(n);
        java.util.Arrays.sort(datos);
        Files.createDirectories(path.getParent());

        int width = 900, height = 500;
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, width, height);
        g.setColor(Color.BLACK);
        g.drawRect(70, 30, 790, 400);
        g.setStroke(new BasicStroke(2f));

        g.setFont(new Font("SansSerif", Font.BOLD, 18));
        FontMetrics titleMetrics = g.getFontMetrics();
        String title = "Kolmogorov-Smirnov (N = " + n + ")";
        g.drawString(title, (width - titleMetrics.stringWidth(title)) / 2, 24);

        g.setFont(new Font("SansSerif", Font.PLAIN, 12));
        for (int tick = 0; tick <= 10; tick++) {
            int x = 70 + (tick * 790 / 10);
            int y = 430 - (tick * 400 / 10);
            g.setColor(Color.BLACK);
            g.drawLine(x, 430, x, 435);
            g.drawLine(65, y, 70, y);

            String xLabel = String.format(Locale.ROOT, "%.1f", tick / 10.0);
            String yLabel = String.format(Locale.ROOT, "%.1f", tick / 10.0);
            FontMetrics metrics = g.getFontMetrics();
            g.drawString(xLabel, x - metrics.stringWidth(xLabel) / 2, 452);
            g.drawString(yLabel, 55 - metrics.stringWidth(yLabel), y + 4);
        }

        g.setFont(new Font("SansSerif", Font.PLAIN, 14));
        String xTitle = "Valores pseudoaleatorios";
        FontMetrics xMetrics = g.getFontMetrics();
        g.drawString(xTitle, 70 + (790 - xMetrics.stringWidth(xTitle)) / 2, 478);

        Graphics2D yGraphics = (Graphics2D) g.create();
        yGraphics.translate(18, 230);
        yGraphics.rotate(-Math.PI / 2);
        FontMetrics yMetrics = yGraphics.getFontMetrics();
        String yTitle = "Distribucion acumulada";
        yGraphics.drawString(yTitle, -yMetrics.stringWidth(yTitle) / 2, 0);
        yGraphics.dispose();

        int pxAnterior = 70, pyAnterior = 430;
        for (int i = 0; i < datos.length; i++) {
            int px = 70 + (int) (datos[i] * 790);
            int py = 430 - (int) (((double) (i + 1) / n) * 400);
            g.setColor(new Color(31, 119, 180));
            g.drawLine(pxAnterior, pyAnterior, px, py);
            pxAnterior = px;
            pyAnterior = py;
        }
        g.setColor(new Color(214, 39, 40));
        g.drawLine(70, 430, 860, 30);

        g.setColor(Color.WHITE);
        g.fillRect(638, 38, 212, 62);
        g.setColor(Color.BLACK);
        g.drawRect(638, 38, 212, 62);
        g.setStroke(new BasicStroke(3f));
        g.setColor(new Color(31, 119, 180));
        g.drawLine(650, 58, 695, 58);
        g.setFont(new Font("SansSerif", Font.PLAIN, 12));
        g.setColor(Color.BLACK);
        g.drawString("Empirica Fn(x)", 702, 62);
        g.setColor(new Color(214, 39, 40));
        g.setStroke(new BasicStroke(2f));
        g.drawLine(650, 82, 695, 82);
        g.setColor(Color.BLACK);
        g.drawString("Uniforme teorica F(x)", 702, 86);

        g.dispose();
        ImageIO.write(image, "png", path.toFile());
    }
}
