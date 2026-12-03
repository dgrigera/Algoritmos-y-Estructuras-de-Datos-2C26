package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.cofres;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.agenda.Agenda;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.EntidadEnCelda;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.Heroe;

import java.util.Objects;

/*
 * cofre: entidad que se para encima de una celda y se abre cuando el heroe
 * la pisa. Cofres y monstruos se ubican al azar en celdas de piso libres
 * y su tipo tambien se sortea entre los del catalogo.
 *
 * Tipos (seccion 5 del enunciado): la catedra define COFRE_DE_PUNTOS y
 * ZAPATOS_DE_AGUA; el grupo agrega las demas. Condiciones sobre los diez:
 * al menos 3 con efecto temporal (vence en un paso futuro programado en la
 * agenda), al menos 2 cambian la relacion del heroe con el terreno, al
 * menos 1 trampa, al menos 1 afecta a los monstruos. Dos cofres que solo
 * difieren en cuanta cantidad aplican son el mismo tipo.
 */
public abstract class Cofre extends EntidadEnCelda {

    private boolean abierta = false; // un cofre se abre una sola vez
    private Runnable alAbrirse = () -> {
    }; // lo que se hace al abrirse el cofre: por defecto nada, la partida es quien avisa que se abrio

    /**
     * crea un cofre sin posicion todavia
     */
    public Cofre() {

    }

    /**
     * deja anotado lo que hay que hacer cuando el cofre se abre: la partida
     * lo usa para sumar los 100 puntos. si nadie anota nada, abrir no avisa
     *
     * @param accion lo que se ejecuta cada vez que el cofre se abre
     */
    public void alAbrirse(Runnable accion) {
        this.alAbrirse = Objects.requireNonNull(accion, "La accion al abrirse no puede ser null");
    }

    /**
     * ejecuta lo anotado en alAbrirse(Runnable): lo llama alSerPisadaPor
     * despues de abrir el cofre
     */
    protected void abrirse() {
        alAbrirse.run();
    }

    /**
     * @return el nombre con el que el catalogo registra este tipo de cofre
     */
    public abstract String tipo();

    /**
     * abrir se ejecuta cuando el heroe pisa un cofre. esta en todas las
     * clases que forman parte de la jerarquia de Cofre, o sea los
     * extends Cofre
     *
     * @param heroe heroe que abre el cofre
     * @param agenda agenda de eventos del juego
     */
    public abstract void abrir(Heroe heroe, Agenda agenda);

    /**
     * cuando el heroe pisa la celda el cofre se abre y se va de ella.
     * se abre primero porque despues de salir ya no tiene celda.
     * un cofre se abre una sola vez: si el heroe vuelve a pisar su celda
     * (o la celda interactua dos veces en el mismo paso), el cofre ya
     * abierto no repite su efecto ni vuelve a sumar puntos
     *
     * @param heroe heroe que pisa la celda
     * @param agenda agenda de eventos del juego
     */
    @Override
    public void alSerPisadaPor(Heroe heroe, Agenda agenda) {
        if (abierta) {
            return; // ya se abrio antes: no repite el efecto
        }
        abierta = true;
        abrir(heroe, agenda);
        ubicarseEn(null); // un cofre abierto desaparece de la celda
        abrirse(); // avisa que se abrio: es lo que suma los 100 puntos del puntaje
    }
}