import java.util.Random;

/**
 * Tablero del buscaminas. Crea y guarda la matriz de casillas, coloca las
 * minas, calcula cuantas minas tiene alrededor cada casilla y revela las
 * casillas en cascada de forma recursiva.
 */
public class Tablero {

    /** Numero de filas del tablero. */
    private final int numeroFilas;
    /** Numero de columnas del tablero. */
    private final int numeroColumnas;
    /** Numero de minas que se colocan en el tablero. */
    private final int numeroMinas;
    /** Matriz con todas las casillas del tablero. */
    private final Casilla[][] casillas;
    /** Indica si ya se colocaron las minas, lo cual pasa en la primera jugada. */
    private boolean minasColocadas;
    /** Numero de casillas sin mina que ya se revelaron. */
    private int casillasReveladas;
    /** Numero de casillas que tienen bandera. */
    private int casillasMarcadas;

    /**
     * Crea un tablero con todas sus casillas ocultas y sin minas. Las minas
     * se colocan hasta la primera jugada.
     *
     * @param numeroFilas    numero de filas del tablero
     * @param numeroColumnas numero de columnas del tablero
     * @param numeroMinas    numero de minas que tendra el tablero
     */
    public Tablero(int numeroFilas, int numeroColumnas, int numeroMinas) {
        this.numeroFilas = numeroFilas;
        this.numeroColumnas = numeroColumnas;
        this.numeroMinas = numeroMinas;
        casillas = new Casilla[numeroFilas][numeroColumnas];
        for (int i = 0; i < numeroFilas; i++) {
            for (int k = 0; k < numeroColumnas; k++) {
                casillas[i][k] = new Casilla();
            }
        }
        minasColocadas = false;
        casillasReveladas = 0;
        casillasMarcadas = 0;
    }

    /**
     * Revela una casilla. Si es la primera jugada, primero coloca las minas
     * para que nunca se pierda en el primer turno.
     *
     * @param fila    fila de la casilla
     * @param columna columna de la casilla
     * @return true si la casilla tenia mina
     */
    public boolean revelar(int fila, int columna) {
        if (!minasColocadas) {
            colocarMinas(fila, columna);
        }
        boolean pisoMina = casillas[fila][columna].tieneMina();
        if (pisoMina) {
            casillas[fila][columna].revelar();
        } else {
            revelarEnCascada(fila, columna);
        }
        return pisoMina;
    }

    /**
     * Metodo recursivo. Revela la casilla y, si no tiene minas alrededor,
     * se llama a si mismo con sus 8 vecinas.
     * <p>
     * Casos base (no hace nada): la posicion esta fuera del tablero, o la
     * casilla ya fue revelada o tiene bandera. Las posiciones fuera del
     * tablero no se revisan antes: el try/catch atrapa la excepcion y la
     * casilla se toma como no oculta. El try solo envuelve la lectura de la
     * casilla y no la llamada recursiva, para no atrapar por error
     * excepciones de otras llamadas.
     * <p>
     * No hace falta revisar si hay mina: solo se expande desde casillas con
     * 0 minas vecinas, asi que sus vecinas nunca tienen mina. Como cada
     * casilla se revela antes de llamar a sus vecinas, ninguna se visita dos
     * veces y la recursion siempre termina.
     *
     * @param fila    fila de la casilla
     * @param columna columna de la casilla
     */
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

    /**
     * Coloca las minas al azar, sin ponerlas en la casilla de la primera
     * jugada ni en sus 8 vecinas, y despues calcula las minas vecinas de
     * cada casilla.
     *
     * @param filaSegura    fila de la primera jugada
     * @param columnaSegura columna de la primera jugada
     */
    private void colocarMinas(int filaSegura, int columnaSegura) {
        Random random = new Random();
        int colocadas = 0;
        while (colocadas < numeroMinas) {
            int fila = random.nextInt(numeroFilas);
            int columna = random.nextInt(numeroColumnas);
            boolean esZonaSegura = Math.abs(fila - filaSegura) <= 1
                    && Math.abs(columna - columnaSegura) <= 1;
            if (!esZonaSegura && !casillas[fila][columna].tieneMina()) {
                casillas[fila][columna].colocarMina();
                colocadas++;
            }
        }
        for (int i = 0; i < numeroFilas; i++) {
            for (int k = 0; k < numeroColumnas; k++) {
                casillas[i][k].setMinasVecinas(contarMinasVecinas(i, k));
            }
        }
        minasColocadas = true;
    }

    /**
     * Cuenta cuantas de las 8 casillas alrededor de una posicion tienen
     * mina. Los vecinos fuera del tablero no cuentan: el try/catch ignora
     * las posiciones que se salen de la matriz.
     *
     * @param fila    fila de la casilla
     * @param columna columna de la casilla
     * @return el numero de minas alrededor de la casilla
     */
    private int contarMinasVecinas(int fila, int columna) {
        int minas = 0;
        for (int i = fila - 1; i <= fila + 1; i++) {
            for (int k = columna - 1; k <= columna + 1; k++) {
                try {
                    if (casillas[i][k].tieneMina()) {
                        minas++;
                    }
                } catch (ArrayIndexOutOfBoundsException e) {}
            }
        }
        // El ciclo tambien recorrio la casilla central, se descuenta si tiene mina
        if (casillas[fila][columna].tieneMina()) {
            minas--;
        }
        return minas;
    }

    /**
     * Pone o quita la bandera de una casilla y actualiza el contador de
     * casillas marcadas.
     *
     * @param fila    fila de la casilla
     * @param columna columna de la casilla
     */
    public void alternarMarca(int fila, int columna) {
        Casilla casilla = casillas[fila][columna];
        if (casilla.estaMarcada()) {
            casillasMarcadas--;
        } else {
            casillasMarcadas++;
        }
        casilla.alternarMarca();
    }

    /**
     * Revela todas las minas del tablero. Se usa cuando el jugador pierde.
     */
    public void revelarMinas() {
        for (int i = 0; i < numeroFilas; i++) {
            for (int k = 0; k < numeroColumnas; k++) {
                if (casillas[i][k].tieneMina()) {
                    casillas[i][k].revelar();
                }
            }
        }
    }

    /**
     * Indica si ya se revelaron todas las casillas que no tienen mina.
     *
     * @return true si ya se revelaron todas las casillas que no tienen mina
     */
    public boolean todasLasSegurasReveladas() {
        return casillasReveladas == numeroFilas * numeroColumnas - numeroMinas;
    }

    /**
     * Revisa si una posicion existe en el tablero.
     *
     * @param fila    fila a revisar
     * @param columna columna a revisar
     * @return true si la posicion esta dentro del tablero
     */
    public boolean estaDentro(int fila, int columna) {
        return fila >= 0 && fila < numeroFilas && columna >= 0 && columna < numeroColumnas;
    }

    /**
     * Indica si la casilla ya fue revelada.
     *
     * @param fila    fila de la casilla
     * @param columna columna de la casilla
     * @return true si la casilla ya fue revelada
     */
    public boolean estaRevelada(int fila, int columna) {
        return casillas[fila][columna].estaRevelada();
    }

    /**
     * Indica si la casilla tiene bandera.
     *
     * @param fila    fila de la casilla
     * @param columna columna de la casilla
     * @return true si la casilla tiene bandera
     */
    public boolean estaMarcada(int fila, int columna) {
        return casillas[fila][columna].estaMarcada();
    }

    /**
     * Indica si la casilla tiene mina.
     *
     * @param fila    fila de la casilla
     * @param columna columna de la casilla
     * @return true si la casilla tiene mina
     */
    public boolean tieneMina(int fila, int columna) {
        return casillas[fila][columna].tieneMina();
    }

    /**
     * Devuelve el numero de minas alrededor de la casilla.
     *
     * @param fila    fila de la casilla
     * @param columna columna de la casilla
     * @return el numero de minas alrededor de la casilla
     */
    public int getMinasVecinas(int fila, int columna) {
        return casillas[fila][columna].getMinasVecinas();
    }

    /**
     * Devuelve el numero de minas menos el numero de banderas puestas.
     *
     * @return el numero de minas menos el numero de banderas puestas
     */
    public int getMinasRestantes() {
        return numeroMinas - casillasMarcadas;
    }

    /**
     * Devuelve el numero de filas del tablero.
     *
     * @return el numero de filas del tablero
     */
    public int getNumeroFilas() {
        return numeroFilas;
    }

    /**
     * Devuelve el numero de columnas del tablero.
     *
     * @return el numero de columnas del tablero
     */
    public int getNumeroColumnas() {
        return numeroColumnas;
    }
}
