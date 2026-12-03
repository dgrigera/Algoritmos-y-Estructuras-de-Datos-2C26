package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.monstruos;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.monstruos.movimiento.MovimientoTerritorial;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Plano;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Posicion;

import java.util.Map;
import java.util.Random;

/*
 monstruo que custodia: se mueve al azar pero solo entre celdas que no
 quedan mas lejos que su radio de la posicion donde empezo, medido con
 distancia manhattan (filas mas columnas, sin diagonales)
 idea de la consigna (seccion 5, no obligatoria). es un tipo distinto
 porque cambia la decision de movimiento. al alcanzar al heroe hace lo
 mismo que el errante
*/

public class Guardian extends MonstruoQueQuitaEnergia {

    // nombre con el que el catalogo registra este tipo
    public static final String NOMBRE_EN_CATALOGO = "GUARDIAN";

    @Override
    public String tipo() {
        return NOMBRE_EN_CATALOGO;
    }

    // final significa que esa variable se puede asignar una sola vez y despues no se puede cambiar
    private final MovimientoTerritorial estrategia; // forma de moverse, con el radio hasta donde se puede alejar de donde empezo
    private final Random azar = new Random(); // para elegir la celda vecina al azar

    /**
     * crea un guardian parado en su posicion inicial
     *
     * @param posicionInicial posicion donde empieza el guardian
     * @param radio cuantas celdas se puede alejar de la posicion inicial
     */
    public Guardian(Posicion posicionInicial, int radio) {
        super(posicionInicial, ENERGIA_QUE_QUITA); // la clase madre guarda la posicion inicial y la energia que quita (30), por eso se las pasamos
        this.estrategia = new MovimientoTerritorial(radio); // el radio lo guarda la estrategia, en el Catalogo vale 3, definido como la constante RADIO_DEL_GUARDIAN
    }

    /**
     * @return cuantas celdas se puede alejar de su posicion inicial
     */
    public int obtenerRadio() {
        return estrategia.obtenerRadio();
    }

    /**
     * datos que hay que guardar de este tipo: los comunes mas su radio
     *
     * @return mapa de nombre de dato a su valor
     */
    @Override
    public Map<String, String> atributos() {
        Map<String, String> atributos = super.atributos();
        atributos.put("radio", String.valueOf(estrategia.obtenerRadio()));
        return atributos;
    }

    /**
     * la decision la toma la estrategia territorial que elige al azar una vecina transitable
     * que no quede mas lejos que el radio de la posicion inicial. si no hay ninguna valida
     * se queda donde esta
     *
     * @param plano plano donde esta parado el monstruo
     * @param heroe posición actual del heroe
     * @return la posicion elegida al azar o la actual si no hay ninguna valida
     */
    @Override
    protected Posicion decidirMovimiento(Plano plano, Posicion heroe) {
        return estrategia.proponer(plano, localizar(), obtenerPosicionInicial(), heroe, azar);
    }
}