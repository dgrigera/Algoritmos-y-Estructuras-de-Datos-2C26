package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.interfaz.vista.menus;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.sesion.Dificultad;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.ranking.EntradaDeRanking;

import java.util.List;
import java.util.Map;

/**
 * Define las operaciones de navegación e interacción
 * administrativa de la aplicación.
 * <p>
 * Permite solicitar decisiones al usuario y presentar
 * información independientemente de la modalidad
 * de interfaz utilizada.
 * <p>
 * No ejecuta acciones del juego ni modifica el estado
 * de las partidas.
 */
public interface Menu {

    /**
     * Presenta el menú principal de la aplicación.
     *
     * @return opción seleccionada por el usuario.
     */
    OpcionDeMenuPrincipal mostrarMenuPrincipal();

    /**
     * Solicita el nombre del jugador.
     *
     * @return nombre no vacío, o {@code null} si se cancela.
     */
    String solicitarNombre();

    /**
     * Solicita la dificultad de una nueva partida.
     *
     * @return dificultad seleccionada, o {@code null} si se cancela.
     */
    Dificultad solicitarDificultad();

    /**
     * Presenta las opciones disponibles durante una pausa.
     *
     * @return opción seleccionada por el usuario.
     */
    OpcionDePausa mostrarMenuPausa();

    /**
     * Presenta el inventario y permite seleccionar
     * un objeto para utilizar.
     *
     * @param inventario objetos y cantidades disponibles.
     * @return identificador del objeto seleccionado,
     *         o {@code null} si no se selecciona ninguno.
     */
    String mostrarInventario(Map<String, Integer> inventario);

    /**
     * Presenta las entradas del ranking en el orden recibido.
     *
     * @param entradas resultados que se mostrarán.
     */
    void mostrarRanking(List<EntradaDeRanking> entradas);

    /**
     * Solicita confirmación para abandonar una partida.
     *
     * @return true si el usuario confirma el abandono.
     */
    boolean confirmarAbandono();

    /** Presenta los controles y la información de ayuda. */
    void mostrarAyuda();

    /**
     * Solicita confirmación para sustituir una partida
     * guardada al iniciar una nueva sesión.
     *
     * @return true si se confirma la sustitución.
     */
    boolean confirmarReemplazoDeGuardado();

    /**
     * Presenta un mensaje informativo.
     *
     * @param mensaje contenido que se mostrará.
     */
    void mostrarMensaje(String mensaje);

    /**
     * Informa al usuario sobre un error de la aplicación.
     *
     * @param mensaje descripción contextual del error.
     * @param error excepción producida.
     */
    void informarError(String mensaje, RuntimeException error);
}
