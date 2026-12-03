package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.objetos;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.agenda.Agenda;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.Heroe;

/**
 * objeto que el heroe guarda en su inventario y puede usar mas tarde
 * es distinto del cofre: el cofre es lo que esta en el mapa y se abre al
 * pisarlo, el objeto usable es lo que queda en la mochila
 */
public interface ObjetoUsable {

    /**
     * el heroe usa el objeto: ejecuta su efecto
     *
     * @param heroe heroe que usa el objeto
     * @param agenda agenda de eventos donde el objeto programa lo que venza despues
     */
    void usar(Heroe heroe, Agenda agenda);
}