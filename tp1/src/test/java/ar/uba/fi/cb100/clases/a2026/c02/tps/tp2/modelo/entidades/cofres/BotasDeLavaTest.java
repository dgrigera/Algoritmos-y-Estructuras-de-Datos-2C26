package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.cofres;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.HeroeFalso;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.Proteccion;
import org.junit.jupiter.api.Test;

public class BotasDeLavaTest {

    @Test
    public void abrirGuardaLasBotasEnElInventario() {
        HeroeFalso heroe = new HeroeFalso();
        BotasDeLava botas = new BotasDeLava();

        botas.abrir(heroe, null);

        assertEquals(1, heroe.cantidadEnInventario("BOTAS_DE_LAVA"));
    }

    @Test
    public void abrirNoProtegeTodaviaAlHeroeDeLaLava() {
        HeroeFalso heroe = new HeroeFalso();
        BotasDeLava botas = new BotasDeLava();

        botas.abrir(heroe, null);

        assertFalse(heroe.estaProtegidoDe(Proteccion.LAVA)); // la proteccion llega recien al usarlas
    }
}