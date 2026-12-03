package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.motores;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.agenda.Agenda;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.celdas.Celda;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.Catalogo;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.Heroe;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.monstruos.Monstruo;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.objetos.ObjetoUsable;

/**
 * motor de interacciones: coordina lo que pasa cuando el heroe interactua con
 * los objetos del juego. las reglas de cada interaccion estan en las entidades
 * (cada objeto usable sabe que hace al usarse), el motor solo decide cuando y en que
 * orden se llaman, y valida que la interaccion sea posible
 */
public class MotorDeInteracciones {

    private final Catalogo catalogo; // para reconocer los objetos que se pueden usar y crear su efecto

    /**
     * crea el motor con el catalogo que usa para reconocer los objetos
     *
     * @param catalogo catalogo de monstruos, cofres y objetos usables del juego
     */
    public MotorDeInteracciones(Catalogo catalogo) {
        this.catalogo = catalogo;
    }

    /**
     * indica si el heroe puede usar el objeto: tiene que tenerlo en el
     * inventario y ser de un tipo que se use (las llaves, por ejemplo, no)
     *
     * @param heroe heroe que quiere usar el objeto
     * @param nombre nombre del objeto en el inventario
     * @return true si el heroe lo tiene y se puede usar
     */
    public boolean puedeUsar(Heroe heroe, String nombre) {
        return heroe.tieneObjeto(nombre) && catalogo.esUsable(nombre); // lo tiene y es de los que se usan
    }

    /**
     * el heroe usa un objeto de su inventario: se gasta una unidad y se
     * ejecuta el efecto que tiene el objeto al usarse
     *
     * @param heroe heroe que usa el objeto
     * @param nombre nombre del objeto en el inventario
     * @param agenda agenda de eventos donde el objeto programa lo que venza despues
     * @throws IllegalArgumentException si el heroe no tiene el objeto o no se puede usar
     */
    public void usarObjeto(Heroe heroe, String nombre, Agenda agenda) {
        if (!puedeUsar(heroe, nombre)) {
            throw new IllegalArgumentException("No se puede usar el objeto: " + nombre);
        }
        ObjetoUsable objeto = catalogo.crearObjetoUsable(nombre); // el objeto que sabe que hacer al usarse
        heroe.usarObjetoDelInventario(nombre); // gasta una unidad del inventario
        objeto.usar(heroe, agenda); // ejecuta el efecto
    }

    /**
     * el heroe llego a una celda: se abren los cofres que haya y los monstruos
     * que estaban ahi lo atacan. es el punto de entrada para quien mueve al heroe
     *
     * @param heroe heroe que acaba de llegar a la celda
     * @param celda celda donde esta parado el heroe
     * @param agenda agenda de eventos del juego
     */
    public void interactuarEnCelda(Heroe heroe, Celda celda, Agenda agenda) {
        celda.pisar(heroe, agenda);
    }

    /**
     * un monstruo llego a la celda del heroe: lo ataca, salvo que este dormido
     * es el punto de entrada para quien mueve a los monstruos
     *
     * @param monstruo monstruo que alcanzo al heroe
     * @param heroe heroe alcanzado
     * @param agenda agenda de eventos del juego
     */
    public void resolverEncuentro(Monstruo monstruo, Heroe heroe, Agenda agenda) {
        if (monstruo.estaDormido()) { // un monstruo dormido no ataca
            return;
        }
        monstruo.alAlcanzarAlHeroe(heroe, agenda);
    }
}