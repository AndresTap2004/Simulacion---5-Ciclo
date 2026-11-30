
# APE9: Método de aceptación-rechazo de Von Neumann

## Objetivo

Implementar en Python y Java el método de aceptación-rechazo de Von Neumann para generar números que sigan la distribución `f(x) = 2x` en el intervalo `[0,1]`. Además, comparar los valores aceptados y rechazados, calcular las eficiencias experimental y teórica, y mostrar las gráficas para `1000`, `5000` y `10000` candidatos.

## Estructura del proyecto

```text
APE9/
├── README.md
├── requirements.txt
├── Guia/
├── img/
├── java/
│   ├── Main.java
│   ├── controlador/
│   │   └── AceptacionRechazoController.java
│   ├── modelo/
│   │   └── AceptacionRechazoModel.java
│   └── vista/
│       └── AceptacionRechazoView.java
└── python/
    ├── main.py
    ├── controlador/
    │   └── aceptacion_rechazo_controller.py
    ├── modelo/
    │   └── aceptacion_rechazo_model.py
    └── vista/
        └── aceptacion_rechazo_view.py
```

### Responsabilidad de cada archivo

- `python/modelo/aceptacion_rechazo_model.py`: genera los candidatos, aplica la condición de aceptación y guarda los valores aceptados y rechazados.
- `python/controlador/aceptacion_rechazo_controller.py`: establece las cantidades de candidatos y prepara la simulación principal o complementaria.
- `python/vista/aceptacion_rechazo_view.py`: muestra los resultados y crea los histogramas y las curvas teóricas.
- `python/main.py`: inicia el programa y conecta las partes encargadas de los cálculos y la presentación.
- `java/modelo/AceptacionRechazoModel.java`: genera los candidatos y calcula los valores aceptados, rechazados y la eficiencia.
- `java/controlador/AceptacionRechazoController.java`: establece las cantidades de candidatos y prepara la simulación principal o complementaria.
- `java/vista/AceptacionRechazoView.java`: muestra los resultados y crea las gráficas de Java en la carpeta `img`.
- `java/Main.java`: inicia la simulación y permite utilizar una semilla diferente.
- `requirements.txt`: contiene las librerías necesarias para ejecutar Python, NumPy y Matplotlib.

## Fórmulas y parámetros

| Parámetro              | Valor                   |
|------------------------|-------------------------|
| Dominio objetivo       | `0 <= x <= 1`           |
| Función objetivo       | `f(x) = 2x`             |
| Función propuesta      | `g(x) = 1`              |
| Constante              | `M = 2`                 |
| Criterio de aceptación | `U <= X`                |
| Eficiencia teórica     | `(1/M)*100 = 50%`       |
| Semilla predeterminada | `12345`                 |
| Candidatos             | `1000`, `5000`, `10000` |

La eficiencia experimental se obtiene dividiendo la cantidad de valores aceptados para el total de candidatos y multiplicando el resultado por 100.

```text
E = (aceptados / candidatos) * 100
```

Los valores `X` y `U` se generan aleatoriamente entre 0 y 1, si `U <= X`, el candidato se acepta, de lo contrario, se rechaza.

## Actividad complementaria

También se puede realizar otra simulación utilizando la función `f(x) = 3x²`, con `g(x) = 1` y `M = 3`. En este caso, el candidato se acepta cuando `U <= X²` y la eficiencia teórica es de `33.33%`.

## Instalación y ejecución

Se necesita tener instalado Python 3 y Java (JDK). Los siguientes comandos se ejecutan desde la carpeta principal `APE9`.

### Python

```powershell
python -m venv .venv
.\.venv\Scripts\Activate.ps1
python -m pip install -r requirements.txt
python .\python\main.py
```

### Java

```powershell
Push-Location .\java
java Main.java
Pop-Location
```

### Actividad complementaria

### Con semilla
```powershell
python .\python\main.py --seed 12345 --complementaria
```

### Sin semilla
```powershell
python .\python\main.py --complementaria
```

### Con semilla
```powershell
Push-Location .\java
java Main.java 12345 --complementaria
Pop-Location
```

### Sin semilla
```powershell
Push-Location .\java
java Main.java --complementaria
Pop-Location
```

