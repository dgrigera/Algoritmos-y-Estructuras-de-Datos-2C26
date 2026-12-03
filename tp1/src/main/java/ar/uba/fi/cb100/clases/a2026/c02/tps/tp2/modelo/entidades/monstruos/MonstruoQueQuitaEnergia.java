package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.monstruos;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.agenda.Agenda;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.Heroe;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Posicion;

/*
    monstruo que al alcanzar al heroe le quita energia y vuelve a su posicion inicial
    es lo que comparten el Errante, el Cazador, el Cobarde y el Guardian
    lo unico que cambia entre ellos es cuanta energia quitan por eso es un dato
    el Ladron no hereda de esta clase porque no quita energia, roba un objeto
*/
public abstract class MonstruoQueQuitaEnergia extends Monstruo {

    private final int energiaQueQuita; // cuanta energia le saca al heroe cada vez que lo alcanza

    /**
     * crea el monstruo parado en su posicion inicial y guarda cuanta energia quita
     * es protected porque la clase es abstracta, solo la llaman los hijos con super
     *
     * @param posicionInicial posicion donde empieza y a la que vuelve despues de atacar
     * @param energiaQueQuita energia que le saca al heroe cada vez que lo alcanza
     */
    protected MonstruoQueQuitaEnergia(Posicion posicionInicial, int energiaQueQuita) {
        super(posicionInicial);
        this.energiaQueQuita = energiaQueQuita;
    }

    /**
     * le saca la energia que corresponde al heroe y vuelve a su posicion inicial
     * la agenda no se usa porque este ataque no programa nada mas para adelante
     *
     * @param heroe heroe que fue alcanzado
     * @param agenda agenda de eventos del juego (no se usa en este tipo)
     */
    @Override
    public void alAlcanzarAlHeroe(Heroe heroe, Agenda agenda) {
        heroe.disminuirEnergia(energiaQueQuita);
        volverAPosicionInicial();
    }
}