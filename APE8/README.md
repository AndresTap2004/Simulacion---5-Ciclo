
# APE8: Generación de variables aleatorias mediante Transformada Inversa

## Objetivo

Generar números aleatorios entre 0 y 1, utilizar la Transformada Inversa para obtener valores de una distribución exponencial, comparar los resultados obtenidos con los valores esperados y mostrar las gráficas en Python y Java.

## Estructura del proyecto

```text
APE8/
├── README.md
├── requirements.txt
├── Guia/
├── img/                              # Se generan al ejecutar Python y Java
│   ├── histograma_uniforme_java.png
│   ├── exponencial_lambda_0_5_java.png
│   ├── comparacion_lambda_java.png
│   ├── histograma_uniforme_python.png
│   ├── exponencial_lambda_0_5_python.png
│   └── comparacion_lambda_python.png
├── java/
│   ├── Main.java
│   ├── controlador/
│   │   └── TransformadaInversaController.java
│   ├── modelo/
│   │   └── TransformadaInversaModel.java
│   └── vista/
│       └── TransformadaInversaView.java
└── python/
    ├── main.py
    ├── controlador/
    │   └── transformada_inversa_controller.py
    ├── modelo/
    │   └── transformada_inversa_model.py
    └── vista/
        └── transformada_inversa_view.py
```

### Responsabilidad de cada archivo

- `python/modelo/transformada_inversa_model.py`: genera números aleatorios entre 0 y 1, los transforma en valores exponenciales y calcula los resultados obtenidos y los valores esperados.
- `python/controlador/transformada_inversa_controller.py`: organiza los cálculos con 10,000 valores y las tres tasas de λ utilizadas.
- `python/vista/transformada_inversa_view.py`: muestra los resultados y guarda las tres gráficas de Python en `img/`, con nombres terminados en `_python.png`.
- `python/main.py`: inicia los cálculos y muestra los resultados junto con las gráficas.
- `java/modelo/TransformadaInversaModel.java`: genera los números aleatorios, aplica la Transformada Inversa y calcula los resultados.
- `java/controlador/TransformadaInversaController.java`: prepara y organiza los cálculos de la simulación.
- `java/vista/TransformadaInversaView.java`: muestra los resultados y crea las gráficas en formato PNG con Java2D, con nombres terminados en `_java.png`.
- `java/Main.java`: inicia los cálculos y se encarga de mostrar los resultados y las gráficas.
- `requirements.txt`: contiene las librerías NumPy y Matplotlib necesarias para realizar los cálculos y crear las gráficas en Python.

## Fórmulas y parámetros

| Parámetro                  | Valor               |
|----------------------------|---------------------|
| Tamaño de muestra (`N`)    | `10000`             |
| Distribución uniforme      | `U(0,1)`            |
| Tasas exponenciales (`λ`)  | `0.5`, `1.0`, `2.0` |

Para cada ejecución se genera una sola muestra de números entre 0 y 1, que se utiliza para calcular los valores exponenciales de las tres tasas. 

Se aplican las siguientes fórmulas:

```text
X = -ln(1 - U) / λ,    λ > 0
f(x) = λ · exp(-λ · x), x ≥ 0
Media teórica = 1 / λ
Varianza teórica = 1 / λ²
Error porcentual = |experimental - teórico| / teórico · 100
```

La varianza que se muestra corresponde a los datos generados y se calcula utilizando `N - 1`. Los números aleatorios de Java y Python se generan por separado, por lo que los resultados pueden cambiar en cada ejecución.

## Instalación y ejecución

Se necesita tener Python 3, NumPy, Matplotlib y Java (JDK) instalados.

Los siguientes comandos se ejecutan desde la carpeta principal del proyecto.

### Java

```powershell
Push-Location .\java
java Main.java
Pop-Location
```
Java muestra los números uniformes generados, los primeros 10 valores exponenciales para `λ = 0.5`, la cantidad total de valores generados y la tabla con los resultados. Además, guarda tres gráficas en `img/`.

### Python

```powershell
python -m venv .venv
.\.venv\Scripts\Activate.ps1
python -m pip install -r requirements.txt
python .\python\main.py
```

Python muestra los mismos tipos de resultados que Java y genera sus tres gráficas en `img/`. 

## Resultados y gráficos

Los valores esperados de la media y la varianza para cada tasa son los siguientes:

| λ   | Media teórica | Varianza teórica |
|-----|---------------|------------------|
| 0.5 | 2.00          | 4.00             |
| 1.0 | 1.00          | 1.00             |
| 2.0 | 0.50          | 0.25             |

Las medias, varianzas y errores porcentuales obtenidos se muestran en la tabla de resultados de cada programa.

## Conclusiones

- La Transformada Inversa permite convertir números aleatorios entre 0 y 1 en valores que siguen una distribución exponencial con la tasa seleccionada.
- Al aumentar λ, la media y la varianza esperadas disminuyen, haciendo que los valores generados se concentren más cerca de cero.
- Los resultados obtenidos pueden ser diferentes de los valores esperados debido a la cantidad limitada de datos y al azar con el que se generan.
