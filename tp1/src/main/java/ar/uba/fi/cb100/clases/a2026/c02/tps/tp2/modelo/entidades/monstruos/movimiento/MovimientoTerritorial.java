package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.monstruos.movimiento;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Plano;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Posicion;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * estrategia de movimiento territorial
 * elige al azar una vecina transitable pero solo entre las que no quedan mas lejos
 * que su radio de la posicion inicial, medido con distancia manhattan
 * a diferencia de las otras guarda un dato propio, el radio, por eso no se comparte
 * entre guardianes con radios distintos
 */
public class MovimientoTerritorial implements EstrategiaDeMovimiento {

    private final int radio; // hasta cuantas celdas se puede alejar de la posicion inicial

    /**
     * crea una estrategia territorial con su radio
     *
     * @param radio cuantas celdas se puede alejar de la posicion inicial, no puede ser negativo
     * @throws IllegalArgumentException si el radio es negativo
     */
    public MovimientoTerritorial(int radio) {
        if (radio < 0) {
            throw new IllegalArgumentException("el radio no puede ser negativo");
        }
        this.radio = radio;
    }

    /**
     * @return el radio de la estrategia
     */
    public int obtenerRadio() {
        return radio;
    }

    /**
     * elige al azar una vecina transitable que no quede mas lejos que el radio de la posicion inicial
     * si no hay ninguna valida se queda donde esta
     *
     * @param plano plano donde se mueve el monstruo
     * @param actual posicion donde esta parado el monstruo ahora
     * @param inicial posicion donde aparecio el monstruo, desde ahi se mide el radio
     * @param heroe posicion actual del heroe, no se usa en esta estrategia
     * @param azar generador que se usa para elegir la vecina
     * @return la posicion elegida al azar, o la actual si no hay ninguna valida
     */
    @Override
    public Posicion proponer(Plano plano, Posicion actual, Posicion inicial, Posicion heroe, Random azar) {
        List<Posicion> validas = new ArrayList<>(); // lista nueva con las vecinas que cumplen la condicion
        for (Posicion vecina : plano.vecinasTransitables(actual)) { // recorre las vecinas transitables de su posicion actual
            if (vecina.distanciaManhattan(inicial) <= radio) { // por cada vecina calcula su distancia manhattan hasta la posicion inicial
                validas.add(vecina); // solo agrega a la lista las que estan a una distancia menor o igual al radio
            }
        }
        if (validas.isEmpty()) { // si no quedo ninguna valida
            return actual; // se queda donde esta
        }
        return validas.get(azar.nextInt(validas.size())); // si quedo alguna elije una al azar igual que Errante
    }
}