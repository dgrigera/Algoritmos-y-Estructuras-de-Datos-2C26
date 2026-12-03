package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.cofres;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.agenda.Agenda;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.Heroe;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Plano;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Posicion;

/**
 * al abrir el cofre la brujula se guarda en el inventario del heroe
 * despues cuando se la consulta, indica la direccion hacia la salida
 */

public class Brujula extends CofreConPlano {

    /**
     * @return el nombre con el que el catalogo registra este tipo de cofre
     */
    @Override
    public String tipo() {
        return NOMBRE_EN_INVENTARIO;
    }

    // nombre con el que se guarda la brujula en el inventario
    public static final String NOMBRE_EN_INVENTARIO = "BRUJULA";
    // la brujula no puede indicar nada si el plano no tiene salida
    public static final String SIN_SALIDA = "SIN_SALIDA";

    // direcciones que puede indicar la brujula
    public static final String ARRIBA = "ARRIBA";
    public static final String ABAJO = "ABAJO";
    public static final String IZQUIERDA = "IZQUIERDA";
    public static final String DERECHA = "DERECHA";
    public static final String ACA = "ACA";

    /**
     * guarda la brujula en el inventario del heroe
     *
     * @param heroe heroe que abre el cofre. es a quien se le guarda la brujula
     * @param agenda agenda de eventos del juego (no se usa en este tipo, la direccion
     * hacia la salida se calcula recien cuando se consulta la brujula)
     */
    @Override
    public void abrir(Heroe heroe, Agenda agenda) {
        heroe.anadirAlInventario(NOMBRE_EN_INVENTARIO, 1);
    }

    /**
     * indica en que direccion queda la salida respecto del heroe
     * si esta en diagonal, elige el eje con mas distancia y, si es la misma
     * en los dos, la vertical
     *
     * @param heroe posicion actual del heroe
     * @param salida posicion de la salida
     * @return ARRIBA, ABAJO, IZQUIERDA, DERECHA, o ACA si el heroe ya esta en la salida
     */
    public String direccionHacia(Posicion heroe, Posicion salida) {
        int diferenciaFila = salida.fila() - heroe.fila();
        int diferenciaColumna = salida.columna() - heroe.columna();
        if (diferenciaFila == 0 && diferenciaColumna == 0) {
            return ACA;
        }
        if (Math.abs(diferenciaFila) >= Math.abs(diferenciaColumna)) {
            if (diferenciaFila < 0) {
                return ARRIBA;
            }
            return ABAJO;
        }
        if (diferenciaColumna < 0) {
            return IZQUIERDA;
        }
        return DERECHA;
    }

    /**
     * indica en que direccion queda la salida del plano respecto del heroe
     * si el plano no tiene salida, no hay hacia donde apuntar
     *
     * @param plano plano donde esta el heroe
     * @param heroe heroe que consulta la brujula
     * @return ARRIBA, ABAJO, IZQUIERDA, DERECHA, ACA si el heroe ya esta en la salida,
     * o SIN_SALIDA si el plano no tiene ninguna
     */
    public String direccionHaciaLaSalida(Plano plano, Heroe heroe) {
        Posicion salida = plano.posicionDeSalida();
        if (salida == null) {
            return SIN_SALIDA;
        }
        return direccionHacia(heroe.localizar(), salida);
    }
}