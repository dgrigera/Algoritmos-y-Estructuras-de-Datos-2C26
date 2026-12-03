package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.ranking;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.sesion.Dificultad;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RankingTest {

    private EntradaDeRanking entrada(
            String nombre,
            long puntaje
    ) {
        return new EntradaDeRanking(
                nombre,
                puntaje,
                Dificultad.FACIL,
                LocalDateTime.of(2026, 1, 1, 12, 0)
        );
    }

    @Test
    void comienzaVacio() {
        Ranking ranking = new Ranking();

        assertEquals(0, ranking.cantidad());
        assertTrue(ranking.resultados().isEmpty());
        assertTrue(ranking.mejores(10).isEmpty());
    }

    @Test
    void ordenaLosResultadosPorPuntajeDescendente() {
        Ranking ranking = new Ranking();

        var a = entrada("A", 100);
        var b = entrada("B", 300);
        var c = entrada("C", 200);

        ranking.registrar(a);
        ranking.registrar(b);
        ranking.registrar(c);

        assertEquals(
                List.of(b, c, a),
                ranking.resultados()
        );

        assertEquals(3, ranking.cantidad());
    }

    @Test
    void conservaElOrdenDeInsercionEnEmpates() {
        Ranking ranking = new Ranking();

        var a = entrada("A", 100);
        var b = entrada("B", 100);
        var c = entrada("C", 100);

        ranking.registrar(a);
        ranking.registrar(b);
        ranking.registrar(c);

        assertEquals(
                List.of(a, b, c),
                ranking.resultados()
        );
    }

    @Test
    void obtieneUnaCantidadLimitadaDeResultados() {
        Ranking ranking = new Ranking();

        var a = entrada("A", 300);
        var b = entrada("B", 200);
        var c = entrada("C", 100);

        ranking.registrar(c);
        ranking.registrar(a);
        ranking.registrar(b);

        assertEquals(List.of(a, b), ranking.mejores(2));
        assertEquals(List.of(a, b, c), ranking.mejores(10));
        assertTrue(ranking.mejores(0).isEmpty());
        assertEquals(3, ranking.cantidad());

        assertThrows(
                IllegalArgumentException.class,
                () -> ranking.mejores(-1)
        );
    }

    @Test
    void admitePuntajesNegativosYDuplicados() {
        Ranking ranking = new Ranking();

        var resultado = entrada("A", -100);

        ranking.registrar(resultado);
        ranking.registrar(resultado);

        assertEquals(2, ranking.cantidad());

        assertEquals(
                List.of(resultado, resultado),
                ranking.resultados()
        );
    }

    @Test
    void devuelveListasInmutables() {
        Ranking ranking = new Ranking();

        ranking.registrar(entrada("A", 100));

        assertThrows(
                UnsupportedOperationException.class,
                () -> ranking.resultados().clear()
        );

        assertThrows(
                UnsupportedOperationException.class,
                () -> ranking.mejores(1).clear()
        );
    }

    @Test
    void rechazaEntradasNulasYNombresVacios() {
        Ranking ranking = new Ranking();

        assertThrows(
                NullPointerException.class,
                () -> ranking.registrar(null)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> entrada("   ", 100)
        );
    }

    @Test
    void conservaElOrdenConInsercionesAscendentes() {
        Ranking ranking = new Ranking();

        for (int i = 1; i <= 100; i++) {
            ranking.registrar(entrada("Jugador " + i, i));
        }

        List<EntradaDeRanking> resultados = ranking.resultados();

        assertEquals(100, ranking.cantidad());

        for (int i = 0; i < 100; i++) {
            assertEquals(100L - i, resultados.get(i).puntaje());
        }
    }

    @Test
    void conservaElOrdenConInsercionesDescendentes() {
        Ranking ranking = new Ranking();

        for (int i = 100; i >= 1; i--) {
            ranking.registrar(entrada("Jugador " + i, i));
        }

        List<EntradaDeRanking> resultados = ranking.resultados();

        assertEquals(100, ranking.cantidad());

        for (int i = 0; i < 100; i++) {
            assertEquals(100L - i, resultados.get(i).puntaje());
        }
    }

    @Test
    void conservaEmpatesEntreDistintosGrupos() {
        Ranking ranking = new Ranking();

        var a = entrada("A", 100);
        var b = entrada("B", 300);
        var c = entrada("C", 200);
        var d = entrada("D", 300);
        var e = entrada("E", 100);
        var f = entrada("F", 200);

        ranking.registrar(a);
        ranking.registrar(b);
        ranking.registrar(c);
        ranking.registrar(d);
        ranking.registrar(e);
        ranking.registrar(f);

        assertEquals(
                List.of(b, d, c, f, a, e),
                ranking.resultados()
        );

        assertEquals(6, ranking.cantidad());
    }

    @Test
    void respetaElLimiteDentroDeUnGrupoDeEmpates() {
        Ranking ranking = new Ranking();

        var a = entrada("A", 500);
        var b = entrada("B", 300);
        var c = entrada("C", 300);
        var d = entrada("D", 300);
        var e = entrada("E", 100);

        ranking.registrar(a);
        ranking.registrar(b);
        ranking.registrar(c);
        ranking.registrar(d);
        ranking.registrar(e);

        assertEquals(List.of(a, b, c), ranking.mejores(3));

        assertEquals(5, ranking.cantidad());
    }

}
