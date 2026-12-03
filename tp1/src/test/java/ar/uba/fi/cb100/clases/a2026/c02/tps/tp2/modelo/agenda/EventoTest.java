package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.agenda;

import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class EventoTest {

    @Test
    void conservaElTipoYLosParametros() {
        EventoDeJuego evento = new Evento(
                "QUITAR_PROTECCION",
                Map.of("proteccion", "AGUA")
        );

        assertEquals("QUITAR_PROTECCION", evento.tipo());
        assertEquals("AGUA", evento.parametros().get("proteccion"));
    }

    @Test
    void conservaUnaCopiaInmutableDeLosParametros() {
        Map<String, String> parametros = new HashMap<>();

        parametros.put("proteccion", "AGUA");

        Evento evento = new Evento(
                "QUITAR_PROTECCION",
                parametros
        );

        parametros.put("proteccion", "LAVA");

        assertEquals(
                "AGUA",
                evento.parametros().get("proteccion")
        );

        assertThrows(
                UnsupportedOperationException.class,
                () -> evento.parametros().clear()
        );
    }

    @Test
    void rechazaTiposVacios() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Evento("", Map.of())
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> new Evento("   ", Map.of())
        );
    }

    @Test
    void rechazaArgumentosNulos() {
        assertThrows(
                NullPointerException.class,
                () -> new Evento(null, Map.of())
        );

        assertThrows(
                NullPointerException.class,
                () -> new Evento("EVENTO", null)
        );
    }

    @Test
    void comparaEventosProgramadosPorPasoDeEjecucion() {
        Evento evento = new Evento("EVENTO", Map.of());

        EventoProgramado primero =
                new EventoProgramado(5, evento);

        EventoProgramado segundo =
                new EventoProgramado(10, evento);

        assertTrue(primero.compareTo(segundo) < 0);
        assertTrue(segundo.compareTo(primero) > 0);
        assertEquals(0, primero.compareTo(primero));
    }

    @Test
    void reconoceLaMismaPrioridadEnEventosDelMismoPaso() {
        EventoProgramado primero = new EventoProgramado(
                5,
                new Evento("PRIMERO", Map.of())
        );

        EventoProgramado segundo = new EventoProgramado(
                5,
                new Evento("SEGUNDO", Map.of())
        );

        assertEquals(0, primero.compareTo(segundo));
        assertNotEquals(primero, segundo);
    }

    @Test
    void rechazaEventosProgramadosInvalidos() {
        Evento evento = new Evento("EVENTO", Map.of());

        assertThrows(
                IllegalArgumentException.class,
                () -> new EventoProgramado(-1, evento)
        );

        assertThrows(
                NullPointerException.class,
                () -> new EventoProgramado(5, null)
        );
    }
}
