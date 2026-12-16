/**
 * Punto de entrada del programa. Solo crea la vista y arranca el juego.
 */
public class App {

    /**
     * Constructor privado: esta clase solo contiene el metodo main y no se
     * crean objetos de ella.
     */
    private App() {
    }

    /**
     * Inicia el buscaminas en consola.
     *
     * @param args argumentos de la linea de comandos (no se usan)
     */
    public static void main(String[] args) {
        ConsolaBuscaMinas consola = new ConsolaBuscaMinas();
        consola.iniciar();
    }
}
