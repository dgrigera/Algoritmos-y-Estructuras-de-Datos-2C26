package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.persistencia.estados;

import java.util.List;
import java.util.Objects;

/**
 * Representa los planos que componen un tablero.
 * <p>
 * Conserva una lista de estados persistibles de planos,
 * manteniendo su orden dentro del tablero.
 *
 * @param planos estados de los planos del tablero.
 */
public record EstadoDeTablero(
        List<EstadoDePlano> planos
) {
    /**
     * Construye una representación persistible del tablero.
     * <p>
     * Conserva una copia inmutable de los estados de planos.
     * No exige una cantidad mínima de planos.
     *
     * @throws NullPointerException si la lista
     *         o alguno de sus elementos es nulo.
     */
    public EstadoDeTablero {
        planos = List.copyOf(
                Objects.requireNonNull(planos)
        );
    }
}
