package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.celdas.Celda;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Posicion;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.agenda.Agenda;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Ubicacion;

/*
 * Interfaz de lo que se para encima de una celda (monstruo, cofre, heroe).
 *
 * Toda entidad tiene una Posicion y sabe en que celda esta parada.
 * ubicarseEn es el unico punto donde cambian esas dos cosas juntas:
 * sale de la celda actual, entra en la de destino y toma la posicion de
 * la celda, asi la entidad y la celda nunca quedan desincronizadas.
 */
public interface Entidad {

    /**
     * posicion actual de la entidad
     */
    Posicion localizar();

    /**
     * @return la ubicación actual de la entidad.
     */
    Ubicacion obtenerUbicacion();

    /**
     * la celda donde esta parada la entidad (null si no esta en ninguna)
     */
    Celda celda();

    /**
     * deja la celda donde estaba, entra en la de destino y adopta su posicion
     */
    void ubicarseEn(Celda destino);

    /**
     * lo llama la celda cuando el heroe la pisa: cada entidad decide que pasa
     * (el cofre se abre el monstruo ataca el heroe no hace nada)
     */
    void alSerPisadaPor(Heroe heroe, Agenda agenda);
}

