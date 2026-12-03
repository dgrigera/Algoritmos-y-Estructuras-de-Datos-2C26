package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.interfaz.vista;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.Heroe;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Plano;

/**
 * Define una representación visual de un plano
 * de la mazmorra y del héroe.
 * <p>
 * Cada implementación determina el formato
 * y el medio utilizado para presentar
 * el estado recibido.
 * <p>
 * Es una interfaz funcional que permite
 * intercambiar implementaciones de visualización
 * sin modificar el modelo del juego.
 */
@FunctionalInterface
public interface Vista {

    /**
     * Presenta un plano y la información del héroe.
     * <p>
     * La implementación concreta determina
     * cómo se representa el estado y dónde
     * se produce la salida.
     *
     * @param plano plano que se representará.
     * @param heroe héroe cuya información se mostrará.
     */
    void mostrar(Plano plano, Heroe heroe);
}
