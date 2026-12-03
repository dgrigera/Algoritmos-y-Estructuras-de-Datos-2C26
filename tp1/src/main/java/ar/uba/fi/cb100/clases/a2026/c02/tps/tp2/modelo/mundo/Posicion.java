package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo;
/**
 * records: genera automaticamente el constructor,
 * los accesores de cada campo y
 * los métodos getters equals, hashCode y toString.
 */

public record Posicion(int fila, int columna) {
    //calcular distancia entre dos posiciones manhattan
    public int distanciaManhattan(Posicion segunda) {
        return Math.abs(this.fila - segunda.fila()) + Math.abs(this.columna - segunda.columna());
    }
    //metodo desplazar para actualizar la posicion
    public Posicion desplazar(int pasosFila, int pasosColumna) {
        return new Posicion(this.fila + pasosFila, this.columna + pasosColumna);
    }
}

