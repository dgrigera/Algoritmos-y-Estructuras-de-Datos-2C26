package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.celdas.conexiones;

import java.util.Objects;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.agenda.Agenda;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.celdas.Celda;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.celdas.Conexion;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.Heroe;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Posicion;

/*
 * celda de conexión entre dos tableros vecinos del mismo piso: al pisarla el
 * heroe se reubica en la celda del tablero destino de la conexiones.
 */
public class Pasillo extends Celda implements CeldaDeConexion {

    private Conexion conexion; // a donde lleva: lo setea quien arma el mundo

    public Pasillo(Posicion posicion) {
        super('x', posicion);
    }

    /**
     * @return la conexiones del pasillo (null mientras no se conecte)
     */
    @Override
    public Conexion conexion() {
        return conexion;
    }

    /**
     * conecta el pasillo con su destino: lo llama la Mazmorra cuando arma el
     * mundo
     *
     * Pre: conexiones no es null.
     *
     * Post: el pasillo sabe a donde lleva.
     */
    public void conectar(Conexion conexion) {
        Objects.requireNonNull(conexion, "La conexiones no puede ser null");
        this.conexion = conexion;
    }

    /* un pasillo es una conexion entre ubicaciones del mundo
     * Pre: nada
     * Post: no modifica la celda
     */
    @Override
    public boolean esConexion() {
        return true;
    }

    /**
     * reubica al heroe en la celda del tablero destino de la conexiones: la
     * reubicacion la resuelve el heroe con la celda destino
     *
     * Pre: heroe != null y el pasillo ya esta conectado.
     *
     * Post: el heroe queda parado en la celda destino; si el pasillo no esta
     * conectado, interrumpe con excepcion.
     */
    @Override
    public void pisar(Heroe heroe, Agenda agenda) {
        Objects.requireNonNull(heroe, "El heroe no puede ser null");
        if (conexion == null) {
            throw new IllegalStateException("El pasillo no esta conectado a ningun destino");
        }
        Celda destino = conexion.resolverDestino();
        if (destino != null) {
            heroe.ubicarseEn(destino);
        }
    }
}
