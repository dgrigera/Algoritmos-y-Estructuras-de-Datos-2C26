package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.motores;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.configuracion.Configuracion;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.sesion.Partida;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.configuracion.ConfiguracionDeDificultad;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.generacion.Generador;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.generacion.Validador;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.generacion.datos.JsonSalida;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.Catalogo;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Mazmorra;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Plano;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.sesion.Dificultad;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.generacion.GeneradorDeLaberinto;

import com.google.gson.JsonObject;

import java.util.*;

/**
 * motor encargado de coordinar la generacion de planos,
 * tableros y mazmorras segun la dificultad seleccionada.
 *
 * utiliza el generador y el validador para construir
 * los planos y delega las conexiones entre ellos
 * a la mazmorra.
 */
public class MotorDeGeneracion {

    private static final int VERSION_DEL_GENERADOR = 1;

    private final GeneradorDeLaberinto generador;
    private final Validador validador = new Validador();
    private final Catalogo catalogo = new Catalogo();

    /**
     * Crea un motor utilizando el generador propio.
     *
     * Post: el motor queda inicializado con el generador
     * predeterminado.
     */
    public MotorDeGeneracion() {
        this(new Generador());
    }

    /**
     * Crea un motor utilizando el generador recibido.
     *
     * Pre: el generador no es null.
     * Post: el motor queda inicializado con el generador recibido.
     *
     * @param generador generador de laberintos.
     * @throws NullPointerException si el generador es null.
     */
    public MotorDeGeneracion(GeneradorDeLaberinto generador) {
        this.generador = Objects.requireNonNull(generador);
    }

    /**
     * genera y valida los simbolos de un plano.
     *
     * Pre: los parametros cumplen el contrato del generador.
     * Post: devuelve un plano que cumple las reglas del validador.
     *
     * @param parametrosJson parametros de generacion en formato JSON.
     * @return arreglo con los simbolos del plano generado.
     */
    public String[] generarSimbolos(String parametrosJson) {
        String salidaJson = generador.generar(parametrosJson);
        validador.validar(salidaJson);

        return new JsonSalida(salidaJson).plano;
    }

    /**
     * genera un plano validado e incorpora sus entidades
     * utilizando el catalogo y la semilla recibida.
     *
     * Pre: los parametros de generacion son validos.
     * Post: devuelve un plano construido con sus entidades.
     *
     * @param parametrosJson parametros de generacion.
     * @param semilla semilla para la seleccion de entidades.
     * @return plano generado y validado.
     */
    public Plano generarPlano(String parametrosJson, long semilla) {
        String[] simbolos = generarSimbolos(parametrosJson);

        return new Plano(simbolos, catalogo, new Random(semilla));
    }

    /**
     * construye una mazmorra de un tablero y un piso.
     *
     * Pre: los parametros permiten generar un plano con salida.
     * Post: la mazmorra queda armada y su salida es alcanzable.
     *
     * @param parametrosJson parametros de generacion.
     * @param semilla semilla para la seleccion de entidades.
     * @return mazmorra construida.
     */
    public Mazmorra generarMazmorra(String parametrosJson, long semilla) {
        Plano plano = generarPlano(parametrosJson, semilla);

        return armarMazmorra(List.of(List.of(plano)));
    }

    /**
     * genera una mazmorra completa segun la dificultad.
     *
     * Pre: la dificultad y la configuracion son validas
     * y corresponden entre si.
     * Post: la mazmorra contiene los tableros, pisos,
     * entidades y conexiones correspondientes.
     *
     * @param dificultad dificultad seleccionada.
     * @param configuracion parametros de la dificultad.
     * @param semilla semilla de generacion de la mazmorra.
     * @return mazmorra construida y validada.
     */
    public Mazmorra generarMazmorra(
            Dificultad dificultad,
            ConfiguracionDeDificultad configuracion,
            long semilla
    ) {

        Objects.requireNonNull(dificultad);
        Objects.requireNonNull(configuracion);

        if (configuracion.tableros() <= 0 || configuracion.pisos() <= 0) {
            throw new IllegalArgumentException(
                    "La cantidad de tableros y pisos debe ser positiva."
            );
        }

        if (configuracion.cofres() < 0 || configuracion.monstruos() < 0) {
            throw new IllegalArgumentException(
                    "La cantidad de entidades no puede ser negativa."
            );
        }

        Random aleatorio = new Random(semilla);

        int cantidadDePlanos = Math.multiplyExact(
                configuracion.tableros(),
                configuracion.pisos()
        );

        int[] cofres = distribuirEntidades(
                configuracion.cofres(),
                cantidadDePlanos,
                aleatorio
        );

        int[] monstruos = distribuirEntidades(
                configuracion.monstruos(),
                cantidadDePlanos,
                aleatorio
        );

        int planoDeSalida = seleccionarPlanoDeSalida(
                dificultad, cantidadDePlanos, aleatorio);

        List<List<Plano>> tableros = new ArrayList<>();

        for (int t = 0; t < configuracion.tableros(); t++) {

            List<Plano> pisos = generarTablero(
                    dificultad,
                    configuracion,
                    aleatorio,
                    t * configuracion.pisos(),
                    cofres,
                    monstruos,
                    planoDeSalida
            );

            tableros.add(pisos);
        }

        return armarMazmorra(tableros);
    }

    /**
     * genera los planos correspondientes a un tablero.
     *
     * Pre: los parametros y las cantidades asignadas son validos.
     * Post: devuelve los pisos del tablero en orden de generacion.
     *
     * @param dificultad dificultad de la partida.
     * @param configuracion parametros de la dificultad.
     * @param aleatorio generador de numeros aleatorios.
     * @param indiceInicial indice del primer plano del tablero.
     * @param cofres cantidades de cofres por plano.
     * @param monstruos cantidades de monstruos por plano.
     * @param planoDeSalida indice del plano que contiene la salida.
     * @return lista de pisos generados.
     */
    private List<Plano> generarTablero(
            Dificultad dificultad,
            ConfiguracionDeDificultad configuracion,
            Random aleatorio,
            int indiceInicial,
            int[] cofres,
            int[] monstruos,
            int planoDeSalida) {

        List<Plano> pisos = new ArrayList<>();

        for (int p = 0; p < configuracion.pisos(); p++) {

            int indicePlano = indiceInicial + p;
            long semillaPlano = aleatorio.nextLong();

            String parametrosJson = parametrosDeGeneracion(
                    dificultad,
                    configuracion,
                    semillaPlano,
                    cofres[indicePlano],
                    monstruos[indicePlano],
                    indicePlano == planoDeSalida
            );

            pisos.add(generarPlano(parametrosJson, semillaPlano));
        }

        return pisos;
    }

    /**
     * construye una mazmorra a partir de los tableros generados.
     *
     * Pre: existe al menos un tablero con pisos y
     * exactamente un plano contiene una salida.
     * Post: la mazmorra queda armada con sus conexiones
     * y la salida es alcanzable desde la entrada.
     *
     * @param tableros listas de pisos de cada tablero.
     * @return mazmorra construida.
     */
    private Mazmorra armarMazmorra(List<List<Plano>> tableros) {
        Mazmorra mazmorra = new Mazmorra();

        for (List<Plano> pisos : tableros) {
            mazmorra.agregarTablero(pisos);
        }

        mazmorra.armarMundo();

        return mazmorra;
    }

    /**
     * Distribuye una cantidad total de entidades entre
     * los distintos planos de la mazmorra.
     * <p>
     * Los excedentes se asignan aleatoriamente,
     * sin repetir planos dentro de una misma distribución.
     *
     * <p> Pre: total es mayor o igual a cero y
     * cantidadDePlanos es mayor a cero.
     * <p> Post: la suma de las cantidades asignadas
     * coincide con el total recibido.
     *
     * @param total cantidad total de entidades.
     * @param cantidadDePlanos cantidad de planos disponibles.
     * @param aleatorio generador de números aleatorios.
     * @return arreglo con las cantidades asignadas a cada
     *         plano.
     */
    private int[] distribuirEntidades(int total, int cantidadDePlanos, Random aleatorio) {

        int[] cantidades = new int[cantidadDePlanos];

        int base = total / cantidadDePlanos;
        int restantes = total % cantidadDePlanos;

        Arrays.fill(cantidades, base);

        if (restantes == 0) {
            return cantidades;
        }

        List<Integer> indices = new ArrayList<>();

        for (int i = 0; i < cantidadDePlanos; i++) {
            indices.add(i);
        }

        Collections.shuffle(indices, aleatorio);

        for (int i = 0; i < restantes; i++) {
            cantidades[indices.get(i)]++;
        }

        return cantidades;
    }

    /**
     * construye los parametros de generacion de un plano
     * respetando el contrato del generador.
     *
     * Pre: la dificultad y la configuracion son validas,
     * cofres y monstruos son mayores o iguales a cero.
     * Post: devuelve un JSON con los parametros del plano.
     *
     * @param dificultad dificultad de la partida.
     * @param configuracion configuracion de la dificultad.
     * @param semilla semilla de generacion.
     * @param cofres cantidad de cofres del plano.
     * @param monstruos cantidad de monstruos del plano.
     * @param conSalida indica si el plano contiene una salida.
     * @return parametros de generacion en formato JSON.
     */
    private String parametrosDeGeneracion(
            Dificultad dificultad,
            ConfiguracionDeDificultad configuracion,
            long semilla,
            int cofres,
            int monstruos,
            boolean conSalida) {

        JsonObject parametros = new JsonObject();

        parametros.addProperty("version", VERSION_DEL_GENERADOR);
        parametros.addProperty("dificultad", dificultad.name());
        parametros.addProperty("filas", configuracion.filas());
        parametros.addProperty("columnas", configuracion.columnas());
        parametros.addProperty("semilla", semilla);
        parametros.addProperty("cofres", cofres);
        parametros.addProperty("monstruos", monstruos);
        parametros.addProperty("conSalida", conSalida);

        return parametros.toString();
    }

    /**
     * determina el indice del plano que contiene la salida.
     *
     * Pre: la dificultad es valida, cantidadDePlanos es mayor
     * a cero y aleatorio no es null.
     * Post: devuelve un indice valido correspondiente
     * al plano que contiene la unica salida.
     *
     * @param dificultad dificultad de la partida.
     * @param cantidadDePlanos cantidad total de planos.
     * @param aleatorio generador de numeros aleatorios.
     * @return indice del plano que contiene la salida.
     *
     * Complejidad temporal: O(1).
     * Complejidad espacial: O(1).
     */
    private int seleccionarPlanoDeSalida(
            Dificultad dificultad,
            int cantidadDePlanos,
            Random aleatorio) {

        return switch (dificultad) {
            case FACIL -> 0;
            case MEDIO -> cantidadDePlanos - 1;
            case DIFICIL -> aleatorio.nextInt(cantidadDePlanos);
        };
    }

    /**
     * Genera una nueva partida a partir de la configuración,
     * la dificultad seleccionada y la identidad del jugador.
     * <p>
     * Si la configuración no especifica una semilla,
     * se selecciona una aleatoriamente y se conserva
     * en la configuración efectiva de la sesión.
     * <p>
     * La configuración original no se modifica.
     *
     * @param configuracion configuración general del juego.
     * @param dificultad dificultad seleccionada.
     * @param nombreJugador nombre del jugador.
     * @return partida generada y lista para comenzar.
     * @throws IllegalArgumentException si los parámetros
     *         de generación o el nombre no son válidos.
     */
    public Partida generarPartida(
            Configuracion configuracion,
            Dificultad dificultad,
            String nombreJugador
    ) {
        Objects.requireNonNull(configuracion);
        Objects.requireNonNull(dificultad);
        Objects.requireNonNull(nombreJugador);

        if (nombreJugador.isBlank()) {
            throw new IllegalArgumentException(
                    "El nombre del jugador no puede estar vacío."
            );
        }

        Configuracion configuracionEfectiva =
                resolverConfiguracion(configuracion);

        Mazmorra mazmorra = generarMazmorra(
                dificultad,
                configuracionEfectiva.paraDificultad(dificultad),
                configuracionEfectiva.semilla()
        );

        return Partida.nueva(
                mazmorra,
                nombreJugador,
                dificultad,
                configuracionEfectiva
        );
        }

    /**
     * Determina la configuración efectiva de una nueva sesión.
     * <p>
     * Si existe una semilla configurada, conserva la
     * configuración recibida. En caso contrario, construye
     * una nueva configuración con una semilla aleatoria.
     *
     * @param configuracion configuración original.
     * @return configuración con una semilla definida.
     */
    private Configuracion resolverConfiguracion(Configuracion configuracion) {
        if (configuracion.semilla() != null) {
            return configuracion;
        }

        return new Configuracion(
                configuracion.energiaInicial(),
                configuracion.costos(),
                new Random().nextLong(),
                configuracion.dificultades()
        );
    }
}
