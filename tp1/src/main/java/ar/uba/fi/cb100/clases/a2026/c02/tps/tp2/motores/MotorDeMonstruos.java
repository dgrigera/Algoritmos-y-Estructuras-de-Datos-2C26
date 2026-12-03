package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.motores;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.agenda.Agenda;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.Heroe;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.monstruos.Monstruo;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Plano;

/**
 * motor encargado de coordinar los movimientos de los monstruos
 * y delegar los encuentros con el heroe al motor de interacciones.
 */
public class MotorDeMonstruos {

    private final MotorDeInteracciones motorDeInteracciones;

    /**
     * crea el motor de monstruos con el motor de interacciones.
     *
     * Pre: motorDeInteracciones no es null.
     * Post: el motor queda listo para coordinar los monstruos.
     *
     * @param motorDeInteracciones motor encargado de los encuentros.
     */
    public MotorDeMonstruos(MotorDeInteracciones motorDeInteracciones) {
        this.motorDeInteracciones = motorDeInteracciones;
    }

    /**
     * Mueve los monstruos del plano actual del heroe y resuelve
     * los encuentros que se produzcan durante sus movimientos.
     * los monstruos dormidos o que no estan ubicados en una
     * celda no participan del turno.
     * el turno se interrumpe si el heroe muere.
     *
     * Pre: plano, heroe y agenda no son null.
     * Post: los monstruos ejecutaron sus movimientos mientras
     * el heroe permanecio vivo.
     *
     * @param plano plano actual del heroe.
     * @param heroe heroe de la partida.
     * @param agenda agenda de eventos de la partida.
     */
    public void moverMonstruos(Plano plano, Heroe heroe, Agenda agenda) {
        for (Monstruo monstruo : plano.monstruos()) {

            if (!heroe.estaVivo()) {
                return;
            }

            if (monstruo.celda() == null || monstruo.estaDormido()) {
                continue;
            }

            monstruo.mover(plano, heroe.localizar());

            if (monstruo.localizar().equals(heroe.localizar())) {
                motorDeInteracciones.resolverEncuentro(
                        monstruo, heroe, agenda);
            }
        }
    }


}