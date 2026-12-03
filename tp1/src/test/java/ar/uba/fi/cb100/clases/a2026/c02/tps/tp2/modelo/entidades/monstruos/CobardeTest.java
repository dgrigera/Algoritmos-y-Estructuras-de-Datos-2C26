package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.monstruos;

import static org.junit.jupiter.api.Assertions.assertEquals;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.Heroe;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.Jugador;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Plano;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Posicion;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class CobardeTest {

    @Test
    public void alAlcanzarAlHeroeLeSacaCincoDeEnergia() {
        Heroe heroe = new Jugador(100, new Posicion(1, 1));
        Cobarde cobarde = new Cobarde(new Posicion(5, 5));

        cobarde.alAlcanzarAlHeroe(heroe, null);

        assertEquals(95, heroe.obtenerEnergia());
    }

    @Test
    public void alAlcanzarAlHeroeVuelveASuPosicionInicial() {
        Heroe heroe = new Jugador(100, new Posicion(1, 1));
        Cobarde cobarde = new Cobarde(new Posicion(5, 5));

        cobarde.alAlcanzarAlHeroe(heroe, null);

        assertEquals(new Posicion(5, 5), cobarde.localizar());
    }

    @Test
    public void decidirMovimientoVaALaVecinaMasLejanaDelHeroe() {
        String[] filas = {
                "#####",
                "#...#",
                "#...#",
                "#...#",
                "#####"
        };
        Plano plano = new Plano(filas);
        Cobarde cobarde = new Cobarde(new Posicion(2, 2));
        Posicion heroe = new Posicion(1, 1);

        Posicion destino = cobarde.decidirMovimiento(plano, heroe);

        assertEquals(3, destino.distanciaManhattan(heroe));
    }

    @Test
    public void moverCambiaLaPosicionDelCobarde() {
        String[] filas = {
                "#####",
                "#...#",
                "#...#",
                "#...#",
                "#####"
        };
        Plano plano = new Plano(filas);
        Posicion inicial = new Posicion(2, 2);
        Posicion heroe = new Posicion(1, 1);
        Cobarde cobarde = new Cobarde(inicial);

        cobarde.mover(plano, heroe);

        assertNotEquals(inicial, cobarde.localizar());
        assertTrue(cobarde.localizar().distanciaManhattan(heroe) > inicial.distanciaManhattan(heroe));
    }
}