package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.monstruos;

import static org.junit.jupiter.api.Assertions.assertEquals;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.Heroe;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.Jugador;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Plano;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Posicion;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

class GuardianTest {

    @Test
    void alAlcanzarAlHeroeLeQuita30DeEnergia() {
        Heroe heroe = new Jugador(100, new Posicion(1, 1));
        Guardian guardian = new Guardian(new Posicion(5, 5), 3);

        guardian.alAlcanzarAlHeroe(heroe, null);

        assertEquals(70, heroe.obtenerEnergia());
    }

    @Test
    void alAlcanzarAlHeroeElGuardianQuedaEnSuPosicionInicial() {
        Heroe heroe = new Jugador(100, new Posicion(1, 1));
        Guardian guardian = new Guardian(new Posicion(5, 5), 3);

        guardian.alAlcanzarAlHeroe(heroe, null);

        assertEquals(new Posicion(5, 5), guardian.localizar());
    }

    @Test
    public void moverNuncaLoAlejaMasDeSuRadio() {
        String[] filas = {
                "#####",
                "#...#",
                "#...#",
                "#...#",
                "#####"
        };
        Plano plano = new Plano(filas);
        Posicion inicial = new Posicion(2, 2);
        Guardian guardian = new Guardian(inicial, 1);

        for (int paso = 0; paso < 50; paso++) {
            guardian.mover(plano, new Posicion(1, 1));
            assertTrue(guardian.localizar().distanciaManhattan(inicial) <= 1);
        }
    }
}