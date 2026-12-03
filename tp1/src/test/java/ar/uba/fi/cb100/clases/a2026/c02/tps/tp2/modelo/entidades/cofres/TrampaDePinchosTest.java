package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.cofres;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.Heroe;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.Jugador;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

class TrampaDePinchosTest {

    @Test
    void abrirLeRestaDiezDeEnergiaAlHeroe() {
        Heroe heroe = new Jugador(100, null); //100 de energia, la posicion no importa en este test
        TrampaDePinchos trampa = new TrampaDePinchos();

        trampa.abrir(heroe, null); //la agenda no se usa en este tipo

        assertEquals(90, heroe.obtenerEnergia());
    }
}