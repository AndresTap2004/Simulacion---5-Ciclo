import csv
from pathlib import Path

import matplotlib.pyplot as plt

from modelo.lcg_model import LinearCongruentialGenerator


class LcgView:
    SAMPLE_SIZE = 10_000

    def mostrar(self, modelo: LinearCongruentialGenerator):
        states = modelo.generate_states(self.SAMPLE_SIZE)
        sequence = [state / modelo.M for state in states]
        project_root = Path(__file__).resolve().parents[2]
        img_dir = project_root / "img"
        img_dir.mkdir(parents=True, exist_ok=True)

        csv_path = img_dir / "secuencia_python.csv"
        with csv_path.open("w", newline="", encoding="utf-8") as output:
            writer = csv.writer(output)
            writer.writerow(("n", "X_n", "U_n"))
            for i, state in enumerate(states, start=1):
                writer.writerow((i, state, format(state / modelo.M, ".17g")))

        plt.figure(figsize=(10, 4))
        plt.plot(range(1, 501), sequence[:500], marker="o", markersize=2,
                 linestyle="none", alpha=0.6)
        plt.title("Generador Congruencial Lineal - Python")
        plt.xlabel("Indice (n)")
        plt.ylabel("Valor U(n)")
        plt.grid(True)
        plt.tight_layout()
        graph_path = img_dir / "secuencia_python.png"
        plt.savefig(graph_path, dpi=150)
        plt.close()

        print("--- GENERADOR CONGRUENCIAL LINEAL EN PYTHON ---")
        print(f"Semilla: {modelo.seed}")
        print(f"Valores generados: {len(states)}")
        print("\nPrimeras 20 observaciones:")
        print(f"{'Indice':<8} | {'X_n':<15} | {'U_n':<22}")
        print("-" * 52)
        for i, (state, value) in enumerate(zip(states, sequence), start=1):
            if i > 20:
                break
            print(f"{i:<8} | {state:<15} | {value:<22.15f}")

        java_csv = project_root / "img" / "secuencia_java.csv"
        if java_csv.exists():
            try:
                with java_csv.open(newline="", encoding="utf-8") as source:
                    reader = csv.DictReader(source)
                    java_states = [int(row["X_n"]) for row in reader]
                match = java_states[:20] == states[:20] and java_states == states
                print("\nComparacion con Java:")
                print("Coincidencia exacta de estados:", "SI" if match else "NO")
                if len(java_states) != len(states):
                    print("Filas diferentes:", len(states), "Python,", len(java_states), "Java")
            except (OSError, KeyError, ValueError) as error:
                print(f"\nNo fue posible comparar con Java: {error}")
        else:
            print("\nJava aun no ha generado secuencia_java.csv.")
        print("\nPeriodo completo:",
              "SI (2^32 estados)" if modelo.has_full_period() else "NO")
        print(f"CSV guardado en: {csv_path.resolve()}")
        print(f"Grafica guardada en: {graph_path.resolve()}")
