package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.sesion;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.configuracion.Configuracion;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.agenda.Agenda;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.celdas.Celda;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.Entidad;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.Heroe;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.Jugador;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.cofres.Cofre;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Mazmorra;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Plano;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Posicion;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Tablero;

import java.util.Objects;

/**
 * Representa una sesión completa del juego.
 * <p>
 * Conserva la identidad del jugador, la configuración,
 * la dificultad y los componentes que constituyen
 * el estado de la partida.
 * <p>
 * Administra las estadísticas y las transiciones
 * del estado de sesión, sin coordinar las acciones
 * ni los turnos del juego.
 * <p>
 * No depende de los motores operativos ni de los
 * mecanismos de generación, persistencia o presentación.
 */
public final class Partida {

    private final String nombreJugador;
    private final Dificultad dificultad;
    private final Configuracion configuracion;

    private final Mazmorra mazmorra;
    private final Heroe heroe;
    private final Agenda agenda;

    private final Estadisticas estadisticas;

    private EstadoDeSesion estado;

    /**
     * Construye una sesión a partir de sus componentes.
     * <p>
     * Los componentes recibidos deben estar previamente
     * construidos y ser coherentes entre sí.
     *
     * @param mazmorra mundo de la partida.
     * @param heroe héroe ubicado en el mundo.
     * @param agenda agenda de eventos.
     * @param estadisticas estadísticas acumuladas.
     * @param nombreJugador nombre del jugador.
     * @param dificultad dificultad seleccionada.
     * @param configuracion configuración utilizada.
     */
    private Partida(
            Mazmorra mazmorra,
            Heroe heroe,
            Agenda agenda,
            Estadisticas estadisticas,
            String nombreJugador,
            Dificultad dificultad,
            Configuracion configuracion
    ) {
        this.mazmorra = Objects.requireNonNull(mazmorra);
        this.heroe = Objects.requireNonNull(heroe);
        this.agenda = Objects.requireNonNull(agenda);
        this.estadisticas = Objects.requireNonNull(estadisticas);

        this.nombreJugador = validarNombre(nombreJugador);
        this.dificultad = Objects.requireNonNull(dificultad);
        this.configuracion = Objects.requireNonNull(configuracion);

        this.estado = EstadoDeSesion.EN_CURSO;

        registrarCofres();
    }

    /**
     * Construye una partida mediante el contrato anterior.
     * <p>
     * Se conserva temporalmente para mantener la
     * compatibilidad con los llamadores existentes.
     *
     * @param mazmorra mazmorra previamente generada.
     * @param energiaInicial energía inicial del héroe.
     * @deprecated utilizar {@link #nueva} para construir
     *             sesiones con su configuración completa.
     */
    @Deprecated
    public Partida(
            Mazmorra mazmorra,
            int energiaInicial
    ) {
        this(
                mazmorra,
                crearHeroe(mazmorra, energiaInicial),
                new Agenda(),
                new Estadisticas(),
                "Jugador",
                Dificultad.FACIL,
                null
        );
    }

    /**
     * Construye una nueva sesión de juego.
     * <p>
     * Ubica al héroe en la entrada de la mazmorra
     * e inicializa una agenda y estadísticas vacías.
     *
     * @param mazmorra mazmorra previamente generada.
     * @param nombreJugador nombre del jugador.
     * @param dificultad dificultad seleccionada.
     * @param configuracion configuración utilizada.
     * @return nueva partida lista para comenzar.
     */
    public static Partida nueva(
            Mazmorra mazmorra,
            String nombreJugador,
            Dificultad dificultad,
            Configuracion configuracion
    ) {
        Objects.requireNonNull(configuracion);
        Objects.requireNonNull(dificultad);

        String nombre = validarNombre(nombreJugador);

        return new Partida(
                mazmorra,
                crearHeroe(
                        mazmorra,
                        configuracion.energiaInicial()
                ),
                new Agenda(),
                new Estadisticas(),
                nombre,
                dificultad,
                configuracion
        );
    }

    /**
     * Restaura una sesión previamente existente.
     * <p>
     * Conserva los componentes recibidos sin generar
     * nuevamente la mazmorra ni modificar la ubicación
     * del héroe o la programación de la agenda.
     * <p>
     * Solo permite restaurar partidas en curso.
     *
     * @param mazmorra mazmorra reconstruida.
     * @param heroe héroe reconstruido.
     * @param agenda agenda reconstruida.
     * @param cofresAbiertos cantidad acumulada de cofres.
     * @return partida restaurada.
     * @param nombreJugador nombre del jugador.
     * @param dificultad dificultad seleccionada.
     * @param configuracion configuración de la sesión.
     */
    public static Partida restaurar(
            Mazmorra mazmorra,
            Heroe heroe,
            Agenda agenda,
            int cofresAbiertos,
            String nombreJugador,
            Dificultad dificultad,
            Configuracion configuracion
    ) {
        Objects.requireNonNull(mazmorra);
        Objects.requireNonNull(heroe);
        Objects.requireNonNull(agenda);
        Objects.requireNonNull(configuracion);

        if (!heroe.estaVivo()) {
            throw new IllegalArgumentException(
                    "No se puede restaurar una partida perdida."
            );
        }

        Celda celda = heroe.celda();

        if (celda == null
                || heroe.obtenerUbicacion() == null
                || mazmorra.celdaEn(heroe.obtenerUbicacion())
                != celda
                || !celda.esTransitable()) {

            throw new IllegalArgumentException(
                    "El héroe no está ubicado en la mazmorra."
            );
        }

        if (celda.esSalida()) {
            throw new IllegalArgumentException(
                    "No se puede restaurar una partida ganada."
            );
        }

        return new Partida(
                mazmorra,
                heroe,
                agenda,
                new Estadisticas(cofresAbiertos),
                nombreJugador,
                dificultad,
                configuracion
        );
    }

    // ========================================================
    // Consultas del modelo
    // ========================================================

    /** @return mazmorra de la partida. */
    public Mazmorra mazmorra() {
        return mazmorra;
    }

    /** @return héroe de la partida. */
    public Heroe heroe() {
        return heroe;
    }

    /** @return agenda de eventos. */
    public Agenda agenda() {
        return agenda;
    }

    /** @return estadísticas acumuladas. */
    public Estadisticas estadisticas() {
        return estadisticas;
    }

    /** @return paso actual de la partida. */
    public int paso() {
        return agenda.pasoActual();
    }

    /** @return cantidad acumulada de cofres abiertos. */
    public int cofresAbiertos() {
        return estadisticas.cofresAbiertos();
    }

    /**
     * Calcula el puntaje de la partida a partir
     * de las estadísticas y del estado actual.
     *
     * @return puntaje, que puede resultar negativo.
     */
    public int puntaje() {
        return estadisticas.calcularPuntaje(
                heroe.obtenerEnergia(),
                agenda.pasoActual()
        );
    }

    /**
     * Obtiene el plano donde se encuentra el héroe.
     * <p>
     * La celda ocupada por el héroe conserva
     * una referencia al plano al que pertenece.
     *
     * @return plano actual.
     * @throws IllegalStateException si el héroe
     *         no se encuentra ubicado en un plano.
     */
    public Plano planoActual() {
        Celda celda = heroe.celda();

        if (celda == null || celda.plano() == null) {
            throw new IllegalStateException(
                    "El héroe no se encuentra ubicado en un plano."
            );
        }

        return celda.plano();
    }

    // ========================================================
    // Consultas de sesión
    // ========================================================

    /** @return nombre del jugador. */
    public String nombreJugador() {
        return nombreJugador;
    }

    /** @return dificultad seleccionada. */
    public Dificultad dificultad() {
        return dificultad;
    }

    /**
     * Obtiene la configuración utilizada por la sesión.
     *
     * @return configuración de la partida.
     */
    public Configuracion configuracion() {
        return configuracion;
    }

    /** @return estado actual de la sesión. */
    public EstadoDeSesion estado() {
        return estado;
    }

    /** @return true si la partida fue ganada. */
    public boolean ganada() {
        return estado == EstadoDeSesion.GANADA;
    }

    /** @return true si la partida fue perdida. */
    public boolean perdida() {
        return estado == EstadoDeSesion.PERDIDA;
    }

    /** @return true si la partida terminó. */
    public boolean terminada() {
        return estado != EstadoDeSesion.EN_CURSO;
    }

    // ========================================================
    // Administración del estado de sesión
    // ========================================================

    /**
     * Comprueba que la partida se encuentre en curso.
     *
     * @throws IllegalStateException si la sesión terminó.
     */
    public void validarPartidaEnCurso() {
        if (terminada()) {
            throw new IllegalStateException(
                    "La partida ya terminó."
            );
        }
    }

    /**
     * Actualiza el estado de la sesión según
     * las condiciones actuales del héroe.
     * <p>
     * La derrota tiene prioridad sobre la victoria.
     * Una sesión terminada no modifica nuevamente
     * su resultado.
     */
    public void actualizarEstado() {
        if (terminada()) {
            return;
        }

        if (!heroe.estaVivo()) {
            estado = EstadoDeSesion.PERDIDA;
            return;
        }

        if (heroe.celda() != null
                && heroe.celda().esSalida()) {

            estado = EstadoDeSesion.GANADA;
        }
    }

    // ========================================================
    // Operaciones auxiliares
    // ========================================================

    /**
     * Crea un héroe y lo ubica en la entrada
     * del primer piso del primer tablero.
     *
     * @param mazmorra mundo de la partida.
     * @param energiaInicial energía inicial del héroe.
     * @return héroe ubicado en la entrada.
     */
    private static Heroe crearHeroe(
            Mazmorra mazmorra,
            int energiaInicial
    ) {
        Objects.requireNonNull(mazmorra);

        if (energiaInicial <= 0) {
            throw new IllegalArgumentException(
                    "La energía inicial debe ser positiva."
            );
        }

        Plano planoInicial = mazmorra.tablero(0).piso(0);

        Posicion entrada = Objects.requireNonNull(
                planoInicial.posicionDeEntrada(),
                "La mazmorra no tiene entrada."
        );

        Heroe heroe = new Jugador(
                energiaInicial,
                entrada
        );

        heroe.ubicarseEn(
                planoInicial.obtenerCelda(entrada)
        );

        return heroe;
    }

    /**
     * Comprueba y normaliza el nombre del jugador.
     *
     * @param nombre nombre que se comprobará.
     * @return nombre normalizado.
     */
    private static String validarNombre(String nombre) {
        nombre = Objects.requireNonNull(nombre).trim();

        if (nombre.isBlank()) {
            throw new IllegalArgumentException(
                    "El nombre del jugador no puede estar vacío."
            );
        }

        return nombre;
    }

    /**
     * Registra los cofres de la mazmorra,
     * asociando sus aperturas a las estadísticas.
     */
    private void registrarCofres() {
        for (Tablero tablero : mazmorra.tableros()) {
            for (Plano plano : tablero.pisos()) {
                registrarCofres(plano);
            }
        }
    }

    /**
     * Asocia los cofres presentes en un plano
     * a las estadísticas de la partida.
     *
     * @param plano plano cuyas celdas se recorrerán.
     */
    private void registrarCofres(Plano plano) {
        for (int fila = 0; fila < plano.filas(); fila++) {
            for (int columna = 0;
                 columna < plano.columnas();
                 columna++) {

                Celda celda = plano.obtenerCelda(
                        new Posicion(fila, columna)
                );

                for (Entidad entidad : celda.entidades()) {
                    if (entidad instanceof Cofre cofre) {
                        cofre.alAbrirse(
                                estadisticas::registrarCofreAbierto
                        );
                    }
                }
            }
        }
    }

    /**
     * Representa el estado actual de una sesión de juego.
     * <p>
     * Los estados GANADA y PERDIDA representan
     * resultados definitivos de una partida.
     */
    public enum EstadoDeSesion {
        EN_CURSO,
        GANADA,
        PERDIDA
    }
}
