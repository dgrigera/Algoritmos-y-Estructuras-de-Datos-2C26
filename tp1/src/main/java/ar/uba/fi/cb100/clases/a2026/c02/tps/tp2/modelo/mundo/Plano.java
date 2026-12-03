package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Objects;
import java.util.Random;
import java.util.Map;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.cofres.CofreConPlano;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.utilidades.estructuras.ColaPrioridad;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.utilidades.estructuras.Grafo;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.utilidades.estructuras.TablaHash;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.Catalogo;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.celdas.Celda;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.cofres.Cofre;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.monstruos.Monstruo;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.celdas.terrenos.Agua;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.celdas.Entrada;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.celdas.terrenos.Lava;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.celdas.terrenos.Pared;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.celdas.conexiones.Pasillo;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.celdas.terrenos.Piso;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.celdas.Salida;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.Heroe;

/*
 * Un plano de la mazmorra: una grilla de filas x columnas
 * es un tipo de Celda y tiene su Posicion.
 * la geometria (limites, vecinos, borde) vive en Grilla; aca queda lo del
 * juego: interpretar los simbolos, el costo de pisar, las celdas visitadas
 * y el camino mas corto.
 *
 * El plano es a la vez un grafo: cada celda transitable es un vertice y cada
 * par de vecinos transitables ortogonales es una arista. La adyacencia es
 * puramente geometrica y se calcula directamente de la grilla, sin mapa.
 */
public class Plano extends Grilla<Celda> {

    private static final String MENSAJE_PLANO_NULO = "El plano no puede ser null";
    private static final String MENSAJE_FILA_NULA = "La fila %d del plano no puede ser null";
    private static final String MENSAJE_FILA_DE_LARGO_INCORRECTO = "La fila %d tiene largo %d y deberia tener %d";
    private static final String MENSAJE_SIMBOLO_DESCONOCIDO = "Simbolo '%c' desconocido en la fila %d, columna %d";
    private static final String MENSAJE_POSICION_NULA = "La posicion no puede ser null";
    private static final String MENSAJE_POSICION_FUERA_DE_LIMITES = "La posicion (%d, %d) esta fuera del plano de %d x %d";
    private static final String MENSAJE_CELDA_NULA = "La celda no puede ser null";
    private static final String MENSAJE_SIN_CATALOGO = "El simbolo %c necesita catalogo y azar, use el constructor Plano(String[], Catalogo, Random)";
    private static final String MENSAJE_SIN_CELDA_INICIAL = "La posicion inicial (%d, %d) del monstruo no es un piso libre";
    private static final String MENSAJE_SIN_CAMINO = "No existe camino desde (%d, %d) hasta (%d, %d)";

    private final List<Monstruo> monstruos = new ArrayList<>();
    private final TablaHash<Posicion, Boolean> celdasVisitadas = new TablaHash<>(); // registro de visitas, con la tabla hash de la materia

    private int tablero = -1;
    private int piso = -1;

    /** Crea un plano a partir del texto que produce el generador de laberintos:
     *  una cadena por fila, con los ocho simbolos fijos, con filas y columnas
     *  >= 5. Si alguna dimension no cumple o aparece un simbolo desconocido,
     *  interrumpe con excepcion.
     *  Post: el plano queda construido con su grilla de celdas; los simbolos C
     *  y M no estan soportados aca, para cargarlos se usa el constructor con
     *  catalogo y azar */
    public Plano(String[] planoSimbolos) {
        this(planoSimbolos, null, null);
    }

    /** Crea un plano a partir del texto del generador y ubica las entidades
     *  que el texto indica: el simbolo C es un Piso con un cofre sorteado del
     *  catalogo parado encima, el M un Piso con un monstruo sorteado y
     *  ubicado. Si alguna dimension no cumple o aparece un simbolo
     *  desconocido, interrumpe con excepcion.
     *  Pre: catalogo y azar no son null si el texto tiene C o M.
     *  Post: el plano queda construido con su grilla y sus entidades paradas
     *  en sus celdas. */
    public Plano(String[] planoSimbolos, Catalogo catalogo, Random azar) {
        super(planoSimbolos.length, planoSimbolos[0].length());
        validarDimensiones(planoSimbolos);
        completarGrilla(planoSimbolos, catalogo, azar);
    }

    /**
     * Asigna la identificación espacial del plano
     * dentro de la mazmorra.
     *
     * @param tablero índice del tablero.
     * @param piso índice del piso dentro del tablero.
     * @throws IllegalArgumentException si algún índice es negativo.
     * @throws IllegalStateException si el plano ya fue identificado.
     */
    void asignarIdentificacion(int tablero, int piso) {
        if (tablero < 0 || piso < 0) {
            throw new IllegalArgumentException(
                    "Los índices no pueden ser negativos."
            );
        }

        if (estaIdentificado()) {
            throw new IllegalStateException(
                    "El plano ya posee una identificación."
            );
        }

        this.tablero = tablero;
        this.piso = piso;
    }

    /** @return la cantidad de filas del plano */
    // filas() y columnas() las provee Grilla

    /** Devuelve la celda que ocupa la posicion.
     *  Pre: la posicion esta dentro de los limites del plano.
     *  Post: no modifica el plano. */
    public Celda obtenerCelda(Posicion posicion) {
        return obtener(posicion);
    }

    /** Devuelve la celda vecina de arriba si es transitable, o null si se sale
     *  del plano o es pared.
     *  Pre: posicion != null.
     *  Post: no modifica el plano. */
    public Celda obtenerCeldaArriba(Posicion posicion) {
        return vecinaTransitable(posicion, -1, 0);
    }

    /** Devuelve la celda vecina de abajo si es transitable, o null si se sale
     *  del plano o es pared.
     *  Pre: posicion != null.
     *  Post: no modifica el plano. */
    public Celda obtenerCeldaAbajo(Posicion posicion) {
        return vecinaTransitable(posicion, 1, 0);
    }

    /** Devuelve la celda vecina de la izquierda si es transitable, o null si
     *  se sale del plano o es pared.
     *  Pre: posicion != null.
     *  Post: no modifica el plano. */
    public Celda obtenerCeldaIzquierda(Posicion posicion) {
        return vecinaTransitable(posicion, 0, -1);
    }

    /** Devuelve la celda vecina de la derecha si es transitable, o null si se
     *  sale del plano o es pared.
     *  Pre: posicion != null.
     *  Post: no modifica el plano. */
    public Celda obtenerCeldaDerecha(Posicion posicion) {
        return vecinaTransitable(posicion, 0, 1);
    }

    /** @return el índice del tablero al que pertenece. */
    public int tablero() {
        return tablero;
    }

    /** @return el índice del piso al que pertenece. */
    public int piso() {
        return piso;
    }

    /** Indica si se puede pisar la celda de la posicion: transitable es todo
     *  lo que no es pared (regla R5 del Anexo B).
     *  Pre: la posicion esta dentro de los limites del plano.
     *  Post: no modifica el plano. */
    public boolean esTransitable(Posicion posicion) {
        validarPosicion(posicion);
        return obtenerCelda(posicion).esTransitable();
    }

    /** Devuelve las posiciones vecinas ortogonales (arriba, abajo, izquierda,
     *  derecha) de la posicion por las que se puede pasar: se calculan directamente de la grilla.
     *  Pre: la posicion esta dentro de los limites del plano.
     *  Post: devuelve una lista nueva; modificarla no altera el plano. */
    public List<Posicion> vecinasTransitables(Posicion posicion) {
        validarPosicion(posicion);
        List<Posicion> vecinas = new ArrayList<>();
        for (Posicion vecina : vecinas(posicion)) {
            if (!esPared(vecina)) {
                vecinas.add(vecina);
            }
        }
        return vecinas;
    }

    /** Devuelve la primera celda del camino mas corto desde origen hasta
     *  destino, respetando el costo del terreno (Dijkstra). El costo de la
     *  celda origen no cuenta: solo el de las celdas que se pisan al avanzar.
     *  El recorrido va sobre el grafo del plano: cada celda transitable es un
     *  vertice y cada movimiento una arista con el costo del terreno; la cola
     *  de prioridad es la propia de la materia.
     *  Pre: origen y destino dentro de los limites del plano.
     *  Post: no modifica el plano; si no hay camino o el origen es el destino,
     *  interrumpe con excepcion. */
    public Celda celdaHacia(Posicion origen, Posicion destino) {
        validarPosicion(origen);
        validarPosicion(destino);
        if (origen.equals(destino)) {
            return null;
        }

        Grafo<Posicion> grafo = comoGrafo();
        Map<Posicion, Integer> costos = new HashMap<>();// lo que cuesta llegar a cada celda
        Map<Posicion, Posicion> anteriores = new HashMap<>(); // desde que celda se llega a cada una
        ColaPrioridad<Candidato> pendientes = new ColaPrioridad<>(
                java.util.Comparator.comparingInt(Candidato::costo)); // las celdas por visitar, la mas cercana primero

        costos.put(origen, 0);
        pendientes.insertar(new Candidato(origen, 0));

        while (!pendientes.estaVacia()) {
            Candidato actual = pendientes.quitarProximo();
            if (actual.posicion().equals(destino)) {
                break;
            }
            Integer costoConocido = costos.get(actual.posicion());
            if (actual.costo() > costoConocido) {
                continue; // ya se encontro un camino mejor a esta celda
            }
            for (Grafo.Arista<Posicion> arista : grafo.aristasDe(actual.posicion())) {
                Posicion vecina = arista.destino();
                int costoNuevo = actual.costo() + arista.peso();
                Integer costoVecina = costos.get(vecina);
                if (costoVecina == null || costoNuevo < costoVecina) {
                    costos.put(vecina, costoNuevo);
                    anteriores.put(vecina, actual.posicion());
                    pendientes.insertar(new Candidato(vecina, costoNuevo));
                }
            }
        }

        if (!anteriores.containsKey(destino)) {
            throw new IllegalStateException(String.format(MENSAJE_SIN_CAMINO,
                    origen.fila(), origen.columna(), destino.fila(), destino.columna()));
        }

        // se retrocede desde el destino hasta el primer paso despues del origen
        Posicion paso = destino;
        while (!anteriores.get(paso).equals(origen)) {
            paso = anteriores.get(paso);
        }
        return obtenerCelda(paso);
    }

    /**
     * Obtiene la ubicación global correspondiente
     * a una posición dentro de este plano.
     *
     * @param posicion posición local.
     * @return ubicación global correspondiente.
     */
    public Ubicacion ubicacionDe(Posicion posicion) {
        Objects.requireNonNull(posicion);

        if (!estaIdentificado()) {
            throw new IllegalStateException(
                    "El plano todavía no posee una identificación."
            );
        }

        if (!dentroDeLimites(posicion)) {
            throw new IllegalArgumentException(
                    "La posición está fuera del plano."
            );
        }

        return new Ubicacion(tablero, piso, posicion);
    }

    /** Devuelve el grafo con pesos del plano: cada celda transitable es un
     *  vertice y cada par de vecinas transitables una arista en los dos
     *  sentidos, con el costo de pisar el terreno como peso. Es el grafo que
     *  usan el Dijkstra de los cazadores y los recorridos sobre el plano.
     *  Pre: nada.
     *  Post: devuelve un grafo nuevo; modificarlo no altera el plano. */
    public Grafo<Posicion> comoGrafo() {
        Grafo<Posicion> grafo = new Grafo<>();
        for (int numeroFila = 0; numeroFila < filas(); numeroFila++) {
            for (int numeroColumna = 0; numeroColumna < columnas(); numeroColumna++) {
                Posicion posicion = new Posicion(numeroFila, numeroColumna);
                if (!esTransitable(posicion)) {
                    continue; // las paredes no son vertice: no se pueden pisar
                }
                grafo.agregarVertice(posicion);
                for (Posicion vecina : vecinasTransitables(posicion)) {
                    grafo.conectar(posicion, vecina, costoDePisar(vecina));
                }
            }
        }
        return grafo;
    }

    /** Devuelve cuanta energia cuesta pisar la celda de la posicion, segun su
     *  terreno. Pisar una pared interrumpe con excepcion.
     *  Pre: la posicion esta dentro de los limites del plano.
     *  Post: no modifica el plano. */
    public int costoDePisar(Posicion posicion) {
        return obtenerCelda(posicion).costoDePisar();
    }

    /** Devuelve cuanta energia le cuesta al heroe pisar la celda de la
     *  posicion, teniendo en cuenta sus protecciones.
     *  Pre: la posicion esta dentro de los limites del plano y heroe != null.
     *  Post: no modifica el plano; pisar una pared interrumpe con excepcion. */
    public int costoDePisar(Posicion posicion, Heroe heroe) {
        return obtenerCelda(posicion).costoDePisar(heroe);
    }

    /** Cambia la celda de la posicion por la recibida. Las entidades paradas
     *  encima de la celda anterior se asumen ya reubicadas por quien arma el
     *  cambio.
     *  Pre: la posicion esta dentro de los limites del plano y celda no es
     *  null.
     *  Post: la grilla tiene la celda nueva en la posicion. */
    public void reemplazarCelda(Posicion posicion, Celda celda) {
        Objects.requireNonNull(celda, MENSAJE_CELDA_NULA);
        celda.asignarPlano(this);
        colocar(posicion, celda);
    }

    /** Devuelve la posicion de la celda de entrada (E), o null si el plano no
     *  tiene ninguna.
     *  Pre: nada.
     *  Post: no modifica el plano. */
    public Posicion posicionDeEntrada() {
        return buscarSimbolo('E');
    }

    /** Devuelve la posicion de la celda de salida (S), o null si el plano no
     *  tiene ninguna.
     *  Pre: nada.
     *  Post: no modifica el plano. */
    public Posicion posicionDeSalida() {
        return buscarSimbolo('S');
    }

    /** @return los monstruos que el plano ubico al construirse con catalogo:
     *  es una lista nueva, modificarla no altera el plano */
    public List<Monstruo> monstruos() {
        return new ArrayList<>(monstruos);
    }

    /** Marca como visitada la celda de la posicion. El registro de visitas
     *  vive en el plano, en la tabla hash (posicion -> visitada), para que
     *  sobreviva a los reemplazos de celdas (que cambian la instancia, no la
     *  posicion) y para que la consulta sea O(1).
     *  Pre: la posicion esta dentro de los limites del plano.
     *  Post: la celda de la posicion queda registrada como visitada. */
    public void marcarVisitada(Posicion posicion) {
        validarPosicion(posicion);
        celdasVisitadas.reservar(posicion, true);
    }

    /** Indica si la celda de la posicion ya fue visitada. Toda celda arranca
     *  sin visitar cuando se construye el plano.
     *  Pre: la posicion esta dentro de los limites del plano.
     *  Post: no modifica el plano. */
    public boolean estaVisitada(Posicion posicion) {
        validarPosicion(posicion);
        return celdasVisitadas.contiene(posicion);// la marca va con true; sin entrada, no esta visitada
    }

    /** Marca como visitadas todas las celdas del plano, incluidas las
     *  paredes y los terrenos no transitables: es lo que necesita el mapa
     *  del heroe al abrirse.
     *  Pre: nada.
     *  Post: toda la grilla queda registrada como visitada. */
    public void marcarTodoVisitado() {
        for (int numeroFila = 0; numeroFila < filas(); numeroFila++) {
            for (int numeroColumna = 0; numeroColumna < columnas(); numeroColumna++) {
                marcarVisitada(new Posicion(numeroFila, numeroColumna));
            }
        }
    }

    /** Devuelve las posiciones de las celdas ya visitadas, recorriendo la
     *  grilla en orden: primero por filas, despues por columnas.
     *  Pre: nada.
     *  Post: devuelve una lista nueva; modificarla no altera el plano. */
    public List<Posicion> celdasVisitadas() {
        List<Posicion> visitadas = new ArrayList<>();
        for (int numeroFila = 0; numeroFila < filas(); numeroFila++) {
            for (int numeroColumna = 0; numeroColumna < columnas(); numeroColumna++) {
                Posicion posicion = new Posicion(numeroFila, numeroColumna);
                if (celdasVisitadas.contiene(posicion)) {
                    visitadas.add(posicion);
                }
            }
        }
        return visitadas;
    }

    /**
     * Valida que el plano tenga al menos 5 filas y 5 columnas y que todas sus
     * filas tengan el mismo largo.
     *
     * Pre: planoSimbolos != null.
     *
     * Post: no modifica nada; si algo no cumple, interrumpe con excepcion.
     */
    private void validarDimensiones(String[] planoSimbolos) {
        if (planoSimbolos.length != filas()) {
            throw new IllegalArgumentException(String.format(MENSAJE_FILA_DE_LARGO_INCORRECTO, 0, planoSimbolos.length, filas()));
        }
        for (int numeroFila = 0; numeroFila < planoSimbolos.length; numeroFila++) {
            validarLargoDeFila(planoSimbolos, numeroFila);
        }
    }

    /**
     * Valida que una fila del plano no sea null y tenga el largo de la
     * primera.
     *
     * Pre: planoSimbolos != null y numeroFila esta entre 0 y su largo - 1.
     *
     * Post: no modifica nada; si algo no cumple, interrumpe con excepcion.
     */
    private void validarLargoDeFila(String[] planoSimbolos, int numeroFila) {
        String fila = planoSimbolos[numeroFila];
        Objects.requireNonNull(fila, String.format(MENSAJE_FILA_NULA, numeroFila));
        if (fila.length() != planoSimbolos[0].length()) {
            throw new IllegalArgumentException(
                    String.format(MENSAJE_FILA_DE_LARGO_INCORRECTO, numeroFila, fila.length(), planoSimbolos[0].length()));
        }
    }

    /**
     * Completa la grilla traduciendo cada simbolo del plano a su tipo de
     * Celda; los simbolos C y M dejan un Piso y sortean la entidad con el
     * catalogo.
     *
     * Pre: todas las filas no nulas y del mismo largo, solo con simbolos
     * validos.
     *
     * Post: cada posicion de la grilla tiene la celda que corresponde a su
     * simbolo y las entidades paradas en sus celdas.
     */
    private void completarGrilla(String[] planoSimbolos, Catalogo catalogo, Random azar) {
        for (int numeroFila = 0; numeroFila < planoSimbolos.length; numeroFila++) {
            completarFila(planoSimbolos[numeroFila], numeroFila, catalogo, azar);
        }
    }

    /**
     * Traduce los simbolos de una fila a celdas de la grilla. Si aparece un
     * simbolo desconocido, interrumpe con excepcion.
     *
     * Pre: fila != null y del largo de la grilla.
     *
     * Post: cada columna de esa fila de la grilla tiene su celda.
     */
    private void completarFila(String filaSimbolos, int numeroFila, Catalogo catalogo, Random azar) {
        for (int numeroColumna = 0; numeroColumna < filaSimbolos.length(); numeroColumna++) {
            char simbolo = filaSimbolos.charAt(numeroColumna);
            Posicion posicion = new Posicion(numeroFila, numeroColumna);
            completarCelda(simbolo, posicion, catalogo, azar);
        }
    }

    /**
     * Traduce un simbolo del Anexo B a una celda nueva de su tipo y la deja
     * en la grilla. Para C y M deja un Piso y sortea el cofre o monstruo con
     * el catalogo: si no hay catalogo (constructor de solo texto),
     * interrumpe. Si el simbolo no es ninguno de los ocho fijos, interrumpe
     * con excepcion.
     *
     * Pre: el simbolo es uno de los ocho fijos: # . ~ ^ C M E S o x.
     *
     * Post: la celda queda en la grilla con su posicion asignada y la
     * entidad (si habia) parada encima.
     */
    private void completarCelda(char simbolo, Posicion posicion, Catalogo catalogo, Random azar) {
        Celda celda = switch (simbolo) {
            case '#' -> new Pared(posicion);
            case '.', 'C', 'M' -> new Piso(posicion); // Cofre y Monstruo implican Piso debajo, por contrato.
            case '~' -> new Agua(posicion);
            case '^' -> new Lava(posicion);
            case 'E' -> new Entrada(posicion);
            case 'S' -> new Salida(posicion);
            case 'x' -> new Pasillo(posicion);

            default -> throw new IllegalArgumentException(
                    String.format(
                            MENSAJE_SIMBOLO_DESCONOCIDO,
                            simbolo,
                            posicion.fila(),
                            posicion.columna())
            );
        };

        celda.asignarPlano(this);

        colocar(posicion, celda);

        if (simbolo == 'C' && catalogo != null) {
            Cofre cofre = sortearCofre(catalogo, azar, simbolo);
            agregarCofre(cofre, posicion);
        }

        if (simbolo == 'M' && catalogo != null) {
            Monstruo monstruo = sortearMonstruo(
                    catalogo,
                    azar,
                    simbolo,
                    posicion
            );

            agregarMonstruo(monstruo);
        }
    }

    /**
     * Incorpora un cofre a una posición del plano.
     * <p>
     * Establece tanto su pertenencia a la celda
     * como su asociación con el plano.
     * <p>
     * No ejecuta el efecto del cofre ni produce
     * interacciones con otras entidades.
     *
     * @param cofre cofre que se incorporará.
     * @param posicion posición donde se ubicará.
     * @throws IllegalArgumentException si la posición
     *         no es transitable.
     * @throws IllegalStateException si el cofre
     *         ya se encuentra ubicado.
     */
    public void agregarCofre(Cofre cofre, Posicion posicion) {
        Objects.requireNonNull(cofre);
        validarPosicion(posicion);

        Celda celda = obtenerCelda(posicion);

        if (!celda.esTransitable()) {
            throw new IllegalArgumentException(
                    "No se puede ubicar un cofre en una pared."
            );
        }

        if (cofre.celda() != null) {
            throw new IllegalStateException(
                    "El cofre ya se encuentra ubicado."
            );
        }

        cofre.ubicarseEn(celda);
        if (cofre instanceof CofreConPlano conPlano) {
            conPlano.ubicarseEnPlano(this);
        }
    }

    /**
     * Incorpora un monstruo al plano en su posición inicial.
     * <p>
     * Establece su pertenencia espacial y lo registra
     * para que pueda participar en los turnos del plano.
     *
     * @param monstruo monstruo que se incorporará.
     * @throws IllegalArgumentException si su posición
     *         inicial no es transitable.
     * @throws IllegalStateException si el monstruo
     *         ya se encuentra ubicado.
     */
    public void agregarMonstruo(Monstruo monstruo) {
        Objects.requireNonNull(monstruo);

        Posicion inicial = monstruo.obtenerPosicionInicial();

        validarPosicion(inicial);

        if (!esTransitable(inicial)) {
            throw new IllegalArgumentException(
                    "La posición inicial del monstruo no es transitable."
            );
        }

        if (monstruo.celda() != null) {
            throw new IllegalStateException(
                    "El monstruo ya se encuentra ubicado."
            );
        }

        monstruo.ubicarseEnPlano(this);

        monstruos.add(monstruo);
    }

    /**
     * crea la entidad que sale del sorteo: un cofre (para C) o un monstruo
     * (para M) de un tipo sorteado del catalogo, en la posicion indicada
     *
     * Pre: catalogo y azar != null.
     *
     * Post: devuelve el cofre creado, sin ubicar todavia.
     */
    private Cofre sortearCofre(Catalogo catalogo, Random azar, char simbolo) {
        validarSorteo(catalogo, azar, simbolo);
        List<String> nombres = new ArrayList<>(catalogo.nombresDeCofres());
        return catalogo.crearCofre(nombres.get(azar.nextInt(nombres.size())));
    }

    /**
     * crea el monstruo que sale del sorteo: un tipo sorteado del catalogo,
     * en la posicion indicada
     *
     * Pre: catalogo y azar != null.
     *
     * Post: devuelve el monstruo creado, sin ubicar todavia.
     */
    private Monstruo sortearMonstruo(Catalogo catalogo, Random azar, char simbolo, Posicion posicionInicial) {
        validarSorteo(catalogo, azar, simbolo);
        List<String> nombres = new ArrayList<>(catalogo.nombresDeMonstruos());
        return catalogo.crearMonstruo(nombres.get(azar.nextInt(nombres.size())), posicionInicial);
    }

    /**
     * valida que haya catalogo y azar para sortear entidades: si no hay,
     * interrumpe con excepcion
     *
     * Pre: nada.
     *
     * Post: no modifica nada.
     */
    private void validarSorteo(Catalogo catalogo, Random azar, char simbolo) {
        if (catalogo == null || azar == null) {
            throw new IllegalArgumentException(String.format(MENSAJE_SIN_CATALOGO, simbolo));
        }
    }

    /**
     * Devuelve la celda vecina en la direccion indicada si es transitable, o
     * null si se sale del plano o es pared.
     *
     * Pre: la posicion esta dentro de los limites del plano.
     *
     * Post: no modifica el plano.
     */
    private Celda vecinaTransitable(Posicion posicion, int pasosFila, int pasosColumna) {
        validarPosicion(posicion);
        Posicion vecina = posicion.desplazar(pasosFila, pasosColumna);
        if (!estaDentroDeLimites(vecina) || esPared(vecina)) {
            return null;
        }
        return obtenerCelda(vecina);
    }

    /**
     * Devuelve la posicion de la primera celda de la grilla con el simbolo
     * pedido, o null si no hay ninguna.
     *
     * Pre: nada.
     *
     * Post: no modifica el plano.
     */
    private Posicion buscarSimbolo(char simboloBuscado) {
        for (int numeroFila = 0; numeroFila < filas(); numeroFila++) {
            for (int numeroColumna = 0; numeroColumna < columnas(); numeroColumna++) {
                Posicion posicion = new Posicion(numeroFila, numeroColumna);
                if (obtenerCelda(posicion).simbolo() == simboloBuscado) {
                    return posicion;
                }
            }
        }
        return null;
    }

    /**
     * Indica si la posicion esta dentro de los limites del plano.
     *
     * Pre: posicion != null.
     *
     * Post: no modifica el plano.
     */
    private boolean estaDentroDeLimites(Posicion posicion) {
        return dentroDeLimites(posicion);
    }    /**
     * Indica si la celda de la posicion es pared.
     *
     * Pre: la posicion esta dentro de los limites del plano.
     *
     * Post: no modifica el plano.
     */
    private boolean esPared(Posicion posicion) {
        return obtenerCelda(posicion).esPared();
    }

    /**
     * Indica si el plano posee una identificación
     * dentro de la organización espacial del mundo.
     *
     * @return true si sus índices fueron asignados.
     */
    public boolean estaIdentificado() {
        return tablero >= 0 && piso >= 0;
    }

    /**
     * Valida que la posicion no sea null y este dentro de los limites: si
     * alguna de las dos no cumple, interrumpe con excepcion.
     *
     * Pre: nada.
     *
     * Post: no modifica nada.
     */
    private void validarPosicion(Posicion posicion) {
        Objects.requireNonNull(posicion, MENSAJE_POSICION_NULA);
        if (!dentroDeLimites(posicion)) {
            throw new IllegalArgumentException(
                    String.format(MENSAJE_POSICION_FUERA_DE_LIMITES, posicion.fila(), posicion.columna(), filas(), columnas()));
        }
    }

    /** par posicion-costo que ordena la cola de prioridad del Dijkstra: la
     *  celda mas cercana al origen sale primero. el orden lo define el
     *  comparador que la cola recibe, no el record */
    private record Candidato(Posicion posicion, int costo) {
    }
}
