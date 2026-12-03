package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.celdas.conexiones;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.celdas.Conexion;

/**
 * Representa una celda que conecta dos ubicaciones
 * de la mazmorra.
 * <p>
 * Permite establecer y consultar la conexión
 * entre las ubicaciones correspondientes.
 */
public interface CeldaDeConexion {

    /**
     * Establece la conexión de la celda con su destino.
     *
     * @param conexion conexión que se desea establecer.
     */
    void conectar(Conexion conexion);

    /**
     * Obtiene la conexión establecida en la celda.
     *
     * @return conexión actual, o null si todavía
     *         no se encuentra conectada.
     */
    Conexion conexion();
}
