package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.utilidades.estructuras;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class PilaTest {

    @Test
    void pilaNuevaEstaVacia() {
        Pila<Integer> pila = new Pila<>();

        assertTrue(pila.estaVacia());
        assertEquals(0, pila.tamanio());
    }

    @Test
    void apilarAgregaElementos() {
        Pila<Integer> pila = new Pila<>();

        pila.apilar(10);
        pila.apilar(20);
        pila.apilar(30);

        assertEquals(3, pila.tamanio());
        assertFalse(pila.estaVacia());
        assertEquals(30, pila.verTope());
    }

    @Test
    void desapilarRespetaLifo() {
        Pila<Integer> pila = new Pila<>();

        pila.apilar(10);
        pila.apilar(20);
        pila.apilar(30);

        assertEquals(30, pila.desapilar());
        assertEquals(20, pila.desapilar());
        assertEquals(10, pila.desapilar());
    }

    @Test
    void desapilarActualizaElTamanio() {
        Pila<Integer> pila = new Pila<>();

        pila.apilar(10);
        pila.apilar(20);
        pila.apilar(30);

        assertEquals(3, pila.tamanio());

        pila.desapilar();
        assertEquals(2, pila.tamanio());

        pila.desapilar();
        assertEquals(1, pila.tamanio());

        pila.desapilar();
        assertEquals(0, pila.tamanio());

        assertTrue(pila.estaVacia());
    }

    @Test
    void verTopeNoRetiraElemento() {
        Pila<Integer> pila = new Pila<>();

        pila.apilar(10);
        pila.apilar(20);

        assertEquals(20, pila.verTope());
        assertEquals(2, pila.tamanio());

        assertEquals(20, pila.verTope());
        assertEquals(2, pila.tamanio());

        assertEquals(20, pila.desapilar());
        assertEquals(10, pila.verTope());
    }

    @Test
    void desapilarPilaVaciaLanzaExcepcion() {
        Pila<Integer> pila = new Pila<>();

        assertThrows(IllegalStateException.class, () -> pila.desapilar());
    }

    @Test
    void verTopePilaVaciaLanzaExcepcion() {
        Pila<Integer> pila = new Pila<>();

        assertThrows(IllegalStateException.class, () -> pila.verTope());
    }

    @Test
    void pilaSePuedeReutilizarDespuesDeVaciarse() {
        Pila<Integer> pila = new Pila<>();

        pila.apilar(10);
        pila.apilar(20);

        assertEquals(20, pila.desapilar());
        assertEquals(10, pila.desapilar());

        assertTrue(pila.estaVacia());
        assertEquals(0, pila.tamanio());

        pila.apilar(30);

        assertFalse(pila.estaVacia());
        assertEquals(1, pila.tamanio());
        assertEquals(30, pila.desapilar());
        assertTrue(pila.estaVacia());
    }

    @Test
    void pilaFuncionaConCadenasDeTexto() {
        Pila<String> pila = new Pila<>();

        pila.apilar("primero");
        pila.apilar("segundo");
        pila.apilar("tercero");

        assertEquals("tercero", pila.desapilar());
        assertEquals("segundo", pila.desapilar());
        assertEquals("primero", pila.desapilar());

        assertTrue(pila.estaVacia());
    }

}