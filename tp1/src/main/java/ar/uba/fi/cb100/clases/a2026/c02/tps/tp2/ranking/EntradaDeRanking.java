package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.ranking;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.sesion.Dificultad;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Representa el resultado de una partida finalizada.
 *
 * @param nombre nombre del jugador.
 * @param puntaje puntuación obtenida.
 * @param dificultad dificultad de la partida.
 * @param fecha fecha y hora de finalización.
 */
public record EntradaDeRanking(
        String nombre,
        long puntaje,
        Dificultad dificultad,
        LocalDateTime fecha
) {

    /**
     * Construye una entrada de ranking con los datos recibidos.
     *
     * @throws NullPointerException si el nombre,
     *         la dificultad o la fecha son nulos.
     * @throws IllegalArgumentException si el nombre
     *         está vacío o contiene únicamente espacios.
     */
    public EntradaDeRanking {
        Objects.requireNonNull(nombre);
        Objects.requireNonNull(dificultad);
        Objects.requireNonNull(fecha);

        nombre = nombre.trim();

        if (nombre.isBlank()) {
            throw new IllegalArgumentException(
                    "El nombre no puede estar vacío."
            );
        }
    }
}
