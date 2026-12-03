package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.motores;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.agenda.Agenda;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.Catalogo;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.Heroe;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.Jugador;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.monstruos.Cazador;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.monstruos.Monstruo;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Plano;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Posicion;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class MotorDeMonstruosTest {

    private MotorDeMonstruos motor;
    private Plano plano;
    private Heroe heroe;
    private Monstruo monstruo;
    private Agenda agenda;

    @BeforeEach
    void preparar() {

        // catalogo que siempre crea un cazador para evitar
        // que el resultado de las pruebas dependa del azar.
        Catalogo catalogo = new Catalogo() {
            @Override
            public Monstruo crearMonstruo(String nombre, Posicion posicion) {
                return new Cazador(posicion);
            }
        };

        plano = new Plano(new String[]{
                "#####",
                "#E.M#",
                "#...#",
                "#..S#",
                "#####"
        }, catalogo, new Random(1));

        Posicion entrada = new Posicion(1, 1);

        heroe = new Jugador(100, entrada);
        heroe.ubicarseEn(plano.obtenerCelda(entrada));

        monstruo = plano.monstruos().get(0);
        agenda = new Agenda();

        motor = new MotorDeMonstruos(
                new MotorDeInteracciones(catalogo));
    }

    @Test
    void elMonstruoSeAcercaAlHeroe() {
        motor.moverMonstruos(plano, heroe, agenda);

        assertEquals(new Posicion(1, 2), monstruo.localizar());
    }

    @Test
    void unMonstruoDormidoNoSeMueve() {
        monstruo.dormir();

        motor.moverMonstruos(plano, heroe, agenda);

        assertEquals(new Posicion(1, 3), monstruo.localizar());
    }

    @Test
    void unMonstruoDespertadoVuelveAMoverse() {
        monstruo.dormir();
        monstruo.despertar();

        motor.moverMonstruos(plano, heroe, agenda);

        assertEquals(new Posicion(1, 2), monstruo.localizar());
    }

    @Test
    void elMonstruoNoAtacaSiNoAlcanzaAlHeroe() {
        motor.moverMonstruos(plano, heroe, agenda);

        assertEquals(100, heroe.obtenerEnergia());
    }

    @Test
    void elMonstruoAtacaCuandoAlcanzaAlHeroe() {
        motor.moverMonstruos(plano, heroe, agenda);
        motor.moverMonstruos(plano, heroe, agenda);

        assertEquals(70, heroe.obtenerEnergia());
    }

    @Test
    void elMonstruoRegresaASuPosicionInicialDespuesDeAtacar() {
        motor.moverMonstruos(plano, heroe, agenda);
        motor.moverMonstruos(plano, heroe, agenda);

        assertEquals(new Posicion(1, 3), monstruo.localizar());
    }

    @Test
    void unPlanoSinMonstruosNoModificaAlHeroe() {
        Plano planoVacio = new Plano(new String[]{
                "#####",
                "#E..#",
                "#...#",
                "#..S#",
                "#####"
        });

        heroe.ubicarseEn(
                planoVacio.obtenerCelda(new Posicion(1, 1)));

        motor.moverMonstruos(planoVacio, heroe, agenda);

        assertEquals(100, heroe.obtenerEnergia());
        assertEquals(new Posicion(1, 1), heroe.localizar());
    }

    @Test
    void losMonstruosNoSeMuevenSiElHeroeEstaMuerto() {
        heroe.disminuirEnergia(100);

        motor.moverMonstruos(plano, heroe, agenda);

        assertFalse(heroe.estaVivo());
        assertEquals(new Posicion(1, 3), monstruo.localizar());
    }

    @Test
    void losMonstruosRestantesNoSeMuevenSiMuereElHeroe() {
        Catalogo catalogo = new Catalogo() {
            @Override
            public Monstruo crearMonstruo(String nombre, Posicion posicion) {
                return new Cazador(posicion);
            }
        };

        Plano planoConMonstruos = new Plano(new String[]{
                "######",
                "#EM.M#",
                "#....#",
                "#...S#",
                "######"
        }, catalogo, new Random(1));

        Posicion entrada = new Posicion(1, 1);

        Heroe heroeDebil = new Jugador(30, entrada);
        heroeDebil.ubicarseEn(planoConMonstruos.obtenerCelda(entrada));

        Monstruo segundo = planoConMonstruos.monstruos().get(1);
        Posicion posicionInicial = segundo.localizar();

        motor.moverMonstruos(planoConMonstruos, heroeDebil, agenda);

        assertFalse(heroeDebil.estaVivo());
        assertEquals(posicionInicial, segundo.localizar());
    }
}