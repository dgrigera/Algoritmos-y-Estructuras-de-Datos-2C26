package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.celdas.terrenos;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.celdas.Celda;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Posicion;

public class Pared extends Celda {
    public Pared() {
        this(null);
    }
    public Pared(Posicion posicion) {
        super('#', posicion);
    }

    /* una pared no se puede pisar
     * Pre: nada
     * Post: interrumpe con excepcion
     */
    @Override
    public int costoDePisar() {
        throw new IllegalArgumentException("Una pared no se puede pisar: " + posicion());
    }

    /* una pared no es transitable: es lo que consulta el resto del codigo,
     * antes de llegar a pedirle el costo
     * Pre: nada
     * Post: no modifica la celda
     */
    @Override
    public boolean esPared() {
        return true;
    }

    /* una pared no se puede pisar, asi que tampoco es transitable
     * Pre: nada
     * Post: no modifica la celda
     */
    @Override
    public boolean esTransitable() {
        return false;
    }

}

