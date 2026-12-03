package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.objetos;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.agenda.Agenda;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.agenda.Eventos;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.agenda.EventoProgramado;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.HeroeFalso;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.Proteccion;

import java.util.Map;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ObjetoDeProteccionTest {

    @Test
    void elHeroeNoEstaProtegidoAntesDeUsarElObjeto() {
        HeroeFalso heroe = new HeroeFalso();

        assertFalse(heroe.estaProtegidoDe(Proteccion.AGUA));
    }

    @Test
    void usarLosZapatosProtegeAlHeroeDelAgua() {
        HeroeFalso heroe = new HeroeFalso();
        ObjetoDeProteccion zapatos =
                new ObjetoDeProteccion(Proteccion.AGUA);

        zapatos.usar(heroe, new Agenda());

        assertTrue(heroe.estaProtegidoDe(Proteccion.AGUA));
    }

    @Test
    void usarLasBotasProtegeAlHeroeDeLaLava() {
        HeroeFalso heroe = new HeroeFalso();
        ObjetoDeProteccion botas =
                new ObjetoDeProteccion(Proteccion.LAVA);

        botas.usar(heroe, new Agenda());

        assertTrue(heroe.estaProtegidoDe(Proteccion.LAVA));
    }

    @Test
    void usarNoProtegeDeOtrosTerrenos() {
        HeroeFalso heroe = new HeroeFalso();
        ObjetoDeProteccion botas =
                new ObjetoDeProteccion(Proteccion.LAVA);

        botas.usar(heroe, new Agenda());

        assertFalse(heroe.estaProtegidoDe(Proteccion.AGUA));
    }

    @Test
    void usarProgramaElVencimientoDeLaProteccion() {
        HeroeFalso heroe = new HeroeFalso();
        Agenda agenda = new Agenda(5);

        ObjetoDeProteccion zapatos =
                new ObjetoDeProteccion(Proteccion.AGUA);

        zapatos.usar(heroe, agenda);

        assertTrue(heroe.estaProtegidoDe(Proteccion.AGUA));
        assertEquals(1, agenda.obtenerEventosPendientes().size());

        EventoProgramado programado =
                agenda.obtenerEventosPendientes().getFirst();

        assertEquals(
                5 + ObjetoDeProteccion.PASOS_DE_PROTECCION,
                programado.pasoEjecucion()
        );

        assertEquals(
                Eventos.VENCER_PROTECCION,
                programado.evento().tipo()
        );

        assertEquals(
                Map.of("tipo", "AGUA"),
                programado.evento().parametros()
        );
    }

    @Test
    void elEventoDeVencimientoEstaDisponibleEnElPasoCorrespondiente() {
        HeroeFalso heroe = new HeroeFalso();
        Agenda agenda = new Agenda();

        ObjetoDeProteccion zapatos =
                new ObjetoDeProteccion(Proteccion.AGUA);

        zapatos.usar(heroe, agenda);

        for (int i = 0;
             i < ObjetoDeProteccion.PASOS_DE_PROTECCION - 1;
             i++) {
            agenda.avanzarPaso();
        }

        assertTrue(heroe.estaProtegidoDe(Proteccion.AGUA));
        assertNull(agenda.extraerProximoVencido());

        agenda.avanzarPaso();

        EventoProgramado vencido =
                agenda.extraerProximoVencido();

        assertNotNull(vencido);

        assertEquals(
                Eventos.VENCER_PROTECCION,
                vencido.evento().tipo()
        );

        assertFalse(agenda.estanEventosPendientes());

        assertTrue(heroe.estaProtegidoDe(Proteccion.AGUA));
    }
}
