package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.generacion;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.generacion.datos.Coordenada;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.generacion.datos.JsonEntrada;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.generacion.datos.JsonSalida;

/*
 * test del intercambio (semana 7 del enunciado): recibimos el generador
 * ajeno GeneradorVitaliciosDeClaude con tres JSON de ejemplo, uno por
 * dificultad. este test valida que nuestro juego los puede usar tal cual:
 * Gson los parsea, los metadatos son coherentes y el plano cumple las once
 * reglas del validador. si una regla falla, la excepcion nombra cual.
 */
class ValidadorDePlanoAjenoTest {

    private static final String CARPETA_EJEMPLOS = "ejemplos";

    private final Validador validador = new Validador();

    @Test
    void elPlanoFacilDelGeneradorAjenoPasaElValidador() throws IOException {
        validarPlanoAjeno("FACIL");
    }

    @Test
    void elPlanoMedioDelGeneradorAjenoPasaElValidador() throws IOException {
        validarPlanoAjeno("MEDIO");
    }

    @Test
    void elPlanoDificilDelGeneradorAjenoPasaElValidador() throws IOException {
        validarPlanoAjeno("DIFICIL");
    }

    /** Lee el JSON de ejemplo del generador ajeno, lo parsea con Gson y
     *  valida sus metadatos y sus once reglas.
     *  Pre: la carpeta ejemplos contiene generador-ajeno-DIFICULTAD.json.
     *  Post: si algo falla, interrumpe el test con el detalle de lo invalido. */
    private void validarPlanoAjeno(String dificultad) throws IOException {
        String texto = leerEjemplo(dificultad);

        JsonSalida salida = assertDoesNotThrow(() -> new JsonSalida(texto),
                "Gson del juego no pudo leer el JSON del generador ajeno: " + dificultad);

        assertEquals(1, salida.version, "la version del JSON ajeno debe ser 1");
        assertFalse(salida.generador == null || salida.generador.isBlank(),
                "el JSON ajeno no nombra su generador");
        assertTrue(salida.parametros != null,
                "el JSON ajeno no trae sus parametros");

        String[] plano = salida.plano;
        assertEquals(salida.parametros.filas, plano.length,
                "el plano ajeno tiene otra cantidad de filas que la pedida");
        for (String fila : plano) {
            assertEquals(salida.parametros.columnas, fila.length(),
                    "el plano ajeno tiene filas de otro largo que el pedido");
        }
        assertTrue(coincideConSimbolo(plano, salida.entrada, 'E'),
                "la coordenada de entrada del JSON ajeno no cae sobre E");
        assertTrue(salida.salida == null || coincideConSimbolo(plano, salida.salida, 'S'),
                "la coordenada de salida del JSON ajeno no cae sobre S");

        assertTrue(validador.validar(salida),
                "el plano ajeno " + dificultad + " no cumple las once reglas");
    }

    /** Lee el texto de un JSON de ejemplo del generador ajeno.
     *  Pre: nada.
     *  Post: devuelve el contenido del archivo, o interrumpe si falta. */
    private String leerEjemplo(String dificultad) throws IOException {
        Path archivo = Path.of(CARPETA_EJEMPLOS, "generador-ajeno-" + dificultad + ".json");

        return assertDoesNotThrow(() -> Files.readString(archivo),
                "falta el ejemplo del generador ajeno: " + archivo);
    }

    /** Indica si la coordenada cae dentro del plano y coincide con su simbolo.
     *  Pre: nada.
     *  Post: no modifica nada. */
    private static boolean coincideConSimbolo(String[] plano, Coordenada coordenada, char simbolo) {
        if (coordenada == null) {
            return false;
        }
        boolean enRango = coordenada.fila >= 1
                && coordenada.fila <= plano.length
                && coordenada.columna >= 1
                && coordenada.columna <= plano[coordenada.fila - 1].length();

        return enRango && plano[coordenada.fila - 1].charAt(coordenada.columna - 1) == simbolo;
    }
}
