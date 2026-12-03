package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.celdas;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Posicion;

public class Entrada extends Celda {
    public Entrada() {
        this(null);
    }
    public Entrada(Posicion posicion) {
        super('E', posicion);
    }

    /* la entrada del plano
     * Pre: nada
     * Post: no modifica la celda
     */
    @Override
    public boolean esEntrada() {
        return true;
    }
}
