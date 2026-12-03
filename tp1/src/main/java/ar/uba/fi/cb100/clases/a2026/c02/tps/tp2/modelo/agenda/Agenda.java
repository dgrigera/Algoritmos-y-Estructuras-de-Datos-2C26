package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.agenda;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.utilidades.estructuras.ColaPrioridad;

import java.util.List;
import java.util.Objects;

/**
 * Administra los eventos pendientes de una partida según el paso
 * en el que deben ejecutarse.
 * <p>
 * Utiliza una cola de prioridad para consultar y extraer primero
 * los eventos con menor paso de ejecución.
 * <p>
 * La agenda no ejecuta los eventos: únicamente controla
 * su programación y vencimiento. Su interpretación corresponde
 * al componente responsable de procesarlos.
 * <p>
 * El paso actual comienza en cero, salvo que se indique otro
 * valor al reconstruir una partida.
 */
public class Agenda {

    private int pasoActual;

    private final ColaPrioridad<EventoProgramado> eventos =
            new ColaPrioridad<>();

    /**
     * Construye una agenda vacía en el paso cero.
     */
    public Agenda() {
        this(0);
    }

    /**
     * Construye una agenda vacía situada en el paso indicado.
     * <p>
     * Permite restaurar el contador temporal de una partida
     * sin incorporar todavía sus eventos pendientes.
     *
     * @param pasoActual paso inicial de la agenda.
     * @throws IllegalArgumentException si el paso es negativo.
     */
    public Agenda(int pasoActual) {
        if (pasoActual < 0) {
            throw new IllegalArgumentException(
                    "El paso actual no puede ser negativo."
            );
        }

        this.pasoActual = pasoActual;
    }

    /**
     * Consulta el paso en el que se encuentra la agenda.
     *
     * @return paso actual, siempre no negativo.
     */
    public int pasoActual() {
        return pasoActual;
    }

    /**
     * Obtiene una instantánea ordenada de los eventos pendientes.
     * <p>
     * El resultado está ordenado por paso de ejecución ascendente.
     * No se garantiza un orden relativo entre eventos programados
     * para el mismo paso.
     * <p>
     * La lista devuelta es inmodificable y su obtención no altera
     * la cola de prioridad.
     *
     * @return lista inmodificable de eventos pendientes,
     *         que puede estar vacía.
     */
    public List<EventoProgramado> obtenerEventosPendientes() {
        return eventos.elementos()
                .stream()
                .sorted()
                .toList();
    }

    /**
     * Incrementa en una unidad el paso actual de la agenda.
     * <p>
     * No ejecuta ni extrae automáticamente los eventos
     * que hayan alcanzado su paso de ejecución.
     *
     * @throws ArithmeticException si el contador supera
     *         {@link Integer#MAX_VALUE}.
     */
    public void avanzarPaso() {
        pasoActual = Math.addExact(pasoActual, 1);
    }

    /**
     * Incorpora un evento a la agenda para su ejecución futura.
     * <p>
     * También permite programar un evento para el paso actual,
     * por lo que puede quedar inmediatamente vencido.
     *
     * @param pasoEjecucion paso en el que deberá ejecutarse.
     * @param evento evento que se desea programar.
     * @throws NullPointerException si el evento es nulo.
     * @throws IllegalArgumentException si el paso indicado
     *         es anterior al paso actual.
     */
    public void programar(
            int pasoEjecucion,
            EventoDeJuego evento
    ) {
        Objects.requireNonNull(
                evento,
                "El evento no puede ser nulo."
        );

        if (pasoEjecucion < pasoActual) {
            throw new IllegalArgumentException(
                    "No se pueden programar eventos en el pasado."
            );
        }

        eventos.insertar(
                new EventoProgramado(pasoEjecucion, evento)
        );
    }

    /**
     * Extrae el evento vencido con menor paso de ejecución.
     * <p>
     * Un evento está vencido cuando su paso de ejecución es
     * menor o igual al paso actual. Si todavía no hay eventos
     * vencidos, la agenda permanece sin cambios.
     *
     * @return próximo evento vencido, o {@code null} si no existe.
     */
    public EventoProgramado extraerProximoVencido() {
        if (eventos.estaVacia()) {
            return null;
        }

        EventoProgramado proximo = eventos.verProximo();

        if (proximo.pasoEjecucion() > pasoActual) {
            return null;
        }

        return eventos.quitarProximo();
    }

    /**
     * Comprueba si quedan eventos programados en la agenda,
     * independientemente de su fecha de ejecución.
     *
     * @return {@code true} si existe al menos un evento pendiente;
     *         {@code false} en caso contrario.
     */
    public boolean estanEventosPendientes() {
        return !eventos.estaVacia();
    }
}
