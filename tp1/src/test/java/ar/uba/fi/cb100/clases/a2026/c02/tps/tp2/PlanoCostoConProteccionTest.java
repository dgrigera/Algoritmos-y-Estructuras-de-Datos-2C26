package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.HeroeFalso;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.Proteccion;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Plano;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Posicion;

/**
 * prueba que el costo de pisar un terreno tenga en cuenta las protecciones del heroe
 */
class PlanoCostoConProteccionTest {

    private static final int COSTO_PISO = 1;
    private static final int COSTO_AGUA = 3;
    private static final int COSTO_LAVA = 8;

    private static final Posicion POSICION_PISO = new Posicion(2, 1);
    private static final Posicion POSICION_AGUA = new Posicion(1, 2);
    private static final Posicion POSICION_LAVA = new Posicion(1, 3);
    private static final Posicion POSICION_PARED = new Posicion(0, 0);

    private Plano plano;
    private HeroeFalso heroe;

    @BeforeEach
    void armarPlanoYHeroe() {
        plano = new Plano(new String[] {
                "#####",
                "#E~^#",
                "#...#",
                "#..S#",
                "#####"
        });
        heroe = new HeroeFalso();
    }

    @Test
    void sinProteccionElAguaCuestaComoSiempre() {
        assertEquals(COSTO_AGUA, plano.costoDePisar(POSICION_AGUA, heroe));
    }

    @Test
    void conZapatosDeAguaElAguaCuestaComoUnPiso() {
        heroe.protegerDe(Proteccion.AGUA);
        assertEquals(COSTO_PISO, plano.costoDePisar(POSICION_AGUA, heroe));
    }

    @Test
    void sinProteccionLaLavaCuestaComoSiempre() {
        assertEquals(COSTO_LAVA, plano.costoDePisar(POSICION_LAVA, heroe));
    }

    @Test
    void conBotasDeLavaLaLavaCuestaComoUnPiso() {
        heroe.protegerDe(Proteccion.LAVA);
        assertEquals(COSTO_PISO, plano.costoDePisar(POSICION_LAVA, heroe));
    }

    @Test
    void laProteccionDeUnTerrenoNoAlcanzaParaElOtro() {
        heroe.protegerDe(Proteccion.AGUA);
        assertEquals(COSTO_LAVA, plano.costoDePisar(POSICION_LAVA, heroe));
    }

    @Test
    void elPisoCuestaLoMismoConOSinProteccion() {
        heroe.protegerDe(Proteccion.AGUA);
        assertEquals(COSTO_PISO, plano.costoDePisar(POSICION_PISO, heroe));
    }

    @Test
    void pisarUnaParedInterrumpeAunConProteccion() {
        heroe.protegerDe(Proteccion.AGUA);
        assertThrows(IllegalArgumentException.class, () -> plano.costoDePisar(POSICION_PARED, heroe));
    }
}