import numpy as np


class AceptacionRechazoModel:
    """Implementa el modelo matematico de aceptacion-rechazo."""

    def __init__(self, nombre, objetivo, propuesta, constante, criterio, eficiencia_teorica):
        self.nombre = nombre
        self.objetivo = objetivo
        self.propuesta = propuesta
        self.constante = constante
        self.criterio = criterio
        self.eficiencia_teorica = eficiencia_teorica
        self.aceptados = np.array([], dtype=float)
        self.rechazados = np.array([], dtype=float)

    def ejecutar(self, candidatos, semilla=12345):
        if candidatos <= 0:
            raise ValueError("El numero de candidatos debe ser mayor que cero.")

        generador = np.random.default_rng(semilla)
        aceptados = []
        rechazados = []

        for _ in range(candidatos):
            x = float(generador.random())
            u = float(generador.random())
            ratio = self.objetivo(x) / (self.constante * self.propuesta(x))

            if u <= ratio:
                aceptados.append(x)
            else:
                rechazados.append(x)

        self.aceptados = np.asarray(aceptados, dtype=float)
        self.rechazados = np.asarray(rechazados, dtype=float)
        return self

    @property
    def candidatos_generados(self):
        return int(self.aceptados.size + self.rechazados.size)

    @property
    def eficiencia_experimental(self):
        if self.candidatos_generados == 0:
            return 0.0
        return self.aceptados.size / self.candidatos_generados * 100.0
