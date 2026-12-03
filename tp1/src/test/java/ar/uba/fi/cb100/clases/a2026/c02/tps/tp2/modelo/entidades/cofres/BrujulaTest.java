package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.cofres;

import static org.junit.jupiter.api.Assertions.assertEquals;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.HeroeFalso;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Plano;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Posicion;
import org.junit.jupiter.api.Test;

public class BrujulaTest {

    @Test
    public void abrirGuardaLaBrujulaEnElInventario() {
        HeroeFalso heroe = new HeroeFalso();
        Brujula brujula = new Brujula();

        brujula.abrir(heroe, null);

        assertEquals(1, heroe.cantidadEnInventario("BRUJULA"));
    }

    @Test
    public void direccionHaciaUnaSalidaMasAbajoDicePorAbajo() {
        Brujula brujula = new Brujula();

        assertEquals(Brujula.ABAJO, brujula.direccionHacia(new Posicion(1, 1), new Posicion(5, 1)));
    }

    @Test
    public void direccionHaciaUnaSalidaMasArribaDicePorArriba() {
        Brujula brujula = new Brujula();

        assertEquals(Brujula.ARRIBA, brujula.direccionHacia(new Posicion(5, 1), new Posicion(1, 1)));
    }

    @Test
    public void direccionHaciaUnaSalidaALaDerechaDicePorLaDerecha() {
        Brujula brujula = new Brujula();

        assertEquals(Brujula.DERECHA, brujula.direccionHacia(new Posicion(1, 1), new Posicion(1, 5)));
    }

    @Test
    public void direccionHaciaUnaSalidaALaIzquierdaDicePorLaIzquierda() {
        Brujula brujula = new Brujula();

        assertEquals(Brujula.IZQUIERDA, brujula.direccionHacia(new Posicion(1, 5), new Posicion(1, 1)));
    }

    @Test
    public void direccionHaciaUnaSalidaEnDiagonalElijeElEjeConMasDistancia() {
        Brujula brujula = new Brujula();

        assertEquals(Brujula.DERECHA, brujula.direccionHacia(new Posicion(1, 1), new Posicion(2, 6)));
    }

    @Test
    public void direccionHaciaLaMismaPosicionDiceAca() {
        Brujula brujula = new Brujula();

        assertEquals(Brujula.ACA, brujula.direccionHacia(new Posicion(3, 3), new Posicion(3, 3)));
    }

    @Test
    public void direccionHaciaLaSalidaDelPlanoIndicaLaDireccionCorrecta() {
        String[] filas = {
                "#####",
                "#..S#",
                "#...#",
                "#...#",
                "#####"
        };
        Plano plano = new Plano(filas);
        Brujula brujula = new Brujula();

        // el heroe de mentira empieza en (1,1) y la salida esta en (1,3)
        assertEquals(Brujula.DERECHA, brujula.direccionHaciaLaSalida(plano, new HeroeFalso()));
    }

    @Test
    public void direccionHaciaLaSalidaDeUnPlanoSinSalidaDiceSinSalida() {
        String[] filas = {
                "#####",
                "#...#",
                "#...#",
                "#...#",
                "#####"
        };
        Plano plano = new Plano(filas);
        Brujula brujula = new Brujula();

        assertEquals(Brujula.SIN_SALIDA, brujula.direccionHaciaLaSalida(plano, new HeroeFalso()));
    }

    @Test
    public void direccionHaciaLaSalidaConElHeroeParadoEnLaSalidaDiceAca() {
        String[] filas = {
                "#####",
                "#S..#",
                "#...#",
                "#...#",
                "#####"
        };
        Plano plano = new Plano(filas);
        Brujula brujula = new Brujula();

        // el heroe de mentira empieza en (1,1), que es justo donde esta la salida
        assertEquals(Brujula.ACA, brujula.direccionHaciaLaSalida(plano, new HeroeFalso()));
    }
}