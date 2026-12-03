package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2;

import java.util.Random;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.Catalogo;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Mazmorra;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Plano;

/*
 * helper de tests: arma el mundo a partir del JSON de salida del generador,
 * con el sorteo de entidades y las conexiones. es lo mismo que hace el Main,
 * pero usable desde los tests.
 */
class MundoDePrueba {

    /** arma la mazmorra de la dificultad FACIL: un tablero con el plano del
     *  JSON, las entidades sorteadas con la misma semilla y el armarMundo de
     *  escaleras, pasillos y alcanzabilidad. interrumpe si algo falla. */
    static Mazmorra de(String salidaJson, long semilla) {
        String[] simbolos = new ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.generacion.datos.JsonSalida(salidaJson).plano;
        Plano piso = new Plano(simbolos, new Catalogo(), new Random(semilla));
        Mazmorra mazmorra = new Mazmorra();
        mazmorra.agregarTablero(piso);
        mazmorra.armarMundo();
        return mazmorra;
    }
}
