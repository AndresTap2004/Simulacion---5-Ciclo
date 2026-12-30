# APE5: Generador Congruencial Lineal (LCG)

## Objetivo

Implementar el Generador Congruencial Lineal en Python y Java utilizando los mismos parámetros, generar 10 000 números en cada lenguaje y comparar sus primeros 20 resultados. Ambos programas permiten cambiar la semilla, muestran el análisis de período y generan una gráfica de la secuencia.

## Estructura del proyecto

```text
APE5/
├── README.md
├── requirements.txt
├── Guia/
├── img/
│   ├── secuencia_java.png
│   └── secuencia_python.png
├── java/
│   ├── Main.java
│   ├── controlador/
│   │   └── LcgController.java
│   ├── modelo/
│   │   └── LinearCongruentialGenerator.java
│   └── vista/
│       └── LcgView.java
└── python/
    ├── main.py
    ├── controlador/
    │   └── lcg_controller.py
    ├── modelo/
    │   └── lcg_model.py
    └── vista/
        └── lcg_view.py
```

### Responsabilidad de cada archivo

- `python/modelo/lcg_model.py`: calcula los números de la secuencia, sus valores entre 0 y 1 y permite iniciar el generador con otra semilla.
- `python/controlador/lcg_controller.py`: organiza la creación y ejecución del generador.
- `python/vista/lcg_view.py`: muestra los resultados, compara con el CSV de Java, guarda los 10 000 estados en CSV y crea la gráfica.
- `python/main.py`: inicia el programa de Python y conecta las partes encargadas de los cálculos y la presentación de resultados.
- `java/Main.java`: inicia el programa de Java.
- `java/modelo/LinearCongruentialGenerator.java`: genera la secuencia de números y calcula sus valores entre 0 y 1.
- `java/controlador/LcgController.java`: organiza los cálculos y la generación de los números.
- `java/vista/LcgView.java`: muestra los resultados y guarda el CSV y la gráfica.
- `requirements.txt`: contiene las librerías necesarias para ejecutar el programa de Python.

## Parámetros y fórmula

| Parámetro                  | Valor                 |
|----------------------------|-----------------------|
| Multiplicador (`a`)        | `1664525`             |
| Incremento (`c`)           | `1013904223`          |
| Módulo (`m`)               | `4294967296` (`2^32`) |
| Semilla inicial (`X0`)     | `12345`               |

En cada paso se calcula un nuevo número entero a partir del número anterior. Después, ese resultado se divide para el módulo y se obtiene un valor entre 0 y 1.

```text
X_next = (a * X_current + c) % m
U_n = X_n / m
```

La semilla `X0` es el valor inicial del generador. A partir de ella se obtiene el primer resultado `X1` y su valor entre 0 y 1, `U1`.

## Instalación y ejecución

Se requiere Python 3 y Java (JDK) instalados. Los siguientes comandos se ejecutan desde la carpeta principal del proyecto.

### Java

```powershell
Push-Location .\java
java Main.java
Pop-Location
```

Java muestra los primeros 20 resultados y genera los 10,000 números de la secuencia. También guarda el CSV y la gráfica en `img/`.

### Python

```powershell
python -m venv .venv
.\.venv\Scripts\Activate.ps1
python -m pip install -r requirements.txt
python .\python\main.py
```

Python genera su propia secuencia utilizando los mismos parámetros, guarda los resultados en el CSV y crea la gráfica en `img/`. También muestra los primeros 20 resultados y, si existe el CSV de Java, verifica coincidencia exacta de los estados.

### Cambiar la semilla

Ambos programas permiten cambiar el valor inicial de la secuencia. Para comparar los resultados, se debe utilizar la misma semilla en Java y Python.

```powershell
python .\python\main.py --seed 7
Push-Location .\java
//java Main 7
java Main.java 7
Pop-Location
```

Si no se indica una semilla, se utiliza el valor predeterminado `12345`.
