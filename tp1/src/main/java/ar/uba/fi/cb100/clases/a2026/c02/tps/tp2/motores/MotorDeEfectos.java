package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.motores;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.sesion.Partida;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.agenda.EventoDeJuego;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.agenda.EventoProgramado;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.agenda.Eventos;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.Proteccion;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.monstruos.Monstruo;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Plano;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Posicion;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Ubicacion;

import java.util.Map;
import java.util.Objects;

/**
 * motor encargado de interpretar y ejecutar los efectos
 * programados en la agenda de la partida.
 */
public class MotorDeEfectos {

    /**
     * procesa todos los eventos cuyo paso de ejecucion
     * sea menor o igual al paso actual de la partida.
     *
     * Pre: la partida no es null.
     * Post: los eventos vencidos fueron extraidos y ejecutados.
     * los eventos futuros permanecen en la agenda.
     *
     * @param partida partida cuyos eventos se procesan.
     */
    public void procesarEventos(Partida partida) {
        Objects.requireNonNull(partida);

        EventoProgramado siguiente;

        while ((siguiente = partida.agenda()
                .extraerProximoVencido()) != null) {

            ejecutarEvento(partida, siguiente.evento());
        }
    }

    /**
     * interpreta el tipo de evento y ejecuta
     * el efecto correspondiente.
     *
     * Pre: la partida y el evento no son null.
     * Post: se aplica el efecto indicado por el evento.
     *
     * @param partida partida sobre la que se aplica el efecto.
     * @param evento evento que se desea ejecutar.
     * @throws IllegalArgumentException si el evento es desconocido.
     */
    private void ejecutarEvento(Partida partida, EventoDeJuego evento) {
        switch (evento.tipo()) {
            case Eventos.VENCER_PROTECCION ->
                    vencerProteccion(partida, evento.parametros());

            case Eventos.DESPERTAR_MONSTRUO ->
                    despertarMonstruo(partida, evento.parametros());

            default -> throw new IllegalArgumentException(
                    "Evento desconocido: " + evento.tipo());
        }
    }

    /**
     * Desactiva la proteccion del heroe cuando no existe
     * otro vencimiento futuro para la misma proteccion.
     *
     * Pre: los parametros identifican una proteccion valida.
     * Post: la proteccion se desactiva si no tiene
     * aplicaciones posteriores vigentes.
     *
     * @param partida partida que contiene al heroe.
     * @param parametros parametros del evento.
     */
    private void vencerProteccion(
            Partida partida,
            Map<String, String> parametros) {

        if (tieneVencimientoPosterior(
                partida, Eventos.VENCER_PROTECCION, parametros)) {
            return;
        }

        Proteccion proteccion = Proteccion.valueOf(
                parametros.get("tipo"));

        partida.heroe().quitarProteccionDe(proteccion);
    }

    /**
     * Busca al monstruo mediante su ubicacion inicial
     * y lo despierta si no tiene otro vencimiento futuro.
     *
     * Pre: los parametros identifican una ubicacion valida.
     * Post: si el monstruo existe y no tiene otro vencimiento
     * futuro, deja de estar dormido.
     *
     * @param partida partida que contiene al monstruo.
     * @param parametros parametros del evento.
     */
    private void despertarMonstruo(Partida partida,
                                   Map<String, String> parametros) {

        if (tieneVencimientoPosterior(
                partida, Eventos.DESPERTAR_MONSTRUO, parametros)) {
            return;
        }

        Ubicacion origen = leerUbicacion(parametros);

        Plano plano = partida.mazmorra()
                .tablero(origen.tablero())
                .piso(origen.piso());

        for (Monstruo monstruo : plano.monstruos()) {
            if (monstruo.obtenerPosicionInicial()
                    .equals(origen.posicion())) {

                monstruo.despertar();
                return;
            }
        }
    }

    /**
     * reconstruye una ubicacion a partir de los parametros
     * textuales almacenados en un evento.
     *
     * Pre: los parametros contienen tablero, piso, fila y columna.
     * Post: devuelve la ubicacion sin modificar los parametros.
     *
     * @param parametros datos de la ubicacion.
     * @return ubicacion reconstruida.
     */
    private Ubicacion leerUbicacion(Map<String, String> parametros) {
        return new Ubicacion(
                Integer.parseInt(parametros.get("tablero")),
                Integer.parseInt(parametros.get("piso")),
                new Posicion(
                        Integer.parseInt(parametros.get("fila")),
                        Integer.parseInt(parametros.get("columna"))
                )
        );
    }

    /**
     * comprueba si existe un vencimiento futuro para el
     * mismo efecto.
     *
     * Pre: la partida, el tipo y los parametros son validos.
     * Post: no modifica la partida ni su agenda.
     *
     * @param partida partida que contiene la agenda.
     * @param tipo tipo de evento buscado.
     * @param parametros parametros que identifican el efecto.
     * @return true si existe otro vencimiento futuro del efecto.
     */
    private boolean tieneVencimientoPosterior(
            Partida partida,
            String tipo,
            Map<String, String> parametros) {

        for (EventoProgramado pendiente :
                partida.agenda().obtenerEventosPendientes()) {

            if (pendiente.pasoEjecucion() > partida.agenda().pasoActual()
                    && pendiente.evento().tipo().equals(tipo)
                    && pendiente.evento().parametros().equals(parametros)) {

                return true;
            }
        }

        return false;
    }


}