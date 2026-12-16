/**
 * Niveles de dificultad del juego. Cada nivel define el tamano del
 * tablero y el numero de minas.
 */
public enum Dificultad {
    /** Tablero de 9x9 con 10 minas. */
    PRINCIPIANTE(9, 9, 10),
    /** Tablero de 16x16 con 40 minas. */
    INTERMEDIO(16, 16, 40),
    /** Tablero de 16x30 con 99 minas. */
    EXPERTO(16, 30, 99);

    /** Numero de filas del tablero. */
    private final int filas;
    /** Numero de columnas del tablero. */
    private final int columnas;
    /** Numero de minas que se colocan en el tablero. */
    private final int minas;

    /**
     * Crea un nivel de dificultad.
     *
     * @param filas    numero de filas del tablero
     * @param columnas numero de columnas del tablero
     * @param minas    numero de minas del tablero
     */
    Dificultad(int filas, int columnas, int minas) {
        this.filas = filas;
        this.columnas = columnas;
        this.minas = minas;
    }

    /**
     * Devuelve el numero de filas del tablero.
     *
     * @return el numero de filas del tablero
     */
    public int getFilas() {
        return filas;
    }

    /**
     * Devuelve el numero de columnas del tablero.
     *
     * @return el numero de columnas del tablero
     */
    public int getColumnas() {
        return columnas;
    }

    /**
     * Devuelve el numero de minas del tablero.
     *
     * @return el numero de minas del tablero
     */
    public int getMinas() {
        return minas;
    }
}
