package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.monstruos;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.Heroe;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.Jugador;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Plano;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Posicion;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ErranteTest {

    @Test
    void alAlcanzarAlHeroeLeRestaTreintaDeEnergia() {
        Heroe heroe = new Jugador(100, null); //100 de energia, la posicion no importa en este test

        Errante errante = new Errante(null); //la posicion no importa en el test

        errante.alAlcanzarAlHeroe(heroe, null); //la agenda no se usa en este tipo

        assertEquals(70, heroe.obtenerEnergia());
    }

    @Test
    public void decidirMovimientoEligeUnaVecinaTransitable() {
        String[] filas = {
                "#####",
                "#...#",
                "#...#",
                "#...#",
                "#####"
        };
        Plano plano = new Plano(filas);
        Errante errante = new Errante(new Posicion(2, 2));

        Posicion destino = errante.decidirMovimiento(plano, new Posicion(1, 1));

        assertTrue(plano.vecinasTransitables(new Posicion(2, 2)).contains(destino));
    }
}