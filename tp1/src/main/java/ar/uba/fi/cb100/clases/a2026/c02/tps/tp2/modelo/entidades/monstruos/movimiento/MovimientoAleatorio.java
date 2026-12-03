package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.monstruos.movimiento;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Plano;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Posicion;

import java.util.List;
import java.util.Random;

/**
 * estrategia de movimiento al azar
 * elige una celda vecina por donde se puede pasar y no tiene en cuenta al heroe
 * no guarda nada, por eso se puede compartir entre varios monstruos
 */
public class MovimientoAleatorio implements EstrategiaDeMovimiento {

    /**
     * propone una vecina transitable elegida al azar
     * si no tiene ninguna vecina se queda donde esta
     *
     * @param plano plano donde se mueve el monstruo
     * @param actual posicion donde esta parado el monstruo ahora
     * @param inicial posicion donde aparecio el monstruo, no se usa en esta estrategia
     * @param heroe posicion actual del heroe, no se usa en esta estrategia
     * @param azar generador que se usa para elegir la vecina
     * @return la vecina elegida al azar, o la posicion actual si no hay vecinas
     */
    @Override
    public Posicion proponer(Plano plano, Posicion actual, Posicion inicial, Posicion heroe, Random azar) {
        List<Posicion> vecinas = plano.vecinasTransitables(actual);
        if (vecinas.isEmpty()) {
            return actual;
        }
        return vecinas.get(azar.nextInt(vecinas.size()));
    }
}