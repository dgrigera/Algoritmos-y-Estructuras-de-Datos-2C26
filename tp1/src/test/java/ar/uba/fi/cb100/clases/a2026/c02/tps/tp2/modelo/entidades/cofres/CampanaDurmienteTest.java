package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.cofres;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.agenda.Agenda;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.agenda.EventoProgramado;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.agenda.Eventos;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.Catalogo;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.HeroeFalso;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.monstruos.Monstruo;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Mazmorra;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Plano;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Posicion;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

public class CampanaDurmienteTest {

    @Test
    void abrirDuermeALosMonstruosYProgramaSuDespertar() {
        String[] filas = {
                "#####",
                "#M..#",
                "#...#",
                "#..M#",
                "#####"
        };

        Plano plano = new Plano(
                filas,
                new Catalogo(),
                new Random(1)
        );

        Mazmorra mazmorra = new Mazmorra();
        mazmorra.agregarTablero(plano);

        CampanaDurmiente campana = new CampanaDurmiente();
        campana.ubicarseEnPlano(plano);

        Agenda agenda = new Agenda(5);

        campana.abrir(new HeroeFalso(), agenda);

        List<Monstruo> monstruos = plano.monstruos();

        assertEquals(2, monstruos.size());

        for (Monstruo monstruo : monstruos) {
            assertTrue(monstruo.estaDormido());
        }

        List<EventoProgramado> pendientes =
                agenda.obtenerEventosPendientes();

        assertEquals(monstruos.size(), pendientes.size());

        for (Monstruo monstruo : monstruos) {
            Posicion origen = monstruo.obtenerPosicionInicial();

            Map<String, String> parametrosEsperados = Map.of(
                    "tablero", "0",
                    "piso", "0",
                    "fila", String.valueOf(origen.fila()),
                    "columna", String.valueOf(origen.columna())
            );

            long coincidencias = pendientes.stream()
                    .filter(programado ->
                            programado.pasoEjecucion() ==
                                    5 + CampanaDurmiente.PASOS_QUE_DUERMEN)
                    .filter(programado ->
                            Eventos.DESPERTAR_MONSTRUO.equals(
                                    programado.evento().tipo()))
                    .filter(programado ->
                            parametrosEsperados.equals(
                                    programado.evento().parametros()))
                    .count();

            assertEquals(1, coincidencias);
        }
    }

    @Test
    void losEventosDeDespertarVencenEnElPasoCorrespondiente() {
        String[] filas = {
                "#####",
                "#M..#",
                "#...#",
                "#..M#",
                "#####"
        };

        Plano plano = new Plano(
                filas,
                new Catalogo(),
                new Random(1)
        );

        Mazmorra mazmorra = new Mazmorra();
        mazmorra.agregarTablero(plano);

        CampanaDurmiente campana = new CampanaDurmiente();
        campana.ubicarseEnPlano(plano);

        Agenda agenda = new Agenda();

        campana.abrir(new HeroeFalso(), agenda);

        for (int i = 0;
             i < CampanaDurmiente.PASOS_QUE_DUERMEN - 1;
             i++) {
            agenda.avanzarPaso();
        }

        assertNull(agenda.extraerProximoVencido());

        agenda.avanzarPaso();

        for (Monstruo monstruo : plano.monstruos()) {
            EventoProgramado vencido =
                    agenda.extraerProximoVencido();

            assertNotNull(vencido);

            assertEquals(
                    Eventos.DESPERTAR_MONSTRUO,
                    vencido.evento().tipo()
            );

            assertTrue(monstruo.estaDormido());
        }

        assertNull(agenda.extraerProximoVencido());
        assertFalse(agenda.estanEventosPendientes());
    }
}
