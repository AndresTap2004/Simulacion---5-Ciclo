from pathlib import Path

import matplotlib

matplotlib.use("Agg")

import matplotlib.pyplot as plt
import numpy as np


class TransformadaInversaView:
    def __init__(self, directorio_salida=None):
        raiz_proyecto = Path(__file__).resolve().parents[2]
        self.directorio_salida = Path(directorio_salida or raiz_proyecto / "img")

    def mostrar_resultados(self, modelo):
        estadisticas_u = modelo.obtener_estadisticas_uniformes()
        resultados = modelo.obtener_resultados_exponenciales()
        muestra_base = modelo.muestras_exponenciales[0.5]

        print("Muestra uniforme U(0,1)")
        print(f"Cantidad de datos: {estadisticas_u['cantidad']}")
        print(f"Media experimental: {estadisticas_u['media']:.6f}")
        print(f"Varianza muestral: {estadisticas_u['varianza']:.6f}")
        print("Primeros 10 valores U:")
        print(np.array2string(modelo.uniformes[:10], precision=6, separator=", "))
        print("\nTransformada inversa con lambda = 0.5")
        print(f"Cantidad de datos generados: {muestra_base.size}")
        print("Primeros 10 valores X:")
        print(np.array2string(muestra_base[:10], precision=6, separator=", "))

        encabezado = (
            f"{'Lambda':>8} | {'Media teórica':>13} | {'Media exp.':>11} | "
            f"{'Error media %':>13} | {'Var. teórica':>12} | "
            f"{'Var. exp.':>10} | {'Error var. %':>12}"
        )
        print("\nComparación de estadísticas exponenciales")
        print(encabezado)
        print("-" * len(encabezado))
        for resultado in resultados:
            print(
                f"{resultado['lambda']:8.1f} | "
                f"{resultado['media_teorica']:13.6f} | "
                f"{resultado['media_experimental']:11.6f} | "
                f"{resultado['error_media_pct']:13.4f} | "
                f"{resultado['varianza_teorica']:12.6f} | "
                f"{resultado['varianza_experimental']:10.6f} | "
                f"{resultado['error_varianza_pct']:12.4f}"
            )

    def generar_graficas(self, modelo):
        self.directorio_salida.mkdir(parents=True, exist_ok=True)
        resultados = modelo.obtener_resultados_exponenciales()
        rutas = (
            self.directorio_salida / "histograma_uniforme_python.png",
            self.directorio_salida / "exponencial_lambda_0_5_python.png",
            self.directorio_salida / "comparacion_lambda_python.png",
        )
        self._graficar_uniformes(modelo.uniformes, rutas[0])
        self._graficar_exponencial(resultados[0], rutas[1])
        self._graficar_comparacion(resultados, rutas[2])
        return rutas

    @staticmethod
    def _graficar_uniformes(muestra, ruta):
        figura, eje = plt.subplots(figsize=(9, 6))
        eje.hist(
            muestra,
            bins=30,
            range=(0.0, 1.0),
            density=True,
            color="#4C78A8",
            edgecolor="white",
            label="Muestra U(0,1)",
        )
        eje.axhline(1.0, color="#E45756", linestyle="--", label="Densidad teórica")
        eje.set_title("Histograma de la distribución uniforme U(0,1)")
        eje.set_xlabel("Valor de U")
        eje.set_ylabel("Densidad")
        eje.set_xlim(0.0, 1.0)
        eje.legend()
        eje.grid(axis="y", alpha=0.25)
        figura.tight_layout()
        figura.savefig(ruta, dpi=150)
        plt.close(figura)

    @staticmethod
    def _graficar_exponencial(resultado, ruta):
        muestra = resultado["muestra"]
        tasa = resultado["lambda"]
        limite_x = float(np.quantile(muestra, 0.995))
        bordes = np.linspace(0.0, limite_x, 41)
        conteos, bordes = np.histogram(muestra, bins=bordes)
        densidad = conteos / (muestra.size * np.diff(bordes))
        curva_x = np.linspace(0.0, limite_x, 400)

        figura, eje = plt.subplots(figsize=(9, 6))
        eje.stairs(
            densidad,
            bordes,
            color="#4C78A8",
            linewidth=1.5,
            label="Histograma experimental",
        )
        eje.plot(
            curva_x,
            tasa * np.exp(-tasa * curva_x),
            color="#E45756",
            linestyle="--",
            linewidth=2,
            label=f"Densidad teórica (lambda={tasa:g})",
        )
        eje.set_title("Transformada inversa: distribución exponencial")
        eje.set_xlabel("Valor de X")
        eje.set_ylabel("Densidad")
        eje.legend()
        eje.grid(axis="y", alpha=0.25)
        figura.tight_layout()
        figura.savefig(ruta, dpi=150)
        plt.close(figura)

    @staticmethod
    def _graficar_comparacion(resultados, ruta):
        tasa_base = resultados[0]["lambda"]
        limite_x = float(np.quantile(resultados[0]["muestra"], 0.995))
        bordes = np.linspace(0.0, limite_x, 41)
        curva_x = np.linspace(0.0, limite_x, 400)
        colores = ("#4C78A8", "#F58518", "#54A24B")

        figura, eje = plt.subplots(figsize=(10, 6))
        for resultado, color in zip(resultados, colores):
            tasa = resultado["lambda"]
            muestra = resultado["muestra"]
            conteos, bordes_actuales = np.histogram(muestra, bins=bordes)
            densidad = conteos / (muestra.size * np.diff(bordes_actuales))
            eje.stairs(
                densidad,
                bordes_actuales,
                color=color,
                linewidth=1.5,
                label=f"Muestra lambda={tasa:g}",
            )
            eje.plot(
                curva_x,
                tasa * np.exp(-tasa * curva_x),
                color=color,
                linestyle="--",
                linewidth=1.8,
                label=f"Teórica lambda={tasa:g}",
            )

        eje.set_title("Distribuciones exponenciales para distintos valores de lambda")
        eje.set_xlabel("Valor de X")
        eje.set_ylabel("Densidad")
        eje.set_xlim(0.0, limite_x)
        eje.legend(ncol=2)
        eje.grid(axis="y", alpha=0.25)
        figura.tight_layout()
        figura.savefig(ruta, dpi=150)
        plt.close(figura)
