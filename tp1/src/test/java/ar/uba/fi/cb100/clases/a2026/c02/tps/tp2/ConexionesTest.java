package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.agenda.Agenda;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.celdas.Celda;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.Jugador;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Mazmorra;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Plano;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Posicion;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Tablero;
import org.junit.jupiter.api.Test;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.celdas.conexiones.Escalera;

class ConexionesTest {

    private static final Posicion POSICION = new Posicion(1, 1);
    private static final Posicion OTRA = new Posicion(2, 2);

    @Test
    void pisarUnaEscaleraConectadaReubicaAlHeroeEnElDestino() {
        Mazmorra mazmorra = new Mazmorra();
        mazmorra.agregarTablero(List.of(
                planoRelleno('E'),
                planoRelleno('S')));
        mazmorra.armarMundo();

        Tablero tablero = mazmorra.tableros().get(0);
        Escalera escalera = buscarPrimeraEscalera(tablero.piso(0));
        Jugador heroe = new Jugador(100, escalera.posicion());

        escalera.pisar(heroe, new Agenda());

        Celda celdaDestino = tablero.piso(1).obtenerCelda(escalera.posicion());
        assertSame(celdaDestino, heroe.celda());
        assertEquals(escalera.posicion(), heroe.localizar());
    }

    /**
     * devuelve la primera escalera del plano
     */
    private Escalera buscarPrimeraEscalera(Plano plano) {
        for (int fila = 0; fila < plano.filas(); fila++) {
            for (int columna = 0; columna < plano.columnas(); columna++) {
                Celda celda = plano.obtenerCelda(new Posicion(fila, columna));
                if (celda instanceof Escalera escalera) {
                    return escalera;
                }
            }
        }
        throw new AssertionError("No habia escalera en el plano");
    }

    @Test
    void pisarUnaEscaleraSinConectarInterrumpe() {
        Escalera escalera = new Escalera(POSICION);
        Jugador heroe = new Jugador(100, POSICION);

        assertThrows(IllegalStateException.class, () -> escalera.pisar(heroe, new Agenda()));
    }

    @Test
    void unTableroConDosPisosQuedaConectadoPorUnaEscalera() {
        Mazmorra mazmorra = new Mazmorra();
        mazmorra.agregarTablero(List.of(
                planoRelleno('E'),
                planoRelleno('S')));

        mazmorra.armarMundo();

        Tablero tablero = mazmorra.tableros().get(0);
        assertEquals(2, tablero.cantidadDePisos());
        boolean hayEscalera = false;
        for (int fila = 0; fila < 5 && !hayEscalera; fila++) {
            for (int columna = 0; columna < 5 && !hayEscalera; columna++) {
                Celda celda = tablero.piso(0).obtenerCelda(new Posicion(fila, columna));
                if (celda instanceof Escalera) {
                    hayEscalera = true;
                    assertEquals('x', celda.simbolo());
                    // la escalera de arriba tambien existe en el piso 1
                    assertTrue(tablero.piso(1).obtenerCelda(new Posicion(fila, columna)) instanceof Escalera);
                }
            }
        }
        assertTrue(hayEscalera);
    }

    @Test
    void laEscaleraDelTableroLlevaDelPisoBajoAlAlto() {
        Mazmorra mazmorra = new Mazmorra();
        mazmorra.agregarTablero(List.of(
                planoRelleno('E'),
                planoRelleno('S')));

        mazmorra.armarMundo();

        Tablero tablero = mazmorra.tableros().get(0);
        // buscamos la escalera del piso bajo
        for (int fila = 0; fila < 5; fila++) {
            for (int columna = 0; columna < 5; columna++) {
                Celda celda = tablero.piso(0).obtenerCelda(new Posicion(fila, columna));
                if (celda instanceof Escalera escalera) {
                    Celda destino = escalera.conexion().resolverDestino();
                    assertSame(tablero.piso(1).obtenerCelda(new Posicion(fila, columna)), destino);
                    return;
                }
            }
        }
        throw new AssertionError("No habia escalera en el piso bajo");
    }

    @Test
    void agregarUnPlanoNullInterrumpe() {
        Mazmorra mazmorra = new Mazmorra();

        assertThrows(NullPointerException.class, () -> mazmorra.agregarTablero((Plano) null));
    }

    /**
     * crea un plano 5x5 completamente libre, con una E (o S) en el centro
     */
    private Plano planoRelleno(char marco) {
        String medio = "#" + marco + "..#";
        return new Plano(new String[] {
                "#####",
                medio,
                "#...#",
                "#...#",
                "#####"
        });
    }
}
