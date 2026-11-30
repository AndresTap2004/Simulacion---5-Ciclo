package modelo;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class AceptacionRechazoModel {
    private final String nombre;
    private final double constante;
    private final String criterio;
    private final double eficienciaTeorica;
    private final boolean complementaria;
    private double[] aceptados;
    private double[] rechazados;
    private int candidatos;

    public AceptacionRechazoModel(
            String nombre,
            double constante,
            String criterio,
            double eficienciaTeorica,
            boolean complementaria) {
        this.nombre = nombre;
        this.constante = constante;
        this.criterio = criterio;
        this.eficienciaTeorica = eficienciaTeorica;
        this.complementaria = complementaria;
    }

    public void ejecutar(int candidatos, long semilla) {
        if (candidatos <= 0) {
            throw new IllegalArgumentException("El número de candidatos debe ser mayor que cero.");
        }

        Random generador = new Random(semilla);
        List<Double> listaAceptados = new ArrayList<>();
        List<Double> listaRechazados = new ArrayList<>();

        for (int i = 0; i < candidatos; i++) {
            double x = generador.nextDouble();
            double u = generador.nextDouble();
            double funcionObjetivo = complementaria ? 3.0 * x * x : 2.0 * x;
            double funcionPropuesta = 1.0;
            double razon = funcionObjetivo / (constante * funcionPropuesta);

            if (u <= razon) {
                listaAceptados.add(x);
            } else {
                listaRechazados.add(x);
            }
        }

        aceptados = convertir(listaAceptados);
        rechazados = convertir(listaRechazados);
        this.candidatos = candidatos;
    }

    public String getNombre() {
        return nombre;
    }

    public double getConstante() {
        return constante;
    }

    public String getCriterio() {
        return criterio;
    }

    public double getEficienciaTeorica() {
        return eficienciaTeorica;
    }

    public int getCandidatos() {
        return candidatos;
    }

    public int getAceptados() {
        return aceptados.length;
    }

    public int getRechazados() {
        return rechazados.length;
    }

    public double getEficienciaExperimental() {
        return candidatos == 0 ? 0.0 : (double) aceptados.length / candidatos * 100.0;
    }

    public double[] getAceptadosArray() {
        return aceptados.clone();
    }

    public double[] getRechazadosArray() {
        return rechazados.clone();
    }

    public boolean esComplementaria() {
        return complementaria;
    }

    public double evaluarObjetivo(double x) {
        return complementaria ? 3.0 * x * x : 2.0 * x;
    }

    private static double[] convertir(List<Double> valores) {
        double[] resultado = new double[valores.size()];
        for (int i = 0; i < valores.size(); i++) {
            resultado[i] = valores.get(i);
        }
        return resultado;
    }
}
