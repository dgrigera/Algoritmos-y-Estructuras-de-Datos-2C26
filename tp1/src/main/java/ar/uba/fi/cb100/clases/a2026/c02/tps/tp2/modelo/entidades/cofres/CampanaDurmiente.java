package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.cofres;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.agenda.Agenda;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.agenda.Eventos;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.Heroe;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.monstruos.Monstruo;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Plano;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Ubicacion;

/**
 * Cofre que duerme temporalmente a los monstruos del plano
 * en el que se encuentra.
 */
public class CampanaDurmiente extends CofreConPlano {

    public static final String NOMBRE_EN_CATALOGO = "CAMPANA_DURMIENTE";
    public static final int PASOS_QUE_DUERMEN = 10;

    /** @return el nombre con el que el catálogo registra este tipo de cofre. */
    @Override
    public String tipo() {
        return NOMBRE_EN_CATALOGO;
    }

    /**
     * Duerme a los monstruos del plano y programa un evento
     * de despertar para cada uno.
     * <p>
     * Cada monstruo se identifica mediante su ubicación inicial,
     * independientemente de su posición al abrirse el cofre.
     * <p>
     * Si el cofre no pertenece a ningún plano, no realiza
     * ninguna operación.
     *
     * @param heroe héroe que abre el cofre.
     * @param agenda agenda de eventos de la partida.
     * @throws IllegalStateException si el plano no posee
     *         una identificación global.
     */
    @Override
    public void abrir(Heroe heroe, Agenda agenda) {
        Plano plano = obtenerPlano();

        if (plano == null) {
            return;
        }

        if (!plano.estaIdentificado()) {
            throw new IllegalStateException(
                    "El plano no tiene una ubicación global."
            );
        }

        int pasoDeVencimiento = Math.addExact(
                agenda.pasoActual(),
                PASOS_QUE_DUERMEN
        );

        for (Monstruo monstruo : plano.monstruos()) {
            Ubicacion origen = new Ubicacion(
                    plano.tablero(),
                    plano.piso(),
                    monstruo.obtenerPosicionInicial()
            );

            monstruo.dormir();

            agenda.programar(
                    pasoDeVencimiento,
                    Eventos.despertarMonstruo(origen)
            );
        }
    }
}
