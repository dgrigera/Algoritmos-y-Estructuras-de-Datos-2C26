package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.configuracion;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.configuracion.validacion.ValidadorDeConfiguracion;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonParseException;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;

/**
 * Lee y valida la configuración inicial del juego
 * desde un recurso JSON de la aplicación.
 * <p>
 * Comprueba la estructura del documento, lo convierte
 * al modelo de configuración y valida sus valores.
 */
public final class LectorDeConfiguracionJson {

    private final ValidadorDeConfiguracion validador =
            new ValidadorDeConfiguracion();

    private final Gson gson = new Gson();

    /**
     * Carga y valida la configuración inicial del juego.
     *
     * @return configuración inicial cargada y validada.
     * @throws IllegalStateException si el recurso no existe
     *         o la configuración es inválida.
     * @throws UncheckedIOException si ocurre un error
     *         de lectura.
     */
    public Configuracion cargar() {

        try (InputStream entrada = getClass()
                .getResourceAsStream("/configuracion.json")) {

            if (entrada == null) {
                throw new IllegalStateException(
                        "No se encontró configuracion.json."
                );
            }

            try (InputStreamReader lector =
                         new InputStreamReader(
                                 entrada,
                                 StandardCharsets.UTF_8
                         )) {

                JsonElement elemento = JsonParser.parseReader(lector);

                if (!elemento.isJsonObject()) {
                    throw new IllegalStateException(
                            "La configuración debe contener un objeto JSON."
                    );
                }

                JsonObject json = elemento.getAsJsonObject();

                validador.validarEstructura(json);

                Configuracion configuracion = gson.fromJson(
                        json,
                        Configuracion.class
                );

                validador.validarSemantica(configuracion);

                return configuracion;
            }

        } catch (IOException e) {
            throw new UncheckedIOException(
                    "No se pudo leer configuracion.json.",
                    e
            );
        } catch (JsonParseException e) {
            throw new IllegalStateException(
                    "El documento de configuración es inválido.",
                    e
            );
        }
    }
}
