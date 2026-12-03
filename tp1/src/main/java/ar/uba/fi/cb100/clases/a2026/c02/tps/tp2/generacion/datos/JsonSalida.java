package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.generacion.datos;

import com.google.gson.*;

public class JsonSalida {
    private static final String MENSAJE_JSON_ENTRADA_VACIO =
            "El JSON de salida no puede ser nulo ni vacío.";
    private static final String MENSAJE_JSON_INVALIDO = "El JSON de salida no es válido.";
    private static final String MENSAJE_JSON_DEBE_SER_OBJETO = "El JSON de salida debe ser un objeto.";
    private static final String MENSAJE_JSON_VALORES_INVALIDOS =
            "El JSON de salida tiene valores con formato inválido.";

    public int version;
    public String generador;
    public JsonEntrada parametros;
    public Coordenada entrada;
    public Coordenada salida;
    public String[] plano;

    /** Constructor vacio que necesita Gson para deserializar. */
    public JsonSalida() {}

    /** Crea una salida vacia con los datos de contexto del generador.
     *  Post: la salida queda lista para completarle entrada, salida y
     *  plano. */
    public JsonSalida(int version, String generador, JsonEntrada parametros) {
        this.version = version;
        this.generador = generador;
        this.parametros = parametros;
    }

    /** Crea una salida parseando el texto JSON producido por el generador.
     *  Pre: salidaJson es un objeto JSON valido.
     *  Post: la salida queda cargada con los valores del JSON; si el texto
     *  no cumple, interrumpe con excepcion. */
    public JsonSalida(String salidaJson) {
        JsonElement elemento = validarJsonElement(salidaJson);
        JsonObject objeto = elemento.getAsJsonObject();
        try {
            new Gson().fromJson(objeto, JsonSalida.class).copyTo(this);

        } catch (JsonParseException e) {
            throw new IllegalArgumentException(MENSAJE_JSON_VALORES_INVALIDOS, e);
        }
    }

    /** Copia los valores de esta salida en la recibida.
     *  Pre: destino != null.
     *  Post: destino queda con los mismos valores que esta salida. */
    private void copyTo(JsonSalida destino) {
        destino.version = this.version;
        destino.generador = this.generador;
        destino.parametros = this.parametros;
        destino.entrada = this.entrada;
        destino.salida = this.salida;
        destino.plano = this.plano;
    }

    /** Valida que el texto sea un JSON no vacio y que sea un objeto.
     *  Pre: nada.
     *  Post: no modifica nada; devuelve el elemento JSON, o interrumpe con
     *  excepcion si el texto no cumple. */
    private JsonElement validarJsonElement(String salidaJson) {
        if (salidaJson == null || salidaJson.isBlank()) {
            throw new IllegalArgumentException(MENSAJE_JSON_ENTRADA_VACIO);
        }

        JsonElement elemento;

        try {
            elemento = JsonParser.parseString(salidaJson);

        } catch (JsonParseException e) {
            throw new IllegalArgumentException(MENSAJE_JSON_INVALIDO, e);
        }

        if (!elemento.isJsonObject()) {
            throw new IllegalArgumentException(MENSAJE_JSON_DEBE_SER_OBJETO);
        }

        return elemento;
    }

    @Override
    public String toString() {
        return new Gson().toJson(this);
    }
}
