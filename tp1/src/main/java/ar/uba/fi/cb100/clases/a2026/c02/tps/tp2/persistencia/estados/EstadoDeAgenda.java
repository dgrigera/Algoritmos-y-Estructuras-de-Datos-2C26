package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.persistencia.estados;

import java.util.List;
import java.util.Objects;

/**
 * Representa el estado persistible de la agenda de una partida.
 * <p>
 * Conserva el contador actual de pasos
 * y los eventos programados que todavía
 * se encuentran pendientes de ejecución.
 *
 * @param pasoActual contador actual de pasos de la partida.
 * @param eventosPendientes eventos programados pendientes.
 */
public record EstadoDeAgenda(
        int pasoActual,
        List<EstadoDeEvento> eventosPendientes
) {
    /**
     * Construye una representación persistible de la agenda.
     * <p>
     * Exige que el contador de pasos no sea negativo
     * y conserva una copia inmutable de los eventos pendientes.
     * <p>
     * No comprueba la relación temporal entre el paso actual
     * y los pasos de ejecución de los eventos.
     *
     * @throws IllegalArgumentException si el paso actual es negativo.
     * @throws NullPointerException si la lista de eventos
     *         o alguno de sus elementos es nulo.
     */
    public EstadoDeAgenda {
        if (pasoActual < 0) {
            throw new IllegalArgumentException(
                    "El paso actual no puede ser negativo."
            );
        }

        eventosPendientes = List.copyOf(
                Objects.requireNonNull(eventosPendientes)
        );
    }
}
