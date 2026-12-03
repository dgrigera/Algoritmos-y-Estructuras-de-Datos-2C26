package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.celdas.Celda;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Posicion;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * heroe de mentira, se usa solo en los tests de los cofres y monstruos
 *
 * el Jugador real no permite consultar su inventario, entonces no se puede
 * comprobar que un cofre guardo el objeto. este heroe se comporta como un heroe
 * pero ademas anota que objetos le agregan, y con cantidadEnInventario se pregunta
 * cuantos tiene
 *
 * no se usa en el juego, solo en los tests
 */
public class HeroeFalso extends EntidadEnCelda implements Heroe {

    private final HashMap<String, Integer> inventario = new HashMap<>(); // objeto -> cantidad, para poder consultarlo en los tests
    private final Set<Proteccion> proteccionesActivas = new HashSet<>(); // terrenos de los que esta protegido, para comprobar que un cofre lo protegio
    private int energia = 100;

    public HeroeFalso() {
        super(new Posicion(1, 1));
    }

    @Override
    public int obtenerEnergiaMaxima() {
        return energia;
    }

    @Override
    public int obtenerEnergia() {
        return energia;
    }

    @Override
    public void disminuirEnergia(int cantidad) {
        energia -= cantidad;
    }

    @Override
    public void aumentarEnergia(int cantidad) {
        energia += cantidad;
    }

    @Override
    public boolean estaVivo() {
        return energia > 0;
    }

    @Override
    public void anadirAlInventario(String identificarObjeto, int cantidad) {
        inventario.merge(identificarObjeto, cantidad, Integer::sum);
    }

    @Override
    public void caminarA(Celda destino) {
        ubicarseEn(destino);
    }

    @Override
    public boolean usarObjetoDelInventario(String identificarObjeto) {
        int cantidad = cantidadEnInventario(identificarObjeto);
        if (cantidad <= 0) {
            return false;
        }
        inventario.put(identificarObjeto, cantidad - 1);
        return true;
    }

    /**
     * indica si el heroe tiene al menos una unidad del objeto, sin gastarla
     *
     * @param identificarObjeto identificador del objeto
     * @return true si tiene al menos una unidad
     */
    @Override
    public boolean tieneObjeto(String identificarObjeto) {
        return cantidadEnInventario(identificarObjeto) > 0;
    }

    /**
     * @return una vista de solo lectura del inventario para los tests
     */
    @Override
    public Map<String, Integer> inventario() {
        return Collections.unmodifiableMap(inventario);
    }

    /**
     * agrega el terreno al conjunto de protecciones activas
     *
     * @param terreno nombre del terreno del que se protege
     */
    @Override
    public void protegerDe(Proteccion terreno) {
        proteccionesActivas.add(terreno); // si ya estaba no hace nada porque es un conjunto
    }

    /**
     * saca el terreno del conjunto de protecciones activas
     *
     * @param terreno nombre del terreno del que deja de estar protegido
     */
    @Override
    public void quitarProteccionDe(Proteccion terreno) {
        proteccionesActivas.remove(terreno); // si no estaba no hace nada
    }

    /**
     * @param terreno nombre del terreno a consultar
     * @return true si el terreno esta en el conjunto de protecciones activas
     */
    @Override
    public boolean estaProtegidoDe(Proteccion terreno) {
        return proteccionesActivas.contains(terreno);
    }

    /**
     * devuelve cuantas unidades de un objeto tiene en el inventario
     *
     * @param identificarObjeto identificador del objeto
     * @return la cantidad, o 0 si no tiene ninguno
     */
    public int cantidadEnInventario(String identificarObjeto) {
        return inventario.getOrDefault(identificarObjeto, 0);
    }
}