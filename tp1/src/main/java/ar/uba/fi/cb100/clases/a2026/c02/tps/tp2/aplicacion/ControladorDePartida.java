package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.aplicacion;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.Juego;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.Juego.Direccion;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.interfaz.entrada.Accion;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.interfaz.entrada.Entrada;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.interfaz.presentador.Presentador;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.interfaz.vista.menus.Menu;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.interfaz.vista.menus.OpcionDePausa;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.sesion.Partida;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.motores.MotorDePersistencia;

import java.io.UncheckedIOException;
import java.nio.file.Path;
import java.util.Objects;

/**
 * Coordina la interacción del usuario durante una partida.
 * <p>
 * Recibe acciones mediante una entrada, delega su ejecución
 * en Juego y presenta el estado mediante un presentador.
 * <p>
 * Atiende las operaciones administrativas de la sesión,
 * como el guardado, la consulta del inventario y la pausa,
 * sin ejecutar turnos innecesarios.
 * <p>
 * No genera partidas, no modifica directamente el modelo
 * ni administra el ranking de resultados.
 */
public final class ControladorDePartida {

    private final Menu menu;
    private final Entrada entrada;
    private final Presentador presentador;

    private final MotorDePersistencia persistencia;
    private final Path archivoDeGuardado;

    /**
     * Construye un controlador con sus dependencias.
     *
     * @param menu menú utilizado durante la sesión.
     * @param entrada origen de las acciones del usuario.
     * @param presentador encargado de representar la partida.
     * @param persistencia motor utilizado para guardar la sesión.
     * @param archivoDeGuardado destino del guardado.
     * @throws NullPointerException si alguna dependencia es nula.
     */
    public ControladorDePartida(
            Menu menu,
            Entrada entrada,
            Presentador presentador,
            MotorDePersistencia persistencia,
            Path archivoDeGuardado
    ) {
        this.menu = Objects.requireNonNull(menu);
        this.entrada = Objects.requireNonNull(entrada);
        this.presentador = Objects.requireNonNull(presentador);
        this.persistencia = Objects.requireNonNull(persistencia);
        this.archivoDeGuardado = Objects.requireNonNull(archivoDeGuardado);
    }

    /**
     * Ejecuta la interacción de una partida en curso
     * hasta su finalización o abandono.
     * <p>
     * Cierra la presentación de la sesión al concluir,
     * incluso si se produce una excepción.
     *
     * @param partida partida que se desea jugar.
     * @throws NullPointerException si la partida es nula.
     * @throws IllegalStateException si la partida ya terminó.
     */
    public void ejecutar(Partida partida) {
        Objects.requireNonNull(partida);
        partida.validarPartidaEnCurso();

        Juego juego = new Juego(partida);

        try {
            presentador.mostrarInicio(partida);
            presentador.mostrarEstado(partida);

            boolean continuar = true;

            while (continuar && !partida.terminada()) {
                Accion accion = entrada.recibirAccion();

                continuar = procesarAccion(juego, accion);
            }

            if (partida.terminada()) {
                presentarResultado(partida);
            }

        } finally {
            presentador.cerrarSesion();
        }
    }

    /**
     * Despacha una acción hacia el componente correspondiente.
     *
     * @param juego juego asociado a la sesión.
     * @param accion acción recibida.
     * @return true si debe continuar la interacción.
     */
    private boolean procesarAccion(Juego juego, Accion accion) {
        Objects.requireNonNull(accion);

        return switch (accion.tipo()) {
            case MOVER_ARRIBA ->
                    ejecutarTurno(
                            juego,
                            () -> juego.mover(Direccion.ARRIBA)
                    );

            case MOVER_ABAJO ->
                    ejecutarTurno(
                            juego,
                            () -> juego.mover(Direccion.ABAJO)
                    );

            case MOVER_IZQUIERDA ->
                    ejecutarTurno(
                            juego,
                            () -> juego.mover(Direccion.IZQUIERDA)
                    );

            case MOVER_DERECHA ->
                    ejecutarTurno(
                            juego,
                            () -> juego.mover(Direccion.DERECHA)
                    );

            case ESPERAR ->
                    ejecutarTurno(juego, juego::esperar);

            case USAR_OBJETO ->
                    usarObjeto(juego, accion.objeto());

            case INVENTARIO ->
                    mostrarInventario(juego);

            case GUARDAR -> {
                guardar(juego.partida());
                yield true;
            }

            case AYUDA -> {
                menu.mostrarAyuda();
                yield true;
            }

            case PAUSA ->
                    pausar(juego);

            case SALIR ->
                    false;
        };
    }

    /**
     * Ejecuta una operación del juego y presenta
     * el estado resultante si se consumió un turno.
     *
     * @param juego juego asociado a la sesión.
     * @param operacion operación que se ejecutará.
     * @return true para continuar la interacción.
     */
    private boolean ejecutarTurno(Juego juego, Runnable operacion) {
        Partida partida = juego.partida();

        int pasoAnterior = partida.paso();
        int cofresAnteriores = partida.cofresAbiertos();

        operacion.run();

        if (partida.paso() == pasoAnterior) {
            presentador.mostrarMensaje(
                    "No se pudo realizar la acción."
            );

            return true;
        }

        registrarAcontecimientos(partida, cofresAnteriores);

        presentador.mostrarEstado(partida);

        return true;
    }

    /**
     * Intenta utilizar un objeto mediante el juego.
     *
     * @param juego juego asociado a la sesión.
     * @param objeto identificador del objeto.
     * @return true para continuar la interacción.
     */
    private boolean usarObjeto(Juego juego, String objeto) {
        try {
            return ejecutarTurno(juego, () -> juego.usar(objeto));

        } catch (IllegalArgumentException excepcion) {
            menu.informarError(
                    "Error de inventario",
                    excepcion
            );

            return true;
        }
    }

    /**
     * Presenta el inventario y utiliza el objeto
     * seleccionado, si corresponde.
     *
     * @param juego juego asociado a la sesión.
     * @return true para continuar la interacción.
     */
    private boolean mostrarInventario(Juego juego) {
        String objeto = menu.mostrarInventario(
                juego.partida().heroe().inventario()
        );

        if (objeto != null) {
            usarObjeto(juego, objeto);
        }

        return true;
    }

    /**
     * Guarda la sesión actual sin consumir un turno.
     *
     * @param partida partida que se almacenará.
     */
    private void guardar(Partida partida) {
        try {
            persistencia.guardar(
                    archivoDeGuardado,
                    partida
            );

            menu.mostrarMensaje(
                    "Partida guardada correctamente."
            );

        } catch (UncheckedIOException |
                 IllegalArgumentException |
                 IllegalStateException excepcion) {

            menu.informarError(
                    "Error de persistencia",
                    excepcion
            );
        }
    }

    /**
     * Administra las opciones disponibles durante la pausa.
     *
     * @param juego juego asociado a la sesión.
     * @return true si se continúa la sesión, o false
     *         si se confirma su abandono.
     */
    private boolean pausar(Juego juego) {
        while (!juego.partida().terminada()) {
            OpcionDePausa opcion = menu.mostrarMenuPausa();

            switch (opcion) {
                case CONTINUAR -> {
                    return true;
                }

                case INVENTARIO ->
                        mostrarInventario(juego);

                case GUARDAR ->
                        guardar(juego.partida());

                case AYUDA ->
                        menu.mostrarAyuda();

                case ABANDONAR -> {
                    if (menu.confirmarAbandono()) {
                        return false;
                    }
                }
            }
        }

        return true;
    }

    /**
     * Comunica los acontecimientos detectables
     * mediante las estadísticas de la partida.
     *
     * @param partida partida que se está ejecutando.
     * @param cofresAnteriores cantidad de cofres abiertos
     *                        antes del último turno.
     */
    private void registrarAcontecimientos(Partida partida, int cofresAnteriores) {
        int cofresAbiertos =
                partida.cofresAbiertos() - cofresAnteriores;

        for (int i = 0; i < cofresAbiertos; i++) {
            presentador.registrarAcontecimiento(
                    "¡Cofre abierto!"
            );
        }
    }

    /**
     * Comunica el resultado de una partida terminada.
     *
     * @param partida partida finalizada.
     */
    private void presentarResultado(Partida partida) {
        presentador.mostrarFinal(partida);

        String resultado = partida.ganada()
                ? "¡Escapaste de la mazmorra!"
                : "Te quedaste sin energía.";

        menu.mostrarMensaje(
                resultado
                        + "\nPuntaje final: "
                        + partida.puntaje()
        );
    }
}
