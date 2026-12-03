package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.ranking;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GrupoDePuntajeTest {

    @Test
    void unGrupoNuevoEstaVacio() {
        GrupoDePuntaje grupo = new GrupoDePuntaje(100);

        assertTrue(grupo.entradas().isEmpty());
    }

    @Test
    void elGrupoConservaSuPuntaje() {
        GrupoDePuntaje grupo = new GrupoDePuntaje(500);

        assertEquals(500L, grupo.puntaje());
    }

    @Test
    void gruposConIgualPuntajeComparanComoIguales() {
        GrupoDePuntaje primero = new GrupoDePuntaje(100);
        GrupoDePuntaje segundo = new GrupoDePuntaje(100);

        assertEquals(0, primero.compareTo(segundo));
    }

    @Test
    void elMayorPuntajeSeOrdenaPrimero() {
        GrupoDePuntaje mayor = new GrupoDePuntaje(500);
        GrupoDePuntaje menor = new GrupoDePuntaje(100);

        assertTrue(mayor.compareTo(menor) < 0);
        assertTrue(menor.compareTo(mayor) > 0);
    }

    @Test
    void rechazaUnaEntradaNula() {
        GrupoDePuntaje grupo = new GrupoDePuntaje(100);

        assertThrows(NullPointerException.class,
                () -> grupo.agregar(null));
    }
}