package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.cofres;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.agenda.Agenda;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.Heroe;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Plano;

/**
 * cofre que marca el plano como visitado
 */
public class Mapa extends CofreConPlano {

    // nombre con el que el catalogo registra este tipo
    public static final String NOMBRE_EN_CATALOGO = "MAPA";

    /**
     * @return el nombre con el que el catalogo registra este tipo de cofre
     */
    @Override
    public String tipo() {
        return NOMBRE_EN_CATALOGO;
    }

    /**
     * marca como visitadas todas las celdas del plano donde esta el cofre
     * si el cofre no conoce su plano, no hace nada
     *
     * @param heroe heroe que abre el cofre (no se usa en este tipo)
     * @param agenda agenda de eventos del juego (no se usa en este tipo)
     */
    @Override
    public void abrir(Heroe heroe, Agenda agenda) {
        Plano plano = obtenerPlano(); // el plano se lo dio el propio plano al crearlo
        if (plano == null) { // si el cofre esta suelto, por ejemplo en un test, no hace nada
            return;
        }
        plano.marcarTodoVisitado(); // marca de una vez todas las celdas del plano
    }
}