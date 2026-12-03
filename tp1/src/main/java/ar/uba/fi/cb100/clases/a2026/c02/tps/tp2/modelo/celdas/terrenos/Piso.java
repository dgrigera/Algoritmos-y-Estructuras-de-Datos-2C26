package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.celdas.terrenos;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.celdas.Celda;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Posicion;

public class Piso extends Celda {
    public Piso() {
        this(null);
    }
    public Piso(Posicion posicion) {
        super('.', posicion);
    }

    /* un piso simple
     * Pre: nada
     * Post: no modifica la celda
     */
    @Override
    public boolean esPiso() {
        return true;
    }
}
