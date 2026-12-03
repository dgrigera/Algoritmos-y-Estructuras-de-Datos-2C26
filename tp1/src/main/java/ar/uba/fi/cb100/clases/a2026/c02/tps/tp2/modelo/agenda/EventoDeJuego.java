package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.agenda;

import java.util.Map;

/**
 * Contrato de un acontecimiento programable dentro de la agenda.
 * <p>
 * Describe un evento mediante un identificador de tipo y un
 * conjunto de parámetros textuales. Esta representación permite
 * transportar los datos necesarios para su posterior interpretación
 * y persistencia, sin acoplar la agenda a una acción concreta.
 * <p>
 * La interfaz no establece cómo debe ejecutarse el evento:
 * esa responsabilidad corresponde al componente que lo procesa.
 */
public interface EventoDeJuego {

    /**
     * Obtiene el identificador del tipo de evento.
     *
     * @return identificador del evento.
     */
    String tipo();

    /**
     * Obtiene los parámetros asociados al evento.
     *
     * @return mapa de nombres y valores de parámetros.
     */
    Map<String, String> parametros();
}
