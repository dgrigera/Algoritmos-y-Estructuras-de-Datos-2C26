package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.agenda.Agenda;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.celdas.Celda;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.Catalogo;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.Heroe;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.HeroeFalso;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.Jugador;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.cofres.BotasDeLava;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.cofres.ZapatosDeAgua;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.monstruos.Errante;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.monstruos.Monstruo;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Plano;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Posicion;
import org.junit.jupiter.api.Test;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.celdas.terrenos.Piso;

class CeldaTest {

    private static final String[] PLANO_VALIDO = {
        "#####",
        "#.~C#",
        "#.^.#",
        "#EMS#",
        "#####"
    };

    private static final int FILA_COFRE = 1;
    private static final int COLUMNA_COFRE = 3;
    private static final int FILA_PISO = 1;
    private static final int COLUMNA_PISO = 1;

    @Test
    void laCeldaConoceLaPosicionQueLeDioElPlano() {
        Plano plano = new Plano(PLANO_VALIDO);

        Celda piso = plano.obtenerCelda(new Posicion(FILA_PISO, COLUMNA_PISO));

        assertEquals(new Posicion(FILA_PISO, COLUMNA_PISO), piso.posicion());
    }

    @Test
    void unaEntidadSeUbicaYQuedaEnLaListaDeLaCelda() {
        Plano plano = new Plano(PLANO_VALIDO);
        Celda piso = plano.obtenerCelda(new Posicion(3, 2));
        HeroeFalso heroe = new HeroeFalso();

        heroe.ubicarseEn(piso);

        assertSame(heroe, piso.entidades().get(0));
        assertSame(piso, heroe.celda());
        assertEquals(new Posicion(3, 2), heroe.localizar());
    }

    @Test
    void unaEntidadQueSeMudaSaleDeSuCeldaAnterior() {
        Plano plano = new Plano(PLANO_VALIDO);
        Celda piso = plano.obtenerCelda(new Posicion(FILA_PISO, COLUMNA_PISO));
        Celda vecina = plano.obtenerCelda(new Posicion(FILA_PISO, COLUMNA_PISO + 1));
        HeroeFalso heroe = new HeroeFalso();
        heroe.ubicarseEn(piso);

        heroe.ubicarseEn(vecina);

        assertTrue(piso.entidades().isEmpty());
        assertSame(heroe, vecina.entidades().get(0));
        assertEquals(new Posicion(FILA_PISO, COLUMNA_PISO + 1), heroe.localizar());
    }

    @Test
    void pisarUnaCeldaConUnCofreLoAbreYLoHaceDesaparecer() {
        Plano plano = new Plano(PLANO_VALIDO, new Catalogo(), new java.util.Random(42));
        Celda celdaDelCofre = plano.obtenerCelda(new Posicion(FILA_COFRE, COLUMNA_COFRE));
        assertFalse(celdaDelCofre.entidades().isEmpty()); // el sorteo dejo el cofre

        celdaDelCofre.pisar(new HeroeFalso(), new Agenda());

        assertTrue(celdaDelCofre.entidades().isEmpty());
    }

    @Test
    void pisarUnaCeldaConDosCofresLosAbreATodos() {
        Piso pisoConDosCofres = new Piso(new Posicion(0, 0));
        new ZapatosDeAgua().ubicarseEn(pisoConDosCofres);
        new BotasDeLava().ubicarseEn(pisoConDosCofres);
        HeroeFalso heroe = new HeroeFalso();

        pisoConDosCofres.pisar(heroe, new Agenda());

        assertEquals(1, heroe.cantidadEnInventario("ZAPATOS_DE_AGUA"));
        assertEquals(1, heroe.cantidadEnInventario("BOTAS_DE_LAVA"));
        assertTrue(pisoConDosCofres.entidades().isEmpty());
    }

    @Test
    void pisarUnaCeldaConUnMonstruoLeQuitaEnergiaAlHeroe() {
        Monstruo errante = new Errante(new Posicion(1, 1));
        Piso piso = new Piso(new Posicion(1, 1));
        errante.ubicarseEn(piso);
        Heroe heroe = new Jugador(100, null);

        piso.pisar(heroe, new Agenda());

        assertEquals(70, heroe.obtenerEnergia());
        // el monstruo volvio a su posicion inicial
        assertEquals(new Posicion(1, 1), errante.localizar());
    }

    @Test
    void costoDePisarSegunElTerreno() {
        Plano plano = new Plano(PLANO_VALIDO);

        assertEquals(1, plano.costoDePisar(new Posicion(FILA_PISO, COLUMNA_PISO))); // piso
        assertEquals(3, plano.costoDePisar(new Posicion(FILA_PISO, COLUMNA_PISO + 1))); // agua
        assertEquals(8, plano.costoDePisar(new Posicion(2, 2))); // lava
        assertThrows(IllegalArgumentException.class, () -> plano.costoDePisar(new Posicion(0, 0))); // pared
    }

    @Test
    void lasVecinasTransitablesDeCadaDireccion() {
        String[] filas = {
            "#####",
            "#...#",
            "#.#.#",
            "#...#",
            "#####"
        };
        Plano plano = new Plano(filas);

        assertEquals(new Piso().simbolo(), plano.obtenerCeldaArriba(new Posicion(3, 1)).simbolo());
        assertEquals(new Piso().simbolo(), plano.obtenerCeldaAbajo(new Posicion(1, 1)).simbolo());
        assertEquals(new Piso().simbolo(), plano.obtenerCeldaIzquierda(new Posicion(1, 2)).simbolo());
        assertEquals(new Piso().simbolo(), plano.obtenerCeldaDerecha(new Posicion(1, 2)).simbolo());
        // pared en (2,2): la derecha de (2,1) no se puede pisar
        assertNull(plano.obtenerCeldaDerecha(new Posicion(2, 1)));
        // borde del plano: arriba de (1,1) no hay nada
        assertNull(plano.obtenerCeldaArriba(new Posicion(1, 1)));
    }

    @Test
    void celdaHaciaDevuelveElPrimerPasoDelCamino() {
        String[] filas = {
            "#####",
            "#...#",
            "#####",
            "#####",
            "#####"
        };
        Plano plano = new Plano(filas);

        Celda paso = plano.celdaHacia(new Posicion(1, 1), new Posicion(1, 3));

        assertEquals(new Posicion(1, 2), paso.posicion());
    }

    @Test
    void celdaHaciaSinCaminoInterrumpe() {
        String[] filas = {
            "#####",
            "#.#.#",
            "#####",
            "#####",
            "#####"
        };
        Plano plano = new Plano(filas);

        assertThrows(IllegalStateException.class,
                () -> plano.celdaHacia(new Posicion(1, 1), new Posicion(1, 3)));
    }

    @Test
    void celdaHaciaConOrigenIgualAlDestinoDevuelveNull() {
        Plano plano = new Plano(PLANO_VALIDO);

        assertNull(plano.celdaHacia(new Posicion(1, 1), new Posicion(1, 1)));
    }

    @Test
    void modificarLaListaDeEntidadesNoAlteraLaCelda() {
        Celda piso = new Piso(new Posicion(1, 1));
        HeroeFalso heroe = new HeroeFalso();
        piso.entrar(heroe);

        piso.entidades().clear();

        assertEquals(1, piso.entidades().size());
    }
}
