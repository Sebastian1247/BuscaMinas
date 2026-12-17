/**
 * Vista del juego en consola. Pide la dificultad, lee las jugadas, dibuja
 * el tablero y muestra el resultado. No contiene reglas del juego: todas
 * las decisiones las toma Juego.
 */
public class ConsolaBuscaMinas {

    /**
     * Crea la vista del juego.
     */
    public ConsolaBuscaMinas() {
    }

    /**
     * Ejecuta una partida completa: pide la dificultad, repite el ciclo de
     * mostrar el tablero y leer una jugada mientras la partida siga, y al
     * final muestra si se gano o se perdio.
     */
    public void iniciar() {
        System.out.println("===== BUSCAMINAS =====");
        Juego juego = crearJuego();
        mostrarInstrucciones();

        while (juego.getEstado() == EstadoJuego.EN_CURSO) {
            System.out.println("Minas restantes: " + juego.getMinasRestantes());
            mostrarTablero(juego);
            leerYEjecutarJugada(juego);
            if (!juego.getMensaje().isEmpty()) {
                System.out.println(juego.getMensaje());
            }
        }

        mostrarTablero(juego);
        if (juego.getEstado() == EstadoJuego.GANADO) {
            System.out.println("Felicidades, despejaste todo el tablero!");
        } else {
            System.out.println("BOOM! Pisaste una mina, fin del juego.");
        }
    }

    /**
     * Muestra los niveles de dificultad mas una opcion personalizada y crea
     * la partida con lo que elija el usuario.
     *
     * @return la partida nueva
     */
    private Juego crearJuego() {
        Dificultad[] niveles = Dificultad.values();
        int opcionPersonalizada = niveles.length + 1;
        System.out.println("Elige la dificultad:");
        for (int i = 0; i < niveles.length; i++) {
            System.out.printf("%d) %-13s %dx%d, %d minas%n", i + 1, niveles[i],
                    niveles[i].getNumeroFilas(), niveles[i].getNumeroColumnas(), niveles[i].getNumeroMinas());
        }
        System.out.printf("%d) %-13s tu eliges el tamano y las minas%n", opcionPersonalizada, "PERSONALIZADO");
        int opcion = pedirNumero("Opcion", 1, opcionPersonalizada);

        Juego juego;
        if (opcion == opcionPersonalizada) {
            int filas = pedirNumero("Filas", Juego.MIN_FILAS, Juego.MAX_FILAS);
            int columnas = pedirNumero("Columnas", Juego.MIN_COLUMNAS, Juego.MAX_COLUMNAS);
            int minas = pedirNumero("Minas", Juego.MIN_MINAS, Juego.calcularMaximoMinas(filas, columnas));
            juego = new Juego(filas, columnas, minas);
        } else {
            juego = new Juego(niveles[opcion - 1]);
        }
        System.out.println();
        return juego;
    }

    /**
     * Pide un numero entero y repite la pregunta hasta que este dentro del
     * rango indicado.
     *
     * @param texto  nombre del dato que se pide
     * @param minimo valor minimo permitido
     * @param maximo valor maximo permitido
     * @return el numero ingresado, entre minimo y maximo
     */
    private int pedirNumero(String texto, int minimo, int maximo) {
        System.out.print(texto + " (" + minimo + "-" + maximo + "): ");
        int numero = Keyboard.readInt();
        while (numero < minimo || numero > maximo) {
            System.out.print("Error, ingresa un numero entre " + minimo + " y " + maximo + ": ");
            numero = Keyboard.readInt();
        }
        return numero;
    }

    /**
     * Explica el formato de las jugadas y el significado de cada simbolo.
     */
    private void mostrarInstrucciones() {
        System.out.println("Escribe tu jugada como: letra fila columna");
        System.out.println("  r 3 4  -> revela la casilla de la fila 3, columna 4");
        System.out.println("  m 3 4  -> pone o quita una bandera en esa casilla");
        System.out.println("Simbolos: # oculta, F bandera, . vacia, 1-8 minas vecinas, * mina");
        System.out.println();
    }

    /**
     * Dibuja el tablero con los numeros de columna arriba y los numeros de
     * fila a la izquierda, para poder ubicar cualquier casilla.
     *
     * @param juego partida cuyo tablero se va a dibujar
     */
    private void mostrarTablero(Juego juego) {
        StringBuilder sb = new StringBuilder();
        sb.append("     ");
        for (int k = 0; k < juego.getNumeroColumnas(); k++) {
            sb.append(String.format("%-3d", k));
        }
        sb.append("\n");
        for (int i = 0; i < juego.getNumeroFilas(); i++) {
            sb.append(String.format("%2d | ", i));
            for (int k = 0; k < juego.getNumeroColumnas(); k++) {
                sb.append(obtenerSimbolo(juego, i, k));
                sb.append("  ");
            }
            sb.append("|\n");
        }
        System.out.println(sb);
    }

    /**
     * Decide con que simbolo se dibuja una casilla segun su estado.
     *
     * @param juego   partida a la que pertenece la casilla
     * @param fila    fila de la casilla
     * @param columna columna de la casilla
     * @return '#' si esta oculta, 'F' si tiene bandera, '*' si es una mina
     *         revelada, '.' si no tiene minas alrededor, o el numero de
     *         minas vecinas
     */
    private char obtenerSimbolo(Juego juego, int fila, int columna) {
        char simbolo;
        if (juego.estaMarcada(fila, columna)) {
            simbolo = 'F';
        } else if (!juego.estaRevelada(fila, columna)) {
            simbolo = '#';
        } else if (juego.tieneMina(fila, columna)) {
            simbolo = '*';
        } else if (juego.getMinasVecinas(fila, columna) == 0) {
            simbolo = '.';
        } else {
            simbolo = (char) ('0' + juego.getMinasVecinas(fila, columna));
        }
        return simbolo;
    }

    /**
     * Lee el texto "letra fila columna" y le pasa la jugada al juego. Aqui
     * solo se revisa el formato del texto; si la casilla existe o si ya
     * esta revelada lo decide Juego, porque son reglas del juego.
     * Repite la pregunta hasta que el formato sea correcto.
     *
     * @param juego partida en la que se hace la jugada
     */
    private void leerYEjecutarJugada(Juego juego) {
        boolean jugadaLeida = false;
        while (!jugadaLeida) {
            System.out.print("Tu jugada: ");
            String texto = Keyboard.readString();
            // Si la lectura falla, Keyboard regresa null y se toma como jugada vacia
            String[] partes = new String[0];
            if (texto != null) {
                partes = texto.trim().split("\\s+");
            }
            if (partes.length != 3 || !esEnteroNoNegativo(partes[1]) || !esEnteroNoNegativo(partes[2])) {
                System.out.println("Formato invalido. Ejemplo: r 3 4");
            } else {
                int fila = Integer.parseInt(partes[1]);
                int columna = Integer.parseInt(partes[2]);
                if (partes[0].equalsIgnoreCase("r")) {
                    juego.revelar(fila, columna);
                    jugadaLeida = true;
                } else if (partes[0].equalsIgnoreCase("m")) {
                    juego.marcar(fila, columna);
                    jugadaLeida = true;
                } else {
                    System.out.println("La accion debe ser 'r' (revelar) o 'm' (marcar)");
                }
            }
        }
    }

    /**
     * Revisa que el texto sea un numero entero no negativo. Se limita a 9
     * digitos para que siempre quepa en un int y Integer.parseInt no lance
     * NumberFormatException.
     *
     * @param texto texto a revisar
     * @return true si el texto es un entero no negativo de hasta 9 digitos
     */
    private boolean esEnteroNoNegativo(String texto) {
        boolean esValido = !texto.isEmpty() && texto.length() <= 9;
        for (int i = 0; esValido && i < texto.length(); i++) {
            if (!Character.isDigit(texto.charAt(i))) {
                esValido = false;
            }
        }
        return esValido;
    }
}
