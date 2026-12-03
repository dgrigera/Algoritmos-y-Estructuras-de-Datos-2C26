package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.persistencia;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.configuracion.Configuracion;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.agenda.EventoDeJuego;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.agenda.EventoProgramado;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.celdas.Conexion;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.celdas.conexiones.CeldaDeConexion;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.celdas.conexiones.Escalera;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.celdas.conexiones.Pasillo;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.Heroe;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.cofres.Cofre;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.monstruos.Monstruo;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.persistencia.estados.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Convierte componentes individuales del modelo
 * en sus representaciones persistibles.
 * <p>
 * Construye instantáneas que conservan los datos necesarios
 * para reconstruir entidades, conexiones, eventos,
 * configuraciones y estadísticas de una partida.
 * <p>
 * Utiliza las operaciones de consulta del modelo para
 * identificar los tipos concretos y recuperar sus atributos,
 * sin modificar los objetos recibidos.
 * <p>
 * No realiza operaciones de entrada/salida ni reconstruye
 * componentes del juego.
 */
public final class RepresentadorDeEstados {

    private static final String TIPO_ESCALERA = "ESCALERA";
    private static final String TIPO_PASILLO = "PASILLO";

    /**
     * Impide la creación de instancias de esta clase
     * de utilidad, cuyos métodos son estáticos.
     */
    private RepresentadorDeEstados() {}

    /**
     * Obtiene una representación persistible del héroe.
     * <p>
     * Conserva su ubicación actual, energía máxima,
     * energía restante, inventario y protecciones activas.
     * <p>
     * Las entradas del inventario cuya cantidad es cero
     * se omiten de la representación persistible.
     *
     * @param heroe héroe cuyo estado se representará.
     * @return estado persistible del héroe.
     * @throws NullPointerException si el héroe es nulo
     *         o no posee ubicación.
     * @throws IllegalArgumentException si sus valores
     *         de energía o inventario son inválidos.
     */
    public static EstadoDeHeroe desde(Heroe heroe) {
        Objects.requireNonNull(heroe);

        Map<String, Integer> inventario = new HashMap<>(heroe.inventario());

        inventario.entrySet().removeIf(
                entrada -> entrada.getValue() == 0
        );

        return new EstadoDeHeroe(
                heroe.obtenerUbicacion(),
                heroe.obtenerEnergiaMaxima(),
                heroe.obtenerEnergia(),
                inventario,
                heroe.proteccionesActivas()
        );
    }

    /**
     * Obtiene una representación persistible de un monstruo.
     * <p>
     * Conserva su tipo, posición actual, posición inicial,
     * estado de sueño y atributos particulares.
     * <p>
     * Los atributos se obtienen mediante las operaciones
     * polimórficas del propio monstruo.
     *
     * @param monstruo monstruo cuyo estado se representará.
     * @return estado persistible del monstruo.
     * @throws NullPointerException si el monstruo o alguno
     *         de sus componentes requeridos es nulo.
     */
    public static EstadoDeMonstruo desde(Monstruo monstruo) {
        Objects.requireNonNull(monstruo);

        return new EstadoDeMonstruo(
                monstruo.tipo(),
                monstruo.localizar(),
                monstruo.obtenerPosicionInicial(),
                monstruo.estaDormido(),
                representarAtributos(monstruo)
        );
    }

    /**
     * Obtiene una representación persistible de un cofre.
     * <p>
     * Conserva su tipo concreto y su posición dentro
     * del plano al que pertenece.
     * <p>
     * Se utiliza para representar cofres que todavía
     * permanecen presentes en la mazmorra.
     *
     * @param cofre cofre cuyo estado se representará.
     * @return estado persistible del cofre.
     * @throws NullPointerException si el cofre es nulo
     *         o no posee posición.
     */
    public static EstadoDeCofre desde(Cofre cofre) {
        Objects.requireNonNull(cofre);

        return new EstadoDeCofre(
                cofre.tipo(),
                cofre.localizar()
        );
    }

    /**
     * Obtiene una representación persistible de una
     * celda de conexión.
     * <p>
     * Conserva su tipo y las ubicaciones de origen
     * y destino de la conexión establecida.
     *
     * @param conector celda de conexión que se representará.
     * @return estado persistible del conector.
     * @throws NullPointerException si el conector es nulo
     *         o no tiene una conexión establecida.
     * @throws IllegalArgumentException si el tipo
     *         de conector no está admitido.
     */
    public static EstadoDeConector desde(
            CeldaDeConexion conector
    ) {
        Objects.requireNonNull(conector);

        Conexion conexion = Objects.requireNonNull(
                conector.conexion(),
                "El conector no tiene conexión establecida."
        );

        return new EstadoDeConector(
                identificarConector(conector),
                conexion.origen(),
                conexion.destino()
        );
    }

    /**
     * Obtiene una representación persistible
     * de un evento programado.
     * <p>
     * Conserva el identificador del evento, su paso
     * de ejecución y sus parámetros textuales.
     *
     * @param programado evento programado que se representará.
     * @return estado persistible del evento.
     * @throws NullPointerException si el evento programado
     *         o su evento de juego son nulos.
     */
    public static EstadoDeEvento desde(
            EventoProgramado programado
    ) {
        Objects.requireNonNull(programado);

        EventoDeJuego evento = programado.evento();

        return new EstadoDeEvento(
                evento.tipo(),
                programado.pasoEjecucion(),
                evento.parametros()
        );
    }

    /**
     * Obtiene una representación persistible
     * de la configuración de una partida.
     *
     * @param configuracion configuración que se representará.
     * @return estado persistible de la configuración.
     * @throws NullPointerException si la configuración es nula.
     */
    public static EstadoDeConfiguracion desde(
            Configuracion configuracion
    ) {
        return new EstadoDeConfiguracion(configuracion);
    }

    /**
     * Obtiene una representación persistible de las
     * estadísticas acumuladas de una partida.
     * <p>
     * El contador temporal se representa por separado
     * mediante el estado de la agenda.
     *
     * @param cofresAbiertos cantidad de cofres abiertos.
     * @return estado persistible de las estadísticas.
     * @throws IllegalArgumentException si la cantidad
     *         de cofres abiertos es negativa.
     */
    public static EstadoDeEstadisticas desde(
            int cofresAbiertos
    ) {
        return new EstadoDeEstadisticas(cofresAbiertos);
    }

    /**
     * Identifica el tipo persistible de una celda
     * de conexión.
     *
     * @param conector conector cuyo tipo se identificará.
     * @return identificador persistible del conector.
     * @throws IllegalArgumentException si el conector
     *         no corresponde a un tipo admitido.
     */
    private static String identificarConector(
            CeldaDeConexion conector
    ) {
        if (conector instanceof Escalera) {
            return TIPO_ESCALERA;
        }

        if (conector instanceof Pasillo) {
            return TIPO_PASILLO;
        }

        throw new IllegalArgumentException(
                "Tipo de conector desconocido: "
                        + conector.getClass().getName()
        );
    }

    /**
     * Obtiene los atributos particulares necesarios
     * para reconstruir un monstruo.
     * <p>
     * Excluye el atributo de sueño, ya que este se
     * representa explícitamente en EstadoDeMonstruo.
     * No modifica el mapa proporcionado por el modelo.
     *
     * @param monstruo monstruo cuyos atributos se representarán.
     * @return mapa independiente e inmutable de atributos.
     */
    private static Map<String, String> representarAtributos(
            Monstruo monstruo
    ) {
        Map<String, String> atributos =
                new HashMap<>(monstruo.atributos());

        atributos.remove(Monstruo.ATRIBUTO_DORMIDO);

        return Map.copyOf(atributos);
    }
}
