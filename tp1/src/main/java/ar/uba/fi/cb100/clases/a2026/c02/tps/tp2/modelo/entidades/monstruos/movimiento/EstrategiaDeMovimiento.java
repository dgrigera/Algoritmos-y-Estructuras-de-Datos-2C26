package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.monstruos.movimiento;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Plano;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Posicion;

import java.util.Random;

/**
 * forma de moverse de un monstruo separada del monstruo para poder
 * cambiarla o reutilizarla sin tocar su clase
 * solo calcula una posicion, no mueve nada
 */
public interface EstrategiaDeMovimiento {

    /**
     * propone la siguiente posicion de un monstruo
     *
     * @param plano plano donde se mueve el monstruo
     * @param actual posicion donde esta parado el monstruo ahora
     * @param inicial posicion donde aparecio el monstruo
     * @param heroe posicion actual del heroe
     * @param azar generador de numeros aleatorios, se recibe de afuera para poder testearlo
     * @return la posicion propuesta, o la actual si se queda quieto
     */
    Posicion proponer(Plano plano, Posicion actual, Posicion inicial, Posicion heroe, Random azar);
}