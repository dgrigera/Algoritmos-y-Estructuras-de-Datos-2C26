package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.celdas.terrenos;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.Heroe;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.celdas.Celda;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Posicion;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.Proteccion;

public class Agua extends Celda {

    private static final int COSTO_AGUA = 3;

    public Agua() {
        this(null);
    }
    public Agua(Posicion posicion) {
        super('~', posicion);
    }

    /* pisar agua cuesta 3
     * Pre: nada
     * Post: no modifica la celda
     */
    @Override
    public int costoDePisar() {
        return COSTO_AGUA;
    }

    /* con zapatos de agua el agua cuesta como un piso
     * Pre: heroe != null
     * Post: no modifica la celda
     */
    @Override
    public int costoDePisar(Heroe heroe) {
        if (heroe.estaProtegidoDe(Proteccion.AGUA)) {
            return COSTO_PISO;
        }
        return costoDePisar();
    }
}