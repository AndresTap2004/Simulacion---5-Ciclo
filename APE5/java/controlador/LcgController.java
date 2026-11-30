package controlador;

import modelo.LinearCongruentialGenerator;

public class LcgController {
    public LinearCongruentialGenerator procesar(long seed) {
        LinearCongruentialGenerator modelo = new LinearCongruentialGenerator(seed);
        return modelo;
    }
}
