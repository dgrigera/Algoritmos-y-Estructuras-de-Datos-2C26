package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.cofres;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.celdas.Celda;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.Heroe;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.Jugador;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Plano;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Posicion;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CofreDePuntosTest {

    @Test
    void abrirNoCambiaLaEnergiaDelHeroe() {
        Heroe heroe = new Jugador(100, null); //100 de energia, la posicion no importa en este test

        CofreDePuntos cofre = new CofreDePuntos();

        cofre.abrir(heroe, null); //la agenda no se usa en este tipo

        assertEquals(100, heroe.obtenerEnergia());
    }

    @Test
    void alSerPisadoSeAbreYSaleDeLaCeldaPorLosDosLados() {
        Plano plano = new Plano(new String[] {
                "#####",
                "#E~^#",
                "#...#",
                "#..S#",
                "#####"
        });
        Celda celda = plano.obtenerCelda(new Posicion(2, 2));
        Heroe heroe = new Jugador(100, null);
        CofreDePuntos cofre = new CofreDePuntos();
        cofre.ubicarseEn(celda);

        cofre.alSerPisadaPor(heroe, null); //la agenda no se usa en este tipo

        assertTrue(celda.entidades().isEmpty()); //la celda ya no tiene al cofre
        assertNull(cofre.celda());               //y el cofre ya no cree estar en la celda
        assertEquals(celda.posicion(), cofre.localizar()); //recuerda donde estaba
    }
}