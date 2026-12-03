package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.cofres;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.Random;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.HeroeFalso;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Plano;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Posicion;
import org.junit.jupiter.api.Test;

public class TeletransportadorTest {

    @Test
    public void elegirDestinoDevuelveLaUnicaCeldaDePisoLibre() {
        String[] filas = {
                "#####",
                "#####",
                "##.##",
                "#####",
                "#####"
        };
        Plano plano = new Plano(filas);
        Teletransportador teletransportador = new Teletransportador();

        Posicion destino = teletransportador.elegirDestino(plano, new Random(1));

        assertEquals(new Posicion(2, 2), destino);
    }

    @Test
    public void elegirDestinoSinCeldasLibresDevuelveNull() {
        String[] filas = {
                "#####",
                "#####",
                "#####",
                "#####",
                "#####"
        };
        Plano plano = new Plano(filas);
        Teletransportador teletransportador = new Teletransportador();

        assertNull(teletransportador.elegirDestino(plano, new Random(1)));
    }

    @Test
    public void elegirDestinoSiempreDevuelveUnPisoComun() {
        String[] filas = {
                "#####",
                "#E..#",
                "#.~.#",
                "#..S#",
                "#####"
        };
        Plano plano = new Plano(filas);
        Teletransportador teletransportador = new Teletransportador();
        Random azar = new Random(1);

        for (int intento = 0; intento < 50; intento++) {
            Posicion destino = teletransportador.elegirDestino(plano, azar);
            assertEquals('.', plano.obtenerCelda(destino).simbolo());
        }
    }

    @Test
    public void abrirLlevaAlHeroeALaUnicaCeldaDePisoLibre() {
        String[] filas = {
                "#####",
                "#####",
                "##.##",
                "#####",
                "#####"
        };
        Plano plano = new Plano(filas);
        Teletransportador teletransportador = new Teletransportador();
        teletransportador.ubicarseEnPlano(plano); //el cofre necesita conocer el plano para abrirse
        HeroeFalso heroe = new HeroeFalso();

        teletransportador.abrir(heroe, null); //la agenda no se usa en este tipo

        assertEquals(new Posicion(2, 2), heroe.localizar());
    }

    @Test
    public void abrirSinPlanoNoMueveAlHeroe() {
        Teletransportador teletransportador = new Teletransportador();
        HeroeFalso heroe = new HeroeFalso();
        Posicion posicionAntes = heroe.localizar();

        teletransportador.abrir(heroe, null);

        assertEquals(posicionAntes, heroe.localizar());
    }
}