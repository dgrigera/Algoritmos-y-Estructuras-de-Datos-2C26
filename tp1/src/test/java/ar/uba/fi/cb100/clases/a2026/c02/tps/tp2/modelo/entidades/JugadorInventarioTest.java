package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Posicion;

/**
 * prueba el inventario del jugador real: anadir, consultar y usar objetos
 */
class JugadorInventarioTest {

    private static final String OBJETO = "LLAVE";
    private static final int ENERGIA_INICIAL = 100;

    private Jugador jugador;

    @BeforeEach
    void crearJugador() {
        jugador = new Jugador(ENERGIA_INICIAL, new Posicion(1, 1));
    }

    @Test
    void unObjetoQueNuncaSeAnadioNoSeTiene() {
        assertFalse(jugador.tieneObjeto(OBJETO));
    }

    @Test
    void unObjetoAnadidoSeTiene() {
        jugador.anadirAlInventario(OBJETO, 1);

        assertTrue(jugador.tieneObjeto(OBJETO));
    }

    @Test
    void usarUnObjetoGastaUnaUnidad() {
        jugador.anadirAlInventario(OBJETO, 1);

        assertTrue(jugador.usarObjetoDelInventario(OBJETO));
        assertFalse(jugador.tieneObjeto(OBJETO));
    }

    @Test
    void anadirVariasVecesSumaLasUnidades() {
        jugador.anadirAlInventario(OBJETO, 2);
        jugador.anadirAlInventario(OBJETO, 1);

        assertTrue(jugador.usarObjetoDelInventario(OBJETO));
        assertTrue(jugador.usarObjetoDelInventario(OBJETO));
        assertTrue(jugador.usarObjetoDelInventario(OBJETO));
        assertFalse(jugador.usarObjetoDelInventario(OBJETO));
    }

    @Test
    void usarUnObjetoQueNoSeTieneDevuelveFalse() {
        assertFalse(jugador.usarObjetoDelInventario(OBJETO));
    }
}