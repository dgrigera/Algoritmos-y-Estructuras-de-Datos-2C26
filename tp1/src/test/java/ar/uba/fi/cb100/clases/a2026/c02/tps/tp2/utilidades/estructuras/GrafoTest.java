package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.utilidades.estructuras;

import org.junit.jupiter.api.Test;
import java.util.Set;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/*
 * tests de la clase Grafo<V> generica, sola, con String como vertice.
 */
public class GrafoTest {

    @Test
    void unGrafoRecienCreadoNoTieneVerticesNiAristas() {
        Grafo<String> grafo = new Grafo<>();

        assertEquals(0, grafo.cantidadDeVertices());
        assertEquals(0, grafo.cantidadDeAristas());
    }

    @Test
    void agregarUnVerticeLoDejaEnElGrafoSinAristas() {
        Grafo<String> grafo = new Grafo<>();

        grafo.agregarVertice("a");

        assertTrue(grafo.tieneVertice("a"));
        assertEquals(1, grafo.cantidadDeVertices());
        assertEquals(0, grafo.cantidadDeAristas());
        assertTrue(grafo.vecinosDe("a").isEmpty());
    }

    @Test
    void agregarElMismoVerticeDosVecesNoLoDuplica() {
        Grafo<String> grafo = new Grafo<>();

        grafo.agregarVertice("a");
        grafo.agregarVertice("a");

        assertEquals(1, grafo.cantidadDeVertices());
    }

    @Test
    void unaAristaConectaAlOrigenConSuDestino() {
        Grafo<String> grafo = new Grafo<>();

        grafo.conectar("a", "b", 3);

        assertEquals(List.of("b"), grafo.vecinosDe("a"));
        assertTrue(grafo.vecinosDe("b").isEmpty()); // es dirigida: b no ve a a
        assertEquals(3, grafo.pesoDe("a", "b"));
        assertEquals(1, grafo.cantidadDeAristas());
    }

    @Test
    void unaAristaDeIdaYVueltaSeVeEnLosDosSentidos() {
        Grafo<String> grafo = new Grafo<>();

        grafo.conectar("a", "b", 1);
        grafo.conectar("b", "a", 1);

        assertEquals(List.of("b"), grafo.vecinosDe("a"));
        assertEquals(List.of("a"), grafo.vecinosDe("b"));
        assertEquals(2, grafo.cantidadDeAristas());
    }

    @Test
    void conectarDosVecesLosMismosVerticesConMenorPesoLoReemplaza() {
        Grafo<String> grafo = new Grafo<>();

        grafo.conectar("a", "b", 5);
        grafo.conectar("a", "b", 2); // la arista mas liviana es la que vale

        assertEquals(1, grafo.cantidadDeAristas());
        assertEquals(2, grafo.pesoDe("a", "b"));
    }

    @Test
    void conectarDosVecesLosMismosVerticesConMayorPesoNoCambiaNada() {
        Grafo<String> grafo = new Grafo<>();

        grafo.conectar("a", "b", 2);
        grafo.conectar("a", "b", 5);

        assertEquals(1, grafo.cantidadDeAristas());
        assertEquals(2, grafo.pesoDe("a", "b"));
    }

    @Test
    void pesoDeUnaAristaQueNoExisteEsNull() {
        Grafo<String> grafo = new Grafo<>();

        grafo.agregarVertice("a");
        grafo.agregarVertice("b");

        assertNull(grafo.pesoDe("a", "b"));
    }

    @Test
    void verticesDevuelveTodosLosDelGrafo() {
        Grafo<String> grafo = new Grafo<>();

        grafo.agregarVertice("a");
        grafo.agregarVertice("b");
        grafo.conectar("a", "c", 1); // agrega a c de paso

        assertEquals(3, grafo.cantidadDeVertices());
        assertTrue(grafo.vertices().containsAll(List.of("a", "b", "c")));
    }

    @Test
    void rechazaUnVerticeNulo() {
        Grafo<String> grafo = new Grafo<>();

        assertThrows(NullPointerException.class, () -> grafo.agregarVertice(null));
    }

    @Test
    void rechazaUnaAristaConPesoNegativo() {
        Grafo<String> grafo = new Grafo<>();

        assertThrows(IllegalArgumentException.class, () -> grafo.conectar("a", "b", -1));
    }

    @Test
    void rechazaConsultarLosVecinosDeUnVerticeQueNoEsta() {
        Grafo<String> grafo = new Grafo<>();

        assertThrows(IllegalArgumentException.class, () -> grafo.vecinosDe("fantasma"));
    }

    @Test
    void bfsObtieneTodosLosVerticesAlcanzables() {
        Grafo<String> grafo = new Grafo<>();

        grafo.conectar("a", "b", 1);
        grafo.conectar("a", "c", 1);
        grafo.conectar("b", "d", 1);
        grafo.conectar("c", "d", 1);

        assertEquals(
                Set.of("a", "b", "c", "d"),
                grafo.verticesAlcanzablesDesde("a"));
    }

    @Test
    void bfsNoIncluyeVerticesInalcanzables() {
        Grafo<String> grafo = new Grafo<>();

        grafo.conectar("a", "b", 1);
        grafo.agregarVertice("c");

        assertEquals(
                Set.of("a", "b"),
                grafo.verticesAlcanzablesDesde("a"));
    }

    @Test
    void bfsRecorreUnGrafoConCiclos() {
        Grafo<String> grafo = new Grafo<>();

        grafo.conectar("a", "b", 1);
        grafo.conectar("b", "c", 1);
        grafo.conectar("c", "a", 1);

        assertEquals(
                Set.of("a", "b", "c"),
                grafo.verticesAlcanzablesDesde("a"));
    }

    @Test
    void bfsRespetaLaDireccionDeLasAristas() {
        Grafo<String> grafo = new Grafo<>();

        grafo.conectar("a", "b", 1);

        assertEquals(
                Set.of("b"),
                grafo.verticesAlcanzablesDesde("b"));
    }

    @Test
    void bfsRechazaUnOrigenInexistente() {
        Grafo<String> grafo = new Grafo<>();

        assertThrows(IllegalArgumentException.class,
                () -> grafo.verticesAlcanzablesDesde("a"));
    }

    @Test
    void bfsFuncionaConVerticesDeTipoInteger() {
        Grafo<Integer> grafo = new Grafo<>();

        grafo.conectar(1, 2, 1);
        grafo.conectar(2, 3, 1);

        assertEquals(
                Set.of(1, 2, 3),
                grafo.verticesAlcanzablesDesde(1));
    }

    @Test
    void dijkstraEncuentraElCaminoDeMenorCosto() {
        Grafo<String> grafo = new Grafo<>();

        grafo.conectar("a", "d", 10);
        grafo.conectar("a", "b", 2);
        grafo.conectar("b", "c", 1);
        grafo.conectar("c", "d", 3);

        assertEquals(
                List.of("a", "b", "c", "d"),
                grafo.caminoDeMenorCosto("a", "d"));
    }

    @Test
    void dijkstraDevuelveListaVaciaSiNoExisteCamino() {
        Grafo<String> grafo = new Grafo<>();

        grafo.conectar("a", "b", 2);
        grafo.agregarVertice("c");

        assertTrue(
                grafo.caminoDeMenorCosto("a", "c").isEmpty());
    }

    @Test
    void dijkstraAdmiteOrigenYDestinoIguales() {
        Grafo<String> grafo = new Grafo<>();

        grafo.agregarVertice("a");

        assertEquals(
                List.of("a"),
                grafo.caminoDeMenorCosto("a", "a"));
    }

    @Test
    void dijkstraFuncionaConCiclos() {
        Grafo<String> grafo = new Grafo<>();

        grafo.conectar("a", "b", 2);
        grafo.conectar("b", "c", 3);
        grafo.conectar("c", "a", 1);
        grafo.conectar("c", "d", 2);

        assertEquals(
                List.of("a", "b", "c", "d"),
                grafo.caminoDeMenorCosto("a", "d"));
    }

    @Test
    void dijkstraRespetaLaDireccionDeLasAristas() {
        Grafo<String> grafo = new Grafo<>();

        grafo.conectar("a", "b", 2);

        assertTrue(
                grafo.caminoDeMenorCosto("b", "a").isEmpty());
    }

    @Test
    void dijkstraRechazaVerticesInexistentes() {
        Grafo<String> grafo = new Grafo<>();

        grafo.agregarVertice("a");

        assertThrows(IllegalArgumentException.class,
                () -> grafo.caminoDeMenorCosto("a", "b"));

        assertThrows(IllegalArgumentException.class,
                () -> grafo.caminoDeMenorCosto("b", "a"));
    }

    @Test
    void dijkstraFuncionaConVerticesInteger() {
        Grafo<Integer> grafo = new Grafo<>();

        grafo.conectar(1, 3, 10);
        grafo.conectar(1, 2, 2);
        grafo.conectar(2, 3, 3);

        assertEquals(
                List.of(1, 2, 3),
                grafo.caminoDeMenorCosto(1, 3));
    }

    @Test
    void dijkstraAdmiteAristasDeCostoCero() {
        Grafo<String> grafo = new Grafo<>();

        grafo.conectar("a", "c", 1);
        grafo.conectar("a", "b", 0);
        grafo.conectar("b", "c", 0);

        assertEquals(
                List.of("a", "b", "c"),
                grafo.caminoDeMenorCosto("a", "c"));
    }

    @Test
    void dijkstraDescartaCandidatosDesactualizados() {
        Grafo<String> grafo = new Grafo<>();

        grafo.conectar("a", "b", 10);
        grafo.conectar("a", "c", 1);
        grafo.conectar("c", "b", 1);
        grafo.conectar("b", "d", 20);

        assertEquals(
                List.of("a", "c", "b", "d"),
                grafo.caminoDeMenorCosto("a", "d"));
    }
}
