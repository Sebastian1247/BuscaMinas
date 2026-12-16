/**
 * Situacion en la que se encuentra la partida despues de cada jugada.
 */
public enum EstadoJuego {
    /** La partida sigue y el jugador puede hacer mas jugadas. */
    EN_CURSO,
    /** El jugador revelo todas las casillas que no tienen mina. */
    GANADO,
    /** El jugador revelo una casilla con mina. */
    PERDIDO
}
