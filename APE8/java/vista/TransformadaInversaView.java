package vista;

import modelo.TransformadaInversaModel;

import javax.imageio.ImageIO;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Stroke;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;

public class TransformadaInversaView {
    private static final int ANCHO = 1200;
    private static final int ALTO = 760;
    private static final int IZQUIERDA = 100;
    private static final int DERECHA = 1140;
    private static final int ARRIBA = 105;
    private static final int ABAJO = 610;
    private static final Color AZUL = new Color(76, 120, 168);
    private static final Color ROJO = new Color(228, 87, 86);
    private static final Color[] COLORES = {
            new Color(76, 120, 168),
            new Color(245, 133, 24),
            new Color(84, 162, 75)
    };

    public void mostrarResultados(TransformadaInversaModel modelo) {
        double[] uniformes = modelo.getMuestraUniforme();
        double[] muestraBase = modelo.getMuestraExponencial(0);

        System.out.println("Muestra uniforme U(0,1)");
        System.out.printf(Locale.ROOT, "Cantidad de datos: %d%n", modelo.getTamanioMuestra());
        System.out.printf(Locale.ROOT, "Media experimental: %.6f%n", modelo.getMediaUniforme());
        System.out.printf(Locale.ROOT, "Varianza muestral: %.6f%n", modelo.getVarianzaUniforme());
        System.out.println("Primeros 10 valores U:");
        imprimirPrimerosDiez(uniformes);

        System.out.println("\nTransformada inversa con lambda = 0.5");
        System.out.printf(Locale.ROOT, "Cantidad de datos generados: %d%n", muestraBase.length);
        System.out.println("Primeros 10 valores X:");
        imprimirPrimerosDiez(muestraBase);

        System.out.println("\nComparación de estadísticas exponenciales");
        System.out.println("Lambda | Media teórica | Media exp. | Error media % | Var. teórica | Var. exp. | Error var. %");
        for (int i = 0; i < modelo.getTasasLambda().length; i++) {
            System.out.printf(
                    Locale.ROOT,
                    "%6.1f | %13.6f | %10.6f | %13.4f | %12.6f | %9.6f | %12.4f%n",
                    modelo.getTasasLambda()[i],
                    modelo.getMediaTeorica(i),
                    modelo.getMediaExponencial(i),
                    modelo.getErrorMediaPorcentual(i),
                    modelo.getVarianzaTeorica(i),
                    modelo.getVarianzaExponencial(i),
                    modelo.getErrorVarianzaPorcentual(i));
        }
    }

    public void generarGraficas(TransformadaInversaModel modelo, Path directorioSalida)
            throws IOException {
        directorioSalida = directorioSalida.toAbsolutePath().normalize();
        Files.createDirectories(directorioSalida);
        Path histograma = directorioSalida.resolve("histograma_uniforme_java.png");
        Path exponencial = directorioSalida.resolve("exponencial_lambda_0_5_java.png");
        Path comparacion = directorioSalida.resolve("comparacion_lambda_java.png");
        graficarUniformes(modelo.getMuestraUniforme(), histograma);
        graficarExponencial(modelo, exponencial);
        graficarComparacion(modelo, comparacion);
        System.out.println("\nGráficas guardadas:");
        System.out.println("- " + histograma);
        System.out.println("- " + exponencial);
        System.out.println("- " + comparacion);
    }

    private void graficarUniformes(double[] muestra, Path archivo) throws IOException {
        BufferedImage imagen = crearLienzo("Histograma de la distribución uniforme U(0,1)");
        Graphics2D graficos = imagen.createGraphics();
        try {
            prepararGraficos(graficos);
            double[] densidades = calcularHistograma(muestra, 30, 0.0, 1.0);
            dibujarEjes(graficos, "Valor de U", "Densidad", 0.0, 1.0, 0.0, 1.5);
            dibujarBarras(graficos, densidades, 1.5, AZUL);
            dibujarLinea(graficos, new double[]{0.0, 1.0}, new double[]{1.0, 1.0},
                    0.0, 1.0, 0.0, 1.5, ROJO, true);
            dibujarLeyenda(graficos, new String[]{"Muestra U(0,1)", "Densidad teórica"},
                    new Color[]{AZUL, ROJO}, new boolean[]{false, true}, 2, 0);
        } finally {
            graficos.dispose();
        }
        ImageIO.write(imagen, "png", archivo.toFile());
    }

    private void graficarExponencial(TransformadaInversaModel modelo, Path archivo)
            throws IOException {
        double tasa = modelo.getTasasLambda()[0];
        double[] muestra = modelo.getMuestraExponencial(0);
        double limiteX = modelo.getCuantilExponencial(0, 0.995);
        double[] densidades = calcularHistograma(muestra, 40, 0.0, limiteX);
        BufferedImage imagen = crearLienzo("Transformada inversa: distribución exponencial");
        Graphics2D graficos = imagen.createGraphics();
        try {
            prepararGraficos(graficos);
            double maximoY = maximo(densidades) * 1.2;
            dibujarEjes(graficos, "Valor de X", "Densidad", 0.0, limiteX, 0.0, maximoY);
            dibujarBarras(graficos, densidades, maximoY, AZUL);
            double[] x = new double[301];
            double[] y = new double[x.length];
            for (int i = 0; i < x.length; i++) {
                x[i] = limiteX * i / (x.length - 1.0);
                y[i] = tasa * Math.exp(-tasa * x[i]);
            }
            dibujarLinea(graficos, x, y, 0.0, limiteX, 0.0, maximoY, ROJO, true);
            dibujarLeyenda(
                    graficos,
                    new String[]{"Histograma experimental", String.format(Locale.ROOT, "Densidad teórica (lambda=%.1f)", tasa)},
                    new Color[]{AZUL, ROJO},
                    new boolean[]{false, true},
                    2,
                    0);
        } finally {
            graficos.dispose();
        }
        ImageIO.write(imagen, "png", archivo.toFile());
    }

    private void graficarComparacion(TransformadaInversaModel modelo, Path archivo)
            throws IOException {
        int cantidadTasas = modelo.getTasasLambda().length;
        double limiteX = modelo.getCuantilExponencial(0, 0.995);
        double[][] histogramas = new double[cantidadTasas][];
        double maximoY = 0.0;
        for (int i = 0; i < cantidadTasas; i++) {
            histogramas[i] = calcularHistograma(
                    modelo.getMuestraExponencial(i), 40, 0.0, limiteX);
            maximoY = Math.max(maximoY, maximo(histogramas[i]));
            maximoY = Math.max(maximoY, modelo.getTasasLambda()[i]);
        }
        maximoY *= 1.15;

        BufferedImage imagen = crearLienzo("Distribuciones exponenciales para distintos valores de lambda");
        Graphics2D graficos = imagen.createGraphics();
        try {
            prepararGraficos(graficos);
            dibujarEjes(graficos, "Valor de X", "Densidad", 0.0, limiteX, 0.0, maximoY);
            String[] etiquetas = new String[cantidadTasas * 2];
            Color[] colores = new Color[etiquetas.length];
            boolean[] discontinuas = new boolean[etiquetas.length];
            for (int i = 0; i < cantidadTasas; i++) {
                double tasa = modelo.getTasasLambda()[i];
                dibujarLineaHistograma(
                        graficos, histogramas[i], 0.0, limiteX, maximoY, COLORES[i]);
                double[] x = new double[301];
                double[] y = new double[x.length];
                for (int punto = 0; punto < x.length; punto++) {
                    x[punto] = limiteX * punto / (x.length - 1.0);
                    y[punto] = tasa * Math.exp(-tasa * x[punto]);
                }
                dibujarLinea(graficos, x, y, 0.0, limiteX, 0.0, maximoY, COLORES[i], true);
                etiquetas[i * 2] = String.format(Locale.ROOT, "Muestra lambda=%.1f", tasa);
                etiquetas[i * 2 + 1] = String.format(Locale.ROOT, "Teórica lambda=%.1f", tasa);
                colores[i * 2] = COLORES[i];
                colores[i * 2 + 1] = COLORES[i];
                discontinuas[i * 2] = false;
                discontinuas[i * 2 + 1] = true;
            }
            dibujarLeyenda(graficos, etiquetas, colores, discontinuas, 3, 0);
        } finally {
            graficos.dispose();
        }
        ImageIO.write(imagen, "png", archivo.toFile());
    }

    private BufferedImage crearLienzo(String titulo) {
        BufferedImage imagen = new BufferedImage(ANCHO, ALTO, BufferedImage.TYPE_INT_RGB);
        Graphics2D graficos = imagen.createGraphics();
        prepararGraficos(graficos);
        graficos.setColor(Color.WHITE);
        graficos.fillRect(0, 0, ANCHO, ALTO);
        graficos.setColor(Color.BLACK);
        graficos.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 22));
        FontMetrics metricas = graficos.getFontMetrics();
        graficos.drawString(titulo, (ANCHO - metricas.stringWidth(titulo)) / 2, 48);
        graficos.dispose();
        return imagen;
    }

    private void dibujarEjes(
            Graphics2D graficos,
            String etiquetaX,
            String etiquetaY,
            double minimoX,
            double maximoX,
            double minimoY,
            double maximoY) {
        graficos.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
        for (int marca = 0; marca <= 5; marca++) {
            int y = ABAJO - marca * (ABAJO - ARRIBA) / 5;
            double valorY = minimoY + (maximoY - minimoY) * marca / 5.0;
            graficos.setColor(new Color(225, 225, 225));
            graficos.drawLine(IZQUIERDA, y, DERECHA, y);
            graficos.setColor(Color.DARK_GRAY);
            graficos.drawString(String.format(Locale.ROOT, "%.3f", valorY), 25, y + 5);
        }
        graficos.setColor(Color.DARK_GRAY);
        graficos.drawLine(IZQUIERDA, ARRIBA, IZQUIERDA, ABAJO);
        graficos.drawLine(IZQUIERDA, ABAJO, DERECHA, ABAJO);
        FontMetrics metricas = graficos.getFontMetrics();
        graficos.drawString(etiquetaX, (IZQUIERDA + DERECHA - metricas.stringWidth(etiquetaX)) / 2, ABAJO + 38);
        graficos.drawString(etiquetaY, 20, ARRIBA - 18);
        graficos.setColor(Color.DARK_GRAY);
        for (int marca = 0; marca <= 5; marca++) {
            double valorX = minimoX + (maximoX - minimoX) * marca / 5.0;
            int x = transformarX(valorX, minimoX, maximoX);
            graficos.drawLine(x, ABAJO, x, ABAJO + 5);
            graficos.drawString(String.format(Locale.ROOT, "%.2f", valorX), x - 18, ABAJO + 20);
        }
    }

    private void dibujarBarras(
            Graphics2D graficos,
            double[] densidades,
            double maximoY,
            Color color) {
        int cantidadBarras = densidades.length;
        double anchoBarra = (double) (DERECHA - IZQUIERDA) / cantidadBarras;
        graficos.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 170));
        for (int i = 0; i < densidades.length; i++) {
            int altura = (int) Math.round(densidades[i] / maximoY * (ABAJO - ARRIBA));
            int x = IZQUIERDA + (int) Math.round(i * anchoBarra);
            graficos.fillRect(x + 1, ABAJO - altura, Math.max(1, (int) anchoBarra - 2), altura);
        }
    }

    private void dibujarLineaHistograma(
            Graphics2D graficos, double[] densidades, double minimoX, double maximoX,
            double maximoY, Color color) {
        double ancho = (maximoX - minimoX) / densidades.length;
        graficos.setColor(color);
        graficos.setStroke(new BasicStroke(2));
        for (int i = 0; i < densidades.length; i++) {
            double x1 = minimoX + i * ancho;
            double x2 = x1 + ancho;
            int px1 = transformarX(x1, minimoX, maximoX);
            int px2 = transformarX(x2, minimoX, maximoX);
            int py = transformarY(densidades[i], 0.0, maximoY);
            graficos.drawLine(px1, py, px2, py);
        }
    }

    private void dibujarLinea(
            Graphics2D graficos, double[] valoresX, double[] valoresY,
            double minimoX, double maximoX, double minimoY, double maximoY,
            Color color, boolean discontinua) {
        Stroke anterior = graficos.getStroke();
        graficos.setColor(color);
        graficos.setStroke(discontinua
                ? new BasicStroke(2, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL, 0, new float[]{8, 6}, 0)
                : new BasicStroke(2));
        for (int i = 1; i < valoresX.length; i++) {
            graficos.drawLine(
                    transformarX(valoresX[i - 1], minimoX, maximoX),
                    transformarY(valoresY[i - 1], minimoY, maximoY),
                    transformarX(valoresX[i], minimoX, maximoX),
                    transformarY(valoresY[i], minimoY, maximoY));
        }
        graficos.setStroke(anterior);
    }

    private void dibujarLeyenda(
            Graphics2D graficos, String[] etiquetas, Color[] colores,
            boolean[] discontinuas, int columnas, int posicionY) {
        int filaAltura = 24;
        int filas = (etiquetas.length + columnas - 1) / columnas;
        int anchoColumna = 260;
        int anchoTotal = columnas * anchoColumna;
        int xInicial = (ANCHO - anchoTotal) / 2;
        int yInicial = posicionY == 0 ? ABAJO + 65 : posicionY;
        graficos.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
        for (int i = 0; i < etiquetas.length; i++) {
            int columna = i / filas;
            int fila = i % filas;
            int x = xInicial + columna * anchoColumna;
            int y = yInicial + fila * filaAltura;
            Stroke anterior = graficos.getStroke();
            graficos.setColor(colores[i]);
            graficos.setStroke(discontinuas[i]
                    ? new BasicStroke(2, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL, 0, new float[]{6, 4}, 0)
                    : new BasicStroke(2));
            graficos.drawLine(x, y, x + 28, y);
            graficos.setStroke(anterior);
            graficos.setColor(Color.DARK_GRAY);
            graficos.drawString(etiquetas[i], x + 36, y + 5);
        }
    }

    private static double[] calcularHistograma(double[] muestra, int bins, double minimo, double maximo) {
        double[] densidades = new double[bins];
        double ancho = (maximo - minimo) / bins;
        for (double valor : muestra) {
            if (valor >= minimo && valor <= maximo) {
                int indice = (int) ((valor - minimo) / ancho);
                if (indice == bins) {
                    indice--;
                }
                densidades[indice] += 1.0 / (muestra.length * ancho);
            }
        }
        return densidades;
    }

    private static double maximo(double[] valores) {
        double resultado = 0.0;
        for (double valor : valores) {
            resultado = Math.max(resultado, valor);
        }
        return resultado;
    }

    private static void imprimirPrimerosDiez(double[] muestra) {
        for (int i = 0; i < Math.min(10, muestra.length); i++) {
            System.out.printf(Locale.ROOT, "%s%.6f", i == 0 ? "" : ", ", muestra[i]);
        }
        System.out.println();
    }

    private static void prepararGraficos(Graphics2D graficos) {
        graficos.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        graficos.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
    }

    private static int transformarX(double valor, double minimo, double maximo) {
        return IZQUIERDA + (int) Math.round((valor - minimo) / (maximo - minimo) * (DERECHA - IZQUIERDA));
    }

    private static int transformarY(double valor, double minimo, double maximo) {
        return ABAJO - (int) Math.round((valor - minimo) / (maximo - minimo) * (ABAJO - ARRIBA));
    }
}
