package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.utilidades.json;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

/**
 * Proporciona operaciones para consultar y validar campos
 * de objetos JSON mediante Gson.
 * <p>
 * Centraliza las comprobaciones de existencia, nulidad,
 * tipos de datos y conversiones numéricas exactas.
 * <p>
 * Los métodos de lectura son estrictos: no convierten
 * cadenas en números, números en cadenas ni otros tipos
 * incompatibles con el valor solicitado.
 * <p>
 * Esta clase únicamente valida la representación JSON.
 * Las restricciones semánticas propias del dominio,
 * como dimensiones mínimas o cantidades permitidas,
 * corresponden a los validadores que la utilizan.
 * <p>
 * Todos sus métodos son estáticos y no modifican
 * los objetos JSON recibidos.
 */
public final class CamposJson {

    /** Impide la construcción de instancias. */
    private CamposJson() {
    }

    // ================================================================================================================
    // EXISTENCIA Y NULIDAD
    // ================================================================================================================

    /**
     * Obtiene un campo obligatorio de un objeto JSON.
     * <p>
     * Exige que la propiedad exista y que su valor
     * no sea {@code null}.
     *
     * @param objeto objeto JSON que contiene el campo.
     * @param campo nombre de la propiedad solicitada.
     * @return elemento JSON asociado al campo.
     * @throws NullPointerException si el objeto o el nombre
     *         del campo son nulos.
     * @throws IllegalArgumentException si el campo no existe
     *         o contiene un valor JSON nulo.
     */
    public static JsonElement exigir(
            JsonObject objeto,
            String campo
    ) {
        Objects.requireNonNull(objeto, "El objeto JSON es nulo.");
        Objects.requireNonNull(campo, "El nombre del campo es nulo.");

        JsonElement valor = objeto.get(campo);

        if (valor == null) {
            throw new IllegalArgumentException(
                    "Falta el campo obligatorio: " + campo
            );
        }

        if (valor.isJsonNull()) {
            throw new IllegalArgumentException(
                    "El campo " + campo + " no puede ser null."
            );
        }

        return valor;
    }

    /**
     * Obtiene un campo obligatorio que admite un valor JSON nulo.
     * <p>
     * A diferencia de {@link #exigir(JsonObject, String)},
     * permite que el campo contenga {@code JsonNull},
     * pero no que la propiedad esté ausente.
     *
     * @param objeto objeto JSON que contiene el campo.
     * @param campo nombre de la propiedad solicitada.
     * @return elemento asociado, que puede ser {@code JsonNull}.
     * @throws NullPointerException si el objeto o el nombre
     *         del campo son nulos.
     * @throws IllegalArgumentException si falta el campo.
     */
    public static JsonElement exigirPresente(
            JsonObject objeto,
            String campo
    ) {
        Objects.requireNonNull(objeto, "El objeto JSON es nulo.");
        Objects.requireNonNull(campo, "El nombre del campo es nulo.");

        JsonElement valor = objeto.get(campo);

        if (valor == null) {
            throw new IllegalArgumentException(
                    "Falta el campo obligatorio: " + campo
            );
        }

        return valor;
    }

    // ================================================================================================================
    // TIPOS NUMÉRICOS
    // ================================================================================================================

    /**
     * Obtiene un entero de 32 bits de un campo JSON.
     * <p>
     * Exige una primitiva numérica que pueda convertirse
     * exactamente a {@code int}, sin truncamientos,
     * fracciones ni desbordamientos.
     *
     * @param objeto objeto JSON que contiene el campo.
     * @param campo nombre del campo solicitado.
     * @return valor entero del campo.
     * @throws IllegalArgumentException si el campo falta,
     *         no es numérico o está fuera del rango de {@code int}.
     */
    public static int entero(
            JsonObject objeto,
            String campo
    ) {
        JsonPrimitive valor = exigirNumero(objeto, campo);

        try {
            return valor.getAsBigDecimal().intValueExact();
        } catch (ArithmeticException | NumberFormatException e) {
            throw new IllegalArgumentException(
                    "El campo " + campo
                            + " debe ser un entero válido de 32 bits.",
                    e
            );
        }
    }

    /**
     * Obtiene un entero de 64 bits de un campo JSON.
     * <p>
     * Exige una primitiva numérica que pueda convertirse
     * exactamente a {@code long}, sin truncamientos,
     * fracciones ni desbordamientos.
     *
     * @param objeto objeto JSON que contiene el campo.
     * @param campo nombre del campo solicitado.
     * @return valor entero largo del campo.
     * @throws IllegalArgumentException si el campo falta,
     *         no es numérico o está fuera del rango de {@code long}.
     */
    public static long largo(
            JsonObject objeto,
            String campo
    ) {
        JsonPrimitive valor = exigirNumero(objeto, campo);

        try {
            return valor.getAsBigDecimal().longValueExact();
        } catch (ArithmeticException | NumberFormatException e) {
            throw new IllegalArgumentException(
                    "El campo " + campo
                            + " debe ser un entero válido de 64 bits.",
                    e
            );
        }
    }

    /**
     * Obtiene un entero largo que admite {@code null}.
     * <p>
     * El campo debe existir. Si contiene un valor JSON nulo,
     * devuelve {@code null}; de lo contrario, exige
     * un entero representable exactamente mediante {@code long}.
     * <p>
     * Resulta útil para parámetros como semillas opcionales,
     * donde {@code null} tiene un significado explícito.
     *
     * @param objeto objeto JSON que contiene el campo.
     * @param campo nombre del campo solicitado.
     * @return valor {@code Long}, o {@code null} si el JSON
     *         contiene explícitamente un valor nulo.
     * @throws IllegalArgumentException si falta el campo
     *         o contiene un valor incompatible.
     */
    public static Long largoONulo(
            JsonObject objeto,
            String campo
    ) {
        JsonElement valor = exigirPresente(objeto, campo);

        return valor.isJsonNull()
                ? null
                : largo(objeto, campo);
    }

    /**
     * Obtiene un número decimal de doble precisión.
     * <p>
     * Exige una primitiva numérica y rechaza resultados
     * no finitos, como infinito o NaN.
     * <p>
     * A diferencia de las conversiones enteras, la conversión
     * a {@code double} puede introducir redondeo debido
     * a la representación de punto flotante.
     *
     * @param objeto objeto JSON que contiene el campo.
     * @param campo nombre del campo solicitado.
     * @return valor decimal finito.
     * @throws IllegalArgumentException si falta el campo,
     *         no es numérico o no puede representarse
     *         como un {@code double} finito.
     */
    public static double decimal(
            JsonObject objeto,
            String campo
    ) {
        JsonPrimitive valor = exigirNumero(objeto, campo);

        final double numero;

        try {
            numero = valor.getAsBigDecimal().doubleValue();
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "El campo " + campo
                            + " debe ser un número decimal válido.",
                    e
            );
        }

        if (!Double.isFinite(numero)) {
            throw new IllegalArgumentException(
                    "El campo " + campo
                            + " debe ser un número decimal finito."
            );
        }

        return numero;
    }

    /**
     * Obtiene una primitiva numérica obligatoria.
     * <p>
     * No admite cadenas que contengan dígitos,
     * booleanos, objetos ni arreglos.
     *
     * @param objeto objeto JSON que contiene el campo.
     * @param campo nombre del campo solicitado.
     * @return primitiva numérica correspondiente.
     * @throws IllegalArgumentException si el campo
     *         no contiene una primitiva numérica.
     */
    private static JsonPrimitive exigirNumero(
            JsonObject objeto,
            String campo
    ) {
        JsonElement valor = exigir(objeto, campo);

        if (!valor.isJsonPrimitive()
                || !valor.getAsJsonPrimitive().isNumber()) {
            throw new IllegalArgumentException(
                    "El campo " + campo
                            + " debe ser numérico."
            );
        }

        return valor.getAsJsonPrimitive();
    }

    // ================================================================================================================
    // TEXTO Y BOOLEANOS
    // ================================================================================================================

    /**
     * Obtiene una cadena de texto de un campo JSON.
     * <p>
     * Exige una primitiva de tipo cadena.
     * No convierte números ni booleanos en texto.
     * <p>
     * Admite cadenas vacías, ya que determinar si un texto
     * puede estar vacío corresponde a las reglas del dominio.
     *
     * @param objeto objeto JSON que contiene el campo.
     * @param campo nombre del campo solicitado.
     * @return cadena de texto asociada.
     * @throws IllegalArgumentException si falta el campo
     *         o su valor no es una cadena.
     */
    public static String texto(
            JsonObject objeto,
            String campo
    ) {
        JsonElement valor = exigir(objeto, campo);

        if (!valor.isJsonPrimitive()
                || !valor.getAsJsonPrimitive().isString()) {
            throw new IllegalArgumentException(
                    "El campo " + campo
                            + " debe ser una cadena de texto."
            );
        }

        return valor.getAsString();
    }

    /**
     * Obtiene un valor booleano de un campo JSON.
     * <p>
     * Exige una primitiva booleana real.
     * No interpreta cadenas como "true" o "false",
     * ni números como valores lógicos.
     *
     * @param objeto objeto JSON que contiene el campo.
     * @param campo nombre del campo solicitado.
     * @return valor booleano asociado.
     * @throws IllegalArgumentException si falta el campo
     *         o su valor no es booleano.
     */
    public static boolean booleano(
            JsonObject objeto,
            String campo
    ) {
        JsonElement valor = exigir(objeto, campo);

        if (!valor.isJsonPrimitive()
                || !valor.getAsJsonPrimitive().isBoolean()) {
            throw new IllegalArgumentException(
                    "El campo " + campo
                            + " debe ser booleano."
            );
        }

        return valor.getAsBoolean();
    }

    // ================================================================================================================
    // ESTRUCTURAS JSON
    // ================================================================================================================

    /**
     * Obtiene un objeto JSON anidado.
     * <p>
     * Exige que el campo exista y contenga
     * un objeto JSON, no un arreglo ni una primitiva.
     *
     * @param origen objeto JSON que contiene el campo.
     * @param campo nombre del campo solicitado.
     * @return objeto JSON asociado.
     * @throws IllegalArgumentException si falta el campo
     *         o no contiene un objeto JSON.
     */
    public static JsonObject objeto(
            JsonObject origen,
            String campo
    ) {
        JsonElement valor = exigir(origen, campo);

        if (!valor.isJsonObject()) {
            throw new IllegalArgumentException(
                    "El campo " + campo
                            + " debe ser un objeto JSON."
            );
        }

        return valor.getAsJsonObject();
    }

    /**
     * Obtiene un arreglo JSON anidado.
     * <p>
     * Exige que el campo exista y contenga
     * un arreglo JSON.
     * <p>
     * No valida el tipo de sus elementos.
     *
     * @param objeto objeto JSON que contiene el campo.
     * @param campo nombre del campo solicitado.
     * @return arreglo JSON asociado.
     * @throws IllegalArgumentException si falta el campo
     *         o no contiene un arreglo JSON.
     */
    public static JsonArray arreglo(
            JsonObject objeto,
            String campo
    ) {
        JsonElement valor = exigir(objeto, campo);

        if (!valor.isJsonArray()) {
            throw new IllegalArgumentException(
                    "El campo " + campo
                            + " debe ser un arreglo JSON."
            );
        }

        return valor.getAsJsonArray();
    }

    // ================================================================================================================
    // VALIDACIÓN DE CAMPOS
    // ================================================================================================================

    /**
     * Comprueba que un objeto JSON contenga exactamente
     * los campos especificados.
     * <p>
     * Rechaza tanto propiedades faltantes como adicionales.
     * No comprueba los tipos ni los valores de los campos.
     * <p>
     * La comparación no depende del orden de las propiedades
     * dentro del documento JSON.
     *
     * @param objeto objeto JSON que se comprobará.
     * @param campos nombres de los campos esperados.
     * @throws NullPointerException si el objeto, el arreglo
     *         de nombres o alguno de sus elementos es nulo.
     * @throws IllegalArgumentException si existen nombres
     *         duplicados o los campos reales no coinciden
     *         exactamente con los esperados.
     */
    public static void exigirCamposExactos(
            JsonObject objeto,
            String... campos
    ) {
        Objects.requireNonNull(objeto, "El objeto JSON es nulo.");
        Objects.requireNonNull(campos, "Los campos esperados son nulos.");

        for (String campo : campos) {
            Objects.requireNonNull(
                    campo,
                    "Un nombre de campo esperado es nulo."
            );
        }

        Set<String> esperados = new HashSet<>(
                Arrays.asList(campos)
        );

        if (esperados.size() != campos.length) {
            throw new IllegalArgumentException(
                    "Los nombres de campos esperados están duplicados."
            );
        }

        Set<String> reales = objeto.keySet();

        if (reales.equals(esperados)) {
            return;
        }

        Set<String> faltantes = new HashSet<>(esperados);
        faltantes.removeAll(reales);

        Set<String> adicionales = new HashSet<>(reales);
        adicionales.removeAll(esperados);

        throw new IllegalArgumentException(
                "Los campos del objeto JSON no coinciden. "
                        + "Faltantes: " + faltantes
                        + ". Adicionales: " + adicionales
        );
    }
}
