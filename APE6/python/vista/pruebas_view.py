from pathlib import Path

import numpy as np
import matplotlib.pyplot as plt
from scipy import stats

from modelo.pruebas_model import ResultadoPruebas
from modelo.lcg_model import LCG


class PruebasView:
    ALFA = 0.05

    def mostrar(self, resultados: list[ResultadoPruebas], seed: int = 12345):
        print("--- VALIDACION ESTADISTICA DE NUMEROS PSEUDOALEATORIOS ---")
        print("Alpha: 0.05 | Chi2 intervalos: 10")
        print(f"{'N':<10} | {'Chi2':<12} | {'Chi2 p':<12} | "
              f"{'KS':<12} | {'KS p':<12} | {'Tiempo (s)':<12}")
        print("-" * 82)
        for r in resultados:
            print(f"{r.n:<10} | {r.chi2:<12.6f} | {r.chi2_p:<12.6f} | "
                  f"{r.ks:<12.6f} | {r.ks_p:<12.6f} | {r.tiempo:<12.6f}")

        r10000 = resultados[1]
        decision_chi = "No se rechaza H0" if r10000.chi2_p >= self.ALFA else "Se rechaza H0"
        decision_ks = "No se rechaza H0" if r10000.ks_p >= self.ALFA else "Se rechaza H0"
        print("\nDetalle N = 10000:")
        print(f"Chi-cuadrado: estadistico={r10000.chi2:.6f}, "
              f"gl={r10000.gl}, p={r10000.chi2_p:.6f}, {decision_chi}")
        print(f"Frecuencias observadas: {r10000.observa_chi}")
        print(f"Frecuencia esperada por intervalo: {r10000.frecuencia_esperada:.2f}")
        print(f"Kolmogorov-Smirnov: D={r10000.ks:.6f}, "
              f"p={r10000.ks_p:.6f}, {decision_ks}")

        datos, _ = LCG(seed).generar_secuencia(10_000)
        self.guardar_grafica(datos)

    def guardar_grafica(self, datos: list[float]):
        project_root = Path(__file__).resolve().parents[2]
        img_dir = project_root / "img"
        img_dir.mkdir(parents=True, exist_ok=True)

        ordenados = np.sort(np.asarray(datos))
        empirica = np.arange(1, len(ordenados) + 1) / len(ordenados)
        plt.figure(figsize=(9, 5))
        plt.plot(ordenados, empirica, label="Distribucion acumulada empirica",
                 color="#1f77b4", linewidth=1.5)
        plt.plot([0, 1], [0, 1], label="Distribucion uniforme teorica",
                 color="#d62728", linestyle="--", linewidth=2)
        plt.title("Kolmogorov-Smirnov (N = 10000)")
        plt.xlabel("Valores pseudoaleatorios")
        plt.ylabel("Distribucion acumulada")
        plt.legend(loc="lower right")
        plt.grid(True, linestyle=":", alpha=0.6)
        plt.tight_layout()

        path = img_dir / "grafica_ks_10000_python.png"
        plt.savefig(path, dpi=300)
        plt.close()
        print(f"Grafica KS guardada en: {path.resolve()}")
