package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.agenda;

import java.util.Objects;

/**
 * Asocia un evento de juego con el paso en el que debe ejecutarse.
 * <p>
 * Su orden natural depende exclusivamente del paso de ejecución.
 * Dos eventos diferentes programados para el mismo paso tienen
 * prioridad equivalente, aunque no necesariamente sean iguales.
 *
 * @param pasoEjecucion paso no negativo previsto para la ejecución.
 * @param evento acontecimiento asociado al paso indicado.
 */
public record EventoProgramado(
        int pasoEjecucion,
        EventoDeJuego evento
) implements Comparable<EventoProgramado> {

    /**
     * Valida los datos del evento programado.
     *
     * @throws IllegalArgumentException si el paso es negativo.
     * @throws NullPointerException si el evento es nulo.
     */
    public EventoProgramado {
        if (pasoEjecucion < 0) {
            throw new IllegalArgumentException(
                    "El paso de ejecución no puede ser negativo."
            );
        }

        Objects.requireNonNull(
                evento,
                "El evento no puede ser nulo."
        );
    }

    /**
     * Compara la prioridad temporal de dos eventos programados.
     * <p>
     * La comparación no considera el tipo ni los parámetros
     * del evento. No garantiza un orden particular entre eventos
     * programados para el mismo paso.
     *
     * @param otro evento programado con el que comparar.
     * @return un valor negativo, cero o positivo si este evento
     *         está programado antes, en el mismo paso o después
     *         del otro, respectivamente.
     * @throws NullPointerException si {@code otro} es nulo.
     */
    @Override
    public int compareTo(EventoProgramado otro) {
        return Integer.compare(
                pasoEjecucion,
                otro.pasoEjecucion
        );
    }
}
