package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.celdas.terrenos;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.Heroe;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.celdas.Celda;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Posicion;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.Proteccion;

public class Lava extends Celda {

    private static final int COSTO_LAVA = 8;

    public Lava() {
        this(null);
    }
    public Lava(Posicion posicion) {
        super('^', posicion);
    }

    /* pisar lava cuesta 8
     * Pre: nada
     * Post: no modifica la celda
     */
    @Override
    public int costoDePisar() {
        return COSTO_LAVA;
    }

    /* con botas de lava, la lava cuesta como un piso
     * Pre: heroe != null
     * Post: no modifica la celda
     */
    @Override
    public int costoDePisar(Heroe heroe) {
        if (heroe.estaProtegidoDe(Proteccion.LAVA)) {
            return COSTO_PISO;
        }
        return costoDePisar();
    }
}
