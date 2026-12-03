package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.celdas.conexiones;

import java.util.Objects;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.agenda.Agenda;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.celdas.Celda;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.celdas.Conexion;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.Heroe;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Posicion;

/*
 * celda de conexión entre dos pisos del mismo tablero: al pisarla el heroe
 * se reubica en la celda de destino de la conexiones.
 */
public class Escalera extends Celda implements CeldaDeConexion {

    private Conexion conexion; // a donde lleva: lo setea quien arma el mundo

    public Escalera(Posicion posicion) {
        super('x', posicion);
    }

    /**
     * @return la conexiones de la escalera (null mientras no se conecte)
     */
    @Override
    public Conexion conexion() {
        return conexion;
    }

    /**
     * conecta la escalera con su destino: lo llama el Tablero cuando arma los
     * pisos
     *
     * Pre: conexiones no es null y el origen de la conexiones es esta celda.
     *
     * Post: la escalera sabe a donde lleva.
     */
    public void conectar(Conexion conexion) {
        Objects.requireNonNull(conexion, "La conexiones no puede ser null");
        this.conexion = conexion;
    }

    /* una escalera es una conexion entre ubicaciones del mundo
     * Pre: nada
     * Post: no modifica la celda
     */
    @Override
    public boolean esConexion() {
        return true;
    }

    /**
     * reubica al heroe en la celda de destino de la conexiones: la reubicacion
     * la resuelve el heroe con la celda destino
     *
     * Pre: heroe != null y la escalera ya esta conectada.
     *
     * Post: el heroe queda parado en la celda de destino; si la escalera no
     * esta conectada, interrumpe con excepcion.
     */
    @Override
    public void pisar(Heroe heroe, Agenda agenda) {
        Objects.requireNonNull(heroe, "El heroe no puede ser null");
        if (conexion == null) {
            throw new IllegalStateException("La escalera no esta conectada a ningun destino");
        }
        Celda destino = conexion.resolverDestino();
        if (destino != null) {
            heroe.ubicarseEn(destino);
        }
    }
}
