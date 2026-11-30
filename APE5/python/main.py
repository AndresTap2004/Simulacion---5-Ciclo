import os
import sys

sys.path.append(os.path.abspath(os.path.dirname(__file__)))

from controlador.lcg_controller import LcgController
from vista.lcg_view import LcgView


def main():
    import argparse
    parser = argparse.ArgumentParser(description="Generador Congruencial Lineal")
    parser.add_argument("--seed", type=int, default=12345)
    args = parser.parse_args()

    controlador = LcgController()
    modelo = controlador.procesar(args.seed)
    vista = LcgView()
    vista.mostrar(modelo)


if __name__ == "__main__":
    main()
