package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.celdas.Celda;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Plano;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Posicion;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.agenda.Agenda;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Ubicacion;

/*
 * base comun de lo que se para encima de una celda (monstruo, cofre, heroe).
 * guarda la celda donde esta parada y es el unico lugar donde cambia, asi
 * Monstruo, Cofre y Jugador no repiten el mismo codigo.
 * la posicion no se guarda aparte: mientras la entidad esta en una celda se
 * la pregunta a la celda, asi no puede quedar distinta a la de la celda.
 */
public abstract class EntidadEnCelda implements Entidad {

    private Celda celdaActual; // celda donde esta parada, null si todavia no esta en ninguna
    private Posicion posicionSinCelda; // posicion de la entidad mientras no esta en ninguna celda

    /**
     * crea una entidad sin posicion todavia: se la asigna quien la ubica en una celda
     */
    protected EntidadEnCelda() {
        this(null);
    }

    /**
     * crea una entidad con una posicion inicial, todavia sin celda
     *
     * @param posicionInicial posicion donde empieza la entidad
     */
    protected EntidadEnCelda(Posicion posicionInicial) {
        this.posicionSinCelda = posicionInicial;
    }

    /**
     * @return posicion actual de la entidad: la de su celda si esta en una,
     * y si no la ultima que tuvo (null si nunca se ubico)
     */
    @Override
    public Posicion localizar() {
        if (celdaActual != null) {
            return celdaActual.posicion(); // la celda es la unica que guarda la posicion
        }
        return posicionSinCelda;
    }

    /**
     * Obtiene la ubicación global de la entidad
     * a partir de su celda actual.
     *
     * @return ubicación de la entidad, o null si
     *         todavía no pertenece a un plano identificado.
     */
    @Override
    public Ubicacion obtenerUbicacion() {
        if (celdaActual == null) {
            return null;
        }

        Plano plano = celdaActual.plano();

        if (plano == null || !plano.estaIdentificado()) {
            return null;
        }

        return plano.ubicacionDe(celdaActual.posicion());
    }

    /**
     * @return la celda donde esta parada la entidad (null si no esta en ninguna)
     */
    @Override
    public Celda celda() {
        return celdaActual;
    }

    /**
     * deja la celda donde estaba y entra en la de destino: unico punto donde
     * cambia la celda, para que las colisiones siempre se detecten por la
     * lista de entidades de la celda
     *
     * @param destino celda a donde se ubica (null para dejarla sin celda)
     */
    @Override
    public void ubicarseEn(Celda destino) {
        if (celdaActual != null) {
            posicionSinCelda = celdaActual.posicion(); // recuerda donde estaba por si queda sin celda
            celdaActual.salir(this);
        }
        this.celdaActual = destino;
        if (destino != null) {
            destino.entrar(this);
        }
    }

    /**
     * cambia la posicion de una entidad que todavia no esta en ninguna celda,
     * lo necesita el monstruo para volver a su posicion inicial cuando no hay
     * un plano. si la entidad esta en una celda no tiene efecto, porque ahi
     * la posicion es la de la celda
     *
     * @param posicion nueva posicion de la entidad
     */
    protected void establecerPosicion(Posicion posicion) {
        this.posicionSinCelda = posicion;
    }

    /**
     * por defecto una entidad no hace nada cuando el heroe pisa su celda:
     * solo los cofres y los monstruos lo redefinen
     *
     * @param heroe heroe que pisa la celda
     * @param agenda agenda de eventos del juego
     */
    @Override
    public void alSerPisadaPor(Heroe heroe, Agenda agenda) {
        // por defecto no hace nada
    }
}