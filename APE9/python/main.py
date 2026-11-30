import os
import sys
import argparse

sys.path.append(os.path.abspath(os.path.dirname(__file__)))

from controlador.aceptacion_rechazo_controller import AceptacionRechazoController
from vista.aceptacion_rechazo_view import AceptacionRechazoView


def main():
    parser = argparse.ArgumentParser(
        description="Método de aceptación-rechazo de Von Neumann")
    parser.add_argument("--seed", type=int, default=12345)
    parser.add_argument(
        "--complementaria",
        action="store_true",
        help="Ejecutar f(x)=3x², M=3 y criterio U<=X²",
    )
    argumentos = parser.parse_args()

    controlador = AceptacionRechazoController(
        semilla=argumentos.seed,
        complementaria=argumentos.complementaria,
    )
    resultados = controlador.procesar()

    vista = AceptacionRechazoView()
    vista.mostrar_resultados(resultados)
    rutas = vista.generar_graficas(resultados)

    print("\nGráficas guardadas en:")
    directorio = rutas[0].resolve().parent
    print(f"{directorio}{os.sep}")


if __name__ == "__main__":
    main()
