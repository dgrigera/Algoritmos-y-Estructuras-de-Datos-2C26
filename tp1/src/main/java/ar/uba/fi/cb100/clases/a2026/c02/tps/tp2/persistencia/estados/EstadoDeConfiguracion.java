package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.persistencia.estados;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.configuracion.Configuracion;

import java.util.Objects;

/**
 * Representa la configuración asociada a una partida guardada.
 * <p>
 * Conserva los valores de configuración utilizados
 * por la sesión para permitir su recuperación
 * sin depender de modificaciones posteriores
 * del archivo externo de configuración.
 *
 * @param configuracion configuración asociada a la partida.
 */
public record EstadoDeConfiguracion(
        Configuracion configuracion
) {
    /**
     * Construye una representación persistible
     * de la configuración de una partida.
     * <p>
     * Exige que la configuración recibida no sea nula
     * y conserva su referencia.
     *
     * @throws NullPointerException si la configuración es nula.
     */
    public EstadoDeConfiguracion {
        Objects.requireNonNull(
                configuracion,
                "La configuración no puede ser nula."
        );
    }
}
