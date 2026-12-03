package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.persistencia.estados;

import java.util.List;
import java.util.Objects;

/**
 * Representa la estructura persistible de una mazmorra.
 * <p>
 * Conserva los estados de sus tableros
 * en una lista independiente e inmutable.
 * La representación de cada tablero contiene
 * los planos que le corresponden.
 *
 * @param tableros estados de los tableros de la mazmorra.
 */
public record EstadoDeMazmorra(
        List<EstadoDeTablero> tableros
) {
    /**
     * Construye una representación de la mazmorra.
     * <p>
     * Conserva una copia inmutable de la lista de tableros.
     * No comprueba que la lista contenga una cantidad
     * mínima de elementos.
     *
     * @throws NullPointerException si la lista
     *         o alguno de sus elementos es nulo.
     */
    public EstadoDeMazmorra {
        tableros = List.copyOf(
                Objects.requireNonNull(tableros)
        );
    }
}
