package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.celdas.Celda;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.celdas.Conexion;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.celdas.conexiones.CeldaDeConexion;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.celdas.conexiones.Escalera;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.celdas.conexiones.Pasillo;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.celdas.terrenos.Pared;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.celdas.terrenos.Piso;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.utilidades.estructuras.Cola;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.utilidades.estructuras.Grafo;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/*
 * la mazmorra completa: apila tableros (cada uno con sus pisos) y, al armar
 * el mundo, coloca las escaleras entre pisos consecutivos de cada tablero,
 * los pasillos entre tableros y verifica que la salida sea alcanzable desde
 * la entrada del primer piso. las conexiones colocadas quedan registradas:
 * son las aristas del grafo del mundo (cada plano es un vertice).
 */
public class Mazmorra {

    private static final String MENSAJE_SIN_PISOS = "La mazmorra necesita al menos un piso en el tablero 0";
    private static final String MENSAJE_TABLERO_INEXISTENTE = "El tablero %d no existe en la mazmorra";
    private static final String MENSAJE_PISO_INEXISTENTE = "El piso %d no existe en el tablero %d";
    private static final String MENSAJE_LISTA_PISOS_NULA = "Los pisos no pueden ser null";
    private static final String MENSAJE_PLANO_NULO = "El plano del piso no puede ser null";
    private static final String MENSAJE_SIN_SALIDA = "La mazmorra necesita exactamente una salida y no hay ninguna";
    private static final String MENSAJE_SALIDAS_MULTIPLES = "La mazmorra necesita exactamente una salida y hay %d";
    private static final String MENSAJE_SIN_ENTRADA = "El primer piso del primer tablero no tiene una celda de entrada (E)";
    private static final String MENSAJE_SALIDA_INALCANZABLE = "La salida no es alcanzable desde la entrada atravesando las conexiones";
    private static final String MENSAJE_SIN_ESCALERA_POSIBLE = "No hay lugar para conectar los dos pisos con una escalera";
    private static final String MENSAJE_SIN_PASILLO_POSIBLE = "El tablero %d no tiene un borde para colocar un pasillo";

    /* cantidad de pasillos segun cuantos tableros tenga la mazmorra (el
     * indice es la cantidad de tableros); con mas tableros se usan todos
     * los pares posibles. siempre se arma primero la minima que conecta
     * todo (el ciclo: 0-1, 1-2 y 2-0 con tres tableros) y el resto son
     * conexiones extra. todo: leer de configuracion.json */
    private static final int[] PASILLOS_POR_CANTIDAD_DE_TABLEROS = { 0, 0, 3 };

    private final List<Tablero> tableros = new ArrayList<>();
    private final List<Conexion> conexiones = new ArrayList<>();

    /**
     * Las dos celdas de escalera ubicadas en la misma posicion de dos pisos
     * consecutivos del mismo tablero.
     * */
    private record RegistroDeEscalera(
            Escalera inferior,
            Escalera superior
    ) {}

    /** construye una mazmorra vacia: los tableros se agregan de a uno y el
     *  mundo se arma con armarMundo */
    public Mazmorra() {
    }

    /** @return los tableros de la mazmorra, en orden: es una lista nueva,
     *  modificarla no altera la mazmorra; para recorrer por numero existe
     *  tambien tablero(int) */
    public List<Tablero> tableros() {
        return new ArrayList<>(tableros);
    }

    /** devuelve el tablero del numero pedido.
     *  Pre: el numero corresponde a un tablero existente.
     *  Post: no modifica nada. */
    public Tablero tablero(int numero) {
        if (numero < 0 || numero >= tableros.size()) {
            throw new IllegalArgumentException(String.format(MENSAJE_TABLERO_INEXISTENTE, numero));
        }
        return tableros.get(numero);
    }

    /** @return las conexiones que armarMundo coloco, en el orden en que se
     *  crearon: son las aristas del grafo del mundo. es una lista nueva,
     *  modificarla no altera la mazmorra */
    public List<Conexion> conexiones() {
        return new ArrayList<>(conexiones);
    }

    /** agrega un tablero con un solo piso a la mazmorra y lo deja como el
     *  ultimo tablero.
     *  Pre: pisoUnico != null.
     *  Post: el tablero queda en la mazmorra con su numero asignado. */
    public void agregarTablero(Plano pisoUnico) {
        Objects.requireNonNull(pisoUnico, MENSAJE_PLANO_NULO);
        Tablero tablero = new Tablero(tableros.size());
        tablero.agregarPiso(pisoUnico);
        tableros.add(tablero);
    }

    /** agrega un tablero con la pila de pisos indicada y lo deja como el
     *  ultimo tablero.
     *  Pre: pisos no es null y no esta vacio.
     *  Post: el tablero queda en la mazmorra con sus pisos y su numero. */
    public void agregarTablero(List<Plano> pisos) {
        Objects.requireNonNull(pisos, MENSAJE_LISTA_PISOS_NULA);
        if (pisos.isEmpty()) {
            throw new IllegalArgumentException(MENSAJE_SIN_PISOS);
        }
        Tablero tablero = new Tablero(tableros.size());
        for (Plano piso : pisos) {
            tablero.agregarPiso(piso);
        }
        tableros.add(tablero);
    }

    /**
     * Incorpora una conexión existente a la mazmorra.
     * <p>
     * Asocia la celda de conexión con su destino
     * y registra la relación entre ambos planos.
     * <p>
     * No genera nuevas conexiones ni modifica
     * aleatoriamente la estructura del mundo.
     *
     * @param conector celda que representa la conexión.
     * @param origen ubicación de origen.
     * @param destino ubicación de destino.
     * @throws IllegalArgumentException si las ubicaciones
     *         o el conector son incompatibles.
     */
    public void agregarConexion(
            Celda conector,
            Ubicacion origen,
            Ubicacion destino
    ) {
        Objects.requireNonNull(conector);
        Objects.requireNonNull(origen);
        Objects.requireNonNull(destino);

        if (!(conector instanceof CeldaDeConexion conectable)) {
            throw new IllegalArgumentException(
                    "La celda no representa una conexión."
            );
        }

        if (origen.equals(destino)) {
            throw new IllegalArgumentException(
                    "Una conexión no puede apuntar a sí misma."
            );
        }

        if (!conector.posicion().equals(origen.posicion())) {
            throw new IllegalArgumentException(
                    "La posición del conector no coincide con su origen."
            );
        }

        Plano planoOrigen = piso(
                origen.tablero(),
                origen.piso()
        );

        Celda celdaOrigen = celdaEn(origen);
        Celda celdaDestino = celdaEn(destino);

        if (!celdaOrigen.esPiso() || !celdaOrigen.entidades().isEmpty()) {
            throw new IllegalArgumentException(
                    "El origen debe ser una celda de piso libre."
            );
        }

        if (!celdaDestino.esTransitable()) {
            throw new IllegalArgumentException(
                    "El destino de la conexión no es transitable."
            );
        }

        if (conector.plano() != null
                || !conector.entidades().isEmpty()
                || conectable.conexion() != null) {

            throw new IllegalArgumentException(
                    "El conector ya fue incorporado al mundo."
            );
        }

        validarTipoDeConexion(
                conector,
                origen,
                destino
        );

        Conexion conexion = new Conexion(
                origen,
                destino,
                this
        );

        conectable.conectar(conexion);

        planoOrigen.reemplazarCelda(
                origen.posicion(),
                conector
        );

        conexiones.add(conexion);
    }

    /**
     * Comprueba que la relación espacial sea compatible
     * con el tipo de celda de conexión.
     *
     * @param conector celda que representa la conexión.
     * @param origen ubicación de origen.
     * @param destino ubicación de destino.
     * @throws IllegalArgumentException si la relación
     *         espacial no es válida.
     */
    private void validarTipoDeConexion(
            Celda conector,
            Ubicacion origen,
            Ubicacion destino
    ) {
        if (conector instanceof Escalera) {
            if (origen.tablero() != destino.tablero()
                    || Math.abs(origen.piso() - destino.piso()) != 1
                    || !origen.posicion().equals(
                    destino.posicion()
            )) {

                throw new IllegalArgumentException(
                        "La escalera debe conectar pisos consecutivos "
                                + "del mismo tablero en la misma posición."
                );
            }

            return;
        }

        if (conector instanceof Pasillo) {
            if (origen.tablero() == destino.tablero()) {
                throw new IllegalArgumentException(
                        "El pasillo debe conectar tableros distintos."
                );
            }

            return;
        }

        throw new IllegalArgumentException(
                "Tipo de conexión desconocido."
        );
    }

    /** termina de armar el mundo: valida que haya exactamente una salida en
     *  todo el mundo, coloca las escaleras entre pisos consecutivos de cada
     *  tablero, coloca los pasillos entre tableros y verifica que la salida
     *  sea alcanzable desde la entrada del primer piso recorriendo el grafo
     *  del mundo con BFS.
     *  Pre: hay al menos un tablero con pisos y se llama una sola vez.
     *  Post: las escaleras y los pasillos quedan colocados, conectados con
     *  su Conexion y registrados; si la salida no cumple o no es
     *  alcanzable, interrumpe con excepcion. */
    public void armarMundo() {
        validarSalidaUnica();
        colocarEscaleras();
        colocarPasillos();
        verificarAlcanzabilidadDeLaSalida();
    }

    /**
     * Comprueba la consistencia de una mazmorra
     * cuyas conexiones ya fueron incorporadas.
     * <p>
     * Valida la unicidad de la salida y su
     * alcanzabilidad desde el plano inicial.
     * <p>
     * No genera nuevas conexiones ni modifica
     * las celdas existentes.
     *
     * @throws IllegalStateException si el mundo
     *         reconstruido no es válido.
     */
    public void finalizarRestauracion() {
        validarSalidaUnica();
        verificarAlcanzabilidadDeLaSalida();
    }

    /** devuelve la celda de una ubicacion del mundo: para que las conexiones
     *  resuelvan su destino.
     *  Pre: la ubicacion apunta a un tablero y piso existentes y su posicion
     *  esta dentro del plano.
     *  Post: no modifica nada. */
    public Celda celdaEn(Ubicacion ubicacion) {
        return piso(ubicacion.tablero(), ubicacion.piso()).obtenerCelda(ubicacion.posicion());
    }

    /** devuelve el piso indicado: tablero y altura en rango, o interrumpe.
     *  Pre: nada.
     *  Post: no modifica nada. */
    private Plano piso(int tablero, int altura) {
        if (tableros.isEmpty()) {
            throw new IllegalStateException(MENSAJE_SIN_PISOS);
        }
        if (tablero < 0 || tablero >= tableros.size()) {
            throw new IllegalArgumentException(String.format(MENSAJE_TABLERO_INEXISTENTE, tablero));
        }
        if (altura < 0 || altura >= tablero(tablero).cantidadDePisos()) {
            throw new IllegalArgumentException(String.format(MENSAJE_PISO_INEXISTENTE, altura, tablero));
        }
        return tablero(tablero).piso(altura);
    }

    /** cuenta las celdas de salida del mundo: debe haber exactamente una en
     *  toda la mazmorra, porque solo un plano de todo el mundo la trae.
     *  Pre: nada.
     *  Post: no modifica nada; si la cantidad no es exactamente una,
     *  interrumpe con excepcion. */
    private void validarSalidaUnica() {
        int salidas = contarSalidas();
        if (salidas == 0) {
            throw new IllegalStateException(MENSAJE_SIN_SALIDA);
        }
        if (salidas > 1) {
            throw new IllegalStateException(String.format(MENSAJE_SALIDAS_MULTIPLES, salidas));
        }
    }

    /** @return cuantas celdas de salida hay en todo el mundo */
    private int contarSalidas() {
        int cantidad = 0;
        for (Tablero tablero : tableros) {
            cantidad += contarSalidas(tablero);
        }
        return cantidad;
    }

    /** @return cuantas celdas de salida hay en cada piso del tablero */
    private int contarSalidas(Tablero tablero) {
        int cantidad = 0;
        int altura = 0;
        while (altura < tablero.cantidadDePisos()) {
            cantidad += contarSalidas(tablero.piso(altura));
            altura++;
        }
        return cantidad;
    }

    /** @return cuantas celdas de salida hay en el plano */
    private int contarSalidas(Plano plano) {
        int cantidad = 0;
        int fila = 0;
        while (fila < plano.filas()) {
            cantidad += contarSalidasEnFila(plano, fila);
            fila++;
        }
        return cantidad;
    }

    /** @return cuantas celdas de salida hay en la fila del plano */
    private int contarSalidasEnFila(Plano plano, int fila) {
        int cantidad = 0;
        int columna = 0;
        while (columna < plano.columnas()) {
            if (plano.obtenerCelda(new Posicion(fila, columna)).esSalida()) {
                cantidad++;
            }
            columna++;
        }
        return cantidad;
    }

    /** coloca las escaleras de cada tablero: entre cada par de pisos
     *  consecutivos va una escalera doble, conectada en los dos sentidos.
     *  Pre: los pisos de cada tablero tienen el mismo tamanio.
     *  Post: cada escalera queda conectada con su Conexion y registrada. */
    private void colocarEscaleras() {
        for (Tablero tablero : tableros) {
            colocarEscaleras(tablero);
        }
    }

    /** coloca una escalera por cada par de pisos consecutivos del tablero y
     *  despues las empareja entre si.
     *  Pre: los pisos del tablero tienen el mismo tamanio.
     *  Post: las escaleras del tablero quedan colocadas y conectadas. */
    private void colocarEscaleras(Tablero tablero) {
        List<RegistroDeEscalera> registros = new ArrayList<>();
        int altura = 0;
        while (altura < tablero.cantidadDePisos() - 1) {
            registros.add(registrarEscalera(tablero, altura));
            altura++;
        }
        emparejarEscaleras(tablero, registros);
    }

    /** elige la celda para la escalera que conecta los dos pisos (si no hay
     *  ninguna libre, abre una con la regla del generador: piso en un plano
     *  y pared en el otro) y deja la escalera doble colocada.
     *  Pre: los dos pisos tienen el mismo tamanio.
     *  Post: las dos celdas de escalera quedan en la grilla, en la misma
     *  posicion de cada piso. */
    private RegistroDeEscalera registrarEscalera(Tablero tablero, int altura) {
        Plano pisoInferior = tablero.piso(altura);
        Plano pisoSuperior = tablero.piso(altura + 1);
        Posicion posicion = elegirParaEscalera(pisoInferior, pisoSuperior);
        if (posicion == null) {
            posicion = abrirCeldaParaEscalera(pisoInferior, pisoSuperior);
        }
        Escalera escaleraInferior = new Escalera(posicion);
        Escalera escaleraSuperior = new Escalera(posicion);
        pisoInferior.reemplazarCelda(posicion, escaleraInferior);
        pisoSuperior.reemplazarCelda(posicion, escaleraSuperior);
        return new RegistroDeEscalera(escaleraInferior, escaleraSuperior);
    }

    /** recorre las celdas de los dos pisos y devuelve la primera posicion
     *  que sirve para colocar una escalera en los dos, o null si no hay
     *  ninguna.
     *  Pre: los dos planos tienen el mismo tamanio.
     *  Post: no modifica nada. */
    private Posicion elegirParaEscalera(Plano pisoInferior, Plano pisoSuperior) {
        Posicion elegida = null;
        int fila = 0;
        while (elegida == null && fila < pisoInferior.filas()) {
            int columna = 0;
            while (elegida == null && columna < pisoInferior.columnas()) {
                Posicion candidata = new Posicion(fila, columna);
                if (esColocableParaEscalera(pisoInferior, candidata) && esColocableParaEscalera(pisoSuperior, candidata)) {
                    elegida = candidata;
                }
                columna++;
            }
            fila++;
        }
        return elegida;
    }

    /** indica si la celda de la posicion sirve para colocar una conexion: no
     *  es entrada ni salida ni otra conexion, y no tiene entidades paradas.
     *  las preguntas son polimorficas: cada celda responde lo que es.
     *  Pre: la posicion esta dentro de los limites del plano.
     *  Post: no modifica nada. */
    private boolean esColocable(Plano plano, Posicion posicion) {
        Celda celda = plano.obtenerCelda(posicion);
        return !celda.esEntrada()
                && !celda.esSalida()
                && !celda.esConexion()
                && celda.entidades().isEmpty();
    }

    /** indica si la celda de la posicion sirve para colocar una escalera:
     *  tiene que poder pisarse en los dos planos. una escalera en una pared
     *  queda en un lugar al que nadie llega (Anexo B.6: transitable en los
     *  dos planos, que no sea entrada, salida u otra conexion, sin
     *  entidades paradas).
     *  Pre: la posicion esta dentro de los limites del plano.
     *  Post: no modifica nada. */
    private boolean esColocableParaEscalera(Plano plano, Posicion posicion) {
        return esColocable(plano, posicion) && plano.obtenerCelda(posicion).esTransitable();
    }

    /** abre una celda para colocar la escalera cuando los dos pisos no
     *  comparten ninguna libre: busca una celda que sea piso en un plano y
     *  pared en el otro, la convierte en pared en el primero y en piso en el
     *  segundo, y la devuelve.
     *  Pre: los dos planos tienen el mismo tamanio.
     *  Post: la celda devuelta es piso los dos planos; si no hay ninguna
     *  candidata, interrumpe con excepcion. */
    private Posicion abrirCeldaParaEscalera(Plano pisoInferior, Plano pisoSuperior) {
        Posicion abierta = null;
        int fila = 1;
        while (abierta == null && fila < pisoInferior.filas() - 1) {
            abierta = abrirColumnasParaEscalera(pisoInferior, pisoSuperior, fila);
            fila++;
        }
        if (abierta == null) {
            throw new IllegalStateException(MENSAJE_SIN_ESCALERA_POSIBLE);
        }
        return abierta;
    }

    /** recorre las columnas interiores de la fila y devuelve la primera
     *  celda que sea piso en un plano y pared en el otro, ya convertida.
     *  Pre: la fila esta dentro del interior de los dos planos.
     *  Post: la celda devuelta es piso en los dos planos, o null. */
    private Posicion abrirColumnasParaEscalera(Plano pisoInferior, Plano pisoSuperior, int fila) {
        Posicion abierta = null;
        int columna = 1;
        while (abierta == null && columna < pisoInferior.columnas() - 1) {
            Posicion candidata = new Posicion(fila, columna);
            abierta = abrirSiPisoContraPared(pisoInferior, pisoSuperior, candidata);
            columna++;
        }
        return abierta;
    }

    /** convierte la celda en piso contra pared si cumple la condicion del
     *  fallback: piso en un plano y pared en el otro.
     *  Pre: la candidata esta dentro del interior de los dos planos.
     *  Post: si la candidata cumplia, queda piso en los dos planos y se
     *  devuelve; si no, no se modifica nada y se devuelve null. */
    private Posicion abrirSiPisoContraPared(Plano pisoInferior, Plano pisoSuperior, Posicion candidata) {
        if (esPiso(pisoInferior, candidata) && esPared(pisoSuperior, candidata)) {
            return abrir(pisoInferior, pisoSuperior, candidata);
        }
        if (esPared(pisoInferior, candidata) && esPiso(pisoSuperior, candidata)) {
            return abrir(pisoSuperior, pisoInferior, candidata);
        }
        return null;
    }

    /** deja pared en el primer plano y piso en el segundo, en la posicion
     *  indicada.
     *  Pre: la posicion esta dentro de los limites de los dos planos.
     *  Post: el primer plano tiene pared y el segundo piso en la posicion. */
    private Posicion abrir(Plano planoAPared, Plano planoAPiso, Posicion posicion) {
        planoAPared.reemplazarCelda(posicion, new Pared(posicion));
        planoAPiso.reemplazarCelda(posicion, new Piso(posicion));
        return posicion;
    }

    /** indica si la celda de la posicion es piso.
     *  Pre: la posicion esta dentro de los limites del plano.
     *  Post: no modifica nada. */
    private boolean esPiso(Plano plano, Posicion posicion) {
        return plano.obtenerCelda(posicion).esPiso();
    }

    /** indica si la celda de la posicion es pared.
     *  Pre: la posicion esta dentro de los limites del plano.
     *  Post: no modifica nada. */
    private boolean esPared(Plano plano, Posicion posicion) {
        return plano.obtenerCelda(posicion).esPared();
    }

    /** conecta las escaleras de un tablero: la de abajo de la conexion entre
     *  los pisos k y k+1 lleva a la de arriba, y la de arriba lleva a la de
     *  abajo, siempre en la misma posicion del tablero.
     *  Pre: los registros salieron de registrarEscalera, en orden.
     *  Post: cada escalera queda conectada y la Conexion registrada. */
    private void emparejarEscaleras(Tablero tablero, List<RegistroDeEscalera> registros) {
        int altura = 0;
        while (altura < registros.size()) {
            RegistroDeEscalera registro = registros.get(altura);
            Posicion posicion = registro.inferior().posicion();
            conexiones.add(nuevaConexionVertical(tablero.numero(), altura, registro.inferior(), altura + 1, posicion));
            conexiones.add(nuevaConexionVertical(tablero.numero(), altura + 1, registro.superior(), altura, posicion));
            altura++;
        }
    }

    /** crea la Conexion entre dos pisos del mismo tablero en la posicion
     *  indicada y la deja asignada a la escalera de origen.
     *  Pre: las alturas corresponden a pisos existentes.
     *  Post: la escalera queda conectada y la Conexion creada. */
    private Conexion nuevaConexionVertical(
            int tablero, int alturaOrigen, Escalera escaleraOrigen, int alturaDestino, Posicion posicion) {
        Conexion conexion = new Conexion(
                new Ubicacion(tablero, alturaOrigen, posicion),
                new Ubicacion(tablero, alturaDestino, posicion),
                this);
        escaleraOrigen.conectar(conexion);
        return conexion;
    }

    /** @return cuantos pasillos hay que armar segun la cantidad de tableros
     *  de la mazmorra */
    private int cantidadDePasillos() {
        int cantidadTableros = tableros.size();
        if (cantidadTableros < PASILLOS_POR_CANTIDAD_DE_TABLEROS.length) {
            return PASILLOS_POR_CANTIDAD_DE_TABLEROS[cantidadTableros];
        }
        return cantidadTableros * (cantidadTableros - 1) / 2;
    }

    /** coloca los pasillos entre tableros: primero los pares consecutivos y
     *  el cierre del ciclo para que todo el mundo quede conectado, y
     *  despues pares extra hasta llegar a la cantidad configurada.
     *  Pre: todo tablero tiene al menos un piso.
     *  Post: cada par de tableros conectado queda con sus dos pasillos, en
     *  un borde de cada uno. */
    private void colocarPasillos() {
        List<int[]> pares = paresDeTablerosParaPasillos(cantidadDePasillos());
        int indice = 0;
        while (indice < pares.size()) {
            colocarParDePasillos(pares.get(indice)[0], pares.get(indice)[1]);
            indice++;
        }
    }

    /** arma la lista de pares de tableros a conectar: el arbol de
     *  consecutivos mas el cierre del ciclo, y despues los pares que
     *  faltan hasta llegar a la cantidad pedida.
     *  Pre: la cantidad es mayor o igual a la minima que conecta todo.
     *  Post: devuelve una lista nueva; modificarla no altera la mazmorra. */
    private List<int[]> paresDeTablerosParaPasillos(int cantidad) {
        List<int[]> pares = new ArrayList<>();
        agregarParesConsecutivos(pares, cantidad);
        agregarParesRestantes(pares, cantidad);
        return pares;
    }

    /** agrega los pares de tableros consecutivos y, si hay mas de dos
     *  tableros, el par que cierra el ciclo entre el ultimo y el primero.
     *  Pre: nada.
     *  Post: la lista queda con esos pares, sin pasar de la cantidad. */
    private void agregarParesConsecutivos(List<int[]> pares, int cantidad) {
        if (tableros.size() < 2) {
            return;
        }
        int origen = 0;
        while (origen < tableros.size() - 1 && pares.size() < cantidad) {
            pares.add(par(origen, origen + 1));
            origen++;
        }
        if (tableros.size() > 2 && pares.size() < cantidad) {
            pares.add(par(tableros.size() - 1, 0));
        }
    }

    /** agrega los pares de tableros todavia no conectados, recorriendo los
     *  pares en orden, hasta llegar a la cantidad pedida.
     *  Pre: nada.
     *  Post: la lista queda con los pares agregados, sin repetir. */
    private void agregarParesRestantes(List<int[]> pares, int cantidad) {
        int origen = 0;
        while (origen < tableros.size() && pares.size() < cantidad) {
            int destino = origen + 1;
            while (destino < tableros.size() && pares.size() < cantidad) {
                agregarParSiNoEsta(pares, origen, destino, cantidad);
                destino++;
            }
            origen++;
        }
    }

    /** agrega el par de tableros a la lista si no esta, de alguno de los
     *  dos sentidos, y no se paso de la cantidad.
     *  Pre: nada.
     *  Post: la lista queda con el par agregado si corresponde. */
    private void agregarParSiNoEsta(List<int[]> pares, int origen, int destino, int cantidad) {
        int indice = 0;
        boolean esta = false;
        while (!esta && indice < pares.size()) {
            int[] par = pares.get(indice);
            esta = (par[0] == origen && par[1] == destino) || (par[0] == destino && par[1] == origen);
            indice++;
        }
        if (!esta && pares.size() < cantidad) {
            pares.add(par(origen, destino));
        }
    }

    /** @return el par de numeros de tablero como un arreglo de dos */
    private int[] par(int origen, int destino) {
        return new int[] { origen, destino };
    }

    /** conecta dos tableros con un pasillo doble: elige un borde con vecina
     *  interior transitable en cada uno, coloca un Pasillo en cada borde y
     *  los conecta en los dos sentidos.
     *  Pre: los dos numeros corresponden a tableros existentes.
     *  Post: los pasillos quedan colocados, conectados y registrados. */
    private void colocarParDePasillos(int numeroOrigen, int numeroDestino) {
        Ubicacion ladoOrigen = elegirPasillo(tablero(numeroOrigen));
        Ubicacion ladoDestino = elegirPasillo(tablero(numeroDestino));
        Pasillo pasilloOrigen = new Pasillo(ladoOrigen.posicion());
        Pasillo pasilloDestino = new Pasillo(ladoDestino.posicion());
        tablero(numeroOrigen).piso(ladoOrigen.piso()).reemplazarCelda(ladoOrigen.posicion(), pasilloOrigen);
        tablero(numeroDestino).piso(ladoDestino.piso()).reemplazarCelda(ladoDestino.posicion(), pasilloDestino);
        conexiones.add(nuevaConexionEntrePasillos(ladoOrigen, ladoDestino, pasilloOrigen));
        conexiones.add(nuevaConexionEntrePasillos(ladoDestino, ladoOrigen, pasilloDestino));
    }

    /** crea la Conexion entre dos pasillos y la deja asignada al de origen.
     *  Pre: las ubicaciones apuntan a pisos existentes.
     *  Post: el pasillo de origen queda conectado y la Conexion creada. */
    private Conexion nuevaConexionEntrePasillos(Ubicacion origen, Ubicacion destino, Pasillo pasillo) {
        Conexion conexion = new Conexion(origen, destino, this);
        pasillo.conectar(conexion);
        return conexion;
    }

    /** elige la celda del borde del tablero para un pasillo: recorre los
     *  pisos y, en cada uno, el borde, hasta encontrar una celda colocable
     *  con alguna vecina transitable en su piso.
     *  Pre: el tablero tiene al menos un piso.
     *  Post: no modifica nada; si no hay ninguna celda, interrumpe con
     *  excepcion. */
    private Ubicacion elegirPasillo(Tablero tablero) {
        Ubicacion elegido = null;
        int altura = 0;
        while (elegido == null && altura < tablero.cantidadDePisos()) {
            elegido = elegirPasilloEnPiso(tablero, altura);
            altura++;
        }
        if (elegido == null) {
            throw new IllegalStateException(String.format(MENSAJE_SIN_PASILLO_POSIBLE, tablero.numero()));
        }
        return elegido;
    }

    /** elige la celda del borde del piso para un pasillo: devuelve la
     *  ubicacion del tablero con la primera celda del borde que sea
     *  colocable y tenga alguna vecina transitable, o null si no hay.
     *  Pre: la altura corresponde a un piso del tablero.
     *  Post: no modifica nada. */
    private Ubicacion elegirPasilloEnPiso(Tablero tablero, int altura) {
        Plano piso = tablero.piso(altura);
        Posicion elegida = recorrerBordeBuscando(piso);
        if (elegida == null) {
            return null;
        }
        return new Ubicacion(tablero.numero(), altura, elegida);
    }

    /** recorre todas las celdas del plano y devuelve la primera del borde
     *  que sirve para un pasillo, o null si no hay ninguna.
     *  Pre: nada.
     *  Post: no modifica el plano. */
    private Posicion recorrerBordeBuscando(Plano piso) {
        Posicion elegida = null;
        int fila = 0;
        while (elegida == null && fila < piso.filas()) {
            int columna = 0;
            while (elegida == null && columna < piso.columnas()) {
                elegida = bordeConVecinaTransitable(piso, new Posicion(fila, columna));
                columna++;
            }
            fila++;
        }
        return elegida;
    }

    /** devuelve la posicion si es una celda del borde del plano, colocable
     *  y con alguna vecina transitable en su piso; si no, devuelve null.
     *  Pre: la posicion esta dentro de los limites del plano.
     *  Post: no modifica nada. */
    private Posicion bordeConVecinaTransitable(Plano piso, Posicion posicion) {
        boolean sirve = piso.esDelBorde(posicion) && esColocable(piso, posicion)
                && !piso.vecinasTransitables(posicion).isEmpty();
        if (sirve) {
            return posicion;
        }
        return null;
    }

    /** verifica que la salida sea alcanzable desde la entrada: recorre el
     *  grafo del mundo con BFS, donde cada plano es un vertice y cada
     *  Conexion colocada una arista.
     *  Pre: las escaleras y los pasillos ya estan colocados.
     *  Post: no modifica nada; si no hay entrada en el primer piso o la
     *  salida no es alcanzable, interrumpe con excepcion. */
    private void verificarAlcanzabilidadDeLaSalida() {
        Set<ClavePiso> alcanzables = pisosAlcanzablesDesdeLaEntrada();
        if (!alcanzables.contains(pisoDeLaSalida())) {
            throw new IllegalStateException(MENSAJE_SALIDA_INALCANZABLE);
        }
    }

    /** devuelve el grafo del mundo: cada plano es un vertice y cada Conexion
     *  colocada una arista de ida (y su conexion inversa, de vuelta). es el
     *  grafo que recorre el BFS de alcanzabilidad.
     *  Pre: las escaleras y los pasillos ya estan colocados.
     *  Post: devuelve un grafo nuevo; modificarlo no altera la mazmorra. */
    public Grafo<ClavePiso> grafoDelMundo() {
        Grafo<ClavePiso> grafo = new Grafo<>();
        for (Tablero tablero : tableros) {
            int altura = 0;
            while (altura < tablero.cantidadDePisos()) {
                grafo.agregarVertice(new ClavePiso(tablero.numero(), altura));
                altura++;
            }
        }
        for (Conexion conexion : conexiones) {
            grafo.conectar(claveDe(conexion.origen()), claveDe(conexion.destino()), 1);
        }
        return grafo;
    }

    /** recorre en ancho el grafo del mundo desde el primer piso del primer
     *  tablero: siguiendo las conexiones colocadas marca los pisos
     *  alcanzables. la cola del BFS es la propia de la materia.
     *  Pre: las conexiones ya estan colocadas.
     *  Post: devuelve el conjunto de pisos alcanzables; si el primer piso no
     *  tiene entrada, interrumpe con excepcion. */
    private Set<ClavePiso> pisosAlcanzablesDesdeLaEntrada() {
        if (tablero(0).piso(0).posicionDeEntrada() == null) {
            throw new IllegalStateException(MENSAJE_SIN_ENTRADA);
        }
        Grafo<ClavePiso> grafo = grafoDelMundo();
        ClavePiso inicio = new ClavePiso(0, 0);
        Set<ClavePiso> visitados = new HashSet<>();
        Cola<ClavePiso> pendientes = new Cola<>();
        visitados.add(inicio);
        pendientes.encolar(inicio);
        while (!pendientes.estaVacia()) {
            visitarVecinosDePiso(pendientes.desencolar(), visitados, pendientes, grafo);
        }
        return visitados;
    }

    /** agrega al recorrido los pisos vecinos del actual segun el grafo del
     *  mundo: cada vecino todavia no visitado queda marcado y encolado.
     *  Pre: nada.
     *  Post: los vecinos nuevos quedan visitados y encolados. */
    private void visitarVecinosDePiso(
            ClavePiso actual, Set<ClavePiso> visitados, Cola<ClavePiso> pendientes, Grafo<ClavePiso> grafo) {
        for (ClavePiso vecino : grafo.vecinosDe(actual)) {
            if (!visitados.contains(vecino)) {
                visitados.add(vecino);
                pendientes.encolar(vecino);
            }
        }
    }

    /** @return la clave (tablero, piso) de una ubicacion */
    private ClavePiso claveDe(Ubicacion ubicacion) {
        return new ClavePiso(ubicacion.tablero(), ubicacion.piso());
    }

    /** @return la clave del piso que tiene la celda de salida; no devuelve
     *  null porque validarSalidaUnica ya exigio exactamente una */
    private ClavePiso pisoDeLaSalida() {
        for (Tablero tablero : tableros) {
            ClavePiso piso = pisoDeLaSalida(tablero);
            if (piso != null) {
                return piso;
            }
        }
        throw new IllegalStateException(MENSAJE_SIN_SALIDA);
    }

    /** @return la clave del piso del tablero que tiene la celda de salida,
     *  o null si ninguno la tiene */
    private ClavePiso pisoDeLaSalida(Tablero tablero) {
        int altura = 0;
        while (altura < tablero.cantidadDePisos()) {
            if (tablero.piso(altura).posicionDeSalida() != null) {
                return new ClavePiso(tablero.numero(), altura);
            }
            altura++;
        }
        return null;
    }

    /** par tablero-piso que identifica a un plano dentro de la
     * mazmorra: es el vertice del grafo del mundo */
    record ClavePiso(int tablero, int piso) {
    }
}
