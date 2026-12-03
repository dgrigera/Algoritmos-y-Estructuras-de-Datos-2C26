package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.celdas.Celda;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Plano;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Posicion;

/**
 * prueba que la posicion de una entidad sea siempre la de su celda
 */
class EntidadEnCeldaTest {

    private static final Posicion POSICION_SIN_CELDA = new Posicion(1, 1); // la que le da HeroeFalso al crearse
    private static final Posicion POSICION_UNO = new Posicion(2, 1);
    private static final Posicion POSICION_DOS = new Posicion(2, 2);

    private Plano plano;
    private HeroeFalso entidad;

    @BeforeEach
    void armarPlanoYEntidad() {
        plano = new Plano(new String[] {
                "#####",
                "#E~^#",
                "#...#",
                "#..S#",
                "#####"
        });
        entidad = new HeroeFalso();
    }

    @Test
    void sinCeldaLaEntidadDevuelveSuPosicionInicial() {
        assertEquals(POSICION_SIN_CELDA, entidad.localizar());
    }

    @Test
    void alUbicarseEnUnaCeldaAdoptaLaPosicionDeLaCelda() {
        Celda celda = plano.obtenerCelda(POSICION_UNO);

        entidad.ubicarseEn(celda);

        assertSame(celda, entidad.celda());
        assertEquals(celda.posicion(), entidad.localizar());
    }

    @Test
    void alCambiarDeCeldaSeActualizanLaPosicionYLasListasDeEntidades() {
        Celda primera = plano.obtenerCelda(POSICION_UNO);
        Celda segunda = plano.obtenerCelda(POSICION_DOS);
        entidad.ubicarseEn(primera);

        entidad.ubicarseEn(segunda);

        assertEquals(segunda.posicion(), entidad.localizar());
        assertTrue(primera.entidades().isEmpty());
        assertEquals(1, segunda.entidades().size());
    }

    @Test
    void alQuedarSinCeldaRecuerdaLaUltimaPosicion() {
        Celda celda = plano.obtenerCelda(POSICION_UNO);
        entidad.ubicarseEn(celda);

        entidad.ubicarseEn(null);

        assertNull(entidad.celda());
        assertEquals(celda.posicion(), entidad.localizar());
        assertTrue(celda.entidades().isEmpty());
    }
}