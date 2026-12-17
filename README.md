# Buscaminas recursivo

Implementación en Java del Buscaminas para consola, desarrollada para la materia de Tecnologías de Programación. El jugador elige una de tres dificultades, o un tablero personalizado, y descubre casillas o coloca banderas escribiendo coordenadas, hasta revelar todas las casillas sin mina o pisar una.

El requisito central del proyecto es el uso de recursividad, que aparece en el revelado en cascada: al descubrir una casilla sin minas alrededor, el juego abre automáticamente toda la zona vacía que la rodea. El proyecto toma como base la estructura del Proyecto 1 (Juego de la Vida): un tablero de casillas en consola con coordenadas de fila y columna, lectura con `Keyboard`, el mismo manejo de bordes y la misma convención de un solo `return` por método.

## Ejecución

Se requiere Java 8 o superior. El proyecto no depende de ningún IDE ni de bibliotecas externas; para compilarlo y ejecutarlo desde una terminal, en la raíz del proyecto:

```
javac -encoding UTF-8 -d bin src/*.java
java -cp bin App
```

También puede abrirse en cualquier IDE con soporte para Java (VS Code, IntelliJ IDEA, Eclipse, NetBeans), marcando `src` como carpeta de código fuente y ejecutando la clase `App`. La salida usa solo caracteres ASCII, por lo que se ve igual en cualquier consola sin configurar la codificación.

## Flujo de una partida

Al iniciar se muestran los tres niveles de dificultad y una cuarta opción, personalizado, y se pide elegir una. La opción se vuelve a pedir mientras no sea un número entre 1 y 4. Con la opción personalizada se piden las filas (5 a 24), las columnas (5 a 30) y las minas (de 1 a filas × columnas − 9), y cada dato se vuelve a pedir mientras esté fuera de su rango. Después se explican el formato de las jugadas y el significado de los símbolos.

Cada turno muestra el número de minas restantes y el tablero, con los números de columna arriba y los de fila a la izquierda. El jugador escribe su jugada con el formato `letra fila columna`:

- `r 3 4` revela la casilla de la fila 3, columna 4.
- `m 3 4` pone o quita una bandera en esa casilla.

Si el texto no tiene ese formato, se vuelve a pedir. Si el formato es correcto pero la jugada no está permitida (la casilla no existe, ya está revelada o tiene bandera), se informa el motivo y el turno se repite sin cambios en el tablero.

La partida termina al revelar una mina, en cuyo caso se muestran todas las minas, o al revelar todas las casillas que no la tienen. En ambos casos se imprime el tablero final con el resultado.

Los símbolos del tablero son:

| Símbolo | Significado |
|---|---|
| `#` | Casilla oculta |
| `F` | Casilla con bandera |
| `.` | Casilla revelada sin minas alrededor |
| `1`–`8` | Casilla revelada con ese número de minas alrededor |
| `*` | Mina (solo se muestra al perder) |

## Reglas

El juego implementa las reglas clásicas del Buscaminas:

| Nivel | Tablero | Minas |
|---|---|---|
| Principiante | 9 × 9 | 10 |
| Intermedio | 16 × 16 | 40 |
| Experto | 16 × 30 | 99 |

- Cada casilla revelada muestra cuántas de sus 8 vecinas, diagonales incluidas, tienen mina.
- Al revelar una casilla sin minas alrededor, se revelan en cascada todas sus vecinas, y así sucesivamente mientras aparezcan casillas vacías.
- La primera jugada nunca pierde: las minas se colocan después de ella y nunca en esa casilla ni en sus 8 vecinas, por lo que el primer movimiento siempre abre una zona del tablero.
- Una casilla con bandera no puede revelarse; primero hay que quitarle la bandera.
- El contador de minas restantes es el número de minas menos el número de banderas. Es solo una guía para el jugador: no confirma que las banderas estén bien puestas, y puede ser negativo si se colocan más banderas que minas.
- Se gana al revelar todas las casillas sin mina; no es necesario marcar las minas.

## Decisiones de diseño

### Revelado recursivo

La recursividad está en `Tablero.revelarEnCascada(fila, columna)`. El método revela la casilla y, si no tiene minas alrededor, se llama a sí mismo con cada una de sus 8 vecinas:

```java
private void revelarEnCascada(int fila, int columna) {
    boolean estaOculta = false;
    try {
        estaOculta = casillas[fila][columna].estaOculta();
    } catch (ArrayIndexOutOfBoundsException e) {}

    if (estaOculta) {
        casillas[fila][columna].revelar();
        casillasReveladas++;
        if (casillas[fila][columna].getMinasVecinas() == 0) {
            for (int i = fila - 1; i <= fila + 1; i++) {
                for (int k = columna - 1; k <= columna + 1; k++) {
                    revelarEnCascada(i, k);
                }
            }
        }
    }
}
```

- **Casos base:** la posición está fuera del tablero, o la casilla ya fue revelada o tiene bandera. En esos casos el método no hace nada.
- **Caso recursivo:** la casilla no tiene minas alrededor, así que el método se llama con sus 8 vecinas. Una casilla con número sí se revela, pero ya no se expande.
- **Terminación:** cada casilla se marca como revelada antes de llamar a sus vecinas. Si una vecina vuelve a llamar a la casilla original, el caso base la detiene, de modo que ninguna casilla se procesa dos veces y no se forman ciclos.
- **Profundidad:** la pila nunca tiene más llamadas que casillas en el tablero; en el nivel experto el máximo es 480, que Java maneja sin problema.

No es necesario comprobar si la casilla tiene mina. La cascada solo se expande desde casillas con 0 minas vecinas, y por definición ninguna vecina de esas casillas tiene mina; la primera llamada tampoco puede caer en una, porque `revelar()` lo verifica antes. El ciclo también vuelve a llamar a la casilla central, lo cual es inofensivo porque ya está revelada; excluirla requeriría una condición más sin ningún beneficio.

Se eligió la recursión porque el revelado en cascada es un problema de relleno por inundación (*flood fill*): cada casilla vacía aplica a sus vecinas la misma regla que se le aplicó a ella. La versión iterativa necesitaría una pila o una cola explícita para recordar las casillas pendientes, mientras que la recursiva usa la pila de llamadas para lo mismo.

### Manejo de los bordes

Igual que en el Proyecto 1, los vecinos que caen fuera del tablero no se revisan antes de acceder a la matriz: el acceso se envuelve en un `try/catch` que ignora la `ArrayIndexOutOfBoundsException`. Se usa tanto en `contarMinasVecinas()` como en `revelarEnCascada()`.

En el método recursivo, el `try` envuelve únicamente la lectura de la casilla y no la llamada recursiva. Si la llamada quedara dentro del `try`, el `catch` también atraparía excepciones de todas las llamadas más profundas y podría cortar la cascada a la mitad sin aviso.

`Tablero` conserva además el método `estaDentro()`, que `Juego` usa para validar la casilla que escribe el jugador. Ahí sí se necesita una comprobación explícita, porque una coordenada inválida debe producir un mensaje de error y no ignorarse en silencio.

### Colocación de las minas

Las minas no se colocan al crear el tablero sino en la primera jugada, para garantizar que el jugador no pierda en el primer turno. `colocarMinas()` elige posiciones al azar y descarta las que ya tienen mina o caen en la zona segura (la casilla elegida y sus 8 vecinas). Como en todos los niveles sobran casillas fuera de esa zona, el ciclo siempre termina. Después de colocarlas, se calcula una sola vez cuántas minas tiene alrededor cada casilla, y ese valor se guarda en la casilla porque ya no cambia durante la partida.

### Estados como enumeraciones

`EstadoCasilla` (oculta, revelada o marcada) es una enumeración y no dos booleanos `revelada` y `marcada`. Dos booleanos permiten cuatro combinaciones, y una de ellas, revelada y marcada a la vez, es imposible en el juego. Con el enum ese estado no puede representarse. Por el mismo motivo, `EstadoJuego` (en curso, ganado o perdido) reemplaza a un par de booleanos `ganado` y `perdido`.

En cambio, `tieneMina` se mantiene como booleano: es una propiedad independiente del estado, ya que una casilla con mina puede estar oculta, marcada o revelada.

`Dificultad` también es una enumeración, porque los niveles son un conjunto fijo y cada uno guarda sus propios datos (filas, columnas y minas). La vista arma el menú recorriendo `Dificultad.values()`, así que agregar un nivel no requiere modificar la consola.

El tablero personalizado no es una constante del enum, porque sus valores los decide el jugador en cada partida. Por eso `Juego` tiene un segundo constructor que recibe filas, columnas y minas, y el constructor que recibe una `Dificultad` solo le pasa sus datos a ese. Los límites del tablero personalizado son reglas del juego y viven en `Juego` (`MIN_FILAS`, `MAX_FILAS`, `MIN_COLUMNAS`, `MAX_COLUMNAS`, `MIN_MINAS` y `calcularMaximoMinas()`); la consola solo los usa para saber qué rango pedir. El máximo de minas es filas × columnas − 9: las 9 casillas de la zona segura del primer clic no pueden tener mina, y si se pidieran más minas que las casillas restantes, el sorteo de posiciones nunca terminaría. El máximo de 30 columnas también mantiene el tablero dentro del ancho de la consola.

### Contadores de casillas

`Tablero` lleva dos contadores, `casillasReveladas` y `casillasMarcadas`, que se actualizan en cada jugada. Comprobar la victoria se reduce a comparar `casillasReveladas` con el total de casillas sin mina, y las minas restantes a una resta, sin recorrer el tablero en cada turno. El contador de reveladas solo incluye casillas sin mina, porque las minas únicamente se revelan al perder.

### Separación entre lógica y presentación

`Casilla` y `Tablero` no contienen ningún texto ni símbolo: solo guardan el estado y aplican la lógica. `ConsolaBuscaMinas` decide cómo se dibuja cada casilla (`obtenerSimbolo()`) y arma el tablero completo (`mostrarTablero()`) a partir de consultas a `Juego`. Cambiar los símbolos, el formato o reemplazar la consola por una interfaz gráfica no requiere tocar el modelo.

La vista solo conoce a `Juego`, nunca a `Tablero` ni a `Casilla`. Para que pueda dibujar, `Juego` expone consultas por posición (`estaRevelada`, `estaMarcada`, `tieneMina` y `getMinasVecinas`) que delega en el tablero, pero no le entrega el tablero mismo. Así la vista no puede saltarse las reglas llamando directamente a `Tablero.revelar()`.

`Juego` no imprime nada. Cuando una jugada no se puede hacer, guarda la explicación en un mensaje que la vista se encarga de mostrar. Se aceptó que el texto de ese mensaje viva en `Juego`, porque quien sabe por qué una jugada no es válida es quien conoce las reglas; moverlo a la vista habría requerido otra enumeración de resultados solo para traducirla a texto.

### Validación de la entrada

La validación está dividida según quién conoce cada regla. La consola valida el formato: que la jugada tenga tres partes, que la acción sea `r` o `m` y que la fila y la columna sean enteros no negativos de hasta 9 dígitos, para que `Integer.parseInt` nunca lance excepción. `Juego` valida las reglas: que la partida siga en curso, que la casilla exista, que no esté revelada y, al revelar, que no tenga bandera.

## Clases

### App

Punto de entrada del programa. Solo crea la vista e inicia el juego.

| Método | Acceso | Descripción |
|---|---|---|
| `main(String[] args)` | public static | Crea `ConsolaBuscaMinas` y llama a `iniciar()` |

### ConsolaBuscaMinas

Vista en consola y única clase que utiliza `Keyboard` y `System.out`. Contiene los textos del juego, dibuja el tablero y valida el formato de la entrada; no contiene reglas del juego.

| Método | Acceso | Descripción |
|---|---|---|
| `ConsolaBuscaMinas()` | public | Crea la vista |
| `iniciar()` | public | Ejecuta una partida completa: pide la dificultad, repite el ciclo de mostrar el tablero y leer una jugada mientras la partida siga, y muestra el resultado |
| `crearJuego()` | private | Lista los niveles y la opción personalizada, y crea la partida con lo que elija el jugador |
| `pedirNumero(String texto, int minimo, int maximo)` | private | Pide un entero y repite la pregunta hasta que esté dentro del rango |
| `mostrarInstrucciones()` | private | Explica el formato de las jugadas y los símbolos |
| `mostrarTablero(Juego juego)` | private | Dibuja el tablero con los números de fila y columna |
| `obtenerSimbolo(Juego juego, int fila, int columna)` | private | Decide el símbolo de una casilla según su estado |
| `leerYEjecutarJugada(Juego juego)` | private | Lee `letra fila columna`, valida el formato y llama a `revelar` o `marcar`; repite la lectura si el formato es incorrecto |
| `esEnteroNoNegativo(String texto)` | private | Comprueba que el texto sea un entero no negativo de hasta 9 dígitos |

### Juego

Coordina una partida: recibe las jugadas, revisa que estén permitidas, aplica las reglas y actualiza el estado. Crea su `Tablero` a partir de la dificultad elegida o de los datos del tablero personalizado. No imprime nada.

| Método | Acceso | Descripción |
|---|---|---|
| `MIN_FILAS`, `MAX_FILAS`, `MIN_COLUMNAS`, `MAX_COLUMNAS`, `MIN_MINAS` | public static final | Límites del tablero personalizado |
| `Juego(Dificultad dificultad)` | public | Crea la partida con el tablero que corresponde al nivel |
| `Juego(int filas, int columnas, int minas)` | public | Crea la partida con un tablero personalizado |
| `calcularMaximoMinas(int filas, int columnas)` | public static | Máximo de minas que admite un tablero: filas × columnas − 9 |
| `revelar(int fila, int columna)` | public | Revela una casilla; si tiene mina la partida se pierde y se muestran todas las minas, y si ya no quedan casillas seguras ocultas se gana |
| `marcar(int fila, int columna)` | public | Pone o quita la bandera de una casilla |
| `esJugadaPermitida(int fila, int columna)` | private | Revisa que la partida siga, que la casilla exista y que no esté revelada; si algo falla, guarda el motivo en el mensaje |
| `getEstado()` | public | Estado actual de la partida |
| `getMensaje()` | public | Motivo por el que no se hizo la última jugada, o cadena vacía si se hizo |
| `getMinasRestantes()` | public | Minas menos banderas puestas |
| `getNumeroFilas()`, `getNumeroColumnas()` | public | Tamaño del tablero, para que la vista lo dibuje |
| `estaRevelada`, `estaMarcada`, `tieneMina`, `getMinasVecinas` | public | Consultas por posición que delega en el tablero, para que la vista dibuje cada casilla |

### Tablero

Crea y guarda la matriz de casillas, coloca las minas, calcula las minas vecinas de cada casilla y contiene el método recursivo del revelado en cascada. Lleva los contadores de casillas reveladas y marcadas.

| Método | Acceso | Descripción |
|---|---|---|
| `Tablero(int numeroFilas, int numeroColumnas, int numeroMinas)` | public | Crea todas las casillas ocultas y sin minas |
| `revelar(int fila, int columna)` | public | En la primera jugada coloca las minas; revela la casilla y devuelve si tenía mina |
| `revelarEnCascada(int fila, int columna)` | private | **Método recursivo.** Revela la casilla y, si no tiene minas alrededor, se llama con sus 8 vecinas |
| `colocarMinas(int filaSegura, int columnaSegura)` | private | Coloca las minas al azar fuera de la zona segura y calcula las minas vecinas de cada casilla |
| `contarMinasVecinas(int fila, int columna)` | private | Cuenta las minas en las 8 casillas de alrededor; ignora las posiciones fuera del tablero |
| `alternarMarca(int fila, int columna)` | public | Pone o quita la bandera y actualiza el contador de marcadas |
| `revelarMinas()` | public | Revela todas las minas al perder |
| `estaDespejado()` | public | Verdadero cuando ya se revelaron todas las casillas sin mina |
| `estaDentro(int fila, int columna)` | public | Comprueba si una posición existe en el tablero |
| `estaRevelada`, `estaMarcada`, `tieneMina`, `getMinasVecinas` | public | Consultas sobre la casilla de una posición |
| `getMinasRestantes()` | public | Minas menos banderas puestas |
| `getNumeroFilas()`, `getNumeroColumnas()` | public | Tamaño del tablero |

### Casilla

Una casilla del tablero. Guarda si tiene mina, cuántas minas hay a su alrededor y su estado, y controla cómo cambia ese estado.

| Método | Acceso | Descripción |
|---|---|---|
| `Casilla()` | public | Crea una casilla oculta, sin mina y sin minas vecinas |
| `colocarMina()` | public | Coloca una mina en la casilla |
| `revelar()` | public | Cambia el estado a revelada |
| `alternarMarca()` | public | Pone la bandera si está oculta o la quita si está marcada; una casilla revelada no cambia |
| `tieneMina()` | public | Indica si la casilla tiene mina |
| `estaOculta()`, `estaRevelada()`, `estaMarcada()` | public | Consultan el estado de la casilla |
| `getMinasVecinas()` | public | Número de minas alrededor |
| `setMinasVecinas(int minasVecinas)` | public | Guarda el número de minas alrededor; lo usa `Tablero` al colocar las minas |

### Dificultad (enum)

Los tres niveles del juego: `PRINCIPIANTE`, `INTERMEDIO` y `EXPERTO`. Cada constante guarda el número de filas, columnas y minas de su tablero.

| Método | Acceso | Descripción |
|---|---|---|
| `Dificultad(int numeroFilas, int numeroColumnas, int numeroMinas)` | private | Constructor de cada constante |
| `getNumeroFilas()`, `getNumeroColumnas()`, `getNumeroMinas()` | public | Datos del tablero del nivel |

### EstadoCasilla (enum)

Estados de una casilla: `OCULTA`, `REVELADA` y `MARCADA`. Una casilla está siempre en exactamente uno de ellos.

### EstadoJuego (enum)

Estados de la partida: `EN_CURSO`, `GANADO` y `PERDIDO`. La vista repite el ciclo de jugadas mientras el estado sea `EN_CURSO`.

### Keyboard

Utilería de lectura de teclado proporcionada en el curso (Lewis y Loftus), con métodos estáticos. El juego utiliza `readInt()` para la dificultad y los datos del tablero personalizado, y `readString()` para las jugadas. En esta versión, `readInt()` ya no imprime su propio mensaje de error en inglés cuando la entrada no es un número; solo devuelve `Integer.MIN_VALUE`, y la consola muestra su propio mensaje y vuelve a preguntar.

## Trabajo futuro

- **Historial de jugadas.** Igual que `HistorialMovimientos` en el Proyecto 1, podría registrarse cada jugada para mostrarla al final de la partida.
- **Abrir alrededor de un número.** En el Buscaminas clásico, revelar un número que ya tiene a su alrededor tantas banderas como minas abre todas sus vecinas restantes. Se implementaría reutilizando `revelarEnCascada()`.
- **Resultados como enumeración.** Si el juego tuviera varias vistas o idiomas, los mensajes de `Juego` podrían reemplazarse por una enumeración de resultados (`FUERA_DEL_TABLERO`, `YA_REVELADA`, etc.) que cada vista tradujera a su propio texto.
- **Otra partida sin reiniciar.** Un ciclo en `ConsolaBuscaMinas.iniciar()` permitiría jugar de nuevo al terminar.

## Autor

- Sebastián Verdugo Bermúdez ([Sebastian1247](https://github.com/Sebastian1247))

Tecnologías de Programación, Maestría en Ciencias de la Computación, 1er semestre. [Tecnológico Nacional de México, Campus Culiacán](https://www.culiacan.tecnm.mx/posgrados/maestria-en-ciencias-de-la-computacion/)
