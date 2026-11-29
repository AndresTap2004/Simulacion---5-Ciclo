import numpy as np


class TransformadaInversaModel:
    def __init__(self, n, tasas_lambda):
        if n < 2:
            raise ValueError("El tamaño de muestra debe ser al menos 2.")
        if not tasas_lambda or any(
            not np.isfinite(tasa) or tasa <= 0 for tasa in tasas_lambda
        ):
            raise ValueError("Todas las tasas lambda deben ser finitas y mayores que cero.")

        self.n = n
        self.tasas_lambda = tuple(tasas_lambda)
        self.uniformes = np.array([], dtype=float)
        self.muestras_exponenciales = {}

    def generar_muestra_uniforme(self):
        self.uniformes = np.random.default_rng().random(self.n)
        self.uniformes[self.uniformes == 0.0] = np.nextafter(0.0, 1.0)
        return self.uniformes

    def aplicar_transformada_inversa(self):
        if self.uniformes.size != self.n:
            raise RuntimeError("Primero debe generarse la muestra uniforme.")

        self.muestras_exponenciales = {
            tasa: -np.log1p(-self.uniformes) / tasa
            for tasa in self.tasas_lambda
        }
        return self.muestras_exponenciales

    @staticmethod
    def calcular_media(muestra):
        return float(np.mean(muestra))

    @staticmethod
    def calcular_varianza_muestral(muestra):
        return float(np.var(muestra, ddof=1))

    @staticmethod
    def calcular_error_porcentual(experimental, teorico):
        return abs(experimental - teorico) / teorico * 100.0

    def obtener_estadisticas_uniformes(self):
        if self.uniformes.size != self.n:
            raise RuntimeError("Primero debe generarse la muestra uniforme.")
        return {
            "cantidad": int(self.uniformes.size),
            "media": self.calcular_media(self.uniformes),
            "varianza": self.calcular_varianza_muestral(self.uniformes),
        }

    def obtener_resultados_exponenciales(self):
        if not self.muestras_exponenciales:
            raise RuntimeError("Primero debe aplicarse la transformada inversa.")

        resultados = []
        for tasa in self.tasas_lambda:
            muestra = self.muestras_exponenciales[tasa]
            media_teorica = 1.0 / tasa
            varianza_teorica = 1.0 / tasa**2
            media_experimental = self.calcular_media(muestra)
            varianza_experimental = self.calcular_varianza_muestral(muestra)

            resultados.append(
                {
                    "lambda": tasa,
                    "muestra": muestra,
                    "media_teorica": media_teorica,
                    "media_experimental": media_experimental,
                    "error_media_pct": self.calcular_error_porcentual(
                        media_experimental, media_teorica
                    ),
                    "varianza_teorica": varianza_teorica,
                    "varianza_experimental": varianza_experimental,
                    "error_varianza_pct": self.calcular_error_porcentual(
                        varianza_experimental, varianza_teorica
                    ),
                }
            )
        return resultados
