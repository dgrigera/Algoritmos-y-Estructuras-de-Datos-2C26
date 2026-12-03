package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.generacion.datos;

import com.google.gson.*;

public class JsonEntrada {
    private static final String CAMPO_VERSION = "version";
    private static final String CAMPO_DIFICULTAD = "dificultad";
    private static final String CAMPO_FILAS = "filas";
    private static final String CAMPO_COLUMNAS = "columnas";
    private static final String CAMPO_SEMILLA = "semilla";
    private static final String CAMPO_COFRES = "cofres";
    private static final String CAMPO_MONSTRUOS = "monstruos";
    private static final String CAMPO_CON_SALIDA = "conSalida";
    private static final String DIFICULTAD_FACIL = "FACIL";
    private static final String DIFICULTAD_MEDIO = "MEDIO";
    private static final String DIFICULTAD_DIFICIL = "DIFICIL";
    private static final String MENSAJE_JSON_ENTRADA_VACIO =
            "El JSON de entrada no puede ser nulo ni vacío.";
    private static final String MENSAJE_JSON_INVALIDO = "El JSON de entrada no es válido.";
    private static final String MENSAJE_JSON_DEBE_SER_OBJETO = "El JSON de entrada debe ser un objeto.";
    private static final String MENSAJE_JSON_VALORES_INVALIDOS =
            "El JSON de entrada tiene valores con formato inválido.";
    private static final String MENSAJE_CAMPO_VERSION_INVALIDA = "El campo 'version' debe ser 1.";
    private static final String MENSAJE_CAMPO_DIFICULTAD_TEXTO = "El campo 'dificultad' debe ser un texto.";
    private static final String MENSAJE_CAMPO_DIFICULTAD_INVALIDA =
            "El campo 'dificultad' debe ser FACIL, MEDIO o DIFICIL.";
    private static final String MENSAJE_CAMPO_FILAS_MINIMAS =
            "El campo 'filas' debe ser mayor o igual a 5.";
    private static final String MENSAJE_CAMPO_COLUMNAS_MINIMAS =
            "El campo 'columnas' debe ser mayor o igual a 5.";
    private static final String MENSAJE_CAMPO_SEMILLA_ENTERA =
            "El campo 'semilla' debe ser un número entero.";
    private static final String MENSAJE_CAMPO_SEMILLA_ENTERA_VALIDA =
            "El campo 'semilla' debe ser un número entero válido.";
    private static final String MENSAJE_CAMPO_COFRES_NO_NEGATIVO =
            "El campo 'cofres' debe ser mayor o igual a 0.";
    private static final String MENSAJE_CAMPO_MONSTRUOS_NO_NEGATIVO =
            "El campo 'monstruos' debe ser mayor o igual a 0.";
    private static final String MENSAJE_CAMPO_CON_SALIDA_BOOLEANO =
            "El campo 'conSalida' debe ser booleano.";
    private static final String FORMATO_CAMPO_ENTERO = "El campo '%s' debe ser un número entero.";
    private static final String FORMATO_CAMPO_ENTERO_VALIDO =
            "El campo '%s' debe ser un número entero válido.";
    private static final String FORMATO_CAMPO_OBLIGATORIO = "Falta el campo obligatorio '%s'.";

    private JsonElement elemento;
    private JsonObject objeto;

    public int version; // Debe ser 1
    public String dificultad; // enum FACIL MEDIO DIFICIL arbitrario de cantidad de lava y agua
    public int filas; // Debe ser mayor igual 5 representa el tamaño del tablero
    public int columnas; // Debe ser mayor igual 5 representa el tamaño del tablero
    public long semilla; // Semilla del random
    public int cofres; // Mayor o igual a 0, representa cantidad en este plano
    public int monstruos; // Mayor o igual a 0, representa cantidad en este plano
    public boolean conSalida; // Si debe incluir salida

    /** Constructor vacio que necesita Gson para deserializar. */
    public JsonEntrada() {}

    /** Crea una entrada leyendo y validando el JSON del pedido del
     *  generador: todos los campos deben estar presentes, con tipos y
     *  rangos correctos (version 1, dificultad FACIL/MEDIO/DIFICIL,
     *  filas y columnas >= 5, cofres y monstruos >= 0).
     *  Pre: parametrosJson es un objeto JSON valido.
     *  Post: la entrada queda cargada con los valores del JSON; si el texto
     *  no es un objeto valido o algun campo no cumple, interrumpe con
     *  excepcion. */
    public JsonEntrada(String parametrosJson) {
        elemento = validarJsonElement(parametrosJson);
        objeto = elemento.getAsJsonObject();
        try {
            new Gson().fromJson(objeto, JsonEntrada.class).copyTo(this);

        } catch (JsonParseException e) {
            throw new IllegalArgumentException(MENSAJE_JSON_VALORES_INVALIDOS, e);
        }

        validarVersion();
        validarDificultad();
        validarFilas();
        validarColumnas();
        validarSemilla();
        validarCofres();
        validarMonstruos();
        validarConSalida();
    }

    /** Copia los valores de esta entrada en la recibida.
     *  Pre: destino != null.
     *  Post: destino queda con los mismos valores que esta entrada. */
    private void copyTo(JsonEntrada destino) {
        destino.version = this.version;
        destino.dificultad = this.dificultad;
        destino.filas = this.filas;
        destino.columnas = this.columnas;
        destino.semilla = this.semilla;
        destino.cofres = this.cofres;
        destino.monstruos = this.monstruos;
        destino.conSalida = this.conSalida;
    }

    /** Valida que el texto sea un JSON no vacio y que sea un objeto.
     *  Pre: nada.
     *  Post: no modifica nada; devuelve el elemento JSON, o interrumpe con
     *  excepcion si el texto no cumple. */
    private JsonElement validarJsonElement(String parametrosJson) {
        if (parametrosJson == null || parametrosJson.isBlank()) {
            throw new IllegalArgumentException(MENSAJE_JSON_ENTRADA_VACIO);
        }

        JsonElement elemento;

        try {
            elemento = JsonParser.parseString(parametrosJson);

        } catch (JsonParseException e) {
            throw new IllegalArgumentException(MENSAJE_JSON_INVALIDO, e);
        }

        if (!elemento.isJsonObject()) {
            throw new IllegalArgumentException(MENSAJE_JSON_DEBE_SER_OBJETO);
        }

        return elemento;
    }

    /** Valida que version valga 1 y este presente. */
    private void validarVersion() {
        validarEnteroPresente(objeto, CAMPO_VERSION);

        if (this.version != 1) {
            throw new IllegalArgumentException(MENSAJE_CAMPO_VERSION_INVALIDA);
        }
    }

    /** Valida que dificultad sea FACIL, MEDIO o DIFICIL y este presente. */
    private void validarDificultad() {
        validarCampoPresente(objeto, CAMPO_DIFICULTAD);
        JsonElement valor = objeto.get(CAMPO_DIFICULTAD);

        if (!valor.isJsonPrimitive() || !valor.getAsJsonPrimitive().isString()) {
            throw new IllegalArgumentException(MENSAJE_CAMPO_DIFICULTAD_TEXTO);
        }

        if (!this.dificultad.equals(DIFICULTAD_FACIL)
                && !this.dificultad.equals(DIFICULTAD_MEDIO)
                && !this.dificultad.equals(DIFICULTAD_DIFICIL)) {
            throw new IllegalArgumentException(MENSAJE_CAMPO_DIFICULTAD_INVALIDA);
        }
    }

    /** Valida que filas valga 5 o mas y este presente. */
    private void validarFilas() {
        validarEnteroPresente(objeto, CAMPO_FILAS);

        if (this.filas < 5) {
            throw new IllegalArgumentException(MENSAJE_CAMPO_FILAS_MINIMAS);
        }
    }

    /** Valida que columnas valga 5 o mas y este presente. */
    private void validarColumnas() {
        validarEnteroPresente(objeto, CAMPO_COLUMNAS);

        if (this.columnas < 5) {
            throw new IllegalArgumentException(MENSAJE_CAMPO_COLUMNAS_MINIMAS);
        }
    }

    /** Valida que semilla sea un numero entero y este presente. */
    private void validarSemilla() {
        validarCampoPresente(objeto, CAMPO_SEMILLA);
        JsonElement elemento = objeto.get(CAMPO_SEMILLA);

        if (!elemento.isJsonPrimitive() || !elemento.getAsJsonPrimitive().isNumber()) {
            throw new IllegalArgumentException(MENSAJE_CAMPO_SEMILLA_ENTERA);
        }

        JsonPrimitive valor = elemento.getAsJsonPrimitive();

        try {
            valor.getAsBigDecimal().longValueExact();

        } catch (ArithmeticException | NumberFormatException e) {
            throw new IllegalArgumentException(MENSAJE_CAMPO_SEMILLA_ENTERA_VALIDA, e);
        }
    }

    /** Valida que cofres valga 0 o mas y este presente. */
    private void validarCofres() {
        validarEnteroPresente(objeto, CAMPO_COFRES);

        if (this.cofres < 0) {
            throw new IllegalArgumentException(MENSAJE_CAMPO_COFRES_NO_NEGATIVO);
        }
    }

    /** Valida que monstruos valga 0 o mas y este presente. */
    private void validarMonstruos() {
        validarEnteroPresente(objeto, CAMPO_MONSTRUOS);

        if (this.monstruos < 0) {
            throw new IllegalArgumentException(MENSAJE_CAMPO_MONSTRUOS_NO_NEGATIVO);
        }
    }

    /** Valida que conSalida sea un booleano y este presente. */
    private void validarConSalida() {
        validarCampoPresente(objeto, CAMPO_CON_SALIDA);
        JsonElement elemento = objeto.get(CAMPO_CON_SALIDA);

        if (!elemento.isJsonPrimitive() || !elemento.getAsJsonPrimitive().isBoolean()) {
            throw new IllegalArgumentException(MENSAJE_CAMPO_CON_SALIDA_BOOLEANO);
        }
    }

    /** Valida que el campo entero este presente, sea numero y no
     *  pierda precision al convertirse.
     *  Post: no modifica nada; interrumpe con excepcion si no cumple. */
    private void validarEnteroPresente(JsonObject objeto, String campo) {
        validarCampoPresente(objeto, campo);
        JsonElement elemento = objeto.get(campo);

        if (!elemento.isJsonPrimitive() || !elemento.getAsJsonPrimitive().isNumber()) {
            throw new IllegalArgumentException(String.format(FORMATO_CAMPO_ENTERO, campo));
        }

        JsonPrimitive valor = elemento.getAsJsonPrimitive();

        try {
            valor.getAsBigDecimal().intValueExact();

        } catch (ArithmeticException | NumberFormatException e) {
            throw new IllegalArgumentException(String.format(FORMATO_CAMPO_ENTERO_VALIDO, campo), e);
        }
    }

    /** Valida que el campo este presente en el objeto y no sea null.
     *  Post: no modifica nada; interrumpe con excepcion si no cumple. */
    private void validarCampoPresente(JsonObject objeto, String campo) {
        if (!objeto.has(campo) || objeto.get(campo).isJsonNull()) {
            throw new IllegalArgumentException(String.format(FORMATO_CAMPO_OBLIGATORIO, campo));
        }
    }
}
