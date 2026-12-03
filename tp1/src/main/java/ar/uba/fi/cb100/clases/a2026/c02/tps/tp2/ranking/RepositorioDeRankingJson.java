package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.ranking;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.sesion.Dificultad;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.utilidades.json.CamposJson;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonParseException;
import com.google.gson.JsonSerializer;
import com.google.gson.reflect.TypeToken;

import java.io.IOException;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.io.Writer;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.format.DateTimeParseException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

/**
 * Almacena y recupera resultados de ranking
 * mediante un archivo JSON.
 * <p>
 * Utiliza Gson para serializar las entradas
 * y adaptadores específicos para representar
 * los valores de {@link LocalDateTime} como cadenas.
 * <p>
 * Durante la carga, comprueba la presencia
 * de los campos obligatorios de cada entrada.
 * Si el archivo no existe, devuelve un ranking vacío.
 * <p>
 * Durante el guardado, escribe primero un archivo temporal
 * y después intenta reemplazar el destino
 * mediante una operación atómica.
 * <p>
 * No calcula puntuaciones ni administra
 * las reglas de las partidas.
 */
public final class RepositorioDeRankingJson {

    private static final Type TIPO_LISTA =
            new TypeToken<List<EntradaDeRanking>>() {}
                    .getType();

    private final Path archivo;
    private final Gson gson;

    /**
     * Construye un repositorio asociado a un archivo JSON.
     * <p>
     * Conserva la ruta recibida y configura Gson
     * para producir documentos con formato legible.
     * <p>
     * Registra adaptadores de serialización
     * y deserialización para {@link LocalDateTime},
     * utilizando su representación textual ISO.
     * <p>
     * No crea ni abre el archivo durante la construcción.
     *
     * @param archivo ruta del archivo utilizado
     *         para almacenar el ranking.
     * @throws NullPointerException si la ruta es nula.
     */
    public RepositorioDeRankingJson(Path archivo) {
        this.archivo = Objects.requireNonNull(archivo);

        // Además, configura su interpretación del LocalDateTime.
        this.gson = new GsonBuilder()
                .setPrettyPrinting()
                .registerTypeAdapter(
                        LocalDateTime.class,
                        (JsonSerializer<LocalDateTime>)
                                (fecha, tipo, contexto) ->
                                        contexto.serialize(
                                                fecha.toString()
                                        )
                )
                .registerTypeAdapter(
                        LocalDateTime.class,
                        (JsonDeserializer<LocalDateTime>)
                                (json, tipo, contexto) ->
                                        LocalDateTime.parse(
                                                json.getAsString()
                                        )
                )
                .create();
    }

    /**
     * Guarda todos los resultados de un ranking en formato JSON.
     * <p>
     * Obtiene las entradas ordenadas por puntuación descendente,
     * crea los directorios necesarios y escribe el contenido
     * en un archivo temporal utilizando UTF-8.
     * <p>
     * Una vez completada la escritura, intenta reemplazar
     * el archivo de destino mediante un movimiento atómico.
     * Si el sistema de archivos no admite esa operación,
     * realiza un reemplazo convencional.
     * <p>
     * Finalmente, intenta eliminar el archivo temporal
     * si todavía existe.
     * No modifica el ranking recibido.
     *
     * @param ranking ranking cuyos resultados se almacenarán.
     * @throws NullPointerException si el ranking es nulo.
     * @throws UncheckedIOException si ocurre un error
     *         al crear directorios, escribir el documento
     *         o reemplazar el archivo de destino.
     */
    public void guardar(Ranking ranking) {
        Objects.requireNonNull(ranking);

        Path destino = archivo.toAbsolutePath();
        Path directorio = destino.getParent();
        Path temporal = null;

        try {
            Files.createDirectories(directorio);

            temporal = Files.createTempFile(
                    directorio,
                    ".ranking-",
                    ".tmp"
            );

            try (Writer escritor = Files.newBufferedWriter(
                    temporal,
                    StandardCharsets.UTF_8
            )) {
                gson.toJson(
                        ranking.resultados(),
                        TIPO_LISTA,
                        escritor
                );
            }

            try {
                Files.move(
                        temporal,
                        destino,
                        StandardCopyOption.ATOMIC_MOVE,
                        StandardCopyOption.REPLACE_EXISTING
                );
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(
                        temporal,
                        destino,
                        StandardCopyOption.REPLACE_EXISTING
                );
            }

        } catch (IOException e) {
            throw new UncheckedIOException(
                    "No se pudo escribir el ranking.", e
            );

        } finally {
            if (temporal != null) {
                try {
                    Files.deleteIfExists(temporal);
                } catch (IOException _) {}
            }
        }
    }

    /**
     * Carga los resultados almacenados en el archivo JSON.
     * <p>
     * Si el archivo no existe, devuelve un ranking vacío.
     * En caso contrario, interpreta su contenido utilizando
     * codificación UTF-8 y exige que el documento contenga
     * un arreglo de entradas de ranking.
     * <p>
     * Comprueba la presencia, cantidad y tipos de los campos
     * de cada entrada, rechazando propiedades faltantes
     * o adicionales, puntuaciones no representables mediante
     * un entero largo, dificultades desconocidas y fechas
     * con formato inválido.
     * <p>
     * Reconstruye cada entrada y la incorpora a un nuevo
     * ranking, que queda ordenado por puntuación descendente.
     * Conserva el orden relativo de los resultados empatados
     * según su aparición en el documento.
     * <p>
     * No modifica el archivo original ni ignora los documentos
     * corruptos. Si alguna entrada es inválida, interrumpe
     * la carga sin devolver un ranking parcialmente reconstruido.
     *
     * @return ranking reconstruido a partir del archivo,
     *         o vacío si el archivo no existe.
     * @throws IllegalStateException si el documento JSON
     *         o alguna de sus entradas es inválida.
     * @throws UncheckedIOException si ocurre un error
     *         de entrada o salida propagado como IOException.
     */
    public Ranking cargar() {
        Ranking ranking = new Ranking();

        if (Files.notExists(archivo)) {
            return ranking;
        }

        try (Reader lector = Files.newBufferedReader(
                archivo,
                StandardCharsets.UTF_8
        )) {
            JsonElement documento = JsonParser.parseReader(lector);

            if (!documento.isJsonArray()) {
                throw new IllegalStateException(
                        "El ranking debe contener un arreglo JSON."
                );
            }

            for (JsonElement elemento : documento.getAsJsonArray()) {
                ranking.registrar(leerEntrada(elemento));
            }

            return ranking;

        } catch (IOException e) {
            throw new UncheckedIOException(
                    "No se pudo leer el ranking.",
                    e
            );
        } catch (JsonParseException
                 | IllegalArgumentException
                 | DateTimeParseException e) {
            throw new IllegalStateException(
                    "El ranking contiene datos inválidos.",
                    e
            );
        }
    }

    /**
     * Interpreta y reconstruye una entrada individual
     * del ranking a partir de su representación JSON.
     * <p>
     * Exige un objeto JSON que contenga exactamente los
     * campos correspondientes al nombre del jugador,
     * la puntuación, la dificultad y la fecha de finalización.
     * <p>
     * Utiliza CamposJson para comprobar los tipos de datos
     * y realizar conversiones numéricas exactas.
     * Interpreta la dificultad mediante su enumerado
     * y la fecha mediante su representación textual ISO.
     * <p>
     * Las restricciones propias de la entrada se comprueban
     * durante la construcción de EntradaDeRanking.
     * No modifica el elemento JSON recibido.
     *
     * @param elemento representación JSON de la entrada.
     * @return entrada de ranking reconstruida.
     * @throws IllegalArgumentException si la estructura,
     *         los campos o la dificultad son inválidos,
     *         o si el nombre está vacío.
     * @throws DateTimeParseException si la fecha no puede
     *         interpretarse como un LocalDateTime.
     */
    private EntradaDeRanking leerEntrada(JsonElement elemento) {
        if (!elemento.isJsonObject()) {
            throw new IllegalArgumentException(
                    "La entrada del ranking debe ser un objeto JSON."
            );
        }

        JsonObject json = elemento.getAsJsonObject();

        CamposJson.exigirCamposExactos(
                json,
                "nombre",
                "puntaje",
                "dificultad",
                "fecha"
        );

        return new EntradaDeRanking(
                CamposJson.texto(json, "nombre"),
                CamposJson.largo(json, "puntaje"),
                Dificultad.valueOf(
                        CamposJson.texto(json, "dificultad")
                ),
                LocalDateTime.parse(
                        CamposJson.texto(json, "fecha")
                )
        );
    }
}
