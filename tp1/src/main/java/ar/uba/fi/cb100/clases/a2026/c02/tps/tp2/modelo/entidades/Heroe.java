package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.celdas.Celda;

import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

/*
 * heroe del juego: es una Entidad que ademas tiene energia e inventario.
 */
public interface Heroe extends Entidad {

    int obtenerEnergiaMaxima();
    int obtenerEnergia();
    void disminuirEnergia(int cantidad); // si el heroe es dañado por los monstruos o el terreno, se le baja la energía. No puede bajar más de 0.
    void aumentarEnergia(int cantidad); // si el heroe usa posion, aumenta vida. valida que nunca sea mayor que el máximo por defecto
    boolean estaVivo(); //¿la energia acabo? valida si el estado de la cantidad de energia llegó a 0

    void anadirAlInventario(String identificarObjeto, int cantidad); // inventario con tabla hash

    /**
     * quita una unidad del objeto indicado del inventario, si tiene
     *
     * @param identificarObjeto nombre del objeto que se desea usar
     * @return true si habia al menos una unidad y se uso, false si no hay
     */
    boolean usarObjetoDelInventario(String identificarObjeto);

    /**
     * indica si el heroe tiene al menos una unidad del objeto, sin gastarla
     *
     * @param identificarObjeto nombre del objeto a consultar
     * @return true si hay al menos una unidad en el inventario
     */
    boolean tieneObjeto(String identificarObjeto);

    /**
     * @return los nombres de los objetos que el inventario tiene ahora, con
     * su cantidad. es una vista de consulta: modificarla no cambia el
     * inventario
     */
    Map<String, Integer> inventario();

    /**
     * Obtiene las protecciones actualmente activas del héroe.
     * <p>
     * Devuelve una instantánea inmutable e independiente
     * de las protecciones existentes al realizar la consulta.
     *
     * @return conjunto de protecciones activas.
     */
    default Set<Proteccion> proteccionesActivas() {
        Set<Proteccion> activas =
                EnumSet.noneOf(Proteccion.class);

        for (Proteccion proteccion : Proteccion.values()) {
            if (estaProtegidoDe(proteccion)) {
                activas.add(proteccion);
            }
        }

        return Set.copyOf(activas);
    }

    /**
     * coloca al heroe en la posicion indicada: es el gesto de moverse
     * una celda (el costo de energia lo aplica quien llama)
     *
     * @param destino la celda a donde se mueve
     */
    void caminarA(Celda destino);

    /**
     * hace que el heroe quede protegido del terreno indicado (por ejemplo "AGUA"):
     * mientras dure, pisarlo le cuesta lo mismo que un piso normal
     *
     * @param terreno nombre del terreno del que se protege
     */
    void protegerDe(Proteccion terreno);

    /**
     * le saca al heroe la proteccion contra el terreno indicado
     *
     * @param terreno nombre del terreno del que deja de estar protegido
     */
    void quitarProteccionDe(Proteccion terreno);

    /**
     * @param terreno nombre del terreno a consultar
     * @return true si el heroe esta protegido de ese terreno
     */
    boolean estaProtegidoDe(Proteccion terreno);
}