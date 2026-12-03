package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.persistencia.estados;

import java.util.Map;
import java.util.Objects;

/**
 * Representa un evento programado de la agenda.
 * <p>
 * Conserva su identificador, el paso en el que debe
 * ejecutarse y los parámetros necesarios
 * para interpretar sus consecuencias.
 *
 * @param tipo identificador del tipo de evento.
 * @param pasoEjecucion paso programado para su ejecución.
 * @param parametros parámetros textuales del evento.
 */
public record EstadoDeEvento(
        String tipo,
        int pasoEjecucion,
        Map<String, String> parametros
) {
    /**
     * Construye una representación persistible de un evento.
     * <p>
     * Comprueba que el identificador no esté vacío
     * y que el paso de ejecución no sea negativo.
     * Conserva una copia inmutable del mapa de parámetros.
     * <p>
     * No verifica que el tipo de evento sea reconocido
     * por el motor encargado de ejecutarlo.
     *
     * @throws NullPointerException si el tipo o los parámetros
     *         son nulos, o si el mapa contiene claves
     *         o valores nulos.
     * @throws IllegalArgumentException si el tipo está vacío
     *         o el paso de ejecución es negativo.
     */
    public EstadoDeEvento {
        Objects.requireNonNull(tipo);

        if (tipo.isBlank() || pasoEjecucion < 0) {
            throw new IllegalArgumentException(
                    "Los datos del evento son inválidos."
            );
        }

        parametros = Map.copyOf(
                Objects.requireNonNull(parametros)
        );
    }
}
