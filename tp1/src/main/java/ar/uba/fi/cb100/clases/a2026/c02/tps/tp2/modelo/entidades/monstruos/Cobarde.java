package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.monstruos;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.monstruos.movimiento.EstrategiaDeMovimiento;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.monstruos.movimiento.MovimientoEvasivo;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Plano;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Posicion;

import java.util.Random;
/**
 * (idea del grupo): escapa eligiendo la celda vecina mas lejana al heroe
 * al alcanzarlo le quita 5 de energia y vuelve a su posicion inicial
 */
public class Cobarde extends MonstruoQueQuitaEnergia {

    // energia que quita el cobarde al alcanzar al heroe
    // es private porque solo la usa esta clase, y tiene un nombre propio, distinto de ENERGIA_QUE_QUITA
    private static final int ENERGIA_QUE_QUITA_COBARDE = 5;

    // nombre con el que el catalogo registra este tipo
    public static final String NOMBRE_EN_CATALOGO = "COBARDE";

    // forma de moverse huyendo del heroe, la misma para todos los cobardes porque no guarda nada
    private static final EstrategiaDeMovimiento ESTRATEGIA = new MovimientoEvasivo();

    @Override
    public String tipo() {
        return NOMBRE_EN_CATALOGO;
    }

    private final Random azar = new Random(); // la estrategia lo pide en su firma aunque el evasivo no lo usa

    /**
     * igual que el Errante pero le pasa a la clase madre su propia energia que quita (5)
     * no guarda nada propio, el azar que tiene es solo porque la estrategia lo pide y no lo usa para moverse
     *
     * @param posicionInicial posicion donde aparece el cobarde
     */
    public Cobarde(Posicion posicionInicial) {
        super(posicionInicial, ENERGIA_QUE_QUITA_COBARDE);
    }

    /**
     * la decision la toma la estrategia evasiva, que elige la casilla vecina mas lejana al heroe
     *
     * @param plano plano donde se mueve el monstruo
     * @param heroe posicion actual del heroe
     * @return la posicion elegida, o la actual si no tiene vecinas
     */
    @Override
    protected Posicion decidirMovimiento(Plano plano, Posicion heroe) {
        return ESTRATEGIA.proponer(plano, localizar(), obtenerPosicionInicial(), heroe, azar);
    }
}