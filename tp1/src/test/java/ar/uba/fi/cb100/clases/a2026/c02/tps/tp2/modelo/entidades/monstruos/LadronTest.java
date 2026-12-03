package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.monstruos;

import static org.junit.jupiter.api.Assertions.assertEquals;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.HeroeFalso;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.cofres.Llave;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.Heroe;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.Jugador;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Plano;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Posicion;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertSame;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class LadronTest {

    @Test
    public void alAlcanzarAlHeroeVuelveASuPosicionInicial() {
        Heroe heroe = new Jugador(100, new Posicion(1, 1));
        Ladron ladron = new Ladron(new Posicion(5, 5), "LLAVE");

        ladron.alAlcanzarAlHeroe(heroe, null);

        assertEquals(new Posicion(5, 5), ladron.localizar());
    }

    @Test
    public void decidirMovimientoEligeUnaVecinaTransitable() {
        String[] filas = {
                "#####",
                "#...#",
                "#...#",
                "#...#",
                "#####"
        };
        Plano plano = new Plano(filas);
        Ladron ladron = new Ladron(new Posicion(2, 2), "LLAVE");

        Posicion destino = ladron.decidirMovimiento(plano, new Posicion(1, 1));

        assertTrue(plano.vecinasTransitables(new Posicion(2, 2)).contains(destino));
    }

    @Test
    public void alAlcanzarAlHeroeLeRobaElObjetoDelInventario() {
        HeroeFalso heroe = new HeroeFalso();
        heroe.anadirAlInventario("LLAVE", 1);
        Ladron ladron = new Ladron(new Posicion(5, 5), "LLAVE");

        ladron.alAlcanzarAlHeroe(heroe, null);

        assertEquals(0, heroe.cantidadEnInventario("LLAVE"));
    }

    @Test
    public void alAlcanzarAlHeroeSinElObjetoIgualVuelveASuPosicionInicial() {
        String[] filas = {
                "#####",
                "#...#",
                "#...#",
                "#...#",
                "#####"
        };
        Plano plano = new Plano(filas);
        Posicion inicial = new Posicion(2, 2);
        Ladron ladron = new Ladron(inicial, Llave.NOMBRE_EN_INVENTARIO);
        ladron.ubicarseEnPlano(plano); // como lo hace el plano al crearlo, asi sabe a que celda volver
        HeroeFalso heroe = new HeroeFalso();
        ladron.mover(plano, new Posicion(1, 1));

        ladron.alAlcanzarAlHeroe(heroe, null);

        assertEquals(0, heroe.cantidadEnInventario(Llave.NOMBRE_EN_INVENTARIO));
        assertEquals(inicial, ladron.localizar());
        assertSame(plano.obtenerCelda(inicial), ladron.celda()); // vuelve a la celda, no solo a la posicion
    }
}