package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.agenda;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.Proteccion;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Ubicacion;

import java.util.Map;
import java.util.Objects;

/**
 * Centraliza la construcción de los eventos conocidos por el juego.
 * <p>
 * Define sus identificadores y los parámetros necesarios para
 * interpretar posteriormente sus consecuencias.
 * <p>
 * No programa ni ejecuta eventos.
 */
public final class Eventos {

    public static final String VENCER_PROTECCION = "VENCER_PROTECCION";
    public static final String DESPERTAR_MONSTRUO = "DESPERTAR_MONSTRUO";

    private Eventos() {
    }

    /**
     * Construye un evento de vencimiento de una protección.
     *
     * @param proteccion protección que deberá desactivarse.
     * @return evento descriptivo del vencimiento.
     */
    public static Evento vencerProteccion(Proteccion proteccion) {
        Objects.requireNonNull(proteccion);

        return new Evento(
                VENCER_PROTECCION,
                Map.of("tipo", proteccion.name())
        );
    }

    /**
     * Construye un evento para despertar a un monstruo.
     * <p>
     * El monstruo se identifica mediante su ubicación inicial,
     * independientemente de su posición actual.
     *
     * @param origen ubicación inicial del monstruo.
     * @return evento descriptivo del despertar.
     */
    public static Evento despertarMonstruo(Ubicacion origen) {
        Objects.requireNonNull(origen);

        return new Evento(
                DESPERTAR_MONSTRUO,
                Map.of(
                        "tablero", String.valueOf(origen.tablero()),
                        "piso", String.valueOf(origen.piso()),
                        "fila", String.valueOf(origen.posicion().fila()),
                        "columna", String.valueOf(origen.posicion().columna())
                )
        );
    }
}
