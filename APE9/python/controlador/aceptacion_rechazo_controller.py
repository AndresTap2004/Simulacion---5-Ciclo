from modelo.aceptacion_rechazo_model import AceptacionRechazoModel


def densidad_2x(x):
    return 2.0 * x


def densidad_3x2(x):
    return 3.0 * x * x


class AceptacionRechazoController:
    TAMANIOS = (1000, 5000, 10000)
    COMPLEMENTARIA = False

    def __init__(self, semilla=12345, complementaria=False):
        self.semilla = semilla
        self.COMPLEMENTARIA = complementaria

    def procesar(self):
        if self.COMPLEMENTARIA:
            modelo = AceptacionRechazoModel(
                nombre="f(x) = 3x²",
                objetivo=densidad_3x2,
                propuesta=lambda x: 1.0,
                constante=3.0,
                criterio="U <= X²",
                eficiencia_teorica=100.0 / 3.0,
            )
        else:
            modelo = AceptacionRechazoModel(
                nombre="f(x) = 2x",
                objetivo=densidad_2x,
                propuesta=lambda x: 1.0,
                constante=2.0,
                criterio="U <= X",
                eficiencia_teorica=50.0,
            )

        resultados = []
        for tamanio in self.TAMANIOS:
            resultado = AceptacionRechazoModel(
                modelo.nombre,
                modelo.objetivo,
                modelo.propuesta,
                modelo.constante,
                modelo.criterio,
                modelo.eficiencia_teorica,
            )
            resultado.ejecutar(tamanio, self.semilla)
            resultados.append(resultado)
        return resultados
