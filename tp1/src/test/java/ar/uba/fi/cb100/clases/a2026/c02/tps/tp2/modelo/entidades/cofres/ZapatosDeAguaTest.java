package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.cofres;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.HeroeFalso;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.Proteccion;
import org.junit.jupiter.api.Test;

public class ZapatosDeAguaTest {

    @Test
    public void abrirGuardaLosZapatosEnElInventario() {
        HeroeFalso heroe = new HeroeFalso();
        ZapatosDeAgua zapatos = new ZapatosDeAgua();

        zapatos.abrir(heroe, null);

        assertEquals(1, heroe.cantidadEnInventario("ZAPATOS_DE_AGUA"));
    }

    @Test
    public void abrirNoProtegeTodaviaAlHeroeDelAgua() {
        HeroeFalso heroe = new HeroeFalso();
        ZapatosDeAgua zapatos = new ZapatosDeAgua();

        zapatos.abrir(heroe, null);

        assertFalse(heroe.estaProtegidoDe(Proteccion.AGUA)); // la proteccion llega recien al usarlos
    }
}