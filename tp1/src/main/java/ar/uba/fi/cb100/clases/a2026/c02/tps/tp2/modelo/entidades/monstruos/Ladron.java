package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.monstruos;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.agenda.Agenda;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.Heroe;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.monstruos.movimiento.EstrategiaDeMovimiento;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.monstruos.movimiento.MovimientoAleatorio;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Plano;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Posicion;

import java.util.Map;
import java.util.Random;

/*
   idea de la consigna del tp: se mueve al azar igual que el Errante
   al alcanzar al heroe no le quita energia, le roba un objeto del inventario y vuelve a su posicion inicial
*/
public class Ladron extends Monstruo {

    // nombre con el que el catalogo registra este tipo
    public static final String NOMBRE_EN_CATALOGO = "LADRON";

    // forma de moverse al azar, la misma que usa el errante porque no guarda nada
    private static final EstrategiaDeMovimiento ESTRATEGIA = new MovimientoAleatorio();

    @Override
    public String tipo() {
        return NOMBRE_EN_CATALOGO;
    }

    // final porque cada ladron roba un unico objeto y ese no cambia despues de crearlo
    private final String objetoQueRoba; // identificador del objeto que le roba al heroe
    private final Random azar = new Random(); // para elegir la celda vecina al azar

    /**
     * crea un ladron parado en su posicion inicial
     *
     * @param posicionInicial posicion donde empieza el ladron
     * @param objetoQueRoba identificador del objeto del inventario que roba
     */
    public Ladron(Posicion posicionInicial, String objetoQueRoba) {
        super(posicionInicial); // el constructor pasa la posicion inicial a Monstruo
        this.objetoQueRoba = objetoQueRoba; // y guarda el objeto
        // en el Catalogo se crea con el nombre de la Llave, Llave.NOMBRE_EN_INVENTARIO, asi que roba llaves
    }

    /**
     * datos que hay que guardar de este tipo: los comunes mas el objeto que roba
     *
     * @return mapa de nombre de dato a su valor
     */
    @Override
    public Map<String, String> atributos() {
        Map<String, String> atributos = super.atributos();
        atributos.put("objetoQueRoba", objetoQueRoba);
        return atributos;
    }

    /**
     * se mueve al azar entre las celdas vecinas por donde se puede pasar,
     * igual que el errante. la decision la toma la estrategia de movimiento aleatorio
     * si no hay ninguna vecina se queda donde esta
     *
     * @param plano plano donde esta parado el monstruo
     * @param heroe posición actual del heroe
     * @return la posicion elegida al azar
     */
    @Override
    protected Posicion decidirMovimiento(Plano plano, Posicion heroe) {
        return ESTRATEGIA.proponer(plano, localizar(), obtenerPosicionInicial(), heroe, azar);
    }

    /**
     * le roba un objeto del inventario al heroe (en vez de quitarle energia)
     * y el monstruo vuelve a su posición inicial
     * esta es la diferencia con Errante
     * en vez de disminuirEnergia, le saca al heroe el objeto del inventario usando usarObjetoDelInventario
     * y después vuelve a su posicion inicial
     *
     * @param heroe heroe que fue alcanzado
     * @param agenda agenda de eventos del juego (no se usa en este tipo)
     */
    @Override
    public void alAlcanzarAlHeroe(Heroe heroe, Agenda agenda) {
        heroe.usarObjetoDelInventario(objetoQueRoba);
        volverAPosicionInicial();
    }
}