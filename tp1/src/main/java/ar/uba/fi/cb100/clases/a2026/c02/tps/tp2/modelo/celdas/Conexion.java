package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.celdas;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Mazmorra;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Ubicacion;

import java.util.Objects;

/*
 * una conexiones entre dos ubicaciones del mundo: la originan las escaleras
 * (entre pisos de un mismo tablero) y los pasillos (entre bordes de
 * tableros vecinos del mismo piso).resolverDestino devuelve la celda de
 * destino real, buscando en la mazmorra que la construyo.
 */
public record Conexion(Ubicacion origen, Ubicacion destino, Mazmorra mazmorra) {

    public Conexion {
        Objects.requireNonNull(origen, "La ubicacion de origen no puede ser null");
        Objects.requireNonNull(destino, "La ubicacion de destino no puede ser null");
        Objects.requireNonNull(mazmorra, "La mazmorra no puede ser null");
    }

    /**
     * devuelve la celda destino de la conexiones, buscando la celda en el
     * tablero y piso que indica la ubicacion
     *
     * Pre: la mazmorra ya tiene creados el tablero y el piso destino.
     *
     * Post: no modifica nada.
     */
    public Celda resolverDestino() {
        return mazmorra.celdaEn(destino);
    }
}
