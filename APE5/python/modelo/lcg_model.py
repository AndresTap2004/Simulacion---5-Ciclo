from math import gcd


class LinearCongruentialGenerator:
    A = 1664525
    C = 1013904223
    M = 2 ** 32

    def __init__(self, seed: int):
        self.seed = seed
        self.current = seed

    def next_state(self) -> int:
        self.current = (self.A * self.current + self.C) % self.M
        return self.current

    def generate_states(self, n: int) -> list[int]:
        return [self.next_state() for _ in range(n)]

    def generate_sequence(self, n: int) -> list[float]:
        return [state / self.M for state in self.generate_states(n)]

    def reset(self):
        self.current = self.seed

    def has_full_period(self) -> bool:
        if gcd(self.C, self.M) != 1:
            return False
        remaining = self.M
        divisor = 2
        while divisor * divisor <= remaining:
            if remaining % divisor == 0:
                if (self.A - 1) % divisor != 0:
                    return False
                while remaining % divisor == 0:
                    remaining //= divisor
            divisor = 3 if divisor == 2 else divisor + 2
        if remaining > 1 and (self.A - 1) % remaining != 0:
            return False
        return self.M % 4 != 0 or (self.A - 1) % 4 == 0
