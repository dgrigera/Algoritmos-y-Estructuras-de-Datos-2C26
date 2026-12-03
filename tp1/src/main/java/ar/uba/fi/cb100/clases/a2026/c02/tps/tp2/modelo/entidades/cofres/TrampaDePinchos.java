package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.cofres;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.agenda.Agenda;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.Heroe;

/**
 * al abrir el cofre los pinchos le restan energia al heroe de una sola vez
 * es la trampa, no se guarda nada en el inventario ni queda ningun efecto activo despues
 */

public class TrampaDePinchos extends Cofre {

    // nombre con el que el catalogo registra este tipo
    public static final String NOMBRE_EN_CATALOGO = "TRAMPA_DE_PINCHOS";

    /**
     * @return el nombre con el que el catalogo registra este tipo de cofre
     */
    @Override
    public String tipo() {
        return NOMBRE_EN_CATALOGO;
    }

    // energia que resta la trampa al heroe
    private static final int ENERGIA_QUE_RESTA = 10;

    /**
     * le resta energia al heroe
     *
     * @param heroe heroe que abre el cofre. es a quien se le resta la energia
     * @param agenda agenda de eventos del juego (no se usa en este tipo, el efecto es inmediato)
     */
    @Override
    public void abrir(Heroe heroe, Agenda agenda) {
        heroe.disminuirEnergia(ENERGIA_QUE_RESTA);
    }
}