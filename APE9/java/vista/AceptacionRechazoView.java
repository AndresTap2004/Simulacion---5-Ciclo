package vista;

import modelo.AceptacionRechazoModel;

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

public class AceptacionRechazoView {
    private static final int ANCHO = 1000;
    private static final int ALTO = 620;
    private static final int IZQUIERDA = 100;
    private static final int DERECHA = 930;
    private static final int ARRIBA = 90;
    private static final int ABAJO = 520;

    public void mostrarResultados(AceptacionRechazoModel[] resultados) {
        AceptacionRechazoModel modelo = resultados[0];
        System.out.println("METODO DE ACEPTACION-RECHAZO DE VON NEUMANN");
        System.out.println("Distribución objetivo: " + modelo.getNombre());
        System.out.println("Criterio de aceptación: " + modelo.getCriterio());
        System.out.printf(Locale.ROOT, "Constante M: %.0f%n", modelo.getConstante());
        System.out.printf(Locale.ROOT, "Eficiencia teórica: %.2f%%%n",
                modelo.getEficienciaTeorica());

        System.out.printf(Locale.ROOT,
                "%n%-12s | %-10s | %-11s | %-13s | %-16s%n",
                "Candidatos", "Aceptados", "Rechazados", "Efic. exp. %",
                "Efic. teórica %");
        System.out.println("----------------------------------------------------------------");
        for (AceptacionRechazoModel resultado : resultados) {
            System.out.printf(Locale.ROOT,
                    "%-12d | %-10d | %-11d | %-13.2f | %-16.2f%n",
                    resultado.getCandidatos(),
                    resultado.getAceptados(),
                    resultado.getRechazados(),
                    resultado.getEficienciaExperimental(),
                    resultado.getEficienciaTeorica());
        }

        try {
            Path directorio = Paths.get("..", "img");
            Files.createDirectories(directorio);
            for (AceptacionRechazoModel resultado : resultados) {
                String tipo = resultado.esComplementaria()
                        ? "complementaria" : "principal";
                generarHistograma(
                        directorio.resolve(
                                "aceptacion_rechazo_" + resultado.getCandidatos()
                                        + "_" + tipo + "_java.png"),
                        resultado);
                generarAceptadosRechazados(
                        directorio.resolve(
                                "aceptados_rechazados_" + resultado.getCandidatos()
                                        + "_" + tipo + "_java.png"),
                        resultado);
            }
            System.out.println("\nGráficas guardadas en:");
            System.out.println(directorio.toAbsolutePath().normalize());
        } catch (IOException e) {
            throw new IllegalStateException("No se pudieron guardar las gráficas", e);
        }
    }

    private void preparar(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
    }

    private void dibujarEjes(
            Graphics2D g,
            String titulo,
            String etiquetaX,
            String etiquetaY,
            double maximoY) {
        g.setColor(Color.WHITE);
        g.fillRect(0, 0, ANCHO, ALTO);
        g.setColor(Color.BLACK);
        g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 20));
        FontMetrics metricas = g.getFontMetrics();
        g.drawString(titulo, (ANCHO - metricas.stringWidth(titulo)) / 2, 42);

        g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
        g.setColor(Color.DARK_GRAY);
        g.drawLine(IZQUIERDA, ARRIBA, IZQUIERDA, ABAJO);
        g.drawLine(IZQUIERDA, ABAJO, DERECHA, ABAJO);

        for (int i = 0; i <= 10; i++) {
            int x = IZQUIERDA + i * (DERECHA - IZQUIERDA) / 10;
            g.setColor(new Color(225, 225, 225));
            g.drawLine(x, ARRIBA, x, ABAJO);
            g.setColor(Color.DARK_GRAY);
            g.drawString(String.format(Locale.ROOT, "%.1f", i / 10.0),
                    x - 10, ABAJO + 24);

            int y = ABAJO - i * (ABAJO - ARRIBA) / 10;
            g.setColor(new Color(225, 225, 225));
            g.drawLine(IZQUIERDA, y, DERECHA, y);
            g.setColor(Color.DARK_GRAY);
            g.drawString(String.format(Locale.ROOT, "%.2f", maximoY * i / 10.0),
                    25, y + 4);
        }

        g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
        FontMetrics etiquetaMetricas = g.getFontMetrics();
        g.drawString(etiquetaX,
                (IZQUIERDA + DERECHA - etiquetaMetricas.stringWidth(etiquetaX)) / 2,
                ABAJO + 48);

        Graphics2D ejeY = (Graphics2D) g.create();
        ejeY.translate(20, (ARRIBA + ABAJO) / 2);
        ejeY.rotate(-Math.PI / 2);
        FontMetrics ejeYMetricas = ejeY.getFontMetrics();
        ejeY.drawString(etiquetaY, -ejeYMetricas.stringWidth(etiquetaY) / 2, 0);
        ejeY.dispose();
    }

    private int[] calcularHistograma(double[] valores, int binCantidad,
                                     double minimo, double maximo) {
        int[] conteos = new int[binCantidad];
        for (double valor : valores) {
            int indice = (int) ((valor - minimo) / (maximo - minimo) * binCantidad);
            if (indice < 0) indice = 0;
            if (indice >= binCantidad) indice = binCantidad - 1;
            conteos[indice]++;
        }
        return conteos;
    }

    private void generarHistograma(Path ruta, AceptacionRechazoModel modelo)
            throws IOException {
        BufferedImage imagen = new BufferedImage(
                ANCHO, ALTO, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = imagen.createGraphics();
        preparar(g);
        int[] conteos = calcularHistograma(
                modelo.getAceptadosArray(), 30, 0.0, 1.0);
        double anchoBin = (double) (DERECHA - IZQUIERDA) / 30.0;
        double suma = modelo.getAceptados();
        double maximoDensidad = 0.0;
        for (int conteo : conteos) {
            maximoDensidad = Math.max(
                    maximoDensidad, conteo / (suma * (1.0 / 30.0)));
        }
        maximoDensidad = Math.max(
                maximoDensidad, modelo.esComplementaria() ? 3.0 : 2.0);
        dibujarEjes(g,
                "Histograma y densidad teórica (N = " + modelo.getCandidatos() + ")",
                "Valor aceptado X", "Densidad", maximoDensidad * 1.12);
        g.setColor(new Color(76, 120, 168));
        for (int i = 0; i < conteos.length; i++) {
            double densidad = conteos[i] / (suma * (1.0 / 30.0));
            int x = IZQUIERDA + i * (DERECHA - IZQUIERDA) / 30;
            int y = ABAJO - (int) (densidad / (maximoDensidad * 1.12)
                    * (ABAJO - ARRIBA));
            int ancho = (int) Math.max(1.0, anchoBin);
            g.fillRect(x, y, ancho - 1, ABAJO - y);
        }

        g.setColor(new Color(228, 87, 86));
        g.setStroke(new BasicStroke(2f));
        int xAnterior = IZQUIERDA;
        int yAnterior = 0;
        for (int i = 0; i <= 300; i++) {
            double x = i / 300.0;
            double densidad = modelo.evaluarObjetivo(x);
            int px = IZQUIERDA + (int) (x * (DERECHA - IZQUIERDA));
            int py = ABAJO - (int) (densidad / (maximoDensidad * 1.12)
                    * (ABAJO - ARRIBA));
            if (i > 0) g.drawLine(xAnterior, yAnterior, px, py);
            xAnterior = px;
            yAnterior = py;
        }

        dibujarLeyenda(g, modelo);
        g.dispose();
        ImageIO.write(imagen, "png", ruta.toFile());
    }

    private void dibujarLeyenda(Graphics2D g, AceptacionRechazoModel modelo) {
        g.setColor(Color.WHITE);
        g.fillRect(690, 54, 220, 68);
        g.setColor(Color.BLACK);
        g.drawRect(690, 54, 220, 68);
        g.setColor(new Color(76, 120, 168));
        g.fillRect(702, 66, 18, 12);
        g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
        g.setColor(Color.BLACK);
        g.drawString("Aceptados", 728, 77);
        g.setColor(new Color(228, 87, 86));
        g.setStroke(new BasicStroke(2f));
        g.drawLine(702, 103, 720, 103);
        g.setColor(Color.BLACK);
        g.drawString("Densidad teórica: " + modelo.getNombre(),
                728, 107);
    }

    private void generarAceptadosRechazados(
            Path ruta, AceptacionRechazoModel modelo) throws IOException {
        BufferedImage imagen = new BufferedImage(
                ANCHO, ALTO, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = imagen.createGraphics();
        preparar(g);
        int[] aceptados = calcularHistograma(
                modelo.getAceptadosArray(), 30, 0.0, 1.0);
        int[] rechazados = calcularHistograma(
                modelo.getRechazadosArray(), 30, 0.0, 1.0);
        int maximo = 1;
        for (int i = 0; i < 30; i++) {
            maximo = Math.max(maximo, Math.max(aceptados[i], rechazados[i]));
        }
        dibujarEjes(g,
                "Candidatos aceptados y rechazados (N = " + modelo.getCandidatos() + ")",
                "Valor X", "Frecuencia", maximo);

        int anchoBin = (DERECHA - IZQUIERDA) / 30;
        for (int i = 0; i < 30; i++) {
            int x = IZQUIERDA + i * anchoBin;
            int altoAceptado = (int) ((double) aceptados[i] / maximo
                    * (ABAJO - ARRIBA));
            int altoRechazado = (int) ((double) rechazados[i] / maximo
                    * (ABAJO - ARRIBA));
            g.setColor(new Color(76, 120, 168));
            g.fillRect(x, ABAJO - altoAceptado, anchoBin / 2 - 1, altoAceptado);
            g.setColor(new Color(228, 87, 86));
            g.fillRect(x + anchoBin / 2, ABAJO - altoRechazado,
                    anchoBin / 2 - 1, altoRechazado);
        }

        g.setColor(Color.WHITE);
        g.fillRect(720, 54, 190, 68);
        g.setColor(Color.BLACK);
        g.drawRect(720, 54, 190, 68);
        g.setColor(new Color(76, 120, 168));
        g.fillRect(733, 68, 15, 12);
        g.setColor(Color.BLACK);
        g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
        g.drawString("Aceptados", 756, 79);
        g.setColor(new Color(228, 87, 86));
        g.fillRect(733, 96, 15, 12);
        g.setColor(Color.BLACK);
        g.drawString("Rechazados", 756, 107);

        g.dispose();
        ImageIO.write(imagen, "png", ruta.toFile());
    }
}
