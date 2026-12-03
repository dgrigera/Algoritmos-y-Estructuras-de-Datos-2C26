package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/*
 * tablero generico: una grilla de filas x columnas de elementos de cualquier
 * tipo T. solo sabe geometria: limites, vecinos ortogonales y borde.
 * no interpreta lo que guarda ni sabe nada del juego: de eso se ocupa la
 * subclase (Plano extiende Grilla<Celda>).
 */
public class Grilla<T> {

    private static final int MINIMO_FILAS = 5;
    private static final int MINIMO_COLUMNAS = 5;

    // desplazamientos de las cuatro direcciones: arriba, abajo, izquierda, derecha
    private static final int[] DESPLAZAMIENTOS_FILA = { -1, 1, 0, 0 };
    private static final int[] DESPLAZAMIENTOS_COLUMNA = { 0, 0, -1, 1 };

    private static final String MENSAJE_FILAS_INSUFICIENTES = "La grilla debe tener al menos 5 filas";
    private static final String MENSAJE_COLUMNAS_INSUFICIENTES = "La grilla debe tener al menos 5 columnas";
    private static final String MENSAJE_POSICION_NULA = "La posicion no puede ser null";
    private static final String MENSAJE_POSICION_FUERA_DE_LIMITES =
            "La posicion (%d, %d) esta fuera de la grilla de %d x %d";

    private final int filas;
    private final int columnas;
    private final Object[][] celdas; // la matriz: cada posicion guarda un elemento de T

    /** crea la grilla con sus dimensiones.
     *  Pre: filas >= 5 y columnas >= 5 (es lo que exige el plano del Anexo B,
     *  borde de pared incluido).
     *  Post: la grilla queda creada, con todas sus posiciones en null hasta
     *  que la subclase las coloque. */
    public Grilla(int filas, int columnas) {
        if (filas < MINIMO_FILAS) {
            throw new IllegalArgumentException(MENSAJE_FILAS_INSUFICIENTES);
        }
        if (columnas < MINIMO_COLUMNAS) {
            throw new IllegalArgumentException(MENSAJE_COLUMNAS_INSUFICIENTES);
        }
        this.filas = filas;
        this.columnas = columnas;
        this.celdas = new Object[this.filas][this.columnas];
    }

    /** @return la cantidad de filas de la grilla */
    public int filas() {
        return filas;
    }

    /** @return la cantidad de columnas de la grilla */
    public int columnas() {
        return columnas;
    }

    /** devuelve el elemento de la posicion.
     *  Pre: la posicion esta dentro de los limites.
     *  Post: no modifica la grilla. */
    @SuppressWarnings("unchecked")
    public T obtener(Posicion posicion) {
        validarPosicion(posicion);
        return (T) celdas[posicion.fila()][posicion.columna()];
    }

    /** deja el elemento en la posicion.
     *  Pre: la posicion esta dentro de los limites.
     *  Post: la posicion de la grilla tiene el elemento nuevo. */
    public void colocar(Posicion posicion, T elemento) {
        validarPosicion(posicion);
        celdas[posicion.fila()][posicion.columna()] = elemento;
    }

    /** indica si la posicion esta dentro de los limites de la grilla.
     *  Pre: posicion != null.
     *  Post: no modifica la grilla. */
    public boolean dentroDeLimites(Posicion posicion) {
        return posicion != null
                && posicion.fila() >= 0 && posicion.fila() < filas
                && posicion.columna() >= 0 && posicion.columna() < columnas;
    }

    /** indica si la posicion esta en el borde de la grilla: primera o ultima
     *  fila, o primera o ultima columna.
     *  Pre: la posicion esta dentro de los limites.
     *  Post: no modifica la grilla. */
    public boolean esDelBorde(Posicion posicion) {
        validarPosicion(posicion);
        return posicion.fila() == 0 || posicion.fila() == filas - 1
                || posicion.columna() == 0 || posicion.columna() == columnas - 1;
    }

    /** devuelve las posiciones vecinas ortogonales (arriba, abajo, izquierda,
     *  derecha) de la posicion que estan dentro de los limites.
     *  Pre: la posicion esta dentro de los limites.
     *  Post: devuelve una lista nueva; modificarla no altera la grilla. */
    public List<Posicion> vecinas(Posicion posicion) {
        validarPosicion(posicion);
        List<Posicion> vecinas = new ArrayList<>();
        for (int direccion = 0; direccion < DESPLAZAMIENTOS_FILA.length; direccion++) {
            Posicion vecina = posicion.desplazar(DESPLAZAMIENTOS_FILA[direccion], DESPLAZAMIENTOS_COLUMNA[direccion]);
            if (dentroDeLimites(vecina)) {
                vecinas.add(vecina);
            }
        }
        return vecinas;
    }

    /**
     * valida que la posicion no sea null y este dentro de los limites: si
     * alguna de las dos no cumple, interrumpe con excepcion.
     *
     * Pre: nada.
     *
     * Post: no modifica nada.
     */
    private void validarPosicion(Posicion posicion) {
        Objects.requireNonNull(posicion, MENSAJE_POSICION_NULA);
        if (!dentroDeLimites(posicion)) {
            throw new IllegalArgumentException(
                    String.format(MENSAJE_POSICION_FUERA_DE_LIMITES, posicion.fila(), posicion.columna(), filas, columnas));
        }
    }
}
