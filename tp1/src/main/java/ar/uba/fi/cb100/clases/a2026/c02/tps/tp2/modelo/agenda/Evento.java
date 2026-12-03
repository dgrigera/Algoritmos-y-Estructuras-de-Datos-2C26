package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.agenda;

import java.util.Map;
import java.util.Objects;

/**
 * Representa un evento de juego mediante un identificador
 * y un conjunto inmutable de parámetros textuales.
 * <p>
 * El identificador no puede ser nulo ni estar en blanco.
 * Los parámetros se copian durante la construcción para evitar
 * modificaciones posteriores a través del mapa original.
 *
 * @param tipo identificador no vacío del evento.
 * @param parametros parámetros asociados, sin claves ni valores nulos.
 */
public record Evento(
        String tipo,
        Map<String, String> parametros
) implements EventoDeJuego {

    /**
     * Valida los datos y realiza una copia inmutable de los parámetros.
     *
     * @throws NullPointerException si el tipo o el mapa es nulo,
     *         o si contiene claves o valores nulos.
     * @throws IllegalArgumentException si el tipo está en blanco.
     */
    public Evento {
        Objects.requireNonNull(tipo);
        Objects.requireNonNull(parametros);

        if (tipo.isBlank()) {
            throw new IllegalArgumentException(
                    "El tipo de evento no puede estar vacío."
            );
        }

        parametros = Map.copyOf(parametros);
    }
}
