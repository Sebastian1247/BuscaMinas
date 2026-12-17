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
    private final int numeroFilas;
    /** Numero de columnas del tablero. */
    private final int numeroColumnas;
    /** Numero de minas que se colocan en el tablero. */
    private final int numeroMinas;

    /**
     * Crea un nivel de dificultad.
     *
     * @param numeroFilas    numero de filas del tablero
     * @param numeroColumnas numero de columnas del tablero
     * @param numeroMinas    numero de minas del tablero
     */
    Dificultad(int numeroFilas, int numeroColumnas, int numeroMinas) {
        this.numeroFilas = numeroFilas;
        this.numeroColumnas = numeroColumnas;
        this.numeroMinas = numeroMinas;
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

    /**
     * Devuelve el numero de minas del tablero.
     *
     * @return el numero de minas del tablero
     */
    public int getNumeroMinas() {
        return numeroMinas;
    }
}
