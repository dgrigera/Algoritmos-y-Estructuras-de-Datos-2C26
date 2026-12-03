package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.persistencia;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.configuracion.Configuracion;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.agenda.Agenda;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.agenda.Evento;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.agenda.EventoDeJuego;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.celdas.Celda;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.celdas.conexiones.Escalera;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.celdas.conexiones.Pasillo;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.Catalogo;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.Heroe;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.Jugador;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.cofres.Cofre;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.monstruos.Monstruo;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Mazmorra;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Plano;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Posicion;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Ubicacion;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.sesion.Partida;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.persistencia.estados.*;

import java.util.List;
import java.util.Objects;

/**
 * Reconstruye los componentes del modelo a partir
 * de sus representaciones persistibles.
 * <p>
 * Crea nuevos objetos del dominio y restaura
 * la estructura de la mazmorra, sus conexiones,
 * entidades, celdas visitadas y componentes de sesión.
 * <p>
 * Utiliza el catálogo para construir entidades
 * y las operaciones del modelo para incorporarlas
 * a sus ubicaciones correspondientes.
 * <p>
 * No genera nuevos laberintos, no ejecuta turnos,
 * no consume energía ni aplica interacciones.
 * Tampoco realiza operaciones de lectura o escritura.
 * <p>
 * Presupone que los estados recibidos fueron
 * previamente validados.
 */
public final class ReconstructorDeEstados {

    /**
     * Impide la creación de instancias de esta clase
     * de utilidad, cuyos métodos son estáticos.
     */
    private ReconstructorDeEstados() {}

    /**
     * Reconstruye una partida completa a partir de su estado.
     * <p>
     * Recupera la mazmorra con sus conexiones,
     * entidades y celdas visitadas.
     * <p>
     * Reconstruye al héroe, restaura su ubicación
     * y recupera la agenda de eventos pendientes.
     * <p>
     * Finalmente, reúne los componentes mediante
     * el contrato de restauración de {@link Partida}.
     * <p>
     * No ejecuta acciones ni reinicia los componentes
     * cuyo estado se encontraba previamente establecido.
     *
     * @param estado estado persistible de la partida.
     * @param catalogo catálogo utilizado para crear entidades.
     * @return partida reconstruida y lista para continuar.
     * @throws NullPointerException si algún argumento es nulo.
     * @throws IllegalArgumentException si existen componentes
     *         incompatibles con los contratos del modelo.
     * @throws IllegalStateException si la partida o la mazmorra
     *         no pueden restaurarse coherentemente.
     */
    public static Partida desde(EstadoDePartida estado, Catalogo catalogo) {

        Objects.requireNonNull(estado);
        Objects.requireNonNull(catalogo);

        Mazmorra mazmorra = desde(
                estado.mazmorra(),
                catalogo
        );

        Heroe heroe = desde(estado.heroe());

        heroe.ubicarseEn(
                mazmorra.celdaEn(
                        estado.heroe().ubicacionActual()
                )
        );

        Agenda agenda = desde(estado.agenda());

        Configuracion configuracion = desde(estado.configuracion());

        return Partida.restaurar(
                mazmorra,
                heroe,
                agenda,
                estado.estadisticas().cofresAbiertos(),
                estado.nombreJugador(),
                estado.dificultad(),
                configuracion
        );
    }

    /**
     * Reconstruye completamente una mazmorra.
     * <p>
     * Crea primero sus tableros y planos base.
     * Posteriormente, incorpora las conexiones,
     * las entidades y las celdas visitadas.
     * <p>
     * Conserva el orden de los tableros, planos
     * y monstruos del estado persistible.
     * <p>
     * No genera conexiones nuevas ni realiza
     * sorteos de entidades.
     *
     * @param estado estado persistible de la mazmorra.
     * @param catalogo catálogo utilizado para crear entidades.
     * @return mazmorra completamente reconstruida.
     * @throws NullPointerException si algún argumento es nulo.
     * @throws IllegalArgumentException si alguno de los
     *         componentes es incompatible con el modelo.
     * @throws IllegalStateException si la mazmorra reconstruida
     *         no satisface las condiciones del mundo.
     */
    public static Mazmorra desde(EstadoDeMazmorra estado, Catalogo catalogo) {

        Objects.requireNonNull(estado);
        Objects.requireNonNull(catalogo);

        Mazmorra mazmorra = reconstruirEstructura(estado);

        restaurarConexiones(mazmorra, estado);

        restaurarContenidoDePlanos(
                mazmorra,
                estado,
                catalogo
        );

        mazmorra.finalizarRestauracion();

        return mazmorra;
    }

    /**
     * Reconstruye la estructura base de una mazmorra.
     * <p>
     * Incorpora sus tableros y planos en el orden original,
     * estableciendo sus identificaciones dentro del mundo.
     * <p>
     * No restaura todavía las conexiones ni las entidades.
     *
     * @param estado estado persistible de la mazmorra.
     * @return mazmorra con su estructura base reconstruida.
     */
    private static Mazmorra reconstruirEstructura(EstadoDeMazmorra estado) {
        Mazmorra mazmorra = new Mazmorra();

        for (EstadoDeTablero tablero : estado.tableros()) {
            mazmorra.agregarTablero(
                    reconstruirPlanos(tablero)
            );
        }

        return mazmorra;
    }

    /**
     * Reconstruye los planos que componen un tablero.
     * <p>
     * Conserva el orden original de sus pisos.
     *
     * @param estado estado persistible del tablero.
     * @return lista de planos base reconstruidos.
     */
    private static List<Plano> reconstruirPlanos(EstadoDeTablero estado) {
        Objects.requireNonNull(estado);

        return estado.planos()
                .stream()
                .map(ReconstructorDeEstados::desde)
                .toList();
    }

    /**
     * Reconstruye la grilla base de un plano.
     * <p>
     * Recupera los terrenos y las celdas especiales
     * representadas mediante símbolos.
     * <p>
     * Las conexiones y entidades se incorporan
     * posteriormente durante la restauración del mundo.
     *
     * @param estado estado persistible del plano.
     * @return plano reconstruido a partir de sus terrenos.
     * @throws NullPointerException si el estado es nulo.
     * @throws IllegalArgumentException si los terrenos
     *         contienen símbolos o dimensiones inválidos.
     */
    public static Plano desde(EstadoDePlano estado) {
        Objects.requireNonNull(estado);

        return new Plano(
                estado.terrenos().toArray(String[]::new)
        );
    }

    /**
     * Restaura las conexiones almacenadas
     * en los planos de la mazmorra.
     * <p>
     * Presupone que todos los tableros y pisos
     * ya fueron reconstruidos.
     *
     * @param mazmorra mazmorra en reconstrucción.
     * @param estado estado persistible de la mazmorra.
     */
    private static void restaurarConexiones(Mazmorra mazmorra, EstadoDeMazmorra estado) {
        for (EstadoDeTablero tablero : estado.tableros()) {
            for (EstadoDePlano plano : tablero.planos()) {
                for (EstadoDeConector conexion :
                        plano.conexiones()) {

                    restaurarConector(
                            mazmorra,
                            conexion
                    );
                }
            }
        }
    }

    /**
     * Reconstruye una celda de conexión y la incorpora
     * a la mazmorra mediante su operación de dominio.
     * <p>
     * Conserva el tipo de conexión, su origen
     * y su destino originales.
     * <p>
     * La mazmorra establece las referencias necesarias
     * y registra la conexión entre los planos.
     *
     * @param mazmorra mazmorra donde se incorporará el conector.
     * @param estado estado persistible del conector.
     * @throws IllegalArgumentException si el tipo
     *         de conector es desconocido o incompatible.
     */
    private static void restaurarConector(Mazmorra mazmorra, EstadoDeConector estado) {

        Ubicacion origen = estado.origen();
        Ubicacion destino = estado.destino();

        Posicion posicion = origen.posicion();

        Celda conector = switch (estado.tipo()) {
            case "ESCALERA" -> new Escalera(posicion);
            case "PASILLO" -> new Pasillo(posicion);

            default -> throw new IllegalArgumentException(
                    "Tipo de conector desconocido: "
                            + estado.tipo()
            );
        };

        mazmorra.agregarConexion(
                conector,
                origen,
                destino
        );
    }

    /**
     * Restaura el contenido de todos los planos
     * de una mazmorra reconstruida.
     * <p>
     * Incorpora los cofres restantes, los monstruos
     * y las posiciones visitadas de cada plano.
     * <p>
     * Presupone que la estructura del mundo
     * y sus conexiones ya fueron reconstruidas.
     *
     * @param mazmorra mazmorra en reconstrucción.
     * @param estado estado persistible de la mazmorra.
     * @param catalogo catálogo utilizado para crear entidades.
     */
    private static void restaurarContenidoDePlanos(
            Mazmorra mazmorra,
            EstadoDeMazmorra estado,
            Catalogo catalogo
    ) {
        for (int t = 0; t < estado.tableros().size(); t++) {
            EstadoDeTablero tablero =
                    estado.tableros().get(t);

            for (int p = 0; p < tablero.planos().size(); p++) {
                EstadoDePlano estadoPlano =
                        tablero.planos().get(p);

                Plano plano =
                        mazmorra.tablero(t).piso(p);

                restaurarCofres(
                        plano,
                        estadoPlano.cofres(),
                        catalogo
                );

                restaurarMonstruos(
                        plano,
                        estadoPlano.monstruos(),
                        catalogo
                );

                restaurarCeldasVisitadas(
                        plano,
                        estadoPlano.celdasVisitadas()
                );
            }
        }
    }

    /**
     * Reconstruye e incorpora los cofres restantes
     * de un plano.
     * <p>
     * Utiliza el catálogo para crear cada cofre
     * y el plano para establecer su ubicación.
     * <p>
     * No ejecuta sus efectos de apertura.
     *
     * @param plano plano donde se incorporarán los cofres.
     * @param estados estados persistibles de los cofres.
     * @param catalogo catálogo utilizado para crearlos.
     */
    private static void restaurarCofres(
            Plano plano,
            List<EstadoDeCofre> estados,
            Catalogo catalogo
    ) {
        for (EstadoDeCofre estado : estados) {
            Cofre cofre = catalogo.crearCofre(
                    estado.tipo()
            );

            plano.agregarCofre(
                    cofre,
                    estado.posicion()
            );
        }
    }

    /**
     * Reconstruye los monstruos registrados en un plano.
     * <p>
     * Conserva sus tipos, posiciones iniciales,
     * posiciones actuales y atributos particulares.
     * <p>
     * Respeta el orden de registro original
     * y restablece sus estados de sueño.
     * <p>
     * No ejecuta estrategias de movimiento
     * ni produce encuentros con el héroe.
     *
     * @param plano plano donde se incorporarán los monstruos.
     * @param estados estados persistibles de los monstruos.
     * @param catalogo catálogo utilizado para crearlos.
     */
    private static void restaurarMonstruos(
            Plano plano,
            List<EstadoDeMonstruo> estados,
            Catalogo catalogo
    ) {
        for (EstadoDeMonstruo estado : estados) {
            Monstruo monstruo = catalogo.crearMonstruo(
                    estado.tipo(),
                    estado.posicionInicial(),
                    estado.atributos()
            );

            plano.agregarMonstruo(monstruo);

            if (!estado.posicionInicial().equals(
                    estado.posicionActual()
            )) {
                monstruo.ubicarseEn(
                        plano.obtenerCelda(
                                estado.posicionActual()
                        )
                );
            }

            if (estado.dormido()) {
                monstruo.dormir();
            }
        }
    }

    /**
     * Restaura las marcas de exploración de un plano.
     * <p>
     * Conserva las posiciones visitadas sin ejecutar
     * desplazamientos ni interacciones adicionales.
     *
     * @param plano plano cuyas visitas se restaurarán.
     * @param posiciones posiciones visitadas almacenadas.
     */
    private static void restaurarCeldasVisitadas(Plano plano, List<Posicion> posiciones) {
        posiciones.forEach(plano::marcarVisitada);
    }

    /**
     * Reconstruye un héroe a partir de su estado persistible.
     * <p>
     * Conserva sus valores de energía máxima y actual,
     * las cantidades de objetos de su inventario
     * y las protecciones activas.
     * <p>
     * No incorpora todavía al héroe a una celda
     * de la mazmorra.
     * <p>
     * Las protecciones se restablecen sin consumir objetos
     * ni programar eventos adicionales.
     *
     * @param estado estado persistible del héroe.
     * @return héroe reconstruido sin celda asignada.
     * @throws NullPointerException si el estado es nulo.
     * @throws IllegalArgumentException si los valores
     *         de energía son inválidos.
     */
    public static Heroe desde(EstadoDeHeroe estado) {
        Objects.requireNonNull(estado);

        Heroe heroe = new Jugador(
                estado.energiaMaxima(),
                estado.energiaActual(),
                estado.ubicacionActual().posicion()
        );

        estado.inventario().forEach(
                heroe::anadirAlInventario
        );

        estado.protecciones().forEach(
                heroe::protegerDe
        );

        return heroe;
    }

    /**
     * Reconstruye una agenda y sus eventos pendientes.
     * <p>
     * Conserva el paso actual y programa cada evento
     * en su paso de ejecución original.
     * <p>
     * No ejecuta eventos ni avanza el tiempo.
     *
     * @param estado estado persistible de la agenda.
     * @return agenda reconstruida.
     * @throws NullPointerException si el estado es nulo.
     * @throws IllegalArgumentException si algún evento
     *         contiene datos de programación inválidos.
     */
    public static Agenda desde(EstadoDeAgenda estado) {
        Objects.requireNonNull(estado);

        Agenda agenda = new Agenda(
                estado.pasoActual()
        );

        for (EstadoDeEvento evento : estado.eventosPendientes()) {
            agenda.programar(
                    evento.pasoEjecucion(),
                    desde(evento)
            );
        }

        return agenda;
    }

    /**
     * Reconstruye un evento de juego a partir de su estado.
     * <p>
     * Conserva su identificador de tipo y sus parámetros
     * sin programar ni ejecutar sus consecuencias.
     *
     * @param estado estado persistible del evento.
     * @return evento de juego reconstruido.
     * @throws NullPointerException si el estado es nulo.
     */
    public static EventoDeJuego desde(EstadoDeEvento estado) {
        Objects.requireNonNull(estado);

        return new Evento(
                estado.tipo(),
                estado.parametros()
        );
    }

    /**
     * Recupera la configuración efectiva de una partida.
     * <p>
     * Devuelve la configuración almacenada, que puede
     * compartirse debido a su naturaleza inmutable.
     *
     * @param estado estado persistible de la configuración.
     * @return configuración de la partida.
     * @throws NullPointerException si el estado
     *         o su configuración son nulos.
     */
    public static Configuracion desde(EstadoDeConfiguracion estado) {
        Objects.requireNonNull(estado);

        return Objects.requireNonNull(
                estado.configuracion()
        );
    }
}
