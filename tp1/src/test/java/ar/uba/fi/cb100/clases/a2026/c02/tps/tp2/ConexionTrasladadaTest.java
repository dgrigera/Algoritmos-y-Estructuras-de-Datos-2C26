package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.Juego.Direccion;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.cofres.CofreDePuntos;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Mazmorra;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Plano;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Posicion;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.sesion.Dificultad;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.sesion.Partida;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.utilidades.ConfiguracionesDePrueba;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/*
 * cuando una escalera (o un pasillo) traslada al heroe, la celda donde
 * queda tambien interactua en el mismo paso: un cofre en el destino se
 * abre ahi mismo y no en el paso siguiente.
 *
 * la situación del test: la escalera de arriba lleva de vuelta a la de
 * abajo, entonces el "destino" que el heroe pisa al subir es la escalera
 * de arriba, y el cofre esta parado ENCIMA de esa celda (una entidad puede
 * estar sobre una conexion). al pisar la escalera de abajo el heroe
 * aparece arriba, y el cofre que estaba encima de la escalera de arriba
 * debe abrirse en ese mismo paso.
 */
class ConexionTrasladadaTest {

    /** dos pisos: el cofre queda parado encima de la escalera superior,
     *  que es la celda destino de la escalera inferior */
    @Test
    void elCofreEnElDestinoDeLaEscaleraSeAbreEnElMismoPaso() {
        Plano pisoBajo = new Plano(new String[]{
                "#####",
                "#E..#",
                "#...#",
                "#...#",
                "#####"
        });
        Plano pisoAlto = new Plano(new String[]{
                "#####",
                "#...#",
                "#...#",
                "#.S.#",
                "#####"
        });
        Mazmorra mazmorra = new Mazmorra();
        mazmorra.agregarTablero(java.util.List.of(pisoBajo, pisoAlto));
        mazmorra.armarMundo();

        Posicion escaleraArriba = buscar(pisoAlto);
        CofreDePuntos cofre = new CofreDePuntos();
        pisoAlto.obtenerCelda(escaleraArriba).entrar(cofre); // el cofre, sobre la escalera de arriba

        Partida partida = Partida.nueva(
                mazmorra,
                "Jugador de prueba",
                Dificultad.FACIL,
                ConfiguracionesDePrueba.conEnergia(100)
        );

        Juego juego = new Juego(partida);

        caminarHastaLaEscalera(juego, pisoBajo); // pisa la escalera de abajo y sube

        assertEquals(1, partida.cofresAbiertos(), "el cofre del destino se abre en el mismo paso");
        assertEquals(escaleraArriba, partida.heroe().localizar());
        assertEquals(2, partida.mazmorra().tablero(0).cantidadDePisos());
    }

    /** camina al heroe hasta la unica celda de escalera del piso bajo */
    private void caminarHastaLaEscalera(Juego juego, Plano piso) {
        int filaEscalera = -1, columnaEscalera = -1;

        for (int fila = 0; fila < piso.filas(); fila++) {
            for (int columna = 0; columna < piso.columnas(); columna++) {
                if (piso.obtenerCelda(new Posicion(fila, columna)).esConexion()) {
                    filaEscalera = fila;
                    columnaEscalera = columna;
                }
            }
        }

        Partida partida = juego.partida();
        Posicion dondeEsta = partida.heroe().localizar();

        while (dondeEsta.fila() < filaEscalera) {
            juego.mover(Direccion.ABAJO);
            dondeEsta = partida.heroe().localizar();
        }
        while (dondeEsta.columna() < columnaEscalera) {
            juego.mover(Direccion.DERECHA);
            dondeEsta = partida.heroe().localizar();
        }
    }

    /** @return la posicion de la escalera del piso alto (donde el heroe
     *  aparece al subirse) */
    private Posicion buscar(Plano piso) {
        for (int fila = 0; fila < piso.filas(); fila++) {
            for (int columna = 0; columna < piso.columnas(); columna++) {
                if (piso.obtenerCelda(new Posicion(fila, columna)).esConexion()) {
                    return new Posicion(fila, columna);
                }
            }
        }
        throw new AssertionError("no hay escalera en el piso");
    }
}
