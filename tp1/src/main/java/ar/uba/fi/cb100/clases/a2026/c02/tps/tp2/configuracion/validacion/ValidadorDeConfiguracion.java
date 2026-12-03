package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.configuracion.validacion;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.configuracion.Configuracion;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.configuracion.ConfiguracionDeDificultad;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.sesion.Dificultad;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.utilidades.json.CamposJson;

import com.google.gson.JsonObject;

import java.lang.reflect.RecordComponent;
import java.util.Arrays;
import java.util.Objects;

/**
 * Valida la estructura JSON y las restricciones semánticas
 * de una configuración del juego.
 * <p>
 * La validación estructural utiliza CamposJson para exigir
 * campos y tipos de datos.
 * <p>
 * La validación semántica trabaja sobre una Configuracion
 * ya construida y comprueba las reglas propias del juego.
 */
public final class ValidadorDeConfiguracion {

    private static final int DIMENSION_MINIMA = 5;

    private static final String[] CAMPOS_DEL_JSON_RAIZ = {
            "energiaInicial",
            "costos",
            "semilla",
            "dificultades"
    };

    private static final String[] CAMPOS_DE_COSTOS = {
            "piso",
            "agua",
            "lava"
    };

    private static final String[] CAMPOS_DE_DIFICULTAD =
            nombresDeComponentes(ConfiguracionDeDificultad.class);

    // ================================================================================================================
    // VALIDACIÓN ESTRUCTURAL
    // ================================================================================================================

    /**
     * Comprueba la estructura completa del JSON de configuración.
     * <p>
     * Exige los campos previstos, sus tipos correspondientes
     * y la ausencia de propiedades adicionales.
     * <p>
     * No comprueba las restricciones semánticas.
     *
     * @param json objeto JSON raíz.
     * @throws NullPointerException si el objeto es nulo.
     * @throws IllegalStateException si la estructura es inválida.
     */
    public void validarEstructura(JsonObject json) {
        Objects.requireNonNull(json);

        try {
            CamposJson.exigirCamposExactos(
                    json,
                    CAMPOS_DEL_JSON_RAIZ
            );

            CamposJson.entero(json, "energiaInicial");
            CamposJson.largoONulo(json, "semilla");

            JsonObject costos =
                    CamposJson.objeto(json, "costos");

            JsonObject dificultades =
                    CamposJson.objeto(json, "dificultades");

            validarEstructuraDeCostos(costos);
            validarEstructuraDeDificultades(dificultades);

        } catch (IllegalArgumentException e) {
            throw new IllegalStateException(
                    "Estructura de configuración inválida: "
                            + e.getMessage(),
                    e
            );
        }
    }

    /**
     * Comprueba los campos y tipos del objeto de costos.
     *
     * @param costos objeto JSON con los costos energéticos.
     * @throws IllegalArgumentException si su estructura es inválida.
     */
    private void validarEstructuraDeCostos(JsonObject costos) {
        CamposJson.exigirCamposExactos(
                costos,
                CAMPOS_DE_COSTOS
        );

        for (String campo : CAMPOS_DE_COSTOS) {
            CamposJson.entero(costos, campo);
        }
    }

    /**
     * Comprueba la estructura del objeto de dificultades.
     * <p>
     * Exige una entrada por cada valor del enum Dificultad,
     * sin admitir dificultades adicionales.
     *
     * @param dificultades objeto JSON de dificultades.
     * @throws IllegalArgumentException si su estructura es inválida.
     */
    private void validarEstructuraDeDificultades(
            JsonObject dificultades
    ) {
        String[] nombres = Arrays.stream(Dificultad.values())
                .map(Enum::name)
                .toArray(String[]::new);

        CamposJson.exigirCamposExactos(
                dificultades,
                nombres
        );

        for (String nombre : nombres) {
            JsonObject valores =
                    CamposJson.objeto(dificultades, nombre);

            validarEstructuraDeDificultad(valores);
        }
    }

    /**
     * Comprueba los campos de una dificultad particular.
     * <p>
     * Los nombres esperados se obtienen de los componentes
     * del record ConfiguracionDeDificultad.
     *
     * @param configuracion objeto JSON de la dificultad.
     * @throws IllegalArgumentException si su estructura es inválida.
     */
    private void validarEstructuraDeDificultad(
            JsonObject configuracion
    ) {
        CamposJson.exigirCamposExactos(
                configuracion,
                CAMPOS_DE_DIFICULTAD
        );

        for (String campo : CAMPOS_DE_DIFICULTAD) {
            CamposJson.entero(configuracion, campo);
        }
    }

    // ================================================================================================================
    // VALIDACIÓN SEMÁNTICA
    // ================================================================================================================

    /**
     * Comprueba las restricciones semánticas de la configuración.
     * <p>
     * Exige energía inicial positiva, costos de terreno válidos
     * y parámetros de generación compatibles con las reglas
     * del juego.
     *
     * @param configuracion configuración que se validará.
     * @throws NullPointerException si la configuración es nula.
     * @throws IllegalStateException si alguna regla es incumplida.
     */
    public void validarSemantica(Configuracion configuracion) {
        Objects.requireNonNull(configuracion);

        if (configuracion.energiaInicial() <= 0) {
            throw new IllegalStateException(
                    "La energía inicial debe ser mayor que cero."
            );
        }

        validarValoresDeCostos(configuracion);

        for (Dificultad dificultad : Dificultad.values()) {
            ConfiguracionDeDificultad valores =
                    configuracion.dificultades().get(dificultad);

            if (valores == null) {
                throw new IllegalStateException(
                        "Falta la configuración de dificultad: "
                                + dificultad
                );
            }

            validarValoresDeDificultad(
                    dificultad,
                    valores
            );
        }
    }

    /**
     * Comprueba los costos energéticos configurados.
     *
     * @param configuracion configuración que contiene los costos.
     * @throws IllegalStateException si los costos son inválidos.
     */
    private void validarValoresDeCostos(
            Configuracion configuracion
    ) {
        for (String terreno : CAMPOS_DE_COSTOS) {
            Integer costo = configuracion.costos().get(terreno);

            if (costo == null) {
                throw new IllegalStateException(
                        "Falta el costo del terreno: " + terreno
                );
            }

            if (costo < 0) {
                throw new IllegalStateException(
                        "El costo del terreno " + terreno
                                + " no puede ser negativo."
                );
            }
        }

        if (configuracion.costos().size() != CAMPOS_DE_COSTOS.length) {
            throw new IllegalStateException(
                    "La configuración contiene terrenos no admitidos."
            );
        }
    }

    /**
     * Comprueba los parámetros de generación de una dificultad.
     * <p>
     * Exige cantidades positivas de tableros y pisos,
     * dimensiones mínimas, cantidades no negativas de
     * entidades y capacidad preliminar suficiente.
     * <p>
     * Esta comprobación de capacidad no garantiza que
     * el laberinto generado tenga suficientes celdas
     * transitables.
     *
     * @param dificultad dificultad cuyos parámetros se validarán.
     * @param configuracion parámetros correspondientes.
     * @throws IllegalStateException si algún parámetro es inválido.
     */
    private void validarValoresDeDificultad(
            Dificultad dificultad,
            ConfiguracionDeDificultad configuracion
    ) {
        int tableros = configuracion.tableros();
        int pisos = configuracion.pisos();
        int filas = configuracion.filas();
        int columnas = configuracion.columnas();
        int cofres = configuracion.cofres();
        int monstruos = configuracion.monstruos();

        if (tableros <= 0 || pisos <= 0) {
            throw new IllegalStateException(
                    "La dificultad " + dificultad
                            + " debe tener cantidades positivas "
                            + "de tableros y pisos."
            );
        }

        if (filas < DIMENSION_MINIMA
                || columnas < DIMENSION_MINIMA) {
            throw new IllegalStateException(
                    "Los planos de la dificultad " + dificultad
                            + " deben tener al menos "
                            + DIMENSION_MINIMA
                            + " filas y columnas."
            );
        }

        if (cofres < 0 || monstruos < 0) {
            throw new IllegalStateException(
                    "La dificultad " + dificultad
                            + " no admite cantidades negativas "
                            + "de cofres o monstruos."
            );
        }

        long capacidad = (long) filas * columnas;
        long entidadesNecesarias =
                (long) cofres + monstruos + 1;

        if (capacidad < entidadesNecesarias) {
            throw new IllegalStateException(
                    "Los planos de la dificultad " + dificultad
                            + " no tienen capacidad suficiente."
            );
        }
    }

    // ================================================================================================================
    // UTILIDADES DE REFLEXIÓN
    // ================================================================================================================

    /**
     * Obtiene los nombres de los componentes de un record.
     *
     * @param tipo clase del record.
     * @return nombres de sus componentes, en orden de declaración.
     * @throws NullPointerException si el tipo es nulo.
     */
    private static String[] nombresDeComponentes(Class<?> tipo) {
        Objects.requireNonNull(tipo);

        RecordComponent[] componentes =
                tipo.getRecordComponents();

        String[] nombres = new String[componentes.length];

        for (int i = 0; i < componentes.length; i++) {
            nombres[i] = componentes[i].getName();
        }

        return nombres;
    }
}
