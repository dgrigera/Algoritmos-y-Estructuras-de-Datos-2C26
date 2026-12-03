package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.monstruos.movimiento;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Plano;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Posicion;

import java.util.List;
import java.util.Random;

/**
 * estrategia de movimiento que huye del heroe
 * elige la vecina transitable mas lejana al heroe
 * no guarda nada, por eso se puede compartir entre varios monstruos
 */
public class MovimientoEvasivo implements EstrategiaDeMovimiento {

    /**
     * elige la casilla vecina mas lejana al heroe
     *
     * @param plano plano donde se mueve el monstruo
     * @param actual posicion donde esta parado el monstruo ahora
     * @param inicial posicion donde aparecio el monstruo, no se usa en esta estrategia
     * @param heroe posicion actual del heroe
     * @param azar generador de numeros aleatorios, no se usa en esta estrategia
     * @return la posicion elegida, o la actual si no tiene vecinas
     */
    @Override
    public Posicion proponer(Plano plano, Posicion actual, Posicion inicial, Posicion heroe, Random azar) {
        List<Posicion> vecinas = plano.vecinasTransitables(actual);
        if (vecinas.isEmpty()) { //si no hay ninguna vecina transitable
            return actual; // se queda
        }
        Posicion masLejana = vecinas.get(0); // si hay arranca asumiendo que la primera es la más lejana
        for (Posicion vecina : vecinas) { // recorre todas
            if (vecina.distanciaManhattan(heroe) > masLejana.distanciaManhattan(heroe)) { // cada vez que encuentra una con mayor distancia Manhattan al heroe
                masLejana = vecina; // la reemplaza
            }
        }
        return masLejana; // devuelve la que quedo
        // si dos vecinas estan igual de lejos, gana la primera que aparecio porque la comparacion es con > y no con >=
    }
}