import os
import sys
import argparse

sys.path.append(os.path.abspath(os.path.dirname(__file__)))

from controlador.pruebas_controller import PruebasController
from vista.pruebas_view import PruebasView


def main():
    parser = argparse.ArgumentParser(
        description="Validacion estadistica de numeros pseudoaleatorios")
    parser.add_argument("--seed", type=int, default=12345)
    args = parser.parse_args()

    controlador = PruebasController(args.seed)
    resultados = controlador.ejecutar()
    vista = PruebasView()
    vista.mostrar(resultados, args.seed)


if __name__ == "__main__":
    main()
