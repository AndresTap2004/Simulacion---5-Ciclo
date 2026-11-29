import os
import sys

sys.path.append(os.path.abspath(os.path.join(os.path.dirname(__file__), "..")))

from modelo.transformada_inversa_model import TransformadaInversaModel


class TransformadaInversaController:
    def __init__(self):
        self.tamanio_muestra = 10_000
        self.tasas_lambda = (0.5, 1.0, 2.0)

    def procesar_simulacion(self):
        modelo = TransformadaInversaModel(self.tamanio_muestra, self.tasas_lambda)
        modelo.generar_muestra_uniforme()
        modelo.aplicar_transformada_inversa()
        return modelo
