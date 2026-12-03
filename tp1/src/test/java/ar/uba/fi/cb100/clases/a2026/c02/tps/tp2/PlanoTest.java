package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Random;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.celdas.Celda;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.Catalogo;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.monstruos.Monstruo;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Plano;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Posicion;
import org.junit.jupiter.api.Test;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.celdas.terrenos.Agua;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.celdas.Entrada;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.celdas.terrenos.Lava;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.celdas.terrenos.Pared;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.celdas.terrenos.Piso;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.celdas.Salida;

class PlanoTest {

    private static final String[] PLANO_VALIDO = {
        "#####",
        "#..~#",
        "#.^C#",
        "#EMS#",
        "#####"
    };

    private static final String[] PLANO_CON_ENTIDADES = {
        "#####",
        "#.CM#",
        "#E.S#",
        "#...#",
        "#####"
    };
    private static final Random AZAR_FIJO = new Random(42);

    private static final int FILA_PISO = 1;
    private static final int COLUMNA_PISO = 1;
    private static final int COLUMNA_AGUA = 3;
    private static final int FILA_COFRE = 2;
    private static final int COLUMNA_COFRE = 3;
    private static final int FILA_ENTRADA = 3;
    private static final int COLUMNA_ENTRADA = 1;
    private static final int COLUMNA_MONSTRUO = 2;
    private static final int COLUMNA_SALIDA = 3;

    private static final int FILA_ENTIDADES_DEL_CATALOGO = 1;
    private static final int COLUMNA_COFRE_DEL_CATALOGO = 2;
    private static final int COLUMNA_MONSTRUO_DEL_CATALOGO = 3;

    @Test
    void seConstruyeConLasDimensionesDelTexto() {
        Plano plano = new Plano(PLANO_VALIDO);

        assertEquals(5, plano.filas());
        assertEquals(5, plano.columnas());
    }

    @Test
    void losSimbolosDelTextoSeTraducenALasCeldasQueCorresponden() {
        Plano plano = new Plano(PLANO_VALIDO);

        assertEquals(new Piso().simbolo(), plano.obtenerCelda(new Posicion(FILA_PISO, COLUMNA_PISO)).simbolo());
        assertEquals(new Agua().simbolo(), plano.obtenerCelda(new Posicion(FILA_PISO, COLUMNA_AGUA)).simbolo());
        assertEquals(new Lava().simbolo(), plano.obtenerCelda(new Posicion(FILA_COFRE, 2)).simbolo());
        assertEquals(new Piso().simbolo(), plano.obtenerCelda(new Posicion(FILA_COFRE, COLUMNA_COFRE)).simbolo());
        assertEquals(new Piso().simbolo(), plano.obtenerCelda(new Posicion(FILA_ENTRADA, COLUMNA_MONSTRUO)).simbolo());
        assertEquals(new Entrada().simbolo(), plano.obtenerCelda(new Posicion(FILA_ENTRADA, COLUMNA_ENTRADA)).simbolo());
        assertEquals(new Salida().simbolo(), plano.obtenerCelda(new Posicion(FILA_ENTRADA, COLUMNA_SALIDA)).simbolo());
        assertEquals(new Pared().simbolo(), plano.obtenerCelda(new Posicion(0, 0)).simbolo());
    }

    @Test
    void todaCeldaQueNoEsParedEsTransitable() {
        Plano plano = new Plano(PLANO_VALIDO);

        assertTrue(plano.esTransitable(new Posicion(FILA_PISO, COLUMNA_PISO)));
        assertTrue(plano.esTransitable(new Posicion(FILA_PISO, COLUMNA_AGUA)));
        assertTrue(plano.esTransitable(new Posicion(FILA_COFRE, 1)));
        assertTrue(plano.esTransitable(new Posicion(FILA_COFRE, COLUMNA_COFRE)));
        assertTrue(plano.esTransitable(new Posicion(FILA_ENTRADA, COLUMNA_MONSTRUO)));
        assertTrue(plano.esTransitable(new Posicion(FILA_ENTRADA, COLUMNA_ENTRADA)));
        assertTrue(plano.esTransitable(new Posicion(FILA_ENTRADA, COLUMNA_SALIDA)));
        assertFalse(plano.esTransitable(new Posicion(0, 0)));
    }

    @Test
    void lasVecinasDeUnaCeldaInteriorSonTodasLasTransitables() {
        Plano plano = new Plano(PLANO_VALIDO);

        List<Posicion> vecinas = plano.vecinasTransitables(new Posicion(FILA_COFRE, 1));

        assertEquals(3, vecinas.size());
        assertTrue(vecinas.contains(new Posicion(FILA_PISO, COLUMNA_PISO)));
        assertTrue(vecinas.contains(new Posicion(FILA_ENTRADA, COLUMNA_ENTRADA)));
        assertTrue(vecinas.contains(new Posicion(FILA_COFRE, 2)));
    }

    @Test
    void lasVecinasDeUnaCeldaRodeadaDeParedesSonNinguna() {
        String[] planoConPisoAislado = {
            "#####",
            "##.##",
            "#####",
            "#####",
            "#####"
        };
        Plano plano = new Plano(planoConPisoAislado);

        List<Posicion> vecinas = plano.vecinasTransitables(new Posicion(1, 2));

        assertTrue(vecinas.isEmpty());
    }

    @Test
    void unaParedDevuelveSusVecinasTransitables() {
        Plano plano = new Plano(PLANO_VALIDO);

        List<Posicion> vecinasDeLaPared = plano.vecinasTransitables(new Posicion(0, 2));

        assertEquals(1, vecinasDeLaPared.size());
        assertTrue(vecinasDeLaPared.contains(new Posicion(1, 2)));
    }

    @Test
    void unaCeldaDelBordeTieneSoloLasVecinasQueEntranEnElPlano() {
        String[] planoConPasillo = {
            "#####",
            "#...#",
            "#...#",
            "#...#",
            "#####"
        };
        Plano plano = new Plano(planoConPasillo);

        List<Posicion> vecinasDelBorde = plano.vecinasTransitables(new Posicion(1, 1));

        assertEquals(2, vecinasDelBorde.size());
        assertTrue(vecinasDelBorde.contains(new Posicion(1, 2)));
        assertTrue(vecinasDelBorde.contains(new Posicion(2, 1)));
    }

    @Test
    void reemplazarCeldaCambiaLaCeldaDeLaPosicion() {
        Plano plano = new Plano(PLANO_VALIDO);
        Posicion posicionDeLaPared = new Posicion(0, 2);

        plano.reemplazarCelda(posicionDeLaPared, new Piso());

        assertEquals(new Piso().simbolo(), plano.obtenerCelda(posicionDeLaPared).simbolo());
        assertTrue(plano.esTransitable(posicionDeLaPared));
    }

    @Test
    void alReemplazarUnaParedPorPisoSusVecinasLaVenComoTransitable() {
        Plano plano = new Plano(PLANO_VALIDO);
        Posicion posicionDeLaPared = new Posicion(0, 2);
        Posicion vecinaDeLaPared = new Posicion(1, 2);

        plano.reemplazarCelda(posicionDeLaPared, new Piso());

        List<Posicion> vecinas = plano.vecinasTransitables(vecinaDeLaPared);
        assertTrue(vecinas.contains(posicionDeLaPared));
    }

    @Test
    void alReemplazarUnaCeldaTransitablePorParedSusVecinasLaPierden() {
        Plano plano = new Plano(PLANO_VALIDO);
        Posicion posicionDeLaCelda = new Posicion(FILA_PISO, COLUMNA_PISO);

        plano.reemplazarCelda(posicionDeLaCelda, new Pared());

        assertFalse(plano.esTransitable(posicionDeLaCelda));
        List<Posicion> vecinasDeLaVecina = plano.vecinasTransitables(new Posicion(FILA_COFRE, 1));
        assertFalse(vecinasDeLaVecina.contains(posicionDeLaCelda));
    }

    @Test
    void laListaDeVecinasDevueltaEsUnaCopia() {
        Plano plano = new Plano(PLANO_VALIDO);
        Posicion posicionDeLaCelda = new Posicion(FILA_COFRE, 1);

        List<Posicion> vecinas = plano.vecinasTransitables(posicionDeLaCelda);
        vecinas.clear();

        assertFalse(plano.vecinasTransitables(posicionDeLaCelda).isEmpty());
    }

    @Test
    void rechazaUnPlanoNulo() {
        assertThrows(NullPointerException.class, () -> new Plano(null));
    }

    @Test
    void rechazaUnPlanoConMenosDeCincoFilas() {
        String[] planoCorto = {
            "#####",
            "#...#",
            "#####"
        };

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class, () -> new Plano(planoCorto));

        assertEquals("La grilla debe tener al menos 5 filas", error.getMessage());
    }

    @Test
    void rechazaUnPlanoConMenosDeCincoColumnas() {
        String[] planoAngosto = {
            "###",
            "###",
            "###",
            "###",
            "###"
        };

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class, () -> new Plano(planoAngosto));

        assertEquals("La grilla debe tener al menos 5 columnas", error.getMessage());
    }

    @Test
    void rechazaUnaFilaDeLargoDistintoALasDemas() {
        String[] planoConFilaRota = {
            "#####",
            "#..#",
            "#...#",
            "#...#",
            "#####"
        };

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class, () -> new Plano(planoConFilaRota));

        assertEquals("La fila 1 tiene largo 4 y deberia tener 5", error.getMessage());
    }

    @Test
    void rechazaUnSimboloDesconocido() {
        String[] planoConSimboloRaro = {
            "#####",
            "#..?#",
            "#...#",
            "#...#",
            "#####"
        };

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class, () -> new Plano(planoConSimboloRaro));

        assertEquals("Simbolo '?' desconocido en la fila 1, columna 3", error.getMessage());
    }

    @Test
    void rechazaUnaPosicionNula() {
        Plano plano = new Plano(PLANO_VALIDO);

        assertThrows(NullPointerException.class, () -> plano.obtenerCelda(null));
        assertThrows(NullPointerException.class, () -> plano.esTransitable(null));
        assertThrows(NullPointerException.class, () -> plano.vecinasTransitables(null));
        assertThrows(NullPointerException.class, () -> plano.reemplazarCelda(null, new Piso()));
    }

    @Test
    void rechazaUnaPosicionFueraDeLimites() {
        Plano plano = new Plano(PLANO_VALIDO);

        assertThrows(IllegalArgumentException.class, () -> plano.obtenerCelda(new Posicion(5, 0)));
        assertThrows(IllegalArgumentException.class, () -> plano.esTransitable(new Posicion(-1, 0)));
        assertThrows(IllegalArgumentException.class, () -> plano.vecinasTransitables(new Posicion(0, 5)));
        assertThrows(IllegalArgumentException.class, () -> plano.reemplazarCelda(new Posicion(-1, -1), new Piso()));
    }

    @Test
    void rechazaReemplazarUnaCeldaNula() {
        Plano plano = new Plano(PLANO_VALIDO);

        assertThrows(NullPointerException.class, () -> plano.reemplazarCelda(new Posicion(FILA_PISO, COLUMNA_PISO), null));
    }

    @Test
    void elMonstruoCreadoConCatalogoQuedaEnLaListaDelPlano() {
        Plano plano = new Plano(PLANO_CON_ENTIDADES, new Catalogo(), AZAR_FIJO);
        Celda celdaDelMonstruo = plano.obtenerCelda(
                new Posicion(FILA_ENTIDADES_DEL_CATALOGO, COLUMNA_MONSTRUO_DEL_CATALOGO));

        List<Monstruo> monstruos = plano.monstruos();

        assertEquals(1, monstruos.size());
        assertSame(monstruos.get(0), celdaDelMonstruo.entidades().get(0));
        assertEquals(new Posicion(FILA_ENTIDADES_DEL_CATALOGO, COLUMNA_MONSTRUO_DEL_CATALOGO),
                monstruos.get(0).localizar());
        assertSame(celdaDelMonstruo, monstruos.get(0).celda());
    }

    @Test
    void elPlanoSinCatalogoNoTieneMonstruos() {
        Plano plano = new Plano(PLANO_CON_ENTIDADES);

        assertTrue(plano.monstruos().isEmpty());
    }

    @Test
    void elCofreCreadoConCatalogoQuedaParadoEnSuCelda() {
        Plano plano = new Plano(PLANO_CON_ENTIDADES, new Catalogo(), AZAR_FIJO);
        Celda celdaDelCofre = plano.obtenerCelda(
                new Posicion(FILA_ENTIDADES_DEL_CATALOGO, COLUMNA_COFRE_DEL_CATALOGO));

        assertFalse(celdaDelCofre.entidades().isEmpty()); // el sorteo dejo el cofre
        assertEquals(new Posicion(FILA_ENTIDADES_DEL_CATALOGO, COLUMNA_COFRE_DEL_CATALOGO),
                celdaDelCofre.entidades().get(0).localizar());
    }

    @Test
    void ningunaCeldaArrancaVisitada() {
        Plano plano = new Plano(PLANO_VALIDO);

        assertTrue(plano.celdasVisitadas().isEmpty());
        assertFalse(plano.estaVisitada(new Posicion(FILA_PISO, COLUMNA_PISO)));
        assertFalse(plano.estaVisitada(new Posicion(0, 0)));
    }

    @Test
    void marcarVisitadaRegistraLaPosicionPedida() {
        Plano plano = new Plano(PLANO_VALIDO);
        Posicion posicionVisitada = new Posicion(FILA_PISO, COLUMNA_AGUA);

        plano.marcarVisitada(posicionVisitada);

        assertTrue(plano.estaVisitada(posicionVisitada));
        assertFalse(plano.estaVisitada(new Posicion(FILA_PISO, COLUMNA_PISO)));
        assertEquals(List.of(posicionVisitada), plano.celdasVisitadas());
    }

    @Test
    void marcarVisitadaDosVecesDejaUnaSolaEntrada() {
        Plano plano = new Plano(PLANO_VALIDO);
        Posicion posicionVisitada = new Posicion(FILA_ENTRADA, COLUMNA_ENTRADA);

        plano.marcarVisitada(posicionVisitada);
        plano.marcarVisitada(posicionVisitada);

        assertEquals(1, plano.celdasVisitadas().size());
        assertTrue(plano.estaVisitada(posicionVisitada));
    }

    @Test
    void laVisitaSobreviveAlReemplazoDeLaCelda() {
        Plano plano = new Plano(PLANO_VALIDO);
        Posicion posicionDeLaPared = new Posicion(0, 2);

        plano.marcarVisitada(posicionDeLaPared);
        plano.reemplazarCelda(posicionDeLaPared, new Piso());

        assertTrue(plano.estaVisitada(posicionDeLaPared));
    }

    @Test
    void marcarTodoVisitadoCubreTodasLasCeldasDelPlano() {
        Plano plano = new Plano(PLANO_VALIDO);

        plano.marcarTodoVisitado();

        assertEquals(plano.filas() * plano.columnas(), plano.celdasVisitadas().size());
        for (Posicion visitada : plano.celdasVisitadas()) {
            assertTrue(plano.estaVisitada(visitada));
        }
    }

    @Test
    void marcarTodoVisitadoCubreParedesYTerrenosNoTransitables() {
        Plano plano = new Plano(PLANO_VALIDO);

        plano.marcarTodoVisitado();

        assertTrue(plano.estaVisitada(new Posicion(0, 0))); // pared
        assertTrue(plano.estaVisitada(new Posicion(FILA_PISO, COLUMNA_AGUA)));
        assertTrue(plano.estaVisitada(new Posicion(FILA_COFRE, 2))); // lava
        assertTrue(plano.estaVisitada(new Posicion(FILA_ENTRADA, COLUMNA_SALIDA)));
    }

    @Test
    void laListaDeVisitadasDevueltaEsUnaCopia() {
        Plano plano = new Plano(PLANO_VALIDO);
        plano.marcarVisitada(new Posicion(FILA_PISO, COLUMNA_PISO));

        plano.celdasVisitadas().clear();

        assertEquals(1, plano.celdasVisitadas().size());
    }

    @Test
    void rechazaMarcarOConsultarUnaPosicionNula() {
        Plano plano = new Plano(PLANO_VALIDO);

        assertThrows(NullPointerException.class, () -> plano.marcarVisitada(null));
        assertThrows(NullPointerException.class, () -> plano.estaVisitada(null));
    }

    @Test
    void rechazaMarcarOConsultarUnaPosicionFueraDeLimites() {
        Plano plano = new Plano(PLANO_VALIDO);

        assertThrows(IllegalArgumentException.class, () -> plano.marcarVisitada(new Posicion(5, 0)));
        assertThrows(IllegalArgumentException.class, () -> plano.marcarVisitada(new Posicion(-1, 0)));
        assertThrows(IllegalArgumentException.class, () -> plano.estaVisitada(new Posicion(0, 5)));
        assertThrows(IllegalArgumentException.class, () -> plano.estaVisitada(new Posicion(0, -1)));
    }
}
