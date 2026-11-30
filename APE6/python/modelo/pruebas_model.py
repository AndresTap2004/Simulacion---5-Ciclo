from dataclasses import dataclass


@dataclass
class ResultadoPruebas:
    n: int
    chi2: float
    chi2_p: float
    gl: int
    ks: float
    ks_p: float
    tiempo: float
    observa_chi: list[int]
    frecuencia_esperada: float
