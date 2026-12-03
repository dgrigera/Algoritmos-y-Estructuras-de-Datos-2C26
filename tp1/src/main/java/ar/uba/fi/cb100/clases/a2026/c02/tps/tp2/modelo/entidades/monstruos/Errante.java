package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.monstruos;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.monstruos.movimiento.EstrategiaDeMovimiento;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.monstruos.movimiento.MovimientoAleatorio;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Plano;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Posicion;

import java.util.Random;

/*
   (lo define la catedra): se mueve al azar entre las celdas vecinas por las que se puede caminar
   al alcanzar al heroe le quita 30 de energía y vuelve a su posición inicial
*/
public class Errante extends MonstruoQueQuitaEnergia { // Errante hereda lo comun, la posicion, mover, dormir y el ataque que quita energia

    // nombre con el que el catalogo registra este tipo
    public static final String NOMBRE_EN_CATALOGO = "ERRANTE";

    // forma de moverse al azar, la misma para todos los errantes porque no guarda nada
    private static final EstrategiaDeMovimiento ESTRATEGIA = new MovimientoAleatorio();

    @Override
    public String tipo() {
        return NOMBRE_EN_CATALOGO;
    }

    private final Random azar = new Random(); // para elegir la celda vecina al azar
    // como Monstruo es abstracta, Errante esta obligado a escribir los metodos abstractos que le quedan, tipo y decidirMovimiento
    // el campo azar es un generador de numeros aleatorios que se usa para elegir la vecina
    // es final porque se crea una vez y no cambia

    /**
     * crea un errante parado en su posicion inicial
     * la pasa a la clase madre con super junto con la energia que quita (30)
     * quien guarda esa energia y la usa al atacar es MonstruoQueQuitaEnergia
     * Errante no necesita guardar nada propio
     *
     * @param posicionInicial posicion donde empieza el errante
     */
    public Errante(Posicion posicionInicial) {
        super(posicionInicial, ENERGIA_QUE_QUITA);
    }

    /**
     * la decision la toma la estrategia de movimiento aleatorio, que elige una vecina transitable al azar
     * si no hay ninguna vecina se queda en su propia posicion
     *
     * @param plano plano donde esta parado el monstruo
     * @param heroe posición actual del heroe
     * @return la posicion elegida al azar
     */
    @Override
    protected Posicion decidirMovimiento(Plano plano, Posicion heroe) {
        return ESTRATEGIA.proponer(plano, localizar(), obtenerPosicionInicial(), heroe, azar);
    }
}