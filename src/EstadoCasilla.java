/**
 * Estados posibles de una casilla del tablero. Una casilla solo puede
 * estar en uno de ellos a la vez.
 */
public enum EstadoCasilla {
    /** La casilla todavia no se ha descubierto. */
    OCULTA,
    /** La casilla ya se descubrio y muestra su contenido. */
    REVELADA,
    /** El jugador puso una bandera porque cree que hay una mina. */
    MARCADA
}
