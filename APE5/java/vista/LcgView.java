package vista;

import modelo.LinearCongruentialGenerator;

import javax.imageio.ImageIO;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Locale;

public class LcgView {
    private static final int SAMPLE_SIZE = 10_000;

    public void mostrar(LinearCongruentialGenerator lcg) throws IOException {
        long[] states = lcg.generateStates(SAMPLE_SIZE);
        double[] sequence = new double[SAMPLE_SIZE];
        for (int i = 0; i < states.length; i++) {
            sequence[i] = (double) states[i] / LinearCongruentialGenerator.M;
        }

        Path output = Paths.get("..", "img");
        Files.createDirectories(output);
        guardarCsv(output.resolve("secuencia_java.csv"), states);
        guardarGrafica(output.resolve("secuencia_java.png"), sequence);

        System.out.println("--- GENERADOR CONGRUENCIAL LINEAL EN JAVA ---");
        System.out.println("Semilla: " + lcg.getSeed());
        System.out.println("Valores generados: " + states.length);
        System.out.println("\nPrimeras 20 observaciones:");
        System.out.printf(Locale.ROOT, "%-8s | %-15s | %-22s%n", "Indice", "X_n", "U_n");
        for (int i = 0; i < 20; i++) {
            System.out.printf(Locale.ROOT, "%-8d | %-15d | %.15f%n",
                    i + 1, states[i], sequence[i]);
        }
        long[] defaultStates = new LinearCongruentialGenerator(12345L).generateStates(20);
        long[] currentStates = new LinearCongruentialGenerator(lcg.getSeed()).generateStates(20);
        if (lcg.getSeed() != 12345L) {
            boolean seedChanged = false;
            for (int i = 0; i < 20; i++) {
                if (defaultStates[i] != currentStates[i]) {
                    seedChanged = true;
                    break;
                }
            }
            System.out.println("\nComparacion de semillas:");
            System.out.println("La semilla " + lcg.getSeed() +
                    (seedChanged ? " cambia " : " conserva ") +
                    "los primeros 20 resultados respecto a 12345.");
        }
        System.out.println("\nPeriodo completo: " + (lcg.hasFullPeriod() ? "SI (2^32 estados)" : "NO"));
        System.out.println("CSV guardado en: " + output.resolve("secuencia_java.csv").toAbsolutePath().normalize());
        System.out.println("Grafica guardada en: " + output.resolve("secuencia_java.png").toAbsolutePath().normalize());
    }

    private void guardarCsv(Path path, long[] states) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
            writer.write("n,X_n,U_n");
            writer.newLine();
            for (int i = 0; i < states.length; i++) {
                writer.write((i + 1) + "," + states[i] + "," +
                        String.format(Locale.ROOT, "%.17g", (double) states[i] / LinearCongruentialGenerator.M));
                writer.newLine();
            }
        }
    }

    private void guardarGrafica(Path path, double[] sequence) throws IOException {
        int width = 1000, height = 500;
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, width, height);
        g.setColor(Color.BLACK);
        g.drawRect(80, 50, 850, 390);

        g.setFont(new Font("SansSerif", Font.BOLD, 18));
        String title = "Generador Congruencial Lineal - Java";
        FontMetrics titleMetrics = g.getFontMetrics();
        g.drawString(title, (width - titleMetrics.stringWidth(title)) / 2, 30);

        g.setFont(new Font("SansSerif", Font.PLAIN, 12));
        for (int tick = 0; tick <= 10; tick++) {
            int x = 80 + tick * 850 / 10;
            int y = 440 - tick * 390 / 10;
            g.setColor(new Color(220, 220, 220));
            g.drawLine(x, 50, x, 440);
            g.drawLine(80, y, 930, y);
            g.setColor(Color.BLACK);
            g.drawLine(x, 440, x, 445);
            g.drawLine(75, y, 80, y);

            String xLabel = Integer.toString(tick * 50);
            String yLabel = String.format(Locale.ROOT, "%.1f", tick / 10.0);
            FontMetrics metrics = g.getFontMetrics();
            g.drawString(xLabel, x - metrics.stringWidth(xLabel) / 2, 462);
            g.drawString(yLabel, 68 - metrics.stringWidth(yLabel), y + 4);
        }

        g.setFont(new Font("SansSerif", Font.PLAIN, 14));
        String xTitle = "Indice (n)";
        FontMetrics xMetrics = g.getFontMetrics();
        g.drawString(xTitle, 80 + (850 - xMetrics.stringWidth(xTitle)) / 2, 488);

        Graphics2D yGraphics = (Graphics2D) g.create();
        yGraphics.translate(22, 245);
        yGraphics.rotate(-Math.PI / 2);
        String yTitle = "Valor U(n)";
        FontMetrics yMetrics = yGraphics.getFontMetrics();
        yGraphics.drawString(yTitle, -yMetrics.stringWidth(yTitle) / 2, 0);
        yGraphics.dispose();

        g.setColor(new Color(31, 119, 180));
        g.setStroke(new BasicStroke(2f));
        int limit = Math.min(sequence.length, 500);
        for (int i = 0; i < limit - 1; i++) {
            int x1 = 80 + i * 850 / (limit - 1);
            int y1 = 440 - (int) (sequence[i] * 390);
            int x2 = 80 + (i + 1) * 850 / (limit - 1);
            int y2 = 440 - (int) (sequence[i + 1] * 390);
            g.fillOval(x1 - 2, y1 - 2, 5, 5);
            g.drawLine(x1, y1, x2, y2);
        }

        g.setColor(Color.WHITE);
        g.fillRect(760, 58, 160, 38);
        g.setColor(Color.BLACK);
        g.drawRect(760, 58, 160, 38);
        g.setColor(new Color(31, 119, 180));
        g.fillOval(772, 68, 8, 8);
        g.setFont(new Font("SansSerif", Font.PLAIN, 12));
        g.setColor(Color.BLACK);
        g.drawString("Primeros 500 valores", 785, 77);

        g.dispose();
        ImageIO.write(image, "png", path.toFile());
    }
}
