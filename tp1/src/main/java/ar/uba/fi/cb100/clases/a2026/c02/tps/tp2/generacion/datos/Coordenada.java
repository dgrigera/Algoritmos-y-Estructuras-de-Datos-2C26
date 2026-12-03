package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.generacion.datos;

import java.util.Objects;

public class Coordenada {
    public int fila;
    public int columna;

    /** Crea una coordenada del plano, numerada desde 1.
     *  Post: la coordenada queda lista para usarse, sin validar limites. */
    public Coordenada(int fila, int columna) {
        this.fila = fila;
        this.columna = columna;
    }

    /** Indica si la coordenada es igual a la recibida: misma fila y misma
     *  columna.
     *  Pre: nada.
     *  Post: no modifica la coordenada. */
    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Coordenada that = (Coordenada) o;
        return fila == that.fila && columna == that.columna;
    }

    /** @return el codigo hash de la coordenada, coherente con equals */
    @Override
    public int hashCode() {
        return Objects.hash(fila, columna);
    }
}
