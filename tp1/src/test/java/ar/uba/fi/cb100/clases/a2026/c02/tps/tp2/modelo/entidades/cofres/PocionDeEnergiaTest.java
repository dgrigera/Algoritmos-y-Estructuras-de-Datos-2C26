package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.cofres;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.Heroe;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.Jugador;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

class PocionDeEnergiaTest {

    @Test
    void abrirLeSumaVeinteDeEnergiaAlHeroe() {
        Heroe heroe = new Jugador(100, null); // 100 de energia. la posicion no importa en este test
        heroe.disminuirEnergia(50); // queda con 50 para que la pocion tenga lugar para sumar
        PocionDeEnergia pocion = new PocionDeEnergia();

        pocion.abrir(heroe, null); // la agenda no se usa en este tipo

        assertEquals(70, heroe.obtenerEnergia());
    }

    @Test
    void abrirNoPasaDeLaEnergiaMaxima() {
        Heroe heroe = new Jugador(100, null);
        heroe.disminuirEnergia(5); // queda con 95. la pocion suma 20 pero el maximo es 100
        PocionDeEnergia pocion = new PocionDeEnergia();

        pocion.abrir(heroe, null);

        assertEquals(100, heroe.obtenerEnergia());
    }
}