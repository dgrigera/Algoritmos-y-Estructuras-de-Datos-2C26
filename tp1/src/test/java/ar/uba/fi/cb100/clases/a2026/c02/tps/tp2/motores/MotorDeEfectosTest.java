package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.motores;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.Juego;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.sesion.Dificultad;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.sesion.Partida;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.agenda.Eventos;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.Catalogo;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.Proteccion;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.monstruos.Monstruo;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Mazmorra;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Plano;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Ubicacion;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.utilidades.ConfiguracionesDePrueba;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class MotorDeEfectosTest {

    private MotorDeEfectos motor;
    private Partida partida;
    private Juego juego;
    private Monstruo monstruo;

    @BeforeEach
    void preparar() {
        Plano plano = new Plano(new String[]{
                "#####",
                "#E.M#",
                "#...#",
                "#..S#",
                "#####"
        }, new Catalogo(), new Random(1));

        Mazmorra mazmorra = new Mazmorra();
        mazmorra.agregarTablero(plano);
        mazmorra.armarMundo();

        partida = Partida.nueva(
                mazmorra,
                "Jugador de prueba",
                Dificultad.FACIL,
                ConfiguracionesDePrueba.conEnergia(100)
        );

        juego = new Juego(partida);

        monstruo = plano.monstruos().getFirst();
        motor = new MotorDeEfectos();
    }

    @Test
    void procesarUnaAgendaVaciaNoModificaLaPartida() {
        motor.procesarEventos(partida);

        assertEquals(100, partida.heroe().obtenerEnergia());
        assertFalse(partida.agenda().estanEventosPendientes());
    }

    @Test
    void unEventoFuturoNoSeEjecutaAntesDeTiempo() {
        partida.heroe().protegerDe(Proteccion.AGUA);

        partida.agenda().programar(
                2, Eventos.vencerProteccion(Proteccion.AGUA));

        partida.agenda().avanzarPaso();
        motor.procesarEventos(partida);

        assertTrue(partida.heroe().estaProtegidoDe(Proteccion.AGUA));
        assertTrue(partida.agenda().estanEventosPendientes());
    }

    @Test
    void unaProteccionSeDesactivaAlVencer() {
        partida.heroe().protegerDe(Proteccion.AGUA);

        partida.agenda().programar(
                1, Eventos.vencerProteccion(Proteccion.AGUA));

        partida.agenda().avanzarPaso();
        motor.procesarEventos(partida);

        assertFalse(partida.heroe().estaProtegidoDe(Proteccion.AGUA));
        assertFalse(partida.agenda().estanEventosPendientes());
    }

    @Test
    void vencerUnaProteccionNoDesactivaLasOtras() {
        partida.heroe().protegerDe(Proteccion.AGUA);
        partida.heroe().protegerDe(Proteccion.LAVA);

        partida.agenda().programar(
                1, Eventos.vencerProteccion(Proteccion.AGUA));

        partida.agenda().avanzarPaso();
        motor.procesarEventos(partida);

        assertFalse(partida.heroe().estaProtegidoDe(Proteccion.AGUA));
        assertTrue(partida.heroe().estaProtegidoDe(Proteccion.LAVA));
    }

    @Test
    void unMonstruoDespiertaCuandoVenceSuEvento() {
        monstruo.dormir();

        Ubicacion origen = new Ubicacion(
                0, 0, monstruo.obtenerPosicionInicial());

        partida.agenda().programar(
                1, Eventos.despertarMonstruo(origen));

        partida.agenda().avanzarPaso();
        motor.procesarEventos(partida);

        assertFalse(monstruo.estaDormido());
        assertFalse(partida.agenda().estanEventosPendientes());
    }

    @Test
    void unMonstruoPermaneceDormidoAntesDelVencimiento() {
        monstruo.dormir();

        Ubicacion origen = new Ubicacion(
                0, 0, monstruo.obtenerPosicionInicial());

        partida.agenda().programar(
                2, Eventos.despertarMonstruo(origen));

        partida.agenda().avanzarPaso();
        motor.procesarEventos(partida);

        assertTrue(monstruo.estaDormido());
        assertTrue(partida.agenda().estanEventosPendientes());
    }

    @Test
    void procesaVariosEventosVencidosEnElMismoPaso() {
        partida.heroe().protegerDe(Proteccion.AGUA);
        monstruo.dormir();

        Ubicacion origen = new Ubicacion(
                0, 0, monstruo.obtenerPosicionInicial());

        partida.agenda().programar(
                1, Eventos.vencerProteccion(Proteccion.AGUA));

        partida.agenda().programar(
                1, Eventos.despertarMonstruo(origen));

        partida.agenda().avanzarPaso();
        motor.procesarEventos(partida);

        assertFalse(partida.heroe().estaProtegidoDe(Proteccion.AGUA));
        assertFalse(monstruo.estaDormido());
        assertFalse(partida.agenda().estanEventosPendientes());
    }

    @Test
    void procesaLosEventosVencidosYConservaLosFuturos() {
        partida.heroe().protegerDe(Proteccion.AGUA);
        partida.heroe().protegerDe(Proteccion.LAVA);

        partida.agenda().programar(
                1, Eventos.vencerProteccion(Proteccion.AGUA));

        partida.agenda().programar(
                3, Eventos.vencerProteccion(Proteccion.LAVA));

        partida.agenda().avanzarPaso();
        motor.procesarEventos(partida);

        assertFalse(partida.heroe().estaProtegidoDe(Proteccion.AGUA));
        assertTrue(partida.heroe().estaProtegidoDe(Proteccion.LAVA));
        assertEquals(1, partida.agenda().obtenerEventosPendientes().size());
    }

    @Test
    void avanzarLaPartidaDesactivaUnaProteccionVencida() {
        partida.heroe().protegerDe(Proteccion.AGUA);

        partida.agenda().programar(
                2, Eventos.vencerProteccion(Proteccion.AGUA));

        juego.esperar();

        assertTrue(partida.heroe().estaProtegidoDe(Proteccion.AGUA));

        juego.esperar();

        assertFalse(partida.heroe().estaProtegidoDe(Proteccion.AGUA));
        assertEquals(2, partida.paso());
    }

    @Test
    void avanzarLaPartidaDespiertaAlMonstruoCuandoCorresponde() {
        monstruo.dormir();

        Ubicacion origen = new Ubicacion(
                0, 0, monstruo.obtenerPosicionInicial());

        partida.agenda().programar(
                2, Eventos.despertarMonstruo(origen));

        juego.esperar();

        assertTrue(monstruo.estaDormido());

        juego.esperar();

        assertFalse(monstruo.estaDormido());
        assertEquals(2, partida.paso());
    }

    @Test
    void unaProteccionRenovadaNoVenceAntesDeTiempo() {
        partida.heroe().protegerDe(Proteccion.AGUA);

        partida.agenda().programar(
                2, Eventos.vencerProteccion(Proteccion.AGUA));

        partida.agenda().avanzarPaso();

        partida.heroe().protegerDe(Proteccion.AGUA);

        partida.agenda().programar(
                3, Eventos.vencerProteccion(Proteccion.AGUA));

        partida.agenda().avanzarPaso();
        motor.procesarEventos(partida);

        assertTrue(partida.heroe().estaProtegidoDe(Proteccion.AGUA));

        partida.agenda().avanzarPaso();
        motor.procesarEventos(partida);

        assertFalse(partida.heroe().estaProtegidoDe(Proteccion.AGUA));
    }

    @Test
    void unMonstruoNoDespiertaAntesDelUltimoVencimiento() {
        monstruo.dormir();

        Ubicacion origen = new Ubicacion(
                0, 0, monstruo.obtenerPosicionInicial());

        partida.agenda().programar(
                2, Eventos.despertarMonstruo(origen));

        partida.agenda().avanzarPaso();

        monstruo.dormir();

        partida.agenda().programar(
                3, Eventos.despertarMonstruo(origen));

        partida.agenda().avanzarPaso();
        motor.procesarEventos(partida);

        assertTrue(monstruo.estaDormido());

        partida.agenda().avanzarPaso();
        motor.procesarEventos(partida);

        assertFalse(monstruo.estaDormido());
        assertFalse(partida.agenda().estanEventosPendientes());
    }
}