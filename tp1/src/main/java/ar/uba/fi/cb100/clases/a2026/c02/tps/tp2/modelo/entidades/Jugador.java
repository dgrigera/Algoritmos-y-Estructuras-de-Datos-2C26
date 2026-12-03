package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/*
 * Jugador que implementa Heroe, definiendo la
 * energia, el inventario y las protecciones contra el terreno.
 */

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.celdas.Celda;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Posicion;

public class Jugador extends EntidadEnCelda implements Heroe {

    private int energia;
    private final int energiaMax;

    private final Map<String, Integer> inventario;
    private final Set<Proteccion> proteccionesActivas;

    /**
     * Construye un jugador con su energía inicial completa.
     *
     * @param energiaInicial energía inicial y máxima.
     * @param posicionInicial posición inicial del jugador.
     */
    public Jugador(int energiaInicial, Posicion posicionInicial) {
        this(
                energiaInicial,
                energiaInicial,
                posicionInicial
        );
    }

    /**
     * Construye un jugador con valores independientes
     * de energía máxima y actual.
     * <p>
     * Permite inicializar un jugador cuyo estado energético
     * no coincide necesariamente con el de una partida nueva.
     *
     * @param energiaMaxima energía máxima del jugador.
     * @param energiaActual energía disponible actualmente.
     * @param posicionInicial posición inicial del jugador.
     * @throws IllegalArgumentException si los valores
     *         de energía son inválidos.
     */
    public Jugador(int energiaMaxima, int energiaActual, Posicion posicionInicial) {
        super(posicionInicial);

        if (energiaMaxima <= 0) {
            throw new IllegalArgumentException(
                    "La energía máxima debe ser positiva."
            );
        }

        if (energiaActual < 0 || energiaActual > energiaMaxima) {
            throw new IllegalArgumentException(
                    "La energía actual está fuera de sus límites."
            );
        }

        this.energiaMax = energiaMaxima;
        this.energia = energiaActual;

        this.inventario = new HashMap<>();
        this.proteccionesActivas = new HashSet<>();
    }

    @Override
    public int obtenerEnergiaMaxima() {
        return this.energiaMax;
    }

    @Override
    public int obtenerEnergia() {
        return this.energia;
    }

    @Override
    public void disminuirEnergia(int cantidad) {
        this.energia -= cantidad;
        if (this.energia < 0) { // la energia no puede bajar de 0
            this.energia = 0;
        }
    }

    @Override
    public void aumentarEnergia(int cantidad) {
        this.energia += cantidad;
        if (this.energia > this.energiaMax) { // la energia no puede superar el maximo
            this.energia = this.energiaMax;
        }
    }

    @Override
    public boolean estaVivo() {
        return this.energia > 0; // esta vivo mientras le quede algo de energia
    }

    @Override
    public void anadirAlInventario(String identificarObjeto, int cantidad) {
        inventario.merge(identificarObjeto, cantidad, Integer::sum); // si no tenia ninguna guarda la nueva, si ya tenia suma las que llegan
    }

    /**
     * pone al jugador en la celda indicada: es el gesto de moverse
     * una celda (el costo de energia lo aplica quien llama)
     *
     * @param destino la celda a donde se mueve
     */
    @Override
    public void caminarA(Celda destino) {
        ubicarseEn(destino); // moverse es lo mismo que ubicarse en la celda de destino
    }

    /**
     * saca una unidad del objeto indicado del inventario, si tiene
     *
     * @param identificarObjeto nombre del objeto que se desea usar
     * @return true si habia al menos una unidad y se uso, false si no hay
     */
    @Override
    public boolean usarObjetoDelInventario(String identificarObjeto) {
        Integer cantidad = inventario.get(identificarObjeto); // cuantas unidades tiene del objeto
        if (cantidad == null || cantidad <= 0) { // si nunca lo tuvo o ya no le quedan
            return false; // no hay nada para usar
        }

        inventario.put(identificarObjeto, cantidad - 1); // gasta una unidad
        return true;
    }

    /**
     * indica si el heroe tiene al menos una unidad del objeto, sin gastarla
     *
     * @param identificarObjeto nombre del objeto a consultar
     * @return true si el inventario tiene el objeto con cantidad mayor a 0
     */
    @Override
    public boolean tieneObjeto(String identificarObjeto) {
        Integer cantidad = inventario.get(identificarObjeto); // cuantas unidades tiene, null si nunca tuvo
        return cantidad != null && cantidad > 0; // solo cuenta si hay al menos una
    }

    /**
     * hace que el heroe quede protegido del terreno indicado
     *
     * @param terreno el terreno del que se protege, por ejemplo AGUA
     */
    @Override
    public void protegerDe(Proteccion terreno) {
        proteccionesActivas.add(terreno); // add agrega el terreno al conjunto, si ya estaba no hace nada
    }

    /**
     * le saca al heroe la proteccion contra el terreno indicado
     *
     * @param terreno el terreno del que deja de estar protegido
     */
    @Override
    public void quitarProteccionDe(Proteccion terreno) {
        proteccionesActivas.remove(terreno); // remove saca el terreno del conjunto, si no estaba no hace nada
    }

    /**
     * indica si el heroe esta protegido del terreno indicado
     *
     * @param terreno el terreno a consultar
     * @return true si el terreno esta en el conjunto de protecciones activas
     */
    @Override
    public boolean estaProtegidoDe(Proteccion terreno) {
        return proteccionesActivas.contains(terreno); // contains responde true o false segun si el terreno esta en el conjunto
    }

    /**
     * @return una vista de solo lectura del inventario: nombre de objeto ->
     * cuantas unidades hay. la vista vive del inventario: si el inventario
     * cambia, la vista lo refleja; modificar la vista lanza excepcion
     */
    @Override
    public Map<String, Integer> inventario() {
        return Collections.unmodifiableMap(inventario);
    }

    /**
     * Obtiene una instantánea inmutable de las protecciones
     * actualmente activas del jugador.
     *
     * @return conjunto de protecciones activas.
     */
    @Override
    public Set<Proteccion> proteccionesActivas() {
        return Set.copyOf(proteccionesActivas);
    }
}