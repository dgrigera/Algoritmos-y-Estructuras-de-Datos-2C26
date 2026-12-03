package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.aplicacion;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.configuracion.Configuracion;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.interfaz.vista.menus.Menu;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.interfaz.vista.menus.OpcionDeMenuPrincipal;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.sesion.Dificultad;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.sesion.Partida;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.motores.MotorDeGeneracion;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.motores.MotorDePersistencia;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.ranking.EntradaDeRanking;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.ranking.Ranking;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.ranking.RepositorioDeRankingJson;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Coordina el ciclo de vida general de la aplicación.
 * <p>
 * Administra la navegación principal, la creación
 * y recuperación de partidas, la ejecución de sesiones
 * interactivas y el registro de sus resultados.
 * <p>
 * Delega las operaciones específicas en los componentes
 * correspondientes sin modificar directamente el modelo
 * ni depender de una modalidad concreta de interfaz.
 */
public final class Aplicacion implements AutoCloseable {

    private static final int LIMITE_DEL_RANKING = 10;

    private final Menu menu;

    private final Configuracion configuracion;
    private final MotorDeGeneracion generacion;
    private final MotorDePersistencia persistencia;
    private final RepositorioDeRankingJson repositorioDeRanking;

    private final ControladorDePartida controlador;

    private final Path archivoDeGuardado;

    private final Runnable liberarRecursos;

    /**
     * Construye una aplicación con sus dependencias.
     *
     * @param menu menú principal de la aplicación.
     * @param configuracion configuración de las nuevas partidas.
     * @param generacion motor encargado de generar partidas.
     * @param persistencia motor encargado de recuperar partidas.
     * @param repositorioDeRanking repositorio de resultados.
     * @param controlador controlador de sesiones interactivas.
     * @param archivoDeGuardado ubicación de la partida guardada.
     * @param liberarRecursos operación encapsulada para el cierre
     *                        de recursos de la aplicación.
     * @throws NullPointerException si alguna dependencia es nula.
     */
    public Aplicacion(
            Menu menu,
            Configuracion configuracion,
            MotorDeGeneracion generacion,
            MotorDePersistencia persistencia,
            RepositorioDeRankingJson repositorioDeRanking,
            ControladorDePartida controlador,
            Path archivoDeGuardado,
            Runnable liberarRecursos
    ) {
        this.menu = Objects.requireNonNull(menu);
        this.configuracion = Objects.requireNonNull(configuracion);
        this.generacion = Objects.requireNonNull(generacion);
        this.persistencia = Objects.requireNonNull(persistencia);
        this.repositorioDeRanking = Objects.requireNonNull(repositorioDeRanking);

        this.controlador = Objects.requireNonNull(controlador);
        this.archivoDeGuardado = Objects.requireNonNull(archivoDeGuardado);

        this.liberarRecursos = Objects.requireNonNull(liberarRecursos);
    }

    /**
     * Ejecuta el ciclo principal de la aplicación
     * hasta que el usuario selecciona la opción de salida.
     */
    public void ejecutar() {
        while (true) {
            OpcionDeMenuPrincipal opcion = menu.mostrarMenuPrincipal();

            switch (opcion) {
                case NUEVA_PARTIDA -> nuevaPartida();
                case CARGAR_PARTIDA -> cargarPartida();

                case VER_RANKING -> mostrarRanking();

                case SALIR -> {
                    return;
                }
            }
        }
    }

    /**
     * Construye una aplicación a partir de los argumentos
     * de ejecución mediante su fábrica.
     *
     * @param argumentos argumentos de ejecución.
     * @return aplicación inicializada.
     */
    public static Aplicacion crear(String[] argumentos) {
        return EnsambladorDeAplicacion.crear(argumentos);
    }

    /**
     * Solicita los parámetros de una nueva sesión,
     * genera la partida y comienza su ejecución.
     * <p>
     * Solicita confirmación antes de sustituir
     * un guardado existente.
     */
    private void nuevaPartida() {
        String nombreJugador = menu.solicitarNombre();

        if (nombreJugador == null) {
            return;
        }

        Dificultad dificultad = menu.solicitarDificultad();

        if (dificultad == null) {
            return;
        }

        if (Files.exists(archivoDeGuardado) && !menu.confirmarReemplazoDeGuardado()) {
            return;
        }

        Partida partida;

        try {
            partida = generacion.generarPartida(
                    configuracion,
                    dificultad,
                    nombreJugador
            );

            eliminarGuardado();

        } catch (IllegalArgumentException |
                 IllegalStateException |
                 UncheckedIOException excepcion) {

            menu.informarError(
                    "No se pudo iniciar una nueva partida",
                    excepcion
            );

            return;
        }

        ejecutarPartida(partida);
    }

    /**
     * Recupera la partida guardada y continúa
     * su ejecución desde el estado almacenado.
     */
    private void cargarPartida() {
        if (!Files.exists(archivoDeGuardado)) {
            menu.mostrarMensaje(
                    "No hay ninguna partida guardada."
            );

            return;
        }

        Partida partida;

        try {
            partida = persistencia.cargar(archivoDeGuardado);

        } catch (UncheckedIOException |
                 IllegalArgumentException |
                 IllegalStateException excepcion) {

            menu.informarError(
                    "No se pudo recuperar la partida",
                    excepcion
            );

            return;
        }

        ejecutarPartida(partida);
    }

    /**
     * Ejecuta una sesión interactiva y administra
     * su resultado al concluir.
     * <p>
     * Conserva el último guardado si la partida
     * fue abandonada antes de terminar.
     *
     * @param partida partida que se desea ejecutar.
     */
    private void ejecutarPartida(Partida partida) {
        controlador.ejecutar(partida);

        if (!partida.terminada()) {
            return;
        }

        finalizarPartida(partida);
    }

    /**
     * Administra el resultado de una partida terminada
     * y elimina su guardado, si existe.
     *
     * @param partida partida finalizada.
     */
    private void finalizarPartida(Partida partida) {
        if (partida.ganada()) {
            registrarResultado(partida);
        }

        try {
            eliminarGuardado();

        } catch (UncheckedIOException excepcion) {
            menu.informarError(
                    "No se pudo eliminar la partida guardada",
                    excepcion
            );
        }
    }

    /**
     * Elimina el archivo de guardado si existe.
     *
     * @throws UncheckedIOException si no puede eliminarse.
     */
    private void eliminarGuardado() {
        try {
            Files.deleteIfExists(archivoDeGuardado);

        } catch (IOException excepcion) {
            throw new UncheckedIOException(
                    "No se pudo eliminar el guardado.",
                    excepcion
            );
        }
    }

    /**
     * Registra el resultado de una partida ganada
     * y actualiza el ranking almacenado.
     *
     * @param partida partida cuyo resultado se registrará.
     */
    private void registrarResultado(Partida partida) {
        try {
            Ranking ranking = repositorioDeRanking.cargar();

            EntradaDeRanking entrada =
                    new EntradaDeRanking(
                            partida.nombreJugador(),
                            partida.puntaje(),
                            partida.dificultad(),
                            LocalDateTime.now()
                    );

            ranking.registrar(entrada);

            repositorioDeRanking.guardar(ranking);

        } catch (UncheckedIOException |
                 IllegalArgumentException |
                 IllegalStateException excepcion) {

            menu.informarError(
                    "No se pudo registrar el resultado",
                    excepcion
            );
        }
    }

    /**
     * Recupera y presenta las mejores puntuaciones
     * del ranking almacenado.
     */
    private void mostrarRanking() {
        try {
            Ranking ranking = repositorioDeRanking.cargar();

            menu.mostrarRanking(
                    ranking.mejores(LIMITE_DEL_RANKING)
            );

        } catch (UncheckedIOException |
                 IllegalArgumentException |
                 IllegalStateException excepcion) {

            menu.informarError(
                    "No se pudo recuperar el ranking",
                    excepcion
            );
        }
    }

    /**
     * Libera definitivamente los recursos asociados
     * a la aplicación.
     */
    @Override
    public void close() {
        liberarRecursos.run();
    }
}
