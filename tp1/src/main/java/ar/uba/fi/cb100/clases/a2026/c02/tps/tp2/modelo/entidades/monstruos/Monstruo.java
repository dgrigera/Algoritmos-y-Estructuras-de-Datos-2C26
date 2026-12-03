package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.monstruos;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.agenda.Agenda;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.celdas.Celda;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.EntidadEnCelda;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.Heroe;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Plano;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Posicion;

import java.util.HashMap;
import java.util.Map;

/**
 * monstruo del juego: guarda su posicion y se mueve en cada paso
 * cada tipo define como decide moverse y que pasa cuando alcanza al heroe
 */
public abstract class Monstruo extends EntidadEnCelda {

    private final Posicion posicionInicial; // donde empezo, a donde vuelve cuando alcanza al heroe
    private Plano plano; // plano donde se mueve, para volver a su celda inicial
    private boolean dormido = false; // si esta dormido no se mueve

    // energia que quita un monstruo basico al alcanzar al heroe
    protected static final int ENERGIA_QUE_QUITA = 30;
    // nombre del dato que guarda si el monstruo esta dormido
    public static final String ATRIBUTO_DORMIDO = "dormido";

    /**
     * crea un monstruo parado en su posicion inicial
     *
     * @param posicionInicial posicion donde empieza el monstruo
     */
    public Monstruo(Posicion posicionInicial) {
        super(posicionInicial);
        this.posicionInicial = posicionInicial; // la actual y la inicial valen lo mismo al principio
    } // todavia no esta en ninguna celda, de eso se ocupa el plano

    /**
     * ubica al monstruo en su plano y celda inicial: lo llama el plano cuando
     * lo crea con su catalogo (constructor con entidades)
     */
    public void ubicarseEnPlano(Plano plano) {
        this.plano = plano;
        Celda celdaInicial = plano.obtenerCelda(posicionInicial);
        if (celdaInicial != null) {
            ubicarseEn(celdaInicial); //guarda el plano, busca la celda de la posicion inicial y ubica al monstruo ahi
        }
    }

    /**
     * devuelve la posicion donde empezo el monstruo
     *
     * @return posicion inicial del monstruo
     */
    public Posicion obtenerPosicionInicial() {
        return posicionInicial;
    }

    /**
     * devuelve al monstruo a la celda de la posicion donde empezo
     */
    protected void volverAPosicionInicial() {
        Celda celdaInicial = plano == null ? null : plano.obtenerCelda(posicionInicial);
        if (celdaInicial != null) {
            ubicarseEn(celdaInicial);
        } else {
            establecerPosicion(posicionInicial); // sin plano no hay celda a donde volver
        }
    }

    /**
     * deja al monstruo dormido: mientras lo este no se mueve
     */
    public void dormir() {
        dormido = true;
    }

    /**
     * despierta al monstruo para que vuelva a moverse
     */
    public void despertar() {
        dormido = false;
    }

    /**
     * @return true si el monstruo esta dormido
     */
    public boolean estaDormido() {
        return dormido;
    }

    /**
     * @return el nombre con el que el catalogo registra este tipo de monstruo
     */
    public abstract String tipo();

    /**
     * datos propios del monstruo que hay que guardar para retomar la partida
     * cada tipo puede agregar los suyos
     *
     * @return mapa de nombre de dato a su valor, siempre incluye si esta dormido
     */
    public Map<String, String> atributos() { // devuelve un mapa o diccionario que relaciona un nombre con un valor y los dos son texto
        Map<String, String> atributos = new HashMap<>(); // mapa vacio
        atributos.put(ATRIBUTO_DORMIDO, String.valueOf(dormido)); // put agrega una entrada al mapa. String.valueOf(dormido) lo convierte en true o false
        return atributos; // devuelve el mapa. para un monstruo dormido el resultado es {dormido=true}
    }


    /**
     * es el metodo que llama el juego en cada paso
     * si le contesta una posicion distinta a la actual lo ubica ahi
     * si contesta null se queda quieto
     * es el esqueleto comun. lo unico que cambia entre tipos es la decision
     *
     * @param plano plano donde se mueve el monstruo
     * @param heroe posicion actual del heroe
     */
    public void mover(Plano plano, Posicion heroe) {
        if (dormido) {
            return; //si esta dormido no hace nada
        }
        Posicion destino = decidirMovimiento(plano, heroe);
        if (destino != null && !destino.equals(localizar())) {
            ubicarseEn(plano.obtenerCelda(destino));
        }
    }

    protected abstract Posicion decidirMovimiento(Plano plano, Posicion heroe); // define como decide moverse cada tipo de monstruo en su turno
    public abstract void alAlcanzarAlHeroe(Heroe heroe, Agenda agenda); // define qué pasa cuando el monstruo alcanza al heroe

    /**
     * cuando el heroe pisa la celda el monstruo lo ataca, salvo que este dormido
     *
     * @param heroe heroe que pisa la celda
     * @param agenda agenda de eventos del juego
     */
    @Override
    public void alSerPisadaPor(Heroe heroe, Agenda agenda) {
        if (!estaDormido()) {
            alAlcanzarAlHeroe(heroe, agenda); // un monstruo dormido no ataca
        }
    }
}