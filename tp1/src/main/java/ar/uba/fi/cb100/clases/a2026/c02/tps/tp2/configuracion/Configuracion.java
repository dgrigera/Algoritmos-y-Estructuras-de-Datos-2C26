package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.configuracion;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.sesion.Dificultad;

import java.util.Map;
import java.util.Objects;

/**
 * Agrupa los parámetros generales y específicos
 * utilizados para configurar una partida.
 * <p>
 * Los mapas se copian de forma inmutable durante
 * la construcción. La validación semántica corresponde
 * al validador de configuración.
 *
 * @param energiaInicial energía inicial del héroe.
 * @param costos costos de desplazamiento por terreno.
 * @param semilla semilla de generación, o {@code null}
 *                si no se especifica.
 * @param dificultades parámetros por dificultad.
 */
public record Configuracion(
        int energiaInicial,
        Map<String, Integer> costos,
        Long semilla,
        Map<Dificultad, ConfiguracionDeDificultad> dificultades
) {

    /**
     * Construye la configuración con copias inmutables
     * de los mapas recibidos.
     *
     * @throws NullPointerException si algún mapa contiene
     *         claves o valores nulos, o es nulo.
     */
    public Configuracion {
        costos = Map.copyOf(
                Objects.requireNonNull(costos)
        );

        dificultades = Map.copyOf(
                Objects.requireNonNull(dificultades)
        );
    }

    /**
     * Consulta el costo de desplazamiento configurado
     * para un tipo de terreno.
     *
     * @param terreno identificador del terreno.
     * @return costo asociado al terreno solicitado.
     * @throws IllegalArgumentException si el terreno
     *         no tiene un costo configurado.
     */
    public int costoDe(String terreno) {
        Objects.requireNonNull(terreno);

        Integer costo = costos.get(terreno);

        if (costo == null) {
            throw new IllegalArgumentException(
                    "No hay un costo configurado para: " + terreno
            );
        }

        return costo;
    }

    /**
     * Obtiene los parámetros de generación asociados
     * a una dificultad determinada.
     *
     * @param dificultad dificultad solicitada.
     * @return configuración específica de la dificultad.
     * @throws IllegalArgumentException si la dificultad
     *         solicitada no está configurada.
     */
    public ConfiguracionDeDificultad paraDificultad(Dificultad dificultad) {
        Objects.requireNonNull(dificultad);

        ConfiguracionDeDificultad valores =
                dificultades.get(dificultad);

        if (valores == null) {
            throw new IllegalArgumentException(
                    "No existe la dificultad: " + dificultad
            );
        }

        return valores;
    }
}
