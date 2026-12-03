package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.cofres;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.agenda.Agenda;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.celdas.Celda;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.Heroe;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Plano;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Posicion;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * cofre que lleva al heroe a otra posicion del plano
 */
public class Teletransportador extends CofreConPlano {

    // nombre con el que el catalogo registra este tipo
    public static final String NOMBRE_EN_CATALOGO = "TELETRANSPORTADOR";

    /**
     * @return el nombre con el que el catalogo registra este tipo de cofre
     */
    @Override
    public String tipo() {
        return NOMBRE_EN_CATALOGO;
    }

    // simbolo de las celdas de piso comun a donde puede llevar el teletransportador
    // static final porque es una sola para toda esta clase y no cambia
    private static final char SIMBOLO_PISO = '.';

    private final Random azar = new Random(); // para elegir la celda destino al azar

    /**
     * @override indica que escribe el metodo abstracto de Cofre
     * lleva al heroe a una celda de piso libre del plano elegida al azar
     * si no hay ninguna celda libre o el cofre no conoce su plano, no hace nada
     *
     * @param heroe heroe que abre el cofre
     * @param agenda agenda de eventos del juego (no se usa en este tipo)
     */
    @Override
    public void abrir(Heroe heroe, Agenda agenda) {
        Plano plano = obtenerPlano();
        if (plano == null) {
            return;
        }
        Posicion destino = elegirDestino(plano, azar);
        if (destino != null) { // si hay destino
            heroe.caminarA(plano.obtenerCelda(destino)); // le pide al plano la celda de esa posicion y le ordena al heroe ir ahi con caminarA
        }
    }

    /**
     * elige al azar una celda de piso libre del plano, sin entidades encima
     * (no elige paredes, agua, lava, escaleras, entrada ni salida)
     *
     * @param plano plano donde se elige el destino
     * @param azar generador de numeros al azar
     * @return la posicion elegida, o null si no hay ninguna celda libre
     */
    public Posicion elegirDestino(Plano plano, Random azar) {
        List<Posicion> libres = new ArrayList<>(); // lista vacia donde va a ir juntando todas las posiciones que sirven como destino
        for (int fila = 0; fila < plano.filas(); fila++) { // dos bucles anidados que recorren todas las celdas del plano fila x fila
            for (int columna = 0; columna < plano.columnas(); columna++) { // y dentro de cada fila columna x columna
                Posicion posicion = new Posicion(fila, columna); // arma la posicion actual del recorrido
                Celda celda = plano.obtenerCelda(posicion); // pide al plano la celda de esa posicion
                // una celda sirve solo si su simbolo es piso comun y no tiene entidades encima es decir ni cofres ni monstruos ni el heroe
                if (celda.simbolo() == SIMBOLO_PISO && celda.entidades().isEmpty()) {
                    libres.add(posicion); // si cumple se agrega a la lista
                }
            }
        }
        if (libres.isEmpty()) {
            return null;
        }
        // si quedo alguna libre
        return libres.get(azar.nextInt(libres.size())); // azar.nextInt(libres.size()) da un número entre 0 y la cantidad menos uno y con ese numero elige una posicion de la lista al azar
    }
}