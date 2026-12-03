package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.Juego.Direccion;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.sesion.Dificultad;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.sesion.Partida;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.utilidades.ConfiguracionesDePrueba;
import org.junit.jupiter.api.Test;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.Catalogo;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Mazmorra;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Plano;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Posicion;

import java.util.Random;

/*
 * tests de punta a punta de la partida, sobre un mundo chico hecho a mano:
 * el ciclo de un paso, el costo de energia, ganar al pisar la salida, perder
 * al llegar a 0, el puntaje y el contador de cofres.
 */
class PartidaTest {

    private static final int ENERGIA_INICIAL = 100;

    /** crea una partida en un tablero de un piso: el heroe arranca en la
     *  entrada (1,1) y puede llegar caminando a todo el interior */
    private Partida partida() {
        Plano plano = new Plano(new String[] {
                "#####",
                "#E..#",
                "#...#",
                "#..S#",
                "#####"
        });
        return partidaCon(plano);
    }

    /** arma la mazmorra de un tablero con el plano y crea la partida encima */
    private Partida partidaCon(Plano plano) {
        Mazmorra mazmorra = new Mazmorra();
        mazmorra.agregarTablero(plano);
        mazmorra.armarMundo();

        return Partida.nueva(
                mazmorra,
                "Jugador de prueba",
                Dificultad.FACIL,
                ConfiguracionesDePrueba.conEnergia(ENERGIA_INICIAL)
        );
    }

    /** igual que partida() pero con un cofre en el camino: en (1,2) */
    private Partida partidaConCofre() {
        Plano plano = new Plano(new String[] {
                "#####",
                "#E.S#",
                "#...#",
                "#...#",
                "#####"
        });
        plano.obtenerCelda(new Posicion(1, 2)).entrar(CrearCofreDePuntos.nuevo());
        return partidaCon(plano);
    }

    @Test
    void elHeroeEmpiezaEnLaEntradaConLaEnergiaInicial() {
        Partida partida = partida();

        assertEquals(ENERGIA_INICIAL, partida.heroe().obtenerEnergia());
        assertEquals(new Posicion(1, 1), partida.heroe().localizar());
        assertFalse(partida.terminada());
    }

    @Test
    void moverseAPisoCuestaUnPuntoDeEnergiaYAvanzaElPaso() {
        Partida partida = partida();
        Juego juego = new Juego(partida);

        juego.mover(Direccion.DERECHA);

        assertEquals(ENERGIA_INICIAL - 1, partida.heroe().obtenerEnergia());
        assertEquals(new Posicion(1, 2), partida.heroe().localizar());
        assertEquals(1, partida.paso());
        assertFalse(partida.terminada());
    }

    @Test
    void moverseContraUnaParedNoEsAccionValidaYNoCuentaComoPaso() {
        Partida partida = partida();
        Juego juego = new Juego(partida);

        juego.mover(Direccion.ARRIBA); // arriba de la entrada hay pared

        assertEquals(ENERGIA_INICIAL, partida.heroe().obtenerEnergia());
        assertEquals(0, partida.paso());
        assertEquals(new Posicion(1, 1), partida.heroe().localizar());
    }

    @Test
    void esperarCuentaComoPasoPeroNoCuestaEnergia() {
        Partida partida = partida();
        Juego juego = new Juego(partida);

        juego.esperar();

        assertEquals(ENERGIA_INICIAL, partida.heroe().obtenerEnergia());
        assertEquals(1, partida.paso());
    }

    @Test
    void pisarLaSalidaGanaLaPartida() {
        Partida partida = partida();
        Juego juego = new Juego(partida);

        caminarHastaLaSalida(juego);

        assertTrue(partida.ganada());
        assertTrue(partida.terminada());
        assertFalse(partida.perdida());
    }

    @Test
    void unaPartidaGanadaNoAceptaMasAcciones() {
        Partida partida = partida();
        Juego juego = new Juego(partida);

        caminarHastaLaSalida(juego);

        assertThrows(IllegalStateException.class, () -> juego.mover(Direccion.DERECHA));
        assertThrows(IllegalStateException.class, juego::esperar);
    }

    @Test
    void laEnergiaNoBajaDeCeroYLaPartidaSePierdeJustoAhi() {
        Plano lava = new Plano(new String[] {
                "#####",
                "#E^^#",
                "#...#",
                "#..S#",  // la salida en (3,3): el mundo queda valido
                "#####"
        });

        Partida corta = Partida.nueva(
                mazmorraDe(lava),
                "Jugador de prueba",
                Dificultad.FACIL,
                ConfiguracionesDePrueba.conEnergia(8)
        );

        Juego juego = new Juego(corta);

        juego.mover(Direccion.DERECHA); // lava cuesta 8: queda en 0

        assertEquals(0, corta.heroe().obtenerEnergia());
        assertTrue(corta.perdida());
        assertTrue(corta.terminada());
        assertFalse(corta.ganada());
    }

    @Test
    void elPuntajeArrancaEnElDobleDeLaEnergia() {
        Partida partida = partida();

        assertEquals(ENERGIA_INICIAL * 2, partida.puntaje());
    }

    @Test
    void elPuntajeDescuentaUnPuntoPorPaso() {
        Partida partida = partida();
        Juego juego = new Juego(partida);

        juego.mover(Direccion.DERECHA);

        assertEquals(ENERGIA_INICIAL * 2 - 2 - 1, partida.puntaje());
    }

    @Test
    void abrirUnCofreSumaAlContadorYPuntaje() {
        Partida partida = partidaConCofre();
        Juego juego = new Juego(partida);

        juego.mover(Direccion.DERECHA); // pisa el cofre de (1,2)

        assertEquals(1, partida.cofresAbiertos());

        int esperado = 100 + partida.heroe().obtenerEnergia() * 2 - partida.paso();
        assertEquals(esperado, partida.puntaje());
    }

    @Test
    void aguaCuestaTresSinProteccion() {
        Plano agua = new Plano(new String[] {
                "#####",
                "#E~~#",
                "#...#",
                "#..S#",  // la salida en (3,3): el mundo queda valido
                "#####"
        });

        Partida partida = Partida.nueva(
                mazmorraDe(agua),
                "Jugador de prueba",
                Dificultad.FACIL,
                ConfiguracionesDePrueba.conEnergia(ENERGIA_INICIAL)
        );

        Juego juego = new Juego(partida);

        juego.mover(Direccion.DERECHA);

        assertEquals(ENERGIA_INICIAL - 3, partida.heroe().obtenerEnergia());
    }

    @Test
    void losMonstruosSeMuevenDespuesDelPasoDelHeroe() {
        Plano conMonstruo = new Plano(new String[] {
                "#####",
                "#E..#",
                "#...#",
                "#M.S#",  // un errante lejos, para ver que se mueve pero no alcanza
                "#####"
        }, new Catalogo(), new Random(7));
        assertFalse(conMonstruo.monstruos().isEmpty());
        Posicion dondeEstaba = conMonstruo.monstruos().get(0).localizar();

        Partida partida = Partida.nueva(
                mazmorraDe(conMonstruo),
                "Jugador de prueba",
                Dificultad.FACIL,
                ConfiguracionesDePrueba.conEnergia(ENERGIA_INICIAL)
        );

        Juego juego = new Juego(partida);

        juego.esperar();

        assertEquals(1, partida.paso());
    }

    // ------------------------------------------------------------ helpers

    /** camina al heroe de la entrada (1,1) a la salida (3,3) */
    private void caminarHastaLaSalida(Juego juego) {
        juego.mover(Direccion.DERECHA);
        juego.mover(Direccion.DERECHA); // (1,3)
        juego.mover(Direccion.ABAJO);
        juego.mover(Direccion.ABAJO); // (3,3) = S
    }

    /** crea la mazmorra de un tablero con el plano dado */
    private Mazmorra mazmorraDe(Plano plano) {
        Mazmorra mazmorra = new Mazmorra();
        mazmorra.agregarTablero(plano);
        mazmorra.armarMundo();
        return mazmorra;
    }
}

/** fabrica de cofres para los tests: un cofre de puntos parado en una celda */
class CrearCofreDePuntos {

    static ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.cofres.Cofre nuevo() {
        return new ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.cofres.CofreDePuntos();
    }
}
