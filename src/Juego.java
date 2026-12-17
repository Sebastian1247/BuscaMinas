/**
 * Coordina una partida de buscaminas. Recibe las jugadas, revisa que esten
 * permitidas, aplica las reglas y actualiza el estado de la partida. No
 * imprime nada: si una jugada no se puede hacer, deja la explicacion en
 * el mensaje.
 */
public class Juego {

    /** Numero minimo de filas de un tablero personalizado. */
    public static final int MIN_FILAS = 5;
    /** Numero maximo de filas de un tablero personalizado. */
    public static final int MAX_FILAS = 24;
    /** Numero minimo de columnas de un tablero personalizado. */
    public static final int MIN_COLUMNAS = 5;
    /** Numero maximo de columnas de un tablero personalizado. */
    public static final int MAX_COLUMNAS = 30;
    /** Numero minimo de minas de un tablero personalizado. */
    public static final int MIN_MINAS = 1;

    /** Tablero sobre el que se juega la partida. */
    private final Tablero tablero;
    /** Estado actual de la partida. */
    private EstadoJuego estado;
    /** Explicacion de por que no se pudo hacer la ultima jugada, o vacio si se hizo. */
    private String mensaje;

    /**
     * Crea una partida nueva con el tablero que corresponde a la dificultad.
     *
     * @param dificultad nivel de dificultad elegido
     */
    public Juego(Dificultad dificultad) {
        this(dificultad.getNumeroFilas(), dificultad.getNumeroColumnas(), dificultad.getNumeroMinas());
    }

    /**
     * Crea una partida nueva con un tablero personalizado. Los valores deben
     * estar dentro de los limites MIN_ y MAX_ de esta clase y las minas no
     * deben pasar de calcularMaximoMinas(filas, columnas).
     *
     * @param filas    numero de filas del tablero
     * @param columnas numero de columnas del tablero
     * @param minas    numero de minas del tablero
     */
    public Juego(int filas, int columnas, int minas) {
        tablero = new Tablero(filas, columnas, minas);
        estado = EstadoJuego.EN_CURSO;
        mensaje = "";
    }

    /**
     * Calcula cuantas minas caben como maximo en un tablero. Se restan las 9
     * casillas de la zona segura del primer clic; si hubiera mas minas, no
     * habria lugar para colocarlas todas.
     *
     * @param filas    numero de filas del tablero
     * @param columnas numero de columnas del tablero
     * @return el numero maximo de minas que admite el tablero
     */
    public static int calcularMaximoMinas(int filas, int columnas) {
        return filas * columnas - 9;
    }

    /**
     * Revela una casilla. Si tiene mina se pierde la partida; si con ella ya
     * quedan reveladas todas las casillas sin mina, se gana.
     *
     * @param fila    fila de la casilla
     * @param columna columna de la casilla
     */
    public void revelar(int fila, int columna) {
        mensaje = "";
        if (esJugadaPermitida(fila, columna)) {
            if (tablero.estaMarcada(fila, columna)) {
                mensaje = "Esa casilla tiene bandera, quitala con 'm' antes de revelarla";
            } else if (tablero.revelar(fila, columna)) {
                estado = EstadoJuego.PERDIDO;
                tablero.revelarMinas();
            } else if (tablero.estaDespejado()) {
                estado = EstadoJuego.GANADO;
            }
        }
    }

    /**
     * Pone o quita la bandera de una casilla.
     *
     * @param fila    fila de la casilla
     * @param columna columna de la casilla
     */
    public void marcar(int fila, int columna) {
        mensaje = "";
        if (esJugadaPermitida(fila, columna)) {
            tablero.alternarMarca(fila, columna);
        }
    }

    /**
     * Revisa las reglas comunes a revelar y marcar: la partida sigue, la
     * casilla existe y todavia no esta revelada. Si alguna no se cumple,
     * guarda la explicacion en el mensaje.
     *
     * @param fila    fila de la casilla
     * @param columna columna de la casilla
     * @return true si la jugada se puede hacer
     */
    private boolean esJugadaPermitida(int fila, int columna) {
        boolean permitida = false;
        if (estado != EstadoJuego.EN_CURSO) {
            mensaje = "La partida ya termino";
        } else if (!tablero.estaDentro(fila, columna)) {
            mensaje = "La casilla (" + fila + "," + columna + ") esta fuera del tablero";
        } else if (tablero.estaRevelada(fila, columna)) {
            mensaje = "Esa casilla ya esta revelada";
        } else {
            permitida = true;
        }
        return permitida;
    }

    /**
     * Devuelve el estado actual de la partida.
     *
     * @return el estado actual de la partida
     */
    public EstadoJuego getEstado() {
        return estado;
    }

    /**
     * Devuelve la explicacion de por que no se hizo la ultima jugada.
     *
     * @return la explicacion de por que no se hizo la ultima jugada, o una
     *         cadena vacia si se hizo
     */
    public String getMensaje() {
        return mensaje;
    }

    /**
     * Devuelve el numero de minas menos el numero de banderas puestas.
     *
     * @return el numero de minas menos el numero de banderas puestas
     */
    public int getMinasRestantes() {
        return tablero.getMinasRestantes();
    }

    /**
     * Devuelve el numero de filas del tablero.
     *
     * @return el numero de filas del tablero
     */
    public int getNumeroFilas() {
        return tablero.getNumeroFilas();
    }

    /**
     * Devuelve el numero de columnas del tablero.
     *
     * @return el numero de columnas del tablero
     */
    public int getNumeroColumnas() {
        return tablero.getNumeroColumnas();
    }

    /**
     * Indica si la casilla ya fue revelada.
     *
     * @param fila    fila de la casilla
     * @param columna columna de la casilla
     * @return true si la casilla ya fue revelada
     */
    public boolean estaRevelada(int fila, int columna) {
        return tablero.estaRevelada(fila, columna);
    }

    /**
     * Indica si la casilla tiene bandera.
     *
     * @param fila    fila de la casilla
     * @param columna columna de la casilla
     * @return true si la casilla tiene bandera
     */
    public boolean estaMarcada(int fila, int columna) {
        return tablero.estaMarcada(fila, columna);
    }

    /**
     * Indica si la casilla tiene mina.
     *
     * @param fila    fila de la casilla
     * @param columna columna de la casilla
     * @return true si la casilla tiene mina
     */
    public boolean tieneMina(int fila, int columna) {
        return tablero.tieneMina(fila, columna);
    }

    /**
     * Devuelve el numero de minas alrededor de la casilla.
     *
     * @param fila    fila de la casilla
     * @param columna columna de la casilla
     * @return el numero de minas alrededor de la casilla
     */
    public int getMinasVecinas(int fila, int columna) {
        return tablero.getMinasVecinas(fila, columna);
    }
}
