package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.utilidades.estructuras;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class ColaTest {

    @Test
    void colaNuevaEstaVacia() {
        Cola<Integer> cola = new Cola<>();

        assertTrue(cola.estaVacia());
        assertEquals(0, cola.tamanio());
    }

    @Test
    void encolarAgregaElementos() {
        Cola<Integer> cola = new Cola<>();

        cola.encolar(10);
        cola.encolar(20);
        cola.encolar(30);

        assertFalse(cola.estaVacia());
        assertEquals(3, cola.tamanio());
        assertEquals(10, cola.verPrimero());
    }

    @Test
    void desencolarRespetaFifo() {
        Cola<Integer> cola = new Cola<>();

        cola.encolar(10);
        cola.encolar(20);
        cola.encolar(30);

        assertEquals(10, cola.desencolar());
        assertEquals(20, cola.desencolar());
        assertEquals(30, cola.desencolar());
    }

    @Test
    void desencolarActualizaElTamanio() {
        Cola<Integer> cola = new Cola<>();

        cola.encolar(10);
        cola.encolar(20);
        cola.encolar(30);

        assertEquals(3, cola.tamanio());

        cola.desencolar();
        assertEquals(2, cola.tamanio());

        cola.desencolar();
        assertEquals(1, cola.tamanio());

        cola.desencolar();
        assertEquals(0, cola.tamanio());

        assertTrue(cola.estaVacia());
    }

    @Test
    void verPrimeroNoRetiraElemento() {
        Cola<Integer> cola = new Cola<>();

        cola.encolar(10);
        cola.encolar(20);

        assertEquals(10, cola.verPrimero());
        assertEquals(10, cola.verPrimero());
        assertEquals(2, cola.tamanio());

        assertEquals(10, cola.desencolar());
        assertEquals(20, cola.verPrimero());
    }

    @Test
    void desencolarColaVaciaLanzaExcepcion() {
        Cola<Integer> cola = new Cola<>();

        assertThrows(IllegalStateException.class, () -> cola.desencolar());
    }

    @Test
    void colaSePuedeReutilizarDespuesDeVaciarse() {
        Cola<Integer> cola = new Cola<>();

        cola.encolar(10);
        cola.encolar(20);

        assertEquals(10, cola.desencolar());
        assertEquals(20, cola.desencolar());

        assertTrue(cola.estaVacia());

        cola.encolar(30);

        assertEquals(30, cola.desencolar());
        assertTrue(cola.estaVacia());
    }

    @Test
    void colaMantieneElOrdenDeLlegada() {
        Cola<String> cola = new Cola<>();

        cola.encolar("primero");
        cola.encolar("segundo");
        cola.encolar("tercero");

        assertEquals("primero", cola.desencolar());
        assertEquals("segundo", cola.desencolar());
        assertEquals("tercero", cola.desencolar());

        assertTrue(cola.estaVacia());
    }

}