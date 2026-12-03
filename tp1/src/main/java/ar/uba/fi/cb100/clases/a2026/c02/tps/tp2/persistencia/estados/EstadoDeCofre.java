package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.persistencia.estados;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Posicion;

import java.util.Objects;

/**
 * Representa el estado persistible de un cofre
 * que permanece presente en la mazmorra.
 * <p>
 * Conserva el identificador de su tipo concreto
 * y su posición dentro del plano.
 * <p>
 * No representa cofres que ya fueron abiertos
 * y retirados de sus celdas.
 *
 * @param tipo identificador del tipo de cofre.
 * @param posicion posición del cofre dentro del plano.
 */
public record EstadoDeCofre(
        String tipo,
        Posicion posicion
) {
    /**
     * Construye una representación persistible de un cofre.
     * <p>
     * Comprueba que el tipo y la posición sean no nulos,
     * y que el identificador del tipo no esté vacío.
     * No verifica que el tipo esté registrado en el catálogo.
     *
     * @throws NullPointerException si el tipo
     *         o la posición son nulos.
     * @throws IllegalArgumentException si el tipo está vacío.
     */
    public EstadoDeCofre {
        Objects.requireNonNull(tipo);
        Objects.requireNonNull(posicion);

        if (tipo.isBlank()) {
            throw new IllegalArgumentException(
                    "El tipo de cofre no puede estar vacío."
            );
        }
    }
}
