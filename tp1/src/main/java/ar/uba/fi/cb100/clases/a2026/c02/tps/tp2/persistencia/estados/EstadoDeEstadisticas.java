package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.persistencia.estados;

/**
 * Representa las estadísticas acumuladas de una partida.
 * <p>
 * Conserva la cantidad de cofres abiertos.
 * El contador de pasos se almacena por separado
 * en {@link EstadoDeAgenda}, evitando duplicar
 * ese dato en el estado persistible.
 *
 * @param cofresAbiertos cantidad acumulada de cofres abiertos.
 */
public record EstadoDeEstadisticas(
        int cofresAbiertos
) {
    /**
     * Construye una representación persistible
     * de las estadísticas de la partida.
     * <p>
     * Exige que la cantidad de cofres abiertos
     * sea mayor o igual a cero.
     *
     * @throws IllegalArgumentException si la cantidad
     *         de cofres abiertos es negativa.
     */
    public EstadoDeEstadisticas {
        if (cofresAbiertos < 0) {
            throw new IllegalArgumentException(
                    "La cantidad de cofres no puede ser negativa."
            );
        }
    }
}
