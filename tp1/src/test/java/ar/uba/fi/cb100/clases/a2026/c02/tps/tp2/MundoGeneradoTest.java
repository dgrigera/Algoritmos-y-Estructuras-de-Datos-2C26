package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.generacion.Generador;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.generacion.Validador;

/*
 * test del enunciado (seccion 9): "la salida es alcanzable desde el inicio
 * en las dificultades, atravesando escaleras y pasillos". para el mundo
 * FACIL: con distintas semillas, el generador produce un plano que pasa el
 * validador y la mazmorra se arma (armarMundo verifica con el grafo del
 * mundo que la salida es alcanzable desde la entrada).
 */
class MundoGeneradoTest {

    private static final int CANTIDAD_DE_SEMILLAS = 10;

    /** los parametros FACIL de la configuracion: un tablero de 25x40 con
     *  12 cofres y 4 monstruos */
    private String pedidoFacil(long semilla) {
        return """
                {"version": 1, "dificultad": "FACIL", "filas": 25, "columnas": 40,
                 "semilla": %d, "cofres": 12, "monstruos": 4, "conSalida": true}
                """.formatted(semilla);
    }

    @Test
    void elMundoFacilSeArmaConDistintasSemillas() {
        for (long semilla = 1; semilla <= CANTIDAD_DE_SEMILLAS; semilla++) {
            String salidaJson = new Generador().generar(pedidoFacil(semilla));

            new Validador().validar(salidaJson); // si una regla falla, interrumpe el test

            MundoDePrueba.de(salidaJson, semilla); // armarMundo valida la alcanzabilidad
        }
    }
}
