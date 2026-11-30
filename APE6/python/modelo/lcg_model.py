import time


class LCG:
    A = 1664525
    C = 1013904223
    M = 2 ** 32

    def __init__(self, seed: int = 12345):
        self.seed = seed
        self.current = seed

    def generar_secuencia(self, n: int):
        datos = []
        inicio = time.perf_counter()
        for _ in range(n):
            self.current = (self.A * self.current + self.C) % self.M
            datos.append(self.current / self.M)
        tiempo = time.perf_counter() - inicio
        return datos, tiempo
