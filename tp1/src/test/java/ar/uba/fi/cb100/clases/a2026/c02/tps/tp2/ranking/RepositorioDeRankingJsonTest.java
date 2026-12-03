package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.ranking;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.sesion.Dificultad;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class RepositorioDeRankingJsonTest {

    @TempDir
    Path directorio;

    @Test
    void devuelveRankingVacioSiNoExisteElArchivo() {
        var repositorio = new RepositorioDeRankingJson(
                directorio.resolve("ranking.json")
        );

        assertEquals(0, repositorio.cargar().cantidad());
    }

    @Test
    void guardaYRecuperaLosResultados() {
        var repositorio = new RepositorioDeRankingJson(
                directorio.resolve("ranking.json")
        );

        Ranking original = new Ranking();

        original.registrar(new EntradaDeRanking(
                "Jugador A",
                100,
                Dificultad.FACIL,
                LocalDateTime.of(2026, 1, 1, 12, 0)
        ));

        original.registrar(new EntradaDeRanking(
                "Jugador B",
                300,
                Dificultad.DIFICIL,
                LocalDateTime.of(2026, 1, 1, 13, 0)
        ));

        repositorio.guardar(original);

        Ranking recuperado = repositorio.cargar();

        assertEquals(
                original.resultados(),
                recuperado.resultados()
        );
    }

    @Test
    void rechazaUnaEntradaSinPuntaje() throws IOException {
        Path archivo = directorio.resolve("ranking.json");

        Files.writeString(archivo, """
                [
                  {
                    "nombre": "Jugador A",
                    "dificultad": "FACIL",
                    "fecha": "2026-01-01T12:00:00"
                  }
                ]
                """);

        var repositorio =
                new RepositorioDeRankingJson(archivo);

        assertThrows(
                IllegalStateException.class,
                repositorio::cargar
        );
    }

    @Test
    void rechazaUnDocumentoConRaizIncorrecta() throws IOException {
        Path archivo = directorio.resolve("ranking.json");

        Files.writeString(archivo, "{}");

        var repositorio =
                new RepositorioDeRankingJson(archivo);

        assertThrows(
                IllegalStateException.class,
                repositorio::cargar
        );
    }
}
