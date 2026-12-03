package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.cofres;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.agenda.Agenda;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.Heroe;

/**
 * no tiene ningun efecto propio más allá de
 * la suma de puntos generica que otorga cualquier cofre al ser abierto
 */
public class CofreDePuntos extends Cofre {

    // nombre con el que el catalogo registra este tipo
    public static final String NOMBRE_EN_CATALOGO = "COFRE_DE_PUNTOS";

    /**
     * @return el nombre con el que el catalogo registra este tipo de cofre
     */
    @Override
    public String tipo() {
        return NOMBRE_EN_CATALOGO;
    }

    /**
     * en este cofre abrir no aplica ningún efecto adicional, según lo
     * explicado en Cofre: los 100 puntos ya se suman de forma genérica para
     * cualquier cofre abierto
     *
     * @param heroe heroe que abre el cofre (no se usa en este tipo).
     * @param agenda agenda de eventos del juego (no se usa en este tipo).
     */
    @Override
    public void abrir(Heroe heroe, Agenda agenda) {

    }
}

