package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.objetos;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.agenda.Agenda;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.agenda.Eventos;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.Heroe;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.Proteccion;

/**
 * Objeto que protege al héroe de un terreno durante un tiempo: los zapatos
 * de agua y las botas de lava son este mismo objeto con distinto terreno.
 */
public class ObjetoDeProteccion implements ObjetoUsable {

    public static final int PASOS_DE_PROTECCION = 20;

    private final Proteccion terreno;

    /**
     * Construye un objeto de protección para el terreno indicado.
     *
     * @param terreno terreno del que protege.
     */
    public ObjetoDeProteccion(Proteccion terreno) {
        this.terreno = terreno;
    }

    /**
     * Activa la protección sobre el héroe y programa su vencimiento
     * en la agenda.
     * <p>
     * Además, una protección a un terreno cambia el costo de pisarlo
     * al de un piso ordinario.
     *
     * @param heroe héroe que utiliza el objeto.
     * @param agenda agenda de eventos de la partida.
     */
    @Override
    public void usar(Heroe heroe, Agenda agenda) {
        int pasoDeVencimiento = Math.addExact(
                agenda.pasoActual(),
                PASOS_DE_PROTECCION
        );

        heroe.protegerDe(terreno);

        agenda.programar(
                pasoDeVencimiento,
                Eventos.vencerProteccion(terreno)
        );
    }
}
