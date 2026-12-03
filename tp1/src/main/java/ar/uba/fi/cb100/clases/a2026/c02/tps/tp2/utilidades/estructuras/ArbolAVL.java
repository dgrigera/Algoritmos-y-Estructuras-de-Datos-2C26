package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.utilidades.estructuras;

import java.util.ArrayList;
import java.util.List;

/**
 * implementacion generica de un arbol binario de busqueda
 * autobalanceado AVL.
 *
 * mantiene la diferencia de altura entre los subarboles
 * de cada nodo entre -1 y 1 mediante rotaciones simples
 * y dobles.
 *
 * los elementos se ordenan mediante compareTo y no se
 * admiten elementos duplicados segun ese criterio.
 * @param <T> tipo de elemento almacenado en el arbol.
 */
public class ArbolAVL<T extends Comparable<T>> {

    /**
     * representa un nodo del arbol, almacenando un dato,
     * las referencias a sus hijos y su altura.
     */
    private class Nodo {
        T dato;
        Nodo izquierdo;
        Nodo derecho;
        int altura;

        /**
         * crea un nodo hoja con el dato recibido.
         *
         * Pre: el dato no es null.
         * Post: el nodo tiene altura 1 y no tiene hijos.
         *
         * @param dato elemento que almacena el nodo.
         */
        Nodo(T dato) {
            this.dato = dato;
            this.altura = 1;
        }
    }

    /** referencia a la raiz del arbol. */
    private Nodo raiz;

    /** cantidad de elementos almacenados en el arbol. */
    private int tamanio;

    /**
     * crea un arbol AVL vacio.
     *
     * Post: la raiz es null y el tamanio es cero.
     *
     * Complejidad temporal: O(1).
     */
    public ArbolAVL() {
        this.raiz = null;
        this.tamanio = 0;
    }

    /**
     * obtiene la altura de un nodo.
     *
     * Post: no modifica el estado del arbol.
     *
     * @param nodo nodo cuya altura se desea consultar.
     * @return altura del nodo o cero si es null.
     *
     * Complejidad temporal: O(1).
     */
    private int altura(Nodo nodo) {
        if (nodo == null) {
            return 0;
        }

        return nodo.altura;
    }

    /**
     * actualiza la altura de un nodo a partir de la
     * mayor altura de sus dos subarboles.
     *
     * Pre: el nodo no es null y las alturas de sus hijos
     * estan actualizadas.
     * Post: la altura del nodo queda actualizada.
     *
     * @param nodo nodo cuya altura se desea actualizar.
     *
     * Complejidad temporal: O(1).
     */
    private void actualizarAltura(Nodo nodo) {
        nodo.altura = 1 + Math.max(
                altura(nodo.izquierdo),
                altura(nodo.derecho)
        );
    }

    /**
     * calcula el factor de balance de un nodo mediante
     * la diferencia entre las alturas de sus subarboles.
     *
     * un valor positivo indica mayor altura a la izquierda
     * y un valor negativo indica mayor altura a la derecha.
     *
     * Post: no modifica el estado del arbol.
     *
     * @param nodo nodo cuyo balance se desea consultar.
     * @return factor de balance o cero si el nodo es null.
     *
     * Complejidad temporal: O(1).
     */
    private int factorBalance(Nodo nodo) {
        if (nodo == null) {
            return 0;
        }

        return altura(nodo.izquierdo) - altura(nodo.derecho);
    }

    /**
     * realiza una rotacion simple hacia la derecha.
     *
     * el hijo izquierdo pasa a ser la nueva raiz
     * del subarbol.
     *
     * Pre: el nodo y su hijo izquierdo no son null.
     * Post: se conserva el orden del arbol binario
     * de busqueda y se actualizan las alturas.
     *
     * @param nodo raiz del subarbol que se desea rotar.
     * @return nueva raiz del subarbol.
     *
     * Complejidad temporal: O(1).
     */
    private Nodo rotarDerecha(Nodo nodo) {
        Nodo nuevaRaiz = nodo.izquierdo;
        Nodo subarbol = nuevaRaiz.derecho;

        // Realizamos la rotacion.
        nuevaRaiz.derecho = nodo;
        nodo.izquierdo = subarbol;

        // Actualizamos primero la altura del nodo desplazado.
        actualizarAltura(nodo);
        actualizarAltura(nuevaRaiz);

        return nuevaRaiz;
    }

    /**
     * realiza una rotacion simple hacia la izquierda.
     *
     * el hijo derecho pasa a ser la nueva raiz
     * del subarbol.
     *
     * Pre: el nodo y su hijo derecho no son null.
     * Post: se conserva el orden del arbol binario
     * de busqueda y se actualizan las alturas.
     *
     * @param nodo raiz del subarbol que se desea rotar.
     * @return nueva raiz del subarbol.
     *
     * Complejidad temporal: O(1).
     */
    private Nodo rotarIzquierda(Nodo nodo) {
        Nodo nuevaRaiz = nodo.derecho;
        Nodo subarbol = nuevaRaiz.izquierdo;

        // Realizamos la rotacion.
        nuevaRaiz.izquierdo = nodo;
        nodo.derecho = subarbol;

        // Actualizamos primero la altura del nodo desplazado.
        actualizarAltura(nodo);
        actualizarAltura(nuevaRaiz);

        return nuevaRaiz;
    }

    /**
     * actualiza la altura de un nodo y corrige su
     * desequilibrio mediante rotaciones simples o dobles.
     *
     * Pre: el nodo no es null, sus subarboles estan
     * balanceados y el desequilibrio proviene de una
     * insercion o eliminacion del AVL.
     * Post: el subarbol recupera la propiedad de balance
     * del AVL sin alterar el orden de sus elementos.
     *
     * @param nodo raiz del subarbol que se desea balancear.
     * @return raiz del subarbol balanceado.
     *
     * Complejidad temporal: O(1).
     */
    private Nodo balancear(Nodo nodo) {
        actualizarAltura(nodo);

        int balance = factorBalance(nodo);

        // Desbalance hacia la izquierda.
        if (balance > 1) {

            // Caso izquierda-derecha: requiere rotacion doble.
            if (factorBalance(nodo.izquierdo) < 0) {
                nodo.izquierdo = rotarIzquierda(nodo.izquierdo);
            }

            // Rotacion simple hacia la derecha.
            return rotarDerecha(nodo);
        }

        // Desbalance hacia la derecha.
        if (balance < -1) {

            // Caso derecha-izquierda: requiere rotacion doble.
            if (factorBalance(nodo.derecho) > 0) {
                nodo.derecho = rotarDerecha(nodo.derecho);
            }

            // Rotacion simple hacia la izquierda.
            return rotarIzquierda(nodo);
        }

        // El nodo ya esta balanceado.
        return nodo;
    }

    /**
     * inserta un elemento en el arbol manteniendo
     * el orden y la propiedad de balance del AVL.
     *
     * Pre: el dato no es null.
     * Post: si el dato no existia, queda almacenado y el
     * tamanio aumenta en uno. si ya existia, el arbol
     * permanece sin modificaciones.
     *
     * @param dato elemento que se desea insertar.
     *
     * Complejidad temporal: O(log n).
     */
    public void insertar(T dato) {
        raiz = insertar(raiz, dato);
    }

    /**
     * inserta recursivamente un elemento en un subarbol
     * y corrige los desequilibrios al regresar.
     *
     * Pre: el dato no es null y el subarbol es un AVL.
     * Post: el subarbol queda ordenado y balanceado.
     *
     * @param nodo raiz del subarbol.
     * @param dato elemento que se desea insertar.
     * @return raiz del subarbol resultante.
     */
    private Nodo insertar(Nodo nodo, T dato) {

        // Encontramos una posicion vacia.
        if (nodo == null) {
            tamanio++;
            return new Nodo(dato);
        }

        int comparacion = dato.compareTo(nodo.dato);

        // El dato es menor: vamos hacia la izquierda.
        if (comparacion < 0) {
            nodo.izquierdo = insertar(nodo.izquierdo, dato);
        }

        // El dato es mayor: vamos hacia la derecha.
        else if (comparacion > 0) {
            nodo.derecho = insertar(nodo.derecho, dato);
        }

        // El dato ya existe: no lo duplicamos.
        else {
            return nodo;
        }

        // Actualizamos alturas y corregimos desequilibrios.
        return balancear(nodo);
    }

    /**
     * determina si un elemento se encuentra almacenado
     * en el arbol segun su criterio de comparacion.
     *
     * Pre: el dato no es null.
     * Post: no modifica el estado del arbol.
     *
     * @param dato elemento que se desea buscar.
     * @return true si el elemento existe, false si no existe.
     *
     * Complejidad temporal: O(log n).
     */
    public boolean buscar(T dato) {
        return buscar(raiz, dato);
    }

    /**
     * busca recursivamente un elemento dentro de un subarbol.
     *
     * Pre: el dato no es null.
     * Post: no modifica el subarbol.
     *
     * @param nodo raiz del subarbol.
     * @param dato elemento buscado.
     * @return true si el elemento existe, false si no existe.
     */
    private boolean buscar(Nodo nodo, T dato) {

        // Llegamos a una posicion vacia: el dato no existe.
        if (nodo == null) {
            return false;
        }

        int comparacion = dato.compareTo(nodo.dato);

        // Encontramos el elemento.
        if (comparacion == 0) {
            return true;
        }

        // Si es menor, buscamos por la izquierda.
        if (comparacion < 0) {
            return buscar(nodo.izquierdo, dato);
        }

        // Si es mayor, buscamos por la derecha.
        return buscar(nodo.derecho, dato);
    }

    /**
     * recupera el elemento almacenado que coincide con el
     * dato buscado segun su criterio de comparacion.
     *
     * Pre: el dato no es null.
     * Post: no modifica el estado del arbol.
     *
     * @param dato elemento que se desea buscar.
     * @return elemento almacenado o null si no existe.
     *
     * Complejidad temporal: O(log n).
     */
    public T obtener(T dato) {
        return obtener(raiz, dato);
    }

    /**
     * recupera recursivamente un elemento de un subarbol.
     *
     * Pre: el dato no es null.
     * Post: no modifica el subarbol.
     *
     * @param nodo raiz del subarbol.
     * @param dato elemento buscado.
     * @return elemento almacenado o null si no existe.
     */
    private T obtener(Nodo nodo, T dato) {

        // El elemento no existe en el subarbol.
        if (nodo == null) {
            return null;
        }

        int comparacion = dato.compareTo(nodo.dato);

        // Devolvemos el elemento almacenado.
        if (comparacion == 0) {
            return nodo.dato;
        }

        // Buscamos en el subarbol izquierdo.
        if (comparacion < 0) {
            return obtener(nodo.izquierdo, dato);
        }

        // Buscamos en el subarbol derecho.
        return obtener(nodo.derecho, dato);
    }

    /**
     * elimina un elemento del arbol manteniendo
     * el orden y la propiedad de balance del AVL.
     *
     * Pre: el dato no es null.
     * Post: si el elemento existia, queda eliminado
     * y el tamanio disminuye en uno. si no existia,
     * se conservan los elementos y el tamanio del arbol.
     *
     * @param dato elemento que se desea eliminar.
     *
     * Complejidad temporal: O(log n).
     */
    public void eliminar(T dato) {
        raiz = eliminar(raiz, dato);
    }

    /**
     * elimina recursivamente un elemento de un subarbol.
     *
     * contempla los tres casos de eliminacion:
     * nodo hoja, nodo con un hijo y nodo con dos hijos.
     *
     * Pre: el dato no es null y el subarbol es un AVL.
     * Post: el subarbol queda ordenado y balanceado.
     *
     * @param nodo raiz del subarbol.
     * @param dato elemento que se desea eliminar.
     * @return raiz del subarbol resultante.
     */
    private Nodo eliminar(Nodo nodo, T dato) {

        // El elemento no existe.
        if (nodo == null) {
            return null;
        }

        int comparacion = dato.compareTo(nodo.dato);

        if (comparacion < 0) {
            nodo.izquierdo = eliminar(nodo.izquierdo, dato);
        } else if (comparacion > 0) {
            nodo.derecho = eliminar(nodo.derecho, dato);
        } else {

            // Caso 1: el nodo no tiene hijos.
            // Caso 2: el nodo tiene un solo hijo.
            if (nodo.izquierdo == null || nodo.derecho == null) {
                tamanio--;

                if (nodo.izquierdo != null) {
                    return nodo.izquierdo;
                }

                return nodo.derecho;
            }

            // Caso 3: el nodo tiene dos hijos.
            Nodo sucesor = buscarMinimo(nodo.derecho);

            // Reemplazamos el dato por el del sucesor.
            nodo.dato = sucesor.dato;

            // Eliminamos el sucesor de su posicion original.
            nodo.derecho = eliminar(nodo.derecho, sucesor.dato);
        }

        // Recalculamos alturas y balanceamos al regresar.
        return balancear(nodo);
    }

    /**
     * busca el nodo que contiene el menor elemento
     * de un subarbol.
     *
     * Pre: el nodo no es null.
     * Post: no modifica el subarbol.
     *
     * @param nodo raiz del subarbol.
     * @return nodo con el menor elemento.
     *
     * Complejidad temporal: O(log n) en un AVL.
     */
    private Nodo buscarMinimo(Nodo nodo) {
        while (nodo.izquierdo != null) {
            nodo = nodo.izquierdo;
        }

        return nodo;
    }

    /**
     * obtiene los elementos del arbol ordenados
     * de menor a mayor mediante un recorrido inorden.
     *
     * Post: devuelve una nueva lista con las referencias
     * a los elementos almacenados, sin modificar el arbol.
     *
     * @return lista ordenada de elementos.
     *
     * Complejidad temporal: O(n).
     * Complejidad espacial auxiliar: O(log n),
     * sin contar la lista resultante de O(n).
     */
    public List<T> recorrerEnOrden() {
        List<T> elementos = new ArrayList<>();

        recorrerEnOrden(raiz, elementos);

        return elementos;
    }

    /**
     * recorre recursivamente un subarbol en orden:
     * izquierda, raiz y derecha.
     *
     * Pre: la lista de elementos no es null.
     * Post: agrega a la lista los elementos del subarbol
     * en orden ascendente, sin modificar el arbol.
     *
     * @param nodo raiz del subarbol.
     * @param elementos lista donde se agregan los datos.
     */
    private void recorrerEnOrden(Nodo nodo, List<T> elementos) {
        if (nodo == null) {
            return;
        }

        // Primero recorremos el subarbol izquierdo.
        recorrerEnOrden(nodo.izquierdo, elementos);

        // Despues agregamos el elemento actual.
        elementos.add(nodo.dato);

        // Finalmente recorremos el subarbol derecho.
        recorrerEnOrden(nodo.derecho, elementos);
    }

    /**
     * consulta la altura total del arbol.
     *
     * Post: no modifica el estado del arbol.
     *
     * @return altura del arbol o cero si esta vacio.
     *
     * Complejidad temporal: O(1).
     */
    public int alturaArbol() {
        return altura(raiz);
    }

    /**
     * consulta la cantidad de elementos almacenados.
     *
     * Post: no modifica el estado del arbol.
     *
     * @return cantidad de elementos.
     *
     * Complejidad temporal: O(1).
     */
    public int tamanio() {
        return tamanio;
    }

    /**
     * determina si el arbol esta vacio.
     *
     * Post: no modifica el estado del arbol.
     *
     * @return true si esta vacio, false en caso contrario.
     *
     * Complejidad temporal: O(1).
     */
    public boolean estaVacio() {
        return raiz == null;
    }
}