import os
import sys

sys.path.append(os.path.abspath(os.path.dirname(__file__)))

from controlador.transformada_inversa_controller import TransformadaInversaController
from vista.transformada_inversa_view import TransformadaInversaView


def main():
    controlador = TransformadaInversaController()
    resultados = controlador.procesar_simulacion()

    vista = TransformadaInversaView()
    vista.mostrar_resultados(resultados)
    rutas = vista.generar_graficas(resultados)

    print("\nGráficas guardadas:")
    for ruta in rutas:
        print(f"- {ruta}")


if __name__ == "__main__":
    main()
