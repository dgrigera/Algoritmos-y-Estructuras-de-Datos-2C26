package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2;

import static org.junit.jupiter.api.Assertions.assertSame;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.Juego.Direccion;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.sesion.Dificultad;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.sesion.Partida;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.utilidades.ConfiguracionesDePrueba;
import org.junit.jupiter.api.Test;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Mazmorra;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Plano;

import java.util.List;

/*
 * la celda del heroe conoce su plano: al cruzar una escalera, la partida
 * sabe en que plano quedo sin recorrer el mundo.
 */
class PlanoActualTest {

    @Test
    void cruzarLaEscaleraActualizaElPlanoActual() {
        Plano bajo = new Plano(new String[]{"#####","#E..#","#...#","#...#","#####"});
        Plano alto = new Plano(new String[]{"#####","#...#","#...#","#.S.#","#####"});
        Mazmorra mazmorra = new Mazmorra();
        mazmorra.agregarTablero(List.of(bajo, alto));
        mazmorra.armarMundo();

        Partida partida = Partida.nueva(
                mazmorra,
                "Jugador de prueba",
                Dificultad.FACIL,
                ConfiguracionesDePrueba.conEnergia(100)
        );

        Juego juego = new Juego(partida);

        assertSame(bajo, partida.planoActual());

        juego.mover(Direccion.DERECHA); // pisa la escalera de (1,2) y sube

        assertSame(alto, partida.planoActual());
    }
}
