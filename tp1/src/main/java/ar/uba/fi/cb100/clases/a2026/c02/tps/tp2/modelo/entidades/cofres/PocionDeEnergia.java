package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.cofres;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.agenda.Agenda;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.Heroe;

/**
 * al abrir el cofre la pocion le devuelve energia al heroe de una sola vez
 * no se guarda nada en el inventario ni queda ningun efecto activo despues
 */

public class PocionDeEnergia extends Cofre {

    // nombre con el que el catalogo registra este tipo
    public static final String NOMBRE_EN_CATALOGO = "POCION_DE_ENERGIA";

    /**
     * @return el nombre con el que el catalogo registra este tipo de cofre
     */
    @Override
    public String tipo() {
        return NOMBRE_EN_CATALOGO;
    }

    // energia que suma la pocion al heroe
    private static final int ENERGIA_QUE_SUMA = 20;

    /**
     * le suma energia al heroe
     *
     * @param heroe heroe que abre el cofre. es a quien se le suma la energia
     * @param agenda agenda de eventos del juego (no se usa en este tipo, el efecto es inmediato)
     */
    @Override
    public void abrir(Heroe heroe, Agenda agenda) {
        heroe.aumentarEnergia(ENERGIA_QUE_SUMA);
    }
}