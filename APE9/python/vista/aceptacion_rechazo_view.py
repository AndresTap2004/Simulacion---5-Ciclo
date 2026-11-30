from pathlib import Path

import matplotlib

matplotlib.use("Agg")

import matplotlib.pyplot as plt
import numpy as np


class AceptacionRechazoView:
    def __init__(self, directorio_salida=None):
        raiz = Path(__file__).resolve().parents[2]
        self.directorio_salida = Path(directorio_salida or raiz / "img")

    def mostrar_resultados(self, resultados):
        modelo = resultados[0]
        print("MÉTODO DE ACEPTACIÓN-RECHAZO DE VON NEUMANN")
        print(f"Distribución objetivo: {modelo.nombre}")
        print(f"Criterio de aceptación: {modelo.criterio}")
        print(f"Constante M: {modelo.constante:g}")
        print(f"Eficiencia teórica: {modelo.eficiencia_teorica:.2f}%")

        encabezado = (
            f"{'Candidatos':>10} | {'Aceptados':>10} | {'Rechazados':>11} | "
            f"{'Efic. exp. %':>13} | {'Efic. teórica %':>16}"
        )
        print("\n" + encabezado)
        print("-" * len(encabezado))
        for resultado in resultados:
            print(
                f"{resultado.candidatos_generados:10d} | "
                f"{resultado.aceptados.size:10d} | "
                f"{resultado.rechazados.size:11d} | "
                f"{resultado.eficiencia_experimental:13.2f} | "
                f"{resultado.eficiencia_teorica:16.2f}"
            )

    def generar_graficas(self, resultados):
        self.directorio_salida.mkdir(parents=True, exist_ok=True)
        rutas = []

        for resultado in resultados:
            n = resultado.candidatos_generados
            ruta_hist = self.directorio_salida / (
                f"aceptacion_rechazo_{n}_{'complementaria' if resultado.constante == 3 else 'principal'}_python.png"
            )
            ruta_acep_rech = self.directorio_salida / (
                f"aceptados_rechazados_{n}_{'complementaria' if resultado.constante == 3 else 'principal'}_python.png"
            )
            self._graficar_distribucion(resultado, ruta_hist)
            self._graficar_aceptados_rechazados(resultado, ruta_acep_rech)
            rutas.extend((ruta_hist, ruta_acep_rech))
        return rutas

    def _graficar_distribucion(self, resultado, ruta):
        figura, eje = plt.subplots(figsize=(9, 6))
        eje.hist(
            resultado.aceptados,
            bins=30,
            range=(0.0, 1.0),
            density=True,
            color="#4C78A8",
            edgecolor="white",
            label="Aceptados",
        )
        x = np.linspace(0.0, 1.0, 400)
        y = np.asarray([resultado.objetivo(valor) for valor in x])
        eje.plot(x, y, color="#E45756", linestyle="--", linewidth=2,
                 label=f"Densidad teórica: {resultado.nombre}")
        eje.set_title(f"Histograma y densidad teórica (N = {resultado.candidatos_generados})")
        eje.set_xlabel("Valor aceptado X")
        eje.set_ylabel("Densidad")
        eje.set_xlim(0.0, 1.0)
        eje.legend()
        eje.grid(axis="y", alpha=0.25)
        figura.tight_layout()
        figura.savefig(ruta, dpi=150)
        plt.close(figura)

    def _graficar_aceptados_rechazados(self, resultado, ruta):
        figura, eje = plt.subplots(figsize=(9, 6))
        eje.hist(
            [resultado.aceptados, resultado.rechazados],
            bins=30,
            range=(0.0, 1.0),
            label=("Aceptados", "Rechazados"),
            color=("#4C78A8", "#E45756"),
            alpha=0.85,
            edgecolor="white",
        )
        eje.set_title(
            f"Candidatos aceptados y rechazados (N = {resultado.candidatos_generados})"
        )
        eje.set_xlabel("Valor X")
        eje.set_ylabel("Frecuencia")
        eje.legend()
        eje.grid(axis="y", alpha=0.25)
        figura.tight_layout()
        figura.savefig(ruta, dpi=150)
        plt.close(figura)
