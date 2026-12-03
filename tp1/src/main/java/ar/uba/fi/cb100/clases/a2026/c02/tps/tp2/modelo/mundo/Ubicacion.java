package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo;

import java.util.Objects;

/*
 * la celda donde esta parada una entidad junto con la mazmorra y el plano
 * (piso) en que esa celda vive: sirve para hablar de "donde esta algo" en
 * mazmorras de varios tableros y pisos.
 */
public record Ubicacion(int tablero, int piso, Posicion posicion) {

    public Ubicacion {
        Objects.requireNonNull(posicion, "La posicion no puede ser null");
    }
}
