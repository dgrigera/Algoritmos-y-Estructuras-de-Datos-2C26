package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.agenda;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class AgendaTest {

    private EventoDeJuego evento(String tipo) {
        return new Evento(tipo, Map.of());
    }

    private void avanzarHasta(Agenda agenda, int paso) {
        while (agenda.pasoActual() < paso) {
            agenda.avanzarPaso();
        }
    }

    // ========================================================================
    // ESTADO INICIAL
    // ========================================================================

    @Test
    void comienzaVaciaEnElPasoCero() {
        Agenda agenda = new Agenda();

        assertEquals(0, agenda.pasoActual());
        assertFalse(agenda.estanEventosPendientes());
        assertNull(agenda.extraerProximoVencido());
        assertTrue(agenda.obtenerEventosPendientes().isEmpty());
    }

    @Test
    void permiteRestaurarElPasoActual() {
        Agenda agenda = new Agenda(15);

        assertEquals(15, agenda.pasoActual());
        assertFalse(agenda.estanEventosPendientes());

        agenda.avanzarPaso();

        assertEquals(16, agenda.pasoActual());
    }

    // ========================================================================
    // PROGRAMACIÓN Y VENCIMIENTO
    // ========================================================================

    @Test
    void extraeSoloLosEventosVencidosEnElPasoActual() {
        Agenda agenda = new Agenda();

        EventoDeJuego primero = evento("PRIMERO");
        EventoDeJuego segundo = evento("SEGUNDO");
        EventoDeJuego tercero = evento("TERCERO");

        agenda.programar(10, segundo);
        agenda.programar(5, primero);
        agenda.programar(20, tercero);

        avanzarHasta(agenda, 7);

        assertEquals(
                new EventoProgramado(5, primero),
                agenda.extraerProximoVencido()
        );

        assertNull(agenda.extraerProximoVencido());
        assertTrue(agenda.estanEventosPendientes());
    }

    @Test
    void extraeLosEventosEnOrdenDePaso() {
        Agenda agenda = new Agenda();

        EventoDeJuego primero = evento("PRIMERO");
        EventoDeJuego segundo = evento("SEGUNDO");
        EventoDeJuego tercero = evento("TERCERO");

        agenda.programar(9, tercero);
        agenda.programar(3, primero);
        agenda.programar(6, segundo);

        avanzarHasta(agenda, 100);

        assertEquals(
                new EventoProgramado(3, primero),
                agenda.extraerProximoVencido()
        );

        assertEquals(
                new EventoProgramado(6, segundo),
                agenda.extraerProximoVencido()
        );

        assertEquals(
                new EventoProgramado(9, tercero),
                agenda.extraerProximoVencido()
        );

        assertFalse(agenda.estanEventosPendientes());
    }

    @Test
    void permiteProgramarUnEventoParaElPasoActual() {
        Agenda agenda = new Agenda(5);

        EventoDeJuego evento = evento("INMEDIATO");

        agenda.programar(5, evento);

        assertEquals(
                new EventoProgramado(5, evento),
                agenda.extraerProximoVencido()
        );

        assertFalse(agenda.estanEventosPendientes());
    }

    @Test
    void unEventoFuturoNoSeExtraeAntesDeSuPaso() {
        Agenda agenda = new Agenda();

        EventoDeJuego evento = evento("FUTURO");

        agenda.programar(15, evento);

        avanzarHasta(agenda, 14);

        assertNull(agenda.extraerProximoVencido());
        assertTrue(agenda.estanEventosPendientes());

        agenda.avanzarPaso();

        assertEquals(
                new EventoProgramado(15, evento),
                agenda.extraerProximoVencido()
        );
    }

    @Test
    void avanzarElPasoNoEliminaEventosVencidos() {
        Agenda agenda = new Agenda();

        agenda.programar(5, evento("PENDIENTE"));

        avanzarHasta(agenda, 10);

        assertTrue(agenda.estanEventosPendientes());
        assertEquals(1, agenda.obtenerEventosPendientes().size());
    }

    // ========================================================================
    // CONSULTA DEL ESTADO
    // ========================================================================

    @Test
    void obtieneLosEventosPendientesEnOrdenDePaso() {
        Agenda agenda = new Agenda();

        EventoProgramado primero =
                new EventoProgramado(3, evento("PRIMERO"));

        EventoProgramado segundo =
                new EventoProgramado(6, evento("SEGUNDO"));

        EventoProgramado tercero =
                new EventoProgramado(9, evento("TERCERO"));

        agenda.programar(
                tercero.pasoEjecucion(),
                tercero.evento()
        );

        agenda.programar(
                primero.pasoEjecucion(),
                primero.evento()
        );

        agenda.programar(
                segundo.pasoEjecucion(),
                segundo.evento()
        );

        assertEquals(
                List.of(primero, segundo, tercero),
                agenda.obtenerEventosPendientes()
        );

        assertEquals(3, agenda.obtenerEventosPendientes().size());
        assertEquals(0, agenda.pasoActual());
    }

    @Test
    void devuelveUnaInstantaneaInmutableEIndependiente() {
        Agenda agenda = new Agenda();

        agenda.programar(5, evento("PRIMERO"));

        List<EventoProgramado> instantanea =
                agenda.obtenerEventosPendientes();

        agenda.programar(10, evento("SEGUNDO"));

        assertEquals(1, instantanea.size());
        assertEquals(2, agenda.obtenerEventosPendientes().size());

        assertThrows(
                UnsupportedOperationException.class,
                instantanea::clear
        );
    }

    @Test
    void conservaEventosConElMismoPasoDeEjecucion() {
        Agenda agenda = new Agenda();

        EventoDeJuego primero = evento("PRIMERO");
        EventoDeJuego segundo = evento("SEGUNDO");

        agenda.programar(5, primero);
        agenda.programar(5, segundo);

        avanzarHasta(agenda, 5);

        EventoProgramado extraido1 =
                agenda.extraerProximoVencido();

        EventoProgramado extraido2 =
                agenda.extraerProximoVencido();

        List<EventoDeJuego> extraidos = List.of(
                extraido1.evento(),
                extraido2.evento()
        );

        assertTrue(extraidos.contains(primero));
        assertTrue(extraidos.contains(segundo));
        assertFalse(agenda.estanEventosPendientes());
    }

    // ========================================================================
    // VALIDACIÓN
    // ========================================================================

    @Test
    void rechazaUnPasoInicialNegativo() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new Agenda(-1)
        );
    }

    @Test
    void rechazaEventosProgramadosEnElPasado() {
        Agenda agenda = new Agenda(10);

        assertThrows(
                IllegalArgumentException.class,
                () -> agenda.programar(9, evento("PASADO"))
        );

        assertFalse(agenda.estanEventosPendientes());
    }

    @Test
    void rechazaEventosNulos() {
        Agenda agenda = new Agenda();

        assertThrows(
                NullPointerException.class,
                () -> agenda.programar(5, null)
        );
    }

    @Test
    void impideElDesbordamientoDelContadorDePasos() {
        Agenda agenda = new Agenda(Integer.MAX_VALUE);

        assertThrows(
                ArithmeticException.class,
                agenda::avanzarPaso
        );

        assertEquals(Integer.MAX_VALUE, agenda.pasoActual());
    }
}
