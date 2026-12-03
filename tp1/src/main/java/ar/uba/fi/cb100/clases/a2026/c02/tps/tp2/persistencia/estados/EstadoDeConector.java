package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.persistencia.estados;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Ubicacion;

import java.util.Objects;

/**
 * Representa el estado persistible de una conexión
 * entre ubicaciones de la mazmorra.
 * <p>
 * Conserva el identificador del tipo de conector,
 * la ubicación desde la que parte la conexión
 * y la ubicación hacia la que conduce.
 * <p>
 * No comprueba la existencia física de las celdas
 * ni la compatibilidad entre sus tipos.
 *
 * @param tipo identificador del tipo de conector.
 * @param origen ubicación de origen de la conexión.
 * @param destino ubicación de destino de la conexión.
 */
public record EstadoDeConector(
        String tipo,
        Ubicacion origen,
        Ubicacion destino
) {
    /**
     * Construye una representación persistible de un conector.
     * <p>
     * Comprueba que el tipo y las ubicaciones sean no nulos,
     * que el identificador no esté vacío y que
     * el origen y el destino sean diferentes.
     *
     * @throws NullPointerException si algún componente es nulo.
     * @throws IllegalArgumentException si el tipo está vacío
     *         o las ubicaciones de origen y destino coinciden.
     */
    public EstadoDeConector {
        Objects.requireNonNull(tipo);
        Objects.requireNonNull(origen);
        Objects.requireNonNull(destino);

        if (tipo.isBlank()) {
            throw new IllegalArgumentException(
                    "El tipo de conector no puede estar vacío."
            );
        }

        if (origen.equals(destino)) {
            throw new IllegalArgumentException(
                    "El origen y destino no pueden coincidir."
            );
        }
    }
}
