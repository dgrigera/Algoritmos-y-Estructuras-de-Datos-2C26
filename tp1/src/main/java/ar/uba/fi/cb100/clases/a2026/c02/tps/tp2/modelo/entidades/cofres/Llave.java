package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.cofres;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.agenda.Agenda;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.Heroe;

/**
 * cofre que guarda una llave, al abrirlo el heroe la suma a su inventario
 */
public class Llave extends Cofre {

    /**
     * @return el nombre con el que el catalogo registra este tipo de cofre
     */
    @Override
    public String tipo() {
        return NOMBRE_EN_INVENTARIO;
    }

    // nombre con el que se guarda la llave en el inventario
    public static final String NOMBRE_EN_INVENTARIO = "LLAVE";

    /**
     * agrega una llave al inventario del heroe
     *
     * @param heroe heroe que abre el cofre
     * @param agenda agenda de eventos del juego
     */
    @Override
    public void abrir(Heroe heroe, Agenda agenda) {
        heroe.anadirAlInventario(NOMBRE_EN_INVENTARIO, 1);
    }
}