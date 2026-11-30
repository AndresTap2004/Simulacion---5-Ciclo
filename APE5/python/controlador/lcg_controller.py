from modelo.lcg_model import LinearCongruentialGenerator


class LcgController:
    def procesar(self, seed: int) -> LinearCongruentialGenerator:
        return LinearCongruentialGenerator(seed)
