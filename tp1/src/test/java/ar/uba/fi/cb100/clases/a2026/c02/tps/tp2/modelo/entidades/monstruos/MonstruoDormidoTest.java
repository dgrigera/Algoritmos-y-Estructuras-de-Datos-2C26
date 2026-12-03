package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.monstruos;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Plano;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Posicion;
import org.junit.jupiter.api.Test;

public class MonstruoDormidoTest {

    private final String[] filas = {
            "#####",
            "#...#",
            "#...#",
            "#...#",
            "#####"
    };

    @Test
    public void unMonstruoDormidoNoSeMueve() {
        Plano plano = new Plano(filas);
        Posicion inicial = new Posicion(2, 2);
        Errante errante = new Errante(inicial);
        errante.dormir();

        errante.mover(plano, new Posicion(1, 1));

        assertTrue(errante.estaDormido());
        assertEquals(inicial, errante.localizar());
    }

    @Test
    public void unMonstruoDespertadoVuelveAMoverse() {
        Plano plano = new Plano(filas);
        Posicion inicial = new Posicion(2, 2);
        Errante errante = new Errante(inicial);
        errante.dormir();
        errante.despertar();

        errante.mover(plano, new Posicion(1, 1));

        assertFalse(errante.estaDormido());
        assertNotEquals(inicial, errante.localizar());
    }

    @Test
    public void losAtributosIndicanSiElMonstruoEstaDormido() {
        Errante errante = new Errante(new Posicion(1, 1));

        assertEquals("false", errante.atributos().get(Monstruo.ATRIBUTO_DORMIDO));

        errante.dormir();

        assertEquals("true", errante.atributos().get(Monstruo.ATRIBUTO_DORMIDO));
    }
}