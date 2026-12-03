package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.interfaz.presentador;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.sesion.Partida;

/**
 * Define las operaciones necesarias para presentar
 * el ciclo de vida de una partida.
 * <p>
 * Permite comunicar su inicio, los cambios de estado,
 * los acontecimientos y el resultado final.
 * <p>
 * Desacopla al coordinador del juego
 * de los mecanismos concretos de presentación.
 */
public interface Presentador {

    /**
     * Presenta el inicio de una partida.
     *
     * @param partida partida que comenzará.
     */
    void mostrarInicio(Partida partida);

    /**
     * Presenta el resultado definitivo de una partida.
     *
     * @param partida partida finalizada.
     */
    void mostrarFinal(Partida partida);

    /**
     * Presenta el estado actual de una partida.
     *
     * @param partida partida cuyo estado se mostrará.
     */
    void mostrarEstado(Partida partida);

    /**
     * Presenta un mensaje informativo al jugador.
     *
     * @param mensaje mensaje que se mostrará.
     */
    void mostrarMensaje(String mensaje);

    /**
     * Recibe un acontecimiento producido durante la partida
     * para su presentación.
     *
     * @param acontecimiento mensaje del acontecimiento.
     */
    void registrarAcontecimiento(String acontecimiento);

    /**
     * Finaliza la presentación de la sesión actual
     * y libera los recursos asociados a ella.
     * <p>
     * Puede invocarse tanto al terminar una partida
     * como al abandonarla.
     */
    default void cerrarSesion() {}
}
