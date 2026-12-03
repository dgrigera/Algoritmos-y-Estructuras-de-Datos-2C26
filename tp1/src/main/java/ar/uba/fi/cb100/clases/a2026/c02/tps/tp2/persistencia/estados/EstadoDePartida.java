package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.persistencia.estados;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.sesion.Dificultad;

import java.util.Objects;

/**
 * Representa el estado completo de una partida
 * para su almacenamiento y posterior reconstrucción.
 * <p>
 * Agrupa los estados persistibles del héroe, la mazmorra,
 * la agenda, la configuración y las estadísticas.
 * <p>
 * Conserva también el nombre del jugador y la dificultad
 * seleccionada. No ejecuta acciones ni contiene
 * la lógica de funcionamiento de la partida.
 *
 * @param heroe estado persistible del héroe.
 * @param mazmorra estructura y entidades de la mazmorra.
 * @param agenda paso actual y eventos pendientes.
 * @param configuracion configuración utilizada por la partida.
 * @param estadisticas estadísticas acumuladas.
 * @param nombreJugador nombre identificativo del jugador.
 * @param dificultad dificultad seleccionada.
 */
public record EstadoDePartida(
        EstadoDeHeroe heroe,
        EstadoDeMazmorra mazmorra,
        EstadoDeAgenda agenda,
        EstadoDeConfiguracion configuracion,
        EstadoDeEstadisticas estadisticas,
        String nombreJugador,
        Dificultad dificultad
) {
    /**
     * Construye un estado de partida con sus componentes.
     * <p>
     * Comprueba que todos los componentes sean no nulos
     * y normaliza el nombre del jugador eliminando
     * los espacios iniciales y finales.
     *
     * @throws NullPointerException si algún componente es nulo.
     * @throws IllegalArgumentException si el nombre del jugador
     *         está vacío o contiene únicamente espacios blancos.
     */
    public EstadoDePartida {
        Objects.requireNonNull(heroe);
        Objects.requireNonNull(mazmorra);
        Objects.requireNonNull(agenda);
        Objects.requireNonNull(configuracion);
        Objects.requireNonNull(estadisticas);
        Objects.requireNonNull(dificultad);

        nombreJugador = Objects.requireNonNull(
                nombreJugador
        ).trim();

        if (nombreJugador.isBlank()) {
            throw new IllegalArgumentException(
                    "El nombre del jugador no puede estar vacío."
            );
        }
    }
}
