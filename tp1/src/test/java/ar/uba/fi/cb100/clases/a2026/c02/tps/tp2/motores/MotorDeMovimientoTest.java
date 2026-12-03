package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.motores;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.Heroe;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.Jugador;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Plano;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Posicion;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MotorDeMovimientoTest {

    private MotorDeMovimiento motor;
    private Plano plano;
    private Heroe heroe;

    @BeforeEach
    void preparar() {
        motor = new MotorDeMovimiento();

        plano = new Plano(new String[]{
                "#####",
                "#E.~#",
                "#...#",
                "#..S#",
                "#####"
        });

        Posicion entrada = new Posicion(1, 1);
        heroe = new Jugador(100, entrada);
        heroe.ubicarseEn(plano.obtenerCelda(entrada));
    }

    @Test
    void permiteMoverseACeldaVecinaTransitable() {
        assertTrue(motor.puedeMover(
                heroe, plano, new Posicion(1, 2)));
    }

    @Test
    void impideMoverseContraUnaPared() {
        assertFalse(motor.puedeMover(
                heroe, plano, new Posicion(0, 1)));
    }

    @Test
    void impideMoverseEnDiagonal() {
        assertFalse(motor.puedeMover(
                heroe, plano, new Posicion(2, 2)));
    }

    @Test
    void impideMoverseFueraDelPlano() {
        assertFalse(motor.puedeMover(
                heroe, plano, new Posicion(-1, 1)));
    }

    @Test
    void moverAlHeroeActualizaSuPosicion() {
        Posicion destino = new Posicion(1, 2);

        motor.moverHeroe(heroe, plano, destino);

        assertEquals(destino, heroe.localizar());
    }

    @Test
    void caminarSobrePisoDescuentaUnaUnidadDeEnergia() {
        motor.moverHeroe(heroe, plano, new Posicion(1, 2));

        assertEquals(99, heroe.obtenerEnergia());
    }

    @Test
    void caminarSobreAguaDescuentaTresUnidadesDeEnergia() {
        motor.moverHeroe(heroe, plano, new Posicion(1, 2));
        motor.moverHeroe(heroe, plano, new Posicion(1, 3));

        assertEquals(96, heroe.obtenerEnergia());
    }

    @Test
    void movimientoInvalidoNoModificaAlHeroe() {
        assertThrows(IllegalArgumentException.class,
                () -> motor.moverHeroe(
                        heroe, plano, new Posicion(0, 1)));

        assertEquals(100, heroe.obtenerEnergia());
        assertEquals(new Posicion(1, 1), heroe.localizar());
    }
}