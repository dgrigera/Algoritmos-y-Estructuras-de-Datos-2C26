package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.cofres;

import static org.junit.jupiter.api.Assertions.assertEquals;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.HeroeFalso;
import org.junit.jupiter.api.Test;

public class LlaveTest {

    @Test
    public void abrirGuardaLaLlaveEnElInventario() {
        HeroeFalso heroe = new HeroeFalso();
        Llave llave = new Llave();

        llave.abrir(heroe, null);

        assertEquals(1, heroe.cantidadEnInventario("LLAVE"));
    }
}