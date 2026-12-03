package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.ranking;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * agrupa las entradas del ranking que tienen el mismo puntaje.
 * conserva el orden de insercion de las entradas.
 *
 * los grupos se comparan unicamente por su puntaje,
 * permitiendo almacenarlos en un arbol AVL.
 */
public class GrupoDePuntaje implements Comparable<GrupoDePuntaje> {

    private final long puntaje;
    private final List<EntradaDeRanking> entradas;

    /**
     * crea un grupo de entradas asociado a un puntaje.
     *
     * Post: el grupo se encuentra vacio.
     *
     * @param puntaje puntaje asociado al grupo.
     */
    public GrupoDePuntaje(long puntaje) {
        this.puntaje = puntaje;
        this.entradas = new ArrayList<>();
    }

    /**
     * incorpora una entrada al final del grupo.
     *
     * Pre: la entrada no es null y tiene el mismo
     * puntaje que el grupo.
     * Post: la entrada queda almacenada respetando
     * el orden de insercion.
     *
     * @param entrada resultado que se desea incorporar.
     */
    public void agregar(EntradaDeRanking entrada) {
        Objects.requireNonNull(entrada);

        if (entrada.puntaje() != puntaje) {
            throw new IllegalArgumentException(
                    "El puntaje de la entrada no coincide con el grupo");
        }

        entradas.add(entrada);
    }

    /**
     * obtiene el puntaje asociado al grupo.
     *
     * @return puntaje del grupo.
     */
    public long puntaje() {
        return puntaje;
    }

    /**
     * obtiene las entradas almacenadas en el grupo.
     *
     * Post: no modifica el estado del grupo.
     *
     * @return lista inmutable de entradas.
     */
    public List<EntradaDeRanking> entradas() {
        return List.copyOf(entradas);
    }

    /**
     * compara dos grupos segun sus puntajes.
     *
     * utiliza un orden descendente para que los mayores
     * puntajes aparezcan primero al recorrer el AVL.
     *
     * Pre: el otro grupo no es null.
     * Post: no modifica ninguno de los grupos.
     *
     * @param otro grupo con el que se desea comparar.
     * @return resultado de la comparacion.
     */
    @Override
    public int compareTo(GrupoDePuntaje otro) {
        return Long.compare(otro.puntaje, this.puntaje);
    }
}