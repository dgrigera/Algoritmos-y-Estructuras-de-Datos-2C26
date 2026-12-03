package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.persistencia.estados;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.Proteccion;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Ubicacion;

import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * Representa el estado persistible del héroe.
 * <p>
 * Conserva su ubicación actual, la capacidad máxima
 * de energía, la energía restante, los objetos disponibles
 * en el inventario y las protecciones activas.
 * <p>
 * Los vencimientos de las protecciones se representan
 * mediante los eventos pendientes de la agenda.
 *
 * @param ubicacionActual ubicación actual del héroe.
 * @param energiaMaxima capacidad máxima de energía.
 * @param energiaActual energía restante.
 * @param inventario identificadores de objetos
 *         y cantidades disponibles.
 * @param protecciones protecciones activas del héroe.
 */
public record EstadoDeHeroe(
        Ubicacion ubicacionActual,
        int energiaMaxima,
        int energiaActual,
        Map<String, Integer> inventario,
        Set<Proteccion> protecciones
) {
    /**
     * Construye una representación del estado del héroe.
     * <p>
     * Exige una ubicación no nula y una capacidad máxima
     * de energía positiva. La energía actual debe estar
     * comprendida entre cero y dicha capacidad.
     * <p>
     * Conserva copias inmutables del inventario y de las
     * protecciones activas. Los identificadores de objetos
     * no pueden estar vacíos y sus cantidades deben ser positivas.
     *
     * @throws NullPointerException si algún componente
     *         de referencia es nulo o alguna colección
     *         contiene elementos, claves o valores nulos.
     * @throws IllegalArgumentException si la energía
     *         es inválida, algún identificador está vacío
     *         o alguna cantidad no es positiva.
     */
    public EstadoDeHeroe {
        Objects.requireNonNull(ubicacionActual);

        inventario = Map.copyOf(
                Objects.requireNonNull(inventario)
        );

        protecciones = Set.copyOf(
                Objects.requireNonNull(protecciones)
        );

        if (energiaMaxima <= 0
                || energiaActual < 0
                || energiaActual > energiaMaxima) {
            throw new IllegalArgumentException(
                    "La energía del héroe es inválida."
            );
        }

        if (inventario.entrySet().stream().anyMatch(
                e -> e.getKey().isBlank() || e.getValue() <= 0
        )) {
            throw new IllegalArgumentException(
                    "El inventario contiene objetos inválidos."
            );
        }
    }
}
