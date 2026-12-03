package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.cofres;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.HeroeFalso;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Plano;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Posicion;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MapaTest {

    // plano chico de prueba, con paredes alrededor y piso adentro
    private static final String[] FILAS = {
            "#####",
            "#...#",
            "#...#",
            "#...#",
            "#####"
    };

    @Test
    void abrirMarcaTodasLasCeldasDelPlanoComoVisitadas() {
        Plano plano = new Plano(FILAS);
        Mapa mapa = new Mapa();
        mapa.ubicarseEnPlano(plano); // le da al mapa el plano donde esta

        mapa.abrir(new HeroeFalso(), null); // la agenda no se usa en este tipo

        for (int fila = 0; fila < plano.filas(); fila++) { // recorre todas las celdas del plano
            for (int columna = 0; columna < plano.columnas(); columna++) {
                assertTrue(plano.estaVisitada(new Posicion(fila, columna))); // cada una tiene que quedar visitada
            }
        }
    }

    @Test
    void abrirSinPlanoNoHaceNada() {
        Mapa mapa = new Mapa(); // mapa suelto, sin plano

        assertDoesNotThrow(() -> mapa.abrir(new HeroeFalso(), null)); // abrirlo no tiene que romper nada
    }
}