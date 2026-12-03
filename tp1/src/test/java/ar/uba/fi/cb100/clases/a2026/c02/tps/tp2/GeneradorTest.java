package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.generacion.Generador;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.generacion.datos.JsonSalida;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.generacion.Validador;
import org.junit.jupiter.api.Test;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

class GeneradorTest {
    private static final String JSON_VALIDO = """
            {
              "version": 1,
              "dificultad": "FACIL",
              "filas": 8,
              "columnas": 9,
              "semilla": 12345,
              "cofres": 2,
              "monstruos": 3,
              "conSalida": true
            }
            """;
    private static final String[] CAMPOS_OBLIGATORIOS = {
            "version", "dificultad", "filas", "columnas",
            "semilla", "cofres", "monstruos", "conSalida"
    };

    private final Generador generador = new Generador();
    private final Validador validador = new Validador();

    @Test
    void generaUnPlanoDelTamanoSolicitadoConBordesCerrados() {
        JsonObject salida = salidaDe(generador.generar(JSON_VALIDO));
        JsonArray plano = salida.getAsJsonArray("plano");

        assertEquals(1, salida.get("version").getAsInt());
        assertEquals("Equipo AAA", salida.get("generador").getAsString());
        assertEquals(8, plano.size());
        assertEquals(2, salida.getAsJsonObject("parametros").get("cofres").getAsInt());
        assertEquals(3, salida.getAsJsonObject("parametros").get("monstruos").getAsInt());
        assertEquals(2, contarSimbolo(plano, 'C'));
        assertEquals(3, contarSimbolo(plano, 'M'));
        assertEquals('E', simboloEn(plano, salida.getAsJsonObject("entrada")));
        assertEquals('S', simboloEn(plano, salida.getAsJsonObject("salida")));
        assertMonstruosLejosDeEntrada(plano, salida.getAsJsonObject("entrada"));
        assertSalidaEsLaCeldaMasLejana(plano, salida);
        assertPlanoConexo(plano, salida.getAsJsonObject("entrada"));
        assertTieneCiclo(plano);

        for (int fila = 0; fila < plano.size(); fila++) {
            String linea = plano.get(fila).getAsString();
            assertEquals(9, linea.length());
            assertEquals('#', linea.charAt(0));
            assertEquals('#', linea.charAt(linea.length() - 1));
            if (fila == 0 || fila == plano.size() - 1) {
                assertTrue(linea.chars().allMatch(simbolo -> simbolo == '#'));
            }
        }
        assertTrue(plano.toString().contains("."));
        imprimirPlano(plano);
    }

    @Test
    void mismaSemillaProduceElMismoPlano() {
        assertEquals(generador.generar(JSON_VALIDO), generador.generar(JSON_VALIDO));
    }

    @Test
    void planoGeneradoCumpleLasReglasDelValidador() {
        JsonSalida salida = new Gson().fromJson(
                generador.generar(JSON_VALIDO), JsonSalida.class);

        assertTrue(validador.validar(salida));
    }

    @Test
    void generaTableroConDimensionesMinimasYConSalidaDesactivada() {
        JsonObject parametros = parametrosCon("filas", JsonParser.parseString("5"));
        parametros.addProperty("columnas", 5);
        parametros.addProperty("conSalida", false);
        parametros.addProperty("monstruos", 0);
        JsonObject salida = salidaDe(generador.generar(parametros.toString()));
        JsonArray plano = salida.getAsJsonArray("plano");

        assertEquals(5, plano.size());
        assertEquals(5, plano.get(0).getAsString().length());
        assertFalse(salida.getAsJsonObject("parametros").get("conSalida").getAsBoolean());
        assertEquals(0, contarSimbolo(plano, 'S'));
        assertFalse(salida.has("salida"));
    }

    @Test
    void rechazaMonstruosSiNoHaySuficientesCeldasLejanasDeLaEntrada() {
        JsonObject parametros = parametrosCon("filas", JsonParser.parseString("5"));
        parametros.addProperty("columnas", 5);
        parametros.addProperty("monstruos", 4);
        parametros.addProperty("conSalida", false);
        parametros.addProperty("cofres", 0);

        assertThrows(IllegalArgumentException.class, () -> generador.generar(parametros.toString()));
    }

    @Test
    void aceptaCadaDificultadPermitida() {
        for (String dificultad : new String[]{"FACIL", "MEDIO", "DIFICIL"}) {
            JsonObject parametros = parametrosCon("dificultad", JsonParser.parseString("\"" + dificultad + "\""));
            JsonObject salida = salidaDe(generador.generar(parametros.toString()));

            assertEquals(dificultad, salida.getAsJsonObject("parametros").get("dificultad").getAsString());
        }
    }

    @Test
    void aumentaLaDecoracionAlSubirLaDificultad() {
        // en un plano chico el tope del 25% de terreno hostil (regla R10)
        // aplana la diferencia entre MEDIO y DIFICIL: la monotonia se
        // verifica sobre el total de agua + lava en el plano grande de
        // FACIL (25x40), donde la dificultad pide menos que el tope
        int hostilFacil = totalHostil(planoGrandeConDificultad("FACIL"));
        int hostilMedio = totalHostil(planoGrandeConDificultad("MEDIO"));
        int hostilDificil = totalHostil(planoGrandeConDificultad("DIFICIL"));

        assertTrue(hostilFacil < hostilMedio);
        assertTrue(hostilMedio < hostilDificil);
    }

    @Test
    void rechazaJsonNuloVacioMalformadoYNoObjeto() {
        assertEntradaInvalida(null);
        assertEntradaInvalida("");
        assertEntradaInvalida("   ");
        assertEntradaInvalida("{");
        assertEntradaInvalida("null");
        assertEntradaInvalida("[]");
        assertEntradaInvalida("\"texto\"");
    }

    @Test
    void rechazaCadaCampoObligatorioAusente() {
        for (String campo : CAMPOS_OBLIGATORIOS) {
            JsonObject parametros = JsonParser.parseString(JSON_VALIDO).getAsJsonObject();
            parametros.remove(campo);

            assertEntradaInvalida(parametros.toString());
        }
    }

    @Test
    void rechazaTiposDeDatosIncompatibles() {
        assertEntradaInvalida(parametrosCon("version", JsonParser.parseString("\"uno\"")).toString());
        assertEntradaInvalida(parametrosCon("dificultad", JsonParser.parseString("3")).toString());
        assertEntradaInvalida(parametrosCon("filas", JsonParser.parseString("\"ocho\"")).toString());
        assertEntradaInvalida(parametrosCon("filas", JsonParser.parseString("\"8\"")).toString());
        assertEntradaInvalida(parametrosCon("columnas", JsonParser.parseString("8.5")).toString());
        assertEntradaInvalida(parametrosCon("semilla", JsonParser.parseString("\"abc\"")).toString());
        assertEntradaInvalida(parametrosCon("cofres", JsonParser.parseString("\"dos\"")).toString());
        assertEntradaInvalida(parametrosCon("monstruos", JsonParser.parseString("1.5")).toString());
        assertEntradaInvalida(parametrosCon("conSalida", JsonParser.parseString("\"true\"")).toString());
    }

    @Test
    void rechazaValoresFueraDeLasReglas() {
        assertEntradaInvalida(parametrosCon("version", JsonParser.parseString("2")).toString());
        assertEntradaInvalida(parametrosCon("dificultad", JsonParser.parseString("\"facil\"")).toString());
        assertEntradaInvalida(parametrosCon("filas", JsonParser.parseString("4")).toString());
        assertEntradaInvalida(parametrosCon("columnas", JsonParser.parseString("4")).toString());
        assertEntradaInvalida(parametrosCon("semilla", JsonParser.parseString("1.5")).toString());
        assertEntradaInvalida(parametrosCon("cofres", JsonParser.parseString("-1")).toString());
        assertEntradaInvalida(parametrosCon("monstruos", JsonParser.parseString("-1")).toString());
    }

    @Test
    void rechazaCamposObligatoriosConValorNulo() {
        for (String campo : CAMPOS_OBLIGATORIOS) {
            JsonObject parametros = parametrosCon(campo, JsonParser.parseString("null"));

            assertEntradaInvalida(parametros.toString());
        }
    }

    @Test
    void rechazaSemillaQueNoCabeEnLong() {
        assertEntradaInvalida(parametrosCon("semilla", JsonParser.parseString("9223372036854775808")).toString());
    }

    private void assertEntradaInvalida(String json) {
        assertThrows(IllegalArgumentException.class, () -> generador.generar(json));
    }

    private JsonObject parametrosCon(String campo, JsonElement valor) {
        JsonObject parametros = JsonParser.parseString(JSON_VALIDO).getAsJsonObject();
        parametros.add(campo, valor);
        return parametros;
    }

    private JsonObject salidaDe(String json) {
        JsonObject salida = JsonParser.parseString(json).getAsJsonObject();
        assertNotNull(salida.get("plano"));
        return salida;
    }

    private void imprimirPlano(JsonArray plano) {
        System.out.println("Plano generado:");
        for (JsonElement fila : plano) {
            System.out.println(fila.getAsString());
        }
    }

    private int contarSimbolo(JsonArray plano, char simbolo) {
        int total = 0;
        for (JsonElement fila : plano) {
            total += (int) fila.getAsString().chars().filter(caracter -> caracter == simbolo).count();
        }
        return total;
    }

    private JsonArray planoConDificultad(String dificultad) {
        JsonObject parametros = parametrosCon("filas", JsonParser.parseString("15"));
        parametros.addProperty("columnas", 15);
        parametros.addProperty("dificultad", dificultad);
        parametros.addProperty("cofres", 0);
        parametros.addProperty("monstruos", 0);
        return salidaDe(generador.generar(parametros.toString())).getAsJsonArray("plano");
    }

    /** plano del tamaño de la dificultad FACIL (25x40), sin cofres ni
     *  monstruos, para comparar la decoracion entre dificultades sin que el
     *  tope del terreno hostil la aplane */
    private JsonArray planoGrandeConDificultad(String dificultad) {
        JsonObject parametros = parametrosCon("filas", JsonParser.parseString("25"));
        parametros.addProperty("columnas", 40);
        parametros.addProperty("dificultad", dificultad);
        parametros.addProperty("cofres", 0);
        parametros.addProperty("monstruos", 0);
        return salidaDe(generador.generar(parametros.toString())).getAsJsonArray("plano");
    }

    /** @return cuantas celdas de agua y lava hay en el plano */
    private int totalHostil(JsonArray plano) {
        return contarSimbolo(plano, '~') + contarSimbolo(plano, '^');
    }

    private char simboloEn(JsonArray plano, JsonObject coordenada) {
        return plano.get(coordenada.get("fila").getAsInt() - 1).getAsString()
                .charAt(coordenada.get("columna").getAsInt() - 1);
    }

    private void assertMonstruosLejosDeEntrada(JsonArray plano, JsonObject entrada) {
        int filaEntrada = entrada.get("fila").getAsInt();
        int columnaEntrada = entrada.get("columna").getAsInt();
        for (int fila = 0; fila < plano.size(); fila++) {
            String linea = plano.get(fila).getAsString();
            for (int columna = 0; columna < linea.length(); columna++) {
                if (linea.charAt(columna) == 'M') {
                    int distancia = Math.abs(fila + 1 - filaEntrada) + Math.abs(columna + 1 - columnaEntrada);
                    assertTrue(distancia >= 3);
                }
            }
        }
    }

    private void assertSalidaEsLaCeldaMasLejana(JsonArray plano, JsonObject salida) {
        JsonObject entrada = salida.getAsJsonObject("entrada");
        JsonObject destino = salida.getAsJsonObject("salida");
        int[][] distancias = distanciasDesde(plano, entrada.get("fila").getAsInt(), entrada.get("columna").getAsInt());
        int mayorDistancia = Arrays.stream(distancias).flatMapToInt(Arrays::stream).max().orElseThrow();
        int distanciaSalida = distancias[destino.get("fila").getAsInt() - 1][destino.get("columna").getAsInt() - 1];

        assertEquals(mayorDistancia, distanciaSalida);
    }

    private void assertPlanoConexo(JsonArray plano, JsonObject entrada) {
        int[][] distancias = distanciasDesde(plano, entrada.get("fila").getAsInt(), entrada.get("columna").getAsInt());
        for (int fila = 0; fila < plano.size(); fila++) {
            String linea = plano.get(fila).getAsString();
            for (int columna = 0; columna < linea.length(); columna++) {
                if (linea.charAt(columna) != '#') {
                    assertTrue(distancias[fila][columna] >= 0);
                }
            }
        }
    }

    private void assertTieneCiclo(JsonArray plano) {
        int celdasTransitables = contarCeldasTransitables(plano);
        int conexiones = contarConexiones(plano);

        assertTrue(conexiones >= celdasTransitables);
    }

    private int contarCeldasTransitables(JsonArray plano) {
        int total = 0;
        for (JsonElement fila : plano) {
            total += (int) fila.getAsString().chars().filter(caracter -> caracter != '#').count();
        }
        return total;
    }

    private int contarConexiones(JsonArray plano) {
        int conexiones = 0;
        for (int fila = 0; fila < plano.size(); fila++) {
            for (int columna = 0; columna < plano.get(fila).getAsString().length(); columna++) {
                if (plano.get(fila).getAsString().charAt(columna) == '#') {
                    continue;
                }
                conexiones += esTransitable(plano, fila + 1, columna) ? 1 : 0;
                conexiones += esTransitable(plano, fila, columna + 1) ? 1 : 0;
            }
        }
        return conexiones;
    }

    private boolean esTransitable(JsonArray plano, int fila, int columna) {
        return fila < plano.size() && columna < plano.get(fila).getAsString().length()
                && plano.get(fila).getAsString().charAt(columna) != '#';
    }

    private int[][] distanciasDesde(JsonArray plano, int filaInicial, int columnaInicial) {
        int filas = plano.size();
        int columnas = plano.get(0).getAsString().length();
        int[][] distancias = new int[filas][columnas];
        for (int[] fila : distancias) {
            Arrays.fill(fila, -1);
        }
        Deque<int[]> pendientes = new ArrayDeque<>();
        pendientes.add(new int[]{filaInicial - 1, columnaInicial - 1});
        distancias[filaInicial - 1][columnaInicial - 1] = 0;
        int[][] direcciones = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};
        while (!pendientes.isEmpty()) {
            int[] actual = pendientes.remove();
            agregarVecinasAlBfs(plano, distancias, pendientes, direcciones, actual);
        }
        return distancias;
    }

    private void agregarVecinasAlBfs(
            JsonArray plano, int[][] distancias, Deque<int[]> pendientes, int[][] direcciones, int[] actual) {
        for (int[] direccion : direcciones) {
            int fila = actual[0] + direccion[0];
            int columna = actual[1] + direccion[1];
            if (fila >= 0 && fila < distancias.length && columna >= 0 && columna < distancias[0].length
                    && distancias[fila][columna] == -1
                    && plano.get(fila).getAsString().charAt(columna) != '#') {
                distancias[fila][columna] = distancias[actual[0]][actual[1]] + 1;
                pendientes.add(new int[]{fila, columna});
            }
        }
    }
}
