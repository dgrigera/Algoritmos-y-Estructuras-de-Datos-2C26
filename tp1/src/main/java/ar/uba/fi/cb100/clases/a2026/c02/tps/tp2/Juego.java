package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.celdas.Celda;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.Catalogo;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.Entidad;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.Heroe;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Plano;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Posicion;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.sesion.Partida;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.motores.MotorDeEfectos;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.motores.MotorDeInteracciones;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.motores.MotorDeMonstruos;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.motores.MotorDeMovimiento;

import java.util.Objects;

/**
 * Coordina la ejecución de una partida.
 * <p>
 * Administra las acciones del héroe y el avance
 * de los turnos mediante los motores especializados.
 * <p>
 * Opera sobre una partida previamente construida,
 * sin encargarse de su generación, persistencia
 * o presentación.
 */
public final class Juego {

    private final Partida partida;

    private final MotorDeMovimiento motorDeMovimiento;
    private final MotorDeInteracciones motorDeInteracciones;
    private final MotorDeMonstruos motorDeMonstruos;
    private final MotorDeEfectos motorDeEfectos;

    /**
     * Representa las direcciones disponibles
     * para el desplazamiento del héroe.
     */
    public enum Direccion {
        ARRIBA,
        ABAJO,
        IZQUIERDA,
        DERECHA
    }

    /**
     * Inicializa los componentes operativos
     * asociados a una partida.
     *
     * @param partida sesión sobre la que se operará.
     */
    public Juego(Partida partida) {
        this.partida = Objects.requireNonNull(partida);

        this.motorDeMovimiento = new MotorDeMovimiento();
        this.motorDeInteracciones = new MotorDeInteracciones(new Catalogo());
        this.motorDeMonstruos = new MotorDeMonstruos(motorDeInteracciones);
        this.motorDeEfectos = new MotorDeEfectos();
    }

    /** @return partida sobre la que opera el juego. */
    public Partida partida() {
        return partida;
    }

    /**
     * Desplaza al héroe en la dirección indicada.
     * <p>
     * Los movimientos inválidos no consumen
     * un turno de la partida.
     *
     * @param direccion dirección del desplazamiento.
     */
    public void mover(Direccion direccion) {
        Objects.requireNonNull(direccion);

        partida.validarPartidaEnCurso();

        Heroe heroe = partida.heroe();
        Plano plano = partida.planoActual();

        Posicion destino = posicionVecina(direccion);

        if (!motorDeMovimiento.puedeMover(
                heroe, plano, destino)) {

            return;
        }

        avanzarPaso(() -> {
            motorDeMovimiento.moverHeroe(
                    heroe,
                    plano,
                    destino
            );

            if (heroe.estaVivo()) {
                resolverInteraccionesDelMovimiento();
            }
        });
    }

    /**
     * Avanza un turno sin ejecutar una acción
     * particular del héroe.
     */
    public void esperar() {
        partida.validarPartidaEnCurso();

        avanzarPaso(() -> {});
    }

    /**
     * Utiliza un objeto disponible en el inventario.
     * <p>
     * Los objetos inexistentes o no utilizables
     * no consumen un turno.
     *
     * @param nombreDelObjeto identificador del objeto.
     * @throws IllegalArgumentException si el objeto
     *         no puede utilizarse.
     */
    public void usar(String nombreDelObjeto) {
        Objects.requireNonNull(nombreDelObjeto);

        partida.validarPartidaEnCurso();

        if (!motorDeInteracciones.puedeUsar(
                partida.heroe(),
                nombreDelObjeto)) {

            throw new IllegalArgumentException(
                    "No se puede usar el objeto: "
                            + nombreDelObjeto
            );
        }

        avanzarPaso(() ->
                motorDeInteracciones.usarObjeto(
                        partida.heroe(),
                        nombreDelObjeto,
                        partida.agenda()
                )
        );
    }

    /**
     * Ejecuta un turno de la partida.
     * <p>
     * Avanza el tiempo, procesa los eventos vencidos,
     * ejecuta la acción del héroe y coordina el turno
     * de los monstruos.
     * <p>
     * Comprueba el estado de la partida después
     * de las operaciones que pueden finalizarla.
     *
     * @param accion acción que realizará el héroe.
     */
    private void avanzarPaso(Runnable accion) {
        partida.agenda().avanzarPaso();

        motorDeEfectos.procesarEventos(partida);

        partida.actualizarEstado();

        if (partida.terminada()) {
            return;
        }

        accion.run();

        if (!partida.heroe().estaVivo()) {
            partida.actualizarEstado();
            return;
        }

        moverMonstruos();

        partida.actualizarEstado();
    }

    /**
     * Delega el turno de los monstruos al motor
     * encargado de sus movimientos e interacciones.
     */
    private void moverMonstruos() {
        motorDeMonstruos.moverMonstruos(
                partida.planoActual(),
                partida.heroe(),
                partida.agenda()
        );
    }

    /**
     * Resuelve las interacciones correspondientes
     * a la celda alcanzada mediante un movimiento.
     * <p>
     * Si la interacción traslada al héroe hacia
     * otra celda, procesa las entidades presentes
     * en el destino sin volver a pisar la conexión.
     */
    private void resolverInteraccionesDelMovimiento() {
        Heroe heroe = partida.heroe();

        Celda celdaPisada = heroe.celda();

        motorDeInteracciones.interactuarEnCelda(
                heroe,
                celdaPisada,
                partida.agenda()
        );

        Celda destino = heroe.celda();

        if (heroe.estaVivo()
                && destino != null
                && destino != celdaPisada) {

            resolverEntidadesDelDestino(destino);
        }
    }

    /**
     * Procesa las entidades presentes en la celda
     * de destino de un traslado.
     * <p>
     * No ejecuta nuevamente el comportamiento
     * del terreno o de la conexión.
     *
     * @param destino celda alcanzada por el héroe.
     */
    private void resolverEntidadesDelDestino(Celda destino) {
        Heroe heroe = partida.heroe();

        for (Entidad entidad : destino.entidades()) {
            if (!heroe.estaVivo()) {
                break;
            }

            entidad.alSerPisadaPor(
                    heroe,
                    partida.agenda()
            );
        }
    }

    /**
     * Calcula la posición vecina correspondiente
     * a una dirección de desplazamiento.
     *
     * @param direccion dirección solicitada.
     * @return posición vecina, sin validar sus límites.
     */
    private Posicion posicionVecina(Direccion direccion) {
        Posicion actual = partida.heroe().localizar();

        return switch (direccion) {
            case ARRIBA -> actual.desplazar(-1, 0);
            case ABAJO -> actual.desplazar(1, 0);
            case IZQUIERDA -> actual.desplazar(0, -1);
            case DERECHA -> actual.desplazar(0, 1);
        };
    }
}
