package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.cofres;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.agenda.Agenda;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.Heroe;

/**
 * al abrir el cofre las botas se guardan en el inventario del heroe
 * lo que pasa cuando el heroe las usa esta en ObjetoDeProteccion
 */

public class BotasDeLava extends Cofre {

    /**
     * @return el nombre con el que el catalogo registra este tipo de cofre
     */
    @Override
    public String tipo() {
        return NOMBRE_EN_INVENTARIO;
    }

    // nombre con el que se guardan las botas de lava en el inventario
    public static final String NOMBRE_EN_INVENTARIO = "BOTAS_DE_LAVA";

    /**
     * guarda las botas en el inventario del heroe
     *
     * @param heroe heroe que abre el cofre. es a quien se le guardan las botas
     * @param agenda agenda de eventos del juego (no se usa en este tipo, los 20 pasos
     * se programan recien cuando el heroe use las botas)
     */
    @Override
    public void abrir(Heroe heroe, Agenda agenda) {
        heroe.anadirAlInventario(NOMBRE_EN_INVENTARIO, 1);
    }
}