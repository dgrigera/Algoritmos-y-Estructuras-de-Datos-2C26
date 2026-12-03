package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.monstruos;

import static org.junit.jupiter.api.Assertions.assertEquals;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.Heroe;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.Jugador;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Plano;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Posicion;
import org.junit.jupiter.api.Test;

class CazadorTest {

    @Test
    void alAlcanzarAlHeroeLeQuita30DeEnergia() {
        Heroe heroe = new Jugador(100, new Posicion(1, 1));
        Cazador cazador = new Cazador(new Posicion(5, 5));

        cazador.alAlcanzarAlHeroe(heroe, null);

        assertEquals(70, heroe.obtenerEnergia());
    }

    @Test
    void alAlcanzarAlHeroeElCazadorQuedaEnSuPosicionInicial() {
        Heroe heroe = new Jugador(100, new Posicion(1, 1));
        Cazador cazador = new Cazador(new Posicion(5, 5));

        cazador.alAlcanzarAlHeroe(heroe, null);

        assertEquals(new Posicion(5, 5), cazador.localizar());
    }

    @Test
    public void decidirMovimientoDaElPrimerPasoDelCaminoHaciaElHeroe() {
        String[] filas = {
                "#####",
                "#...#",
                "###.#",
                "#...#",
                "#####"
        };
        Plano plano = new Plano(filas);
        Cazador cazador = new Cazador(new Posicion(1, 1));

        Posicion destino = cazador.decidirMovimiento(plano, new Posicion(3, 1));

        assertEquals(new Posicion(1, 2), destino);
    }
}