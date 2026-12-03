package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/*
 * un tablero de la mazmorra: una pila de pisos (planos) apilados de abajo
 * hacia arriba, que el mundo conecta entre si con escaleras. el numero
 * identifica al tablero dentro de la mazmorra.
 */
public class Tablero {

    private static final String MENSAJE_NUMERO_NEGATIVO =
            "El numero del tablero no puede ser negativo";
    private static final String MENSAJE_PLANO_NULO = "El piso no puede ser null";
    private static final String MENSAJE_ALTURA_FUERA_DE_RANGO =
            "El piso %d no existe en el tablero que tiene %d pisos";

    private final int numero;
    private final List<Plano> pisos = new ArrayList<>();

    /** crea un tablero vacio con su numero dentro de la mazmorra.
     *  Pre: nada.
     *  Post: el tablero queda listo para recibir pisos; si el numero es
     *  negativo, interrumpe con excepcion. */
    public Tablero(int numero) {
        if (numero < 0) {
            throw new IllegalArgumentException(MENSAJE_NUMERO_NEGATIVO);
        }
        this.numero = numero;
    }

    /** @return el numero del tablero dentro de la mazmorra */
    public int numero() {
        return numero;
    }

    /** @return los pisos del tablero, en orden de abajo hacia arriba: es una
     *  lista nueva, modificarla no altera el tablero; para recorrer por
     *  altura existe tambien piso(int) */
    public List<Plano> pisos() {
        return new ArrayList<>(pisos);
    }

    /** agrega un piso al final de la pila.
     *  Pre: piso != null.
     *  Post: el plano queda como ultimo piso del tablero. */
    public void agregarPiso(Plano piso) {
        Objects.requireNonNull(piso, MENSAJE_PLANO_NULO);
        piso.asignarIdentificacion(numero, pisos.size());
        pisos.add(piso);
    }

    /** devuelve el piso de la altura pedida.
     *  Pre: nada.
     *  Post: no modifica el tablero; si la altura esta fuera de rango,
     *  interrumpe con excepcion. */
    public Plano piso(int altura) {
        if (altura < 0 || altura >= pisos.size()) {
            throw new IllegalArgumentException(
                    String.format(MENSAJE_ALTURA_FUERA_DE_RANGO, altura, pisos.size()));
        }
        return pisos.get(altura);
    }

    /** @return cuantos pisos tiene el tablero */
    public int cantidadDePisos() {
        return pisos.size();
    }
}
