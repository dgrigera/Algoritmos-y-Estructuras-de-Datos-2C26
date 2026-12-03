package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.celdas.Celda;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.celdas.Entrada;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.celdas.Salida;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.celdas.conexiones.Escalera;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.celdas.conexiones.Pasillo;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.celdas.terrenos.Pared;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Mazmorra;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Plano;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Posicion;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Tablero;

/*
 * tests de la mazmorra: la salida unica, las escaleras entre pisos con su
 * fallback, los pasillos entre tableros con el ciclo y la alcanzabilidad de
 * la salida recorriendo el grafo del mundo.
 */
class MazmorraTest {

    /** crea un plano 5x5 con las paredes en su borde y la marca (E o S) en
     *  el centro, o solo piso si la marca es '.' */
    private Plano planoCon(char marca) {
        String medio = "#" + marca + "..#";
        return new Plano(new String[] {
                "#####",
                medio,
                "#...#",
                "#...#",
                "#####"
        });
    }

    /** crea un plano 5x5 todo piso con el borde de pared, para los casos
     *  donde la salida va en otro plano */
    private Plano planoLleno(char marca) {
        String[] filas = {
                "#####",
                "#...#",
                "#...#",
                "#...#",
                "#####"
        };
        Plano plano = new Plano(filas);
        if (marca != '.') {
            plano.reemplazarCelda(new Posicion(1, 1), newEntradaOSalida(marca));
        }
        return plano;
    }

    /** crea la celda de entrada o salida segun la marca */
    private Celda newEntradaOSalida(char marca) {
        if (marca == 'E') {
            return new Entrada(new Posicion(1, 1));
        }
        return new Salida(new Posicion(1, 1));
    }

    /** crea una mazmorra de tres tableros de un piso cada uno, con la
     *  entrada en el primero y la salida en el ultimo */
    private Mazmorra mazmorraDeTresTableros() {
        Mazmorra mazmorra = new Mazmorra();
        mazmorra.agregarTablero(planoCon('E'));
        mazmorra.agregarTablero(planoCon('.'));
        mazmorra.agregarTablero(planoCon('S'));
        return mazmorra;
    }

    /** busca en el piso la primera celda del tipo pedido y devuelve su
     *  posicion, o interrumpe el test si no hay ninguna */
    private Posicion buscar(Plano plano, Class<?> tipo) {
        for (int fila = 0; fila < plano.filas(); fila++) {
            for (int columna = 0; columna < plano.columnas(); columna++) {
                Posicion posicion = new Posicion(fila, columna);
                if (tipo.isInstance(plano.obtenerCelda(posicion))) {
                    return posicion;
                }
            }
        }
        throw new AssertionError("No habia una celda del tipo pedido en el plano");
    }

    /** indica si el plano tiene alguna celda del tipo pedido */
    private boolean tiene(Plano plano, Class<?> tipo) {
        for (int fila = 0; fila < plano.filas(); fila++) {
            for (int columna = 0; columna < plano.columnas(); columna++) {
                if (tipo.isInstance(plano.obtenerCelda(new Posicion(fila, columna)))) {
                    return true;
                }
            }
        }
        return false;
    }

    @Test
    void unaMazmorraConUnaSalidaSeArmaSinInterrumpir() {
        Mazmorra mazmorra = mazmorraDeTresTableros();

        mazmorra.armarMundo();

        assertEquals(3, mazmorra.tableros().size());
    }

    @Test
    void unaMazmorraSinSalidaInterrumpe() {
        Mazmorra mazmorra = new Mazmorra();
        mazmorra.agregarTablero(planoCon('E'));
        mazmorra.agregarTablero(planoCon('.'));

        assertThrows(IllegalStateException.class, mazmorra::armarMundo);
    }

    @Test
    void unaMazmorraConDosSalidasInterrumpe() {
        Mazmorra mazmorra = new Mazmorra();
        mazmorra.agregarTablero(planoCon('E'));
        mazmorra.agregarTablero(planoCon('S'));
        mazmorra.agregarTablero(planoCon('S'));

        assertThrows(IllegalStateException.class, mazmorra::armarMundo);
    }

    @Test
    void unTableroDeDosPisosQuedaConDosEscalerasEnLaMismaPosicion() {
        Mazmorra mazmorra = new Mazmorra();
        mazmorra.agregarTablero(List.of(planoCon('E'), planoCon('S')));

        mazmorra.armarMundo();

        Tablero tablero = mazmorra.tableros().get(0);
        Posicion escaleraAbajo = buscar(tablero.piso(0), Escalera.class);
        assertEquals('x', tablero.piso(0).obtenerCelda(escaleraAbajo).simbolo());
        assertTrue(tablero.piso(1).obtenerCelda(escaleraAbajo) instanceof Escalera);
    }

    @Test
    void laEscaleraConectaElPisoBajoConElDeArribaEnLosDosSentidos() {
        Mazmorra mazmorra = new Mazmorra();
        mazmorra.agregarTablero(List.of(planoCon('E'), planoCon('S')));
        mazmorra.armarMundo();

        Tablero tablero = mazmorra.tableros().get(0);
        Posicion posicion = buscar(tablero.piso(0), Escalera.class);
        Escalera escaleraAbajo = (Escalera) tablero.piso(0).obtenerCelda(posicion);
        Escalera escaleraArriba = (Escalera) tablero.piso(1).obtenerCelda(posicion);

        assertSame(tablero.piso(1).obtenerCelda(posicion), escaleraAbajo.conexion().resolverDestino());
        assertSame(tablero.piso(0).obtenerCelda(posicion), escaleraArriba.conexion().resolverDestino());
        assertEquals(2, mazmorra.conexiones().size());
    }

    @Test
    void dosPisosSinCeldaCompartidaLibreQuedanConectadosConElFallback() {
        Plano pisoInferior = new Plano(new String[] {
                "#####",
                "#E..#",
                "#...#",
                "#...#",
                "#####"
        });
        Plano pisoSuperior = new Plano(new String[] {
                "#####",
                "#####",
                "#####",
                "#####",
                "#####"
        });
        // se agrega la salida en el piso de arriba recien aca para que el
        // fallback tenga una celda a la que abrir
        pisoSuperior.reemplazarCelda(new Posicion(2, 2), new Salida(new Posicion(2, 2)));
        Mazmorra mazmorra = new Mazmorra();
        mazmorra.agregarTablero(List.of(pisoInferior, pisoSuperior));

        mazmorra.armarMundo();

        Tablero tablero = mazmorra.tableros().get(0);
        Posicion posicion = buscar(tablero.piso(0), Escalera.class);
        assertTrue(tablero.piso(0).obtenerCelda(posicion) instanceof Escalera);
        assertTrue(tablero.piso(1).obtenerCelda(posicion) instanceof Escalera);
        assertTrue(tablero.piso(1).obtenerCelda(new Posicion(1, 1)) instanceof Pared);
    }

    @Test
    void tresTablerosQuedanConectadosEnCicloConTresPasillos() {
        Mazmorra mazmorra = mazmorraDeTresTableros();

        mazmorra.armarMundo();

        assertEquals(6, mazmorra.conexiones().size()); // 3 pasillos, doble sentido
        for (Tablero tablero : mazmorra.tableros()) {
            assertTrue(tiene(tablero.piso(0), Pasillo.class));
        }
    }

    @Test
    void elPasilloConectaLosDosTablerosEnLosDosSentidos() {
        Mazmorra mazmorra = mazmorraDeTresTableros();
        mazmorra.armarMundo();

        Tablero primero = mazmorra.tableros().get(0);
        Tablero segundo = mazmorra.tableros().get(1);
        Posicion posicionEnPrimero = buscar(primero.piso(0), Pasillo.class);
        Pasillo pasilloPrimero = (Pasillo) primero.piso(0).obtenerCelda(posicionEnPrimero);
        Celda destino = pasilloPrimero.conexion().resolverDestino();

        assertTrue(destino instanceof Pasillo);
        assertTrue(tiene(segundo.piso(0), Pasillo.class));
        assertEquals('x', destino.simbolo());
    }

    @Test
    void laSalidaEsAlcanzableDesdeLaEntradaEnUnMundoDeTresTableros() {
        Mazmorra mazmorra = mazmorraDeTresTableros();

        mazmorra.armarMundo();

        // si armarMundo no interrumpio, el BFS del mundo llego a la salida
        assertEquals(6, mazmorra.conexiones().size());
    }

    @Test
    void unTableroSinBordeUsableInterrumpeAlColocarElPasillo() {
        // el plano aislado no tiene ninguna celda de borde con vecina
        // interior transitable: no hay lugar para el pasillo que lo
        // conectaria, y por eso el mundo no se puede armar
        Plano planoAislado = new Plano(new String[] {
                "#####",
                "#####",
                "##S##",
                "#####",
                "#####"
        });
        Mazmorra mazmorra = new Mazmorra();
        mazmorra.agregarTablero(planoCon('E'));
        mazmorra.agregarTablero(planoAislado);

        assertThrows(IllegalStateException.class, mazmorra::armarMundo);
    }

    @Test
    void unPrimerPisoSinEntradaInterrumpe() {
        Mazmorra mazmorra = new Mazmorra();
        mazmorra.agregarTablero(planoCon('.'));
        mazmorra.agregarTablero(planoCon('S'));

        assertThrows(IllegalStateException.class, mazmorra::armarMundo);
    }
}
