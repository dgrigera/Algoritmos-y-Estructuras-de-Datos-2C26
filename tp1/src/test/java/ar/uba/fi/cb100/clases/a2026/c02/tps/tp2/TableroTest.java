package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Plano;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Posicion;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Tablero;

class TableroTest {

    private static final Posicion CENTRO = new Posicion(2, 2);

    /** crea un plano 5x5 con las paredes en su borde */
    private Plano plano() {
        return new Plano(new String[] {
                "#####",
                "#...#",
                "#...#",
                "#...#",
                "#####"
        });
    }

    @Test
    void unTableroNuevoNoTienePisosYConservaSuNumero() {
        Tablero tablero = new Tablero(3);

        assertEquals(3, tablero.numero());
        assertEquals(0, tablero.cantidadDePisos());
    }

    @Test
    void losPisosSeRecuperanEnElOrdenEnQueSeAgregaron() {
        Tablero tablero = new Tablero(0);
        Plano primero = plano();
        Plano segundo = plano();
        Plano tercero = plano();

        tablero.agregarPiso(primero);
        tablero.agregarPiso(segundo);
        tablero.agregarPiso(tercero);

        assertEquals(3, tablero.cantidadDePisos());
        assertSame(primero, tablero.piso(0));
        assertSame(segundo, tablero.piso(1));
        assertSame(tercero, tablero.piso(2));
    }

    @Test
    void pedirUnPisoFueraDeRangoInterrumpe() {
        Tablero tablero = new Tablero(0);
        tablero.agregarPiso(plano());

        assertThrows(IllegalArgumentException.class, () -> tablero.piso(-1));
        assertThrows(IllegalArgumentException.class, () -> tablero.piso(1));
    }

    @Test
    void agregarUnPisoNullInterrumpe() {
        Tablero tablero = new Tablero(0);

        assertThrows(NullPointerException.class, () -> tablero.agregarPiso(null));
    }

    @Test
    void losPisosAgregadosQuedanConSuCeldaEnLaMismaPosicion() {
        Tablero tablero = new Tablero(0);

        tablero.agregarPiso(plano());

        assertEquals('.', tablero.piso(0).obtenerCelda(CENTRO).simbolo());
    }
}
