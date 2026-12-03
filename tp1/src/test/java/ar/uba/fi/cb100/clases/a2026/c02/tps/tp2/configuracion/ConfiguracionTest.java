package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.configuracion;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.configuracion.validacion.ValidadorDeConfiguracion;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.sesion.Dificultad;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class ConfiguracionTest {

    private final ValidadorDeConfiguracion validador =
            new ValidadorDeConfiguracion();

    // ================================================================================================================
    // DATOS DE PRUEBA
    // ================================================================================================================

    private ConfiguracionDeDificultad dificultadValida() {
        return new ConfiguracionDeDificultad(
                1, 1, 15, 20, 3, 4
        );
    }

    private Map<String, Integer> costosValidos() {
        return new HashMap<>(Map.of(
                "piso", 1,
                "agua", 3,
                "lava", 8
        ));
    }

    private Map<Dificultad, ConfiguracionDeDificultad> dificultadesValidas() {
        Map<Dificultad, ConfiguracionDeDificultad> dificultades =
                new HashMap<>();

        for (Dificultad dificultad : Dificultad.values()) {
            dificultades.put(dificultad, dificultadValida());
        }

        return dificultades;
    }

    private Configuracion configuracionValida() {
        return new Configuracion(
                100,
                costosValidos(),
                null,
                dificultadesValidas()
        );
    }

    private JsonObject jsonValido() {
        String json = """
                {
                  "energiaInicial": 100,
                  "costos": {
                    "piso": 1,
                    "agua": 3,
                    "lava": 8
                  },
                  "semilla": null,
                  "dificultades": {
                    "FACIL": {
                      "tableros": 1,
                      "pisos": 1,
                      "filas": 25,
                      "columnas": 40,
                      "cofres": 12,
                      "monstruos": 4
                    },
                    "MEDIO": {
                      "tableros": 1,
                      "pisos": 3,
                      "filas": 15,
                      "columnas": 20,
                      "cofres": 6,
                      "monstruos": 6
                    },
                    "DIFICIL": {
                      "tableros": 3,
                      "pisos": 3,
                      "filas": 15,
                      "columnas": 20,
                      "cofres": 3,
                      "monstruos": 10
                    }
                  }
                }
                """;

        return JsonParser.parseString(json).getAsJsonObject();
    }

    // ================================================================================================================
    // MODELO DE CONFIGURACIÓN
    // ================================================================================================================

    @Test
    void construyeConfiguracionYConsultaSusValores() {
        Configuracion configuracion = configuracionValida();

        assertEquals(100, configuracion.energiaInicial());
        assertNull(configuracion.semilla());

        assertEquals(1, configuracion.costoDe("piso"));
        assertEquals(3, configuracion.costoDe("agua"));
        assertEquals(8, configuracion.costoDe("lava"));

        assertEquals(
                dificultadValida(),
                configuracion.paraDificultad(Dificultad.FACIL)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> configuracion.costoDe("pared")
        );
    }

    @Test
    void conservaCopiasInmutablesDeSusMapas() {
        Map<String, Integer> costos = costosValidos();

        Map<Dificultad, ConfiguracionDeDificultad> dificultades =
                dificultadesValidas();

        Configuracion configuracion = new Configuracion(
                100, costos, 42L, dificultades
        );

        // Modificar los mapas originales no altera la configuración.
        costos.put("piso", 99);
        dificultades.clear();

        assertEquals(1, configuracion.costoDe("piso"));
        assertEquals(42L, configuracion.semilla());
        assertFalse(configuracion.dificultades().isEmpty());

        assertThrows(
                UnsupportedOperationException.class,
                () -> configuracion.costos().put("piso", 5)
        );

        assertThrows(
                UnsupportedOperationException.class,
                () -> configuracion.dificultades().clear()
        );
    }

    // ================================================================================================================
    // VALIDACIÓN ESTRUCTURAL
    // ================================================================================================================

    @Test
    void aceptaUnaEstructuraJsonValida() {
        assertDoesNotThrow(
                () -> validador.validarEstructura(jsonValido())
        );
    }

    @Test
    void rechazaCamposFaltantesAdicionalesYTiposIncorrectos() {
        JsonObject sinEnergia = jsonValido();
        sinEnergia.remove("energiaInicial");

        assertThrows(
                IllegalStateException.class,
                () -> validador.validarEstructura(sinEnergia)
        );

        JsonObject conCampoExtra = jsonValido();
        conCampoExtra.addProperty("desconocido", 123);

        assertThrows(
                IllegalStateException.class,
                () -> validador.validarEstructura(conCampoExtra)
        );

        JsonObject tipoIncorrecto = jsonValido();
        tipoIncorrecto.addProperty("energiaInicial", "cien");

        assertThrows(
                IllegalStateException.class,
                () -> validador.validarEstructura(tipoIncorrecto)
        );

        JsonObject costoFaltante = jsonValido();
        costoFaltante.getAsJsonObject("costos").remove("lava");

        assertThrows(
                IllegalStateException.class,
                () -> validador.validarEstructura(costoFaltante)
        );

        JsonObject dificultadFaltante = jsonValido();
        dificultadFaltante.getAsJsonObject("dificultades").remove("DIFICIL");

        assertThrows(
                IllegalStateException.class,
                () -> validador.validarEstructura(dificultadFaltante)
        );
    }

    // ================================================================================================================
    // VALIDACIÓN SEMÁNTICA
    // ================================================================================================================

    @Test
    void aceptaUnaConfiguracionSemanticamenteValida() {
        assertDoesNotThrow(
                () -> validador.validarSemantica(configuracionValida())
        );
    }

    @Test
    void rechazaEnergiaYCostosInvalidos() {
        Configuracion energiaInvalida = new Configuracion(
                0,
                costosValidos(),
                null,
                dificultadesValidas()
        );

        assertThrows(
                IllegalStateException.class,
                () -> validador.validarSemantica(energiaInvalida)
        );

        Map<String, Integer> costos = costosValidos();
        costos.put("agua", -1);

        Configuracion costoNegativo = new Configuracion(
                100, costos, null, dificultadesValidas()
        );

        assertThrows(
                IllegalStateException.class,
                () -> validador.validarSemantica(costoNegativo)
        );

        costos = costosValidos();
        costos.put("pared", 1);

        Configuracion paredConCosto = new Configuracion(
                100, costos, null, dificultadesValidas()
        );

        assertThrows(
                IllegalStateException.class,
                () -> validador.validarSemantica(paredConCosto)
        );
    }

    @Test
    void rechazaParametrosDeDificultadInvalidos() {
        ConfiguracionDeDificultad[] casosInvalidos = {
                new ConfiguracionDeDificultad(0, 1, 15, 20, 3, 4),
                new ConfiguracionDeDificultad(1, 0, 15, 20, 3, 4),
                new ConfiguracionDeDificultad(1, 1, 4, 20, 3, 4),
                new ConfiguracionDeDificultad(1, 1, 15, 4, 3, 4),
                new ConfiguracionDeDificultad(1, 1, 15, 20, -1, 4),
                new ConfiguracionDeDificultad(1, 1, 15, 20, 3, -1),
                new ConfiguracionDeDificultad(1, 1, 5, 5, 20, 20)
        };

        for (ConfiguracionDeDificultad valores : casosInvalidos) {
            Map<Dificultad, ConfiguracionDeDificultad> dificultades =
                    dificultadesValidas();

            dificultades.put(Dificultad.FACIL, valores);

            Configuracion configuracion = new Configuracion(
                    100,
                    costosValidos(),
                    null,
                    dificultades
            );

            assertThrows(
                    IllegalStateException.class,
                    () -> validador.validarSemantica(configuracion),
                    "Debería rechazar: " + valores
            );
        }
    }

    // ================================================================================================================
    // LECTURA DEL ARCHIVO REAL
    // ================================================================================================================

    @Test
    void cargaLaConfiguracionDelProyecto() {
        Configuracion configuracion =
                new LectorDeConfiguracionJson().cargar();

        assertNotNull(configuracion);

        assertDoesNotThrow(
                () -> validador.validarSemantica(configuracion)
        );

        for (Dificultad dificultad : Dificultad.values()) {
            assertNotNull(configuracion.paraDificultad(dificultad));
        }
    }
}
