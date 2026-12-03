package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.persistencia.estados;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Posicion;

import java.util.Map;
import java.util.Objects;

/**
 * Representa el estado persistible de un monstruo.
 * <p>
 * Conserva el identificador de su tipo concreto,
 * su posición actual y su posición original
 * de aparición dentro del plano.
 * <p>
 * Registra también si se encuentra dormido
 * y los atributos particulares necesarios
 * para reconstruir su comportamiento.
 *
 * @param tipo identificador del tipo de monstruo.
 * @param posicionActual posición actual dentro del plano.
 * @param posicionInicial posición original de aparición.
 * @param dormido indica si el monstruo está dormido.
 * @param atributos propiedades particulares del tipo
 *         de monstruo, representadas como cadenas.
 */
public record EstadoDeMonstruo(
        String tipo,
        Posicion posicionActual,
        Posicion posicionInicial,
        boolean dormido,
        Map<String, String> atributos
) {
    /**
     * Construye una representación persistible de un monstruo.
     * <p>
     * Comprueba que el tipo y las posiciones sean no nulos,
     * y que el identificador del tipo no esté vacío.
     * <p>
     * Conserva una copia inmutable de los atributos particulares.
     * No verifica que el tipo esté registrado en el catálogo
     * ni que las posiciones sean transitables.
     *
     * @throws NullPointerException si el tipo, alguna posición
     *         o el mapa de atributos es nulo,
     *         o si el mapa contiene claves o valores nulos.
     * @throws IllegalArgumentException si el tipo está vacío.
     */
    public EstadoDeMonstruo {
        Objects.requireNonNull(tipo);
        Objects.requireNonNull(posicionActual);
        Objects.requireNonNull(posicionInicial);

        if (tipo.isBlank()) {
            throw new IllegalArgumentException(
                    "El tipo de monstruo no puede estar vacío."
            );
        }

        atributos = Map.copyOf(
                Objects.requireNonNull(atributos)
        );
    }
}
