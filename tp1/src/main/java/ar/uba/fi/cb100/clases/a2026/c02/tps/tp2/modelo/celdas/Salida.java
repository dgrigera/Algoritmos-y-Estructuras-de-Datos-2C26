package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.celdas;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Posicion;

public class Salida extends Celda {
    public Salida() {
        this(null);
    }
    public Salida(Posicion posicion) {
        super('S', posicion);
    }

    /* la salida del plano
     * Pre: nada
     * Post: no modifica la celda
     */
    @Override
    public boolean esSalida() {
        return true;
    }
}
