
# APE6: Validación estadística de números pseudoaleatorios

## Objetivo

Implementar un generador congruencial lineal (LCG) en Python y Java, comprobar si los números generados se distribuyen de manera uniforme mediante las pruebas Chi-cuadrado y Kolmogorov-Smirnov (KS), y comparar el tiempo que tarda cada lenguaje en generar `1000`, `10000`, `100000` y `1000000` números.

## Estructura del proyecto

```text
APE6/
├── README.md
├── requirements.txt
├── Guia/
├── img/
├── java/
│   ├── Main.java
│   ├── controlador/
│   │   └── PruebasController.java
│   ├── modelo/
│   │   ├── LCG.java
│   │   └── ResultadoPruebas.java
│   └── vista/
│       └── PruebasView.java
└── python/
    ├── main.py
    ├── controlador/
    │   └── pruebas_controller.py
    ├── modelo/
    │   ├── lcg_model.py
    │   └── pruebas_model.py
    └── vista/
        └── pruebas_view.py
```

### Responsabilidad de cada archivo

- `python/modelo/lcg_model.py`: genera números pseudoaleatorios mediante el LCG y mide cuánto tiempo tarda en generarlos.
- `python/controlador/pruebas_controller.py`: realiza las pruebas Chi-cuadrado y Kolmogorov-Smirnov para comprobar la distribución de los números generados.
- `python/vista/pruebas_view.py`: muestra los resultados y crea la gráfica de la prueba KS.
- `python/main.py`: inicia el programa de Python y conecta las partes encargadas de los cálculos y la presentación de resultados.
- `java/modelo/LCG.java`: genera números pseudoaleatorios utilizando el generador congruencial lineal.
- `java/controlador/PruebasController.java`: realiza las pruebas estadísticas en Java y calcula sus resultados.
- `java/vista/PruebasView.java`: muestra los resultados y genera la gráfica de la prueba KS.
- `java/Main.java`: ejecuta las simulaciones, mide el tiempo de generación de números y realiza las pruebas estadísticas para `N = 10000`.
- `requirements.txt`: contiene las librerías necesarias para ejecutar el programa de Python.

## Fórmula

```text
X_next = (a * X_current + c) % m
U_n = X_next / m
```

Las pruebas estadísticas utilizan las siguientes hipótesis:

- `H0`: los números generados siguen una distribución uniforme entre 0 y 1.
- `H1`: los números generados no siguen una distribución uniforme entre 0 y 1.

Se utiliza un nivel de significancia de `α = 0.05`. Ambas versiones dividen los datos en 10 intervalos para Chi-cuadrado y utilizan 9 grados de libertad. Java y Python muestran las frecuencias observadas, la frecuencia esperada y los resultados de ambas pruebas para `N = 10000`, además de comparar los tiempos para todos los tamaños configurados.

## Ejecución

### Python

Desde la carpeta principal del proyecto, ejecuta:

```powershell
python -m venv .venv
.\.venv\Scripts\Activate.ps1
python -m pip install -r requirements.txt
python .\python\main.py
```

El programa muestra los resultados de las pruebas Chi-cuadrado y KS, junto con el tiempo que tarda en generar los números para cada tamaño de muestra. También guarda la gráfica de KS para `N = 10000` en `img/grafica_ks_10000_python.png`.

### Java

Desde la carpeta principal del proyecto, ejecuta:

```powershell
Push-Location .\java
java Main.java
Pop-Location
```

Java muestra el tiempo que tarda en generar los números para cada tamaño de muestra y los resultados de las pruebas Chi-cuadrado y KS para `N = 10000`. La gráfica se guarda en `img/grafica_ks_10000_java.png`.

## Cambiar la semilla

Se puede cambiar la semilla inicial utilizando un argumento opcional. Para comparar los resultados, se debe utilizar el mismo valor en Python y Java.

```powershell
python .\python\main.py --seed 7
Push-Location .\java
java Main.java 7
Pop-Location
```

Si no se indica una semilla, se utiliza el valor predeterminado `12345`.
