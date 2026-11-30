import numpy as np
from scipy import stats

from modelo.lcg_model import LCG
from modelo.pruebas_model import ResultadoPruebas


class PruebasController:
    TAMANIOS = (1000, 10_000, 100_000, 1_000_000)
    ALFA = 0.05

    def __init__(self, seed: int = 12345):
        self.seed = seed

    def ejecutar(self) -> list[ResultadoPruebas]:
        resultados = []
        for n in self.TAMANIOS:
            datos, tiempo = LCG(self.seed).generar_secuencia(n)
            secuencia = np.asarray(datos, dtype=float)

            observadas, _ = np.histogram(secuencia, bins=10, range=(0.0, 1.0))
            esperada = n / 10
            chi2 = float(np.sum((observadas - esperada) ** 2 / esperada))
            chi2_p = float(stats.chi2.sf(chi2, 9))

            ks_resultado = stats.kstest(secuencia, "uniform", args=(0, 1),
                                        alternative="two-sided", method="auto")
            ks = float(ks_resultado.statistic)
            ks_p = float(ks_resultado.pvalue)

            resultados.append(ResultadoPruebas(
                n=n,
                chi2=chi2,
                chi2_p=chi2_p,
                gl=9,
                ks=ks,
                ks_p=ks_p,
                tiempo=tiempo,
                observa_chi=observadas.tolist(),
                frecuencia_esperada=esperada,
            ))
        return resultados
