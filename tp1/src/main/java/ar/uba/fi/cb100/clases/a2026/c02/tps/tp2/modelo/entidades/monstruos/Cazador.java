package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.monstruos;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.monstruos.movimiento.EstrategiaDeMovimiento;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.monstruos.movimiento.MovimientoPerseguidor;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Plano;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Posicion;

import java.util.Random;

/*
    (lo define la catedra): da un paso por el camino de menor costo de energía hacia el heroe, calculado con Dijkstra
    al alcanzarlo hace lo mismo que el Errante
*/

public class Cazador extends MonstruoQueQuitaEnergia {

    // nombre con el que el catalogo registra este tipo
    public static final String NOMBRE_EN_CATALOGO = "CAZADOR";

    // forma de moverse persiguiendo al heroe, la misma para todos los cazadores porque no guarda nada
    private static final EstrategiaDeMovimiento ESTRATEGIA = new MovimientoPerseguidor();

    @Override
    public String tipo() {
        return NOMBRE_EN_CATALOGO;
    }

    private final Random azar = new Random(); // la estrategia lo pide en su firma aunque el perseguidor no lo usa

    /**
     * crea un cazador parado en su posicion inicial
     * igual que Errante, pasa a la clase madre la posicion inicial y la energia que quita (30)
     *
     * @param posicionInicial posicion donde empieza el cazador
     */
    public Cazador(Posicion posicionInicial) {
        super(posicionInicial, ENERGIA_QUE_QUITA);
    }

    /**
     * la decision la toma la estrategia perseguidora, que calcula con dijkstra
     * el camino de menor costo hacia el heroe y devuelve el primer paso
     * si no hay camino devuelve la posicion actual
     *
     * @param plano plano donde esta parado el monstruo
     * @param heroe posición actual del heroe
     * @return la primera celda del camino o la actual si no hay camino
     */
    @Override
    protected Posicion decidirMovimiento(Plano plano, Posicion heroe) {
        return ESTRATEGIA.proponer(plano, localizar(), obtenerPosicionInicial(), heroe, azar);
    }
}