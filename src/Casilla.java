/**
 * Una casilla del tablero. Guarda si tiene mina, cuantas minas hay a su
 * alrededor y en que estado esta, y controla como cambia ese estado.
 */
public class Casilla {

    /** Indica si la casilla tiene una mina. */
    private boolean tieneMina;
    /** Numero de minas que hay en las 8 casillas de alrededor. */
    private int minasVecinas;
    /** Estado actual de la casilla: oculta, revelada o marcada. */
    private EstadoCasilla estado;

    /**
     * Crea una casilla oculta, sin mina y sin minas vecinas.
     */
    public Casilla() {
        tieneMina = false;
        minasVecinas = 0;
        estado = EstadoCasilla.OCULTA;
    }

    /**
     * Coloca una mina en la casilla.
     */
    public void colocarMina() {
        tieneMina = true;
    }

    /**
     * Descubre la casilla para que se muestre su contenido.
     */
    public void revelar() {
        estado = EstadoCasilla.REVELADA;
    }

    /**
     * Pone la bandera si la casilla esta oculta, o la quita si ya estaba
     * marcada. Una casilla revelada no cambia.
     */
    public void alternarMarca() {
        if (estado == EstadoCasilla.OCULTA) {
            estado = EstadoCasilla.MARCADA;
        } else if (estado == EstadoCasilla.MARCADA) {
            estado = EstadoCasilla.OCULTA;
        }
    }

    /**
     * Indica si la casilla tiene una mina.
     *
     * @return true si la casilla tiene una mina
     */
    public boolean tieneMina() {
        return tieneMina;
    }

    /**
     * Indica si la casilla todavia no se ha descubierto ni marcado.
     *
     * @return true si la casilla todavia no se ha descubierto ni marcado
     */
    public boolean estaOculta() {
        return estado == EstadoCasilla.OCULTA;
    }

    /**
     * Indica si la casilla ya fue descubierta.
     *
     * @return true si la casilla ya fue descubierta
     */
    public boolean estaRevelada() {
        return estado == EstadoCasilla.REVELADA;
    }

    /**
     * Indica si la casilla tiene bandera.
     *
     * @return true si la casilla tiene bandera
     */
    public boolean estaMarcada() {
        return estado == EstadoCasilla.MARCADA;
    }

    /**
     * Devuelve el numero de minas que hay alrededor de la casilla.
     *
     * @return el numero de minas que hay alrededor de la casilla
     */
    public int getMinasVecinas() {
        return minasVecinas;
    }

    /**
     * Asigna el numero de minas que hay alrededor de la casilla.
     *
     * @param minasVecinas numero de minas que hay alrededor de la casilla
     */
    public void setMinasVecinas(int minasVecinas) {
        this.minasVecinas = minasVecinas;
    }
}
