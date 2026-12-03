package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.motores;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.Catalogo;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.sesion.Partida;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.persistencia.ExtractorDeEstados;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.persistencia.ReconstructorDeEstados;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.persistencia.estados.EstadoDePartida;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.persistencia.validacion.ValidadorDePartidaGuardada;

import com.google.gson.*;

import java.io.IOException;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Objects;

/**
 * Coordina el almacenamiento y la recuperación de partidas
 * mediante documentos JSON.
 * <p>
 * Delega la extracción del estado en {@link ExtractorDeEstados},
 * la validación en {@link ValidadorDePartidaGuardada}
 * y la reconstrucción en {@link ReconstructorDeEstados}.
 * <p>
 * Utiliza una versión explícita del formato de guardado
 * para rechazar documentos incompatibles.
 * <p>
 * Durante el guardado, escribe primero un archivo temporal
 * y después intenta sustituir el destino mediante
 * una operación atómica. Si el sistema de archivos
 * no admite dicha operación, utiliza un reemplazo convencional.
 * <p>
 * No ejecuta turnos, no genera nuevos laberintos
 * ni modifica deliberadamente la partida original.
 */
public final class MotorDePersistencia {

    private static final int VERSION = 1;

    private final Gson gson;
    private final Catalogo catalogo;
    private final ValidadorDePartidaGuardada validador;

    /**
     * Construye un motor de persistencia.
     * <p>
     * Conserva el catálogo, crea un validador
     * de partidas guardadas y configura un serializador
     * JSON con formato legible, interpretación estricta
     * y sin escape adicional de caracteres HTML.
     *
     * @param catalogo catálogo utilizado para validar
     *                 y reconstruir las entidades guardadas.
     * @throws NullPointerException si el catálogo es nulo.
     */
    public MotorDePersistencia(Catalogo catalogo) {
        this.catalogo = Objects.requireNonNull(catalogo);

        this.validador = new ValidadorDePartidaGuardada(catalogo);

        this.gson = new GsonBuilder()
                .setPrettyPrinting()
                .disableHtmlEscaping()
                .create();
    }

    /**
     * Guarda el estado actual de una partida en un archivo JSON.
     * <p>
     * Extrae una representación de la partida, valida
     * su estructura y construye un documento que contiene
     * la versión del formato y el estado serializado.
     * <p>
     * Escribe el documento en un archivo temporal
     * antes de intentar sustituir el archivo de destino.
     * La partida original no se modifica deliberadamente.
     *
     * @param destino ruta del archivo donde se guardará la partida.
     * @param partida partida cuyo estado se almacenará.
     * @throws NullPointerException si algún argumento es nulo.
     * @throws IllegalArgumentException si el estado extraído
     *         incumple alguna restricción de validación.
     * @throws IllegalStateException si el estado no puede
     *         representarse como una partida válida.
     * @throws UncheckedIOException si ocurre un error
     *         de escritura o de acceso al sistema de archivos.
     */
    public void guardar(Path destino, Partida partida) {
        Objects.requireNonNull(destino);
        Objects.requireNonNull(partida);

        EstadoDePartida estado = ExtractorDeEstados.desde(partida);

        validador.validar(estado);

        JsonObject documento = new JsonObject();

        documento.addProperty("version", VERSION);

        documento.add(
                "partida",
                gson.toJsonTree(estado)
        );

        escribirAtomico(destino, documento);
    }

    /**
     * Reconstruye una partida a partir de un archivo JSON.
     * <p>
     * Lee el documento, comprueba la compatibilidad de su versión
     * y verifica que contenga un estado de partida.
     * <p>
     * Deserializa el estado mediante Gson, convirtiendo los errores
     * de deserialización en excepciones de estado inválido.
     * Posteriormente, valida el estado obtenido y delega
     * la reconstrucción de la mazmorra, las entidades
     * y los demás componentes de la partida.
     * <p>
     * Conserva las excepciones de estado producidas durante
     * la validación o reconstrucción, y convierte los errores
     * de argumentos nulos o inválidos en excepciones de estado.
     * <p>
     * No modifica el archivo de origen ni ejecuta turnos.
     *
     * @param origen ruta del archivo de guardado que se leerá.
     * @return partida reconstruida a partir del estado almacenado.
     * @throws NullPointerException si la ruta es nula.
     * @throws UncheckedIOException si ocurre un error de lectura.
     * @throws IllegalStateException si el documento es inválido,
     *         su versión es incompatible, falla la deserialización
     *         o la partida no puede reconstruirse correctamente.
     */
    public Partida cargar(Path origen) {
        Objects.requireNonNull(origen);

        JsonObject documento = leerDocumento(origen);

        validarVersion(documento);

        JsonElement elemento = documento.get("partida");

        if (elemento == null || !elemento.isJsonObject()) {
            throw new IllegalStateException(
                    "El archivo no contiene una partida válida."
            );
        }

        EstadoDePartida estado;

        try {
            estado = gson.fromJson(
                    elemento,
                    EstadoDePartida.class
            );

        } catch (RuntimeException excepcion) {
            throw new IllegalStateException(
                    "No se pudo deserializar el estado de la partida.",
                    excepcion
            );
        }

        try {
            validador.validar(estado);
            return ReconstructorDeEstados.desde(estado, catalogo);

        } catch (IllegalArgumentException | NullPointerException excepcion) {
            throw new IllegalStateException(
                    "No se pudo reconstruir la partida guardada.",
                    excepcion
            );
        }
    }

    /**
     * Lee e interpreta un documento JSON desde un archivo.
     * <p>
     * Utiliza codificación UTF-8 y exige que el elemento
     * raíz del documento sea un objeto JSON.
     * Cierra automáticamente el lector al finalizar.
     *
     * @param origen ruta del archivo que se leerá.
     * @return objeto JSON correspondiente a la raíz del documento.
     * @throws UncheckedIOException si ocurre un error de lectura.
     * @throws IllegalStateException si el contenido no es JSON
     *         válido o su elemento raíz no es un objeto.
     */
    private JsonObject leerDocumento(Path origen) {
        try (Reader lector = Files.newBufferedReader(origen, StandardCharsets.UTF_8)) {

            JsonElement elemento = gson.fromJson(lector, JsonElement.class);

            if (elemento == null || !elemento.isJsonObject()) {
                throw new IllegalStateException(
                        "El documento raíz debe ser un objeto JSON."
                );
            }

            return elemento.getAsJsonObject();

        } catch (IOException excepcion) {
            throw new UncheckedIOException(
                    "No se pudo leer la partida: " + origen,
                    excepcion
            );

        } catch (JsonParseException excepcion) {
            throw new IllegalStateException(
                    "El archivo no contiene JSON válido.",
                    excepcion
            );
        }
    }

    /**
     * Comprueba la compatibilidad de la versión del documento.
     * <p>
     * Exige que el campo {@code version} exista,
     * sea una primitiva numérica y pueda interpretarse
     * como un entero compatible con la versión admitida.
     * <p>
     * No modifica el documento recibido.
     *
     * @param documento documento JSON cuya versión se comprobará.
     * @throws IllegalStateException si la versión está ausente,
     *         es inválida o no coincide con la versión admitida.
     */
    private void validarVersion(JsonObject documento) {
        JsonElement version = documento.get("version");

        if (version == null
                || !version.isJsonPrimitive()
                || !version.getAsJsonPrimitive().isNumber()) {
            throw new IllegalStateException(
                    "El archivo no tiene una versión válida."
            );
        }

        int encontrada;

        try {
            encontrada = version.getAsInt();
        } catch (NumberFormatException excepcion) {
            throw new IllegalStateException(
                    "La versión no es un entero válido.",
                    excepcion
            );
        }

        if (encontrada != VERSION) {
            throw new IllegalStateException(
                    "Versión de guardado incompatible: "
                            + encontrada
            );
        }
    }

    /**
     * Escribe un documento JSON y sustituye el archivo de destino.
     * <p>
     * Convierte la ruta en absoluta, crea los directorios
     * necesarios y genera un archivo temporal en el mismo
     * directorio del destino.
     * <p>
     * Escribe el documento utilizando UTF-8 y, una vez
     * finalizada la serialización, intenta realizar
     * un reemplazo atómico.
     * <p>
     * Si el sistema de archivos no admite movimientos
     * atómicos, realiza un reemplazo convencional.
     * Finalmente, intenta eliminar cualquier archivo
     * temporal que haya quedado pendiente.
     *
     * @param destino ruta del archivo que se escribirá.
     * @param documento documento JSON que se almacenará.
     * @throws UncheckedIOException si ocurre un error
     *         al crear directorios, escribir el documento
     *         o sustituir el archivo de destino.
     */
    private void escribirAtomico(Path destino, JsonObject documento) {

        Path absoluto = destino.toAbsolutePath().normalize();
        Path directorio = absoluto.getParent();
        Path temporal = null;

        if (directorio == null) {
            throw new IllegalArgumentException(
                    "La ruta de destino no identifica un archivo."
            );
        }

        try {
            Files.createDirectories(directorio);

            temporal = Files.createTempFile(
                    directorio,
                    ".partida-",
                    ".tmp"
            );

            try (Writer escritor = Files.newBufferedWriter(
                    temporal,
                    StandardCharsets.UTF_8
            )) {
                gson.toJson(documento, escritor);
            }

            try {
                Files.move(
                        temporal,
                        absoluto,
                        StandardCopyOption.ATOMIC_MOVE,
                        StandardCopyOption.REPLACE_EXISTING
                );

            } catch (AtomicMoveNotSupportedException excepcion) {
                Files.move(
                        temporal,
                        absoluto,
                        StandardCopyOption.REPLACE_EXISTING
                );
            }

        } catch (IOException excepcion) {
            throw new UncheckedIOException(
                    "No se pudo guardar la partida: "
                            + destino,
                    excepcion
            );

        } finally {
            if (temporal != null) {
                try {
                    Files.deleteIfExists(temporal);
                } catch (IOException _) {}
            }
        }
    }
}
