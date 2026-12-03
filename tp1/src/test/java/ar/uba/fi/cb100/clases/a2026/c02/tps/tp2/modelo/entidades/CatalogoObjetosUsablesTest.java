package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.cofres.BotasDeLava;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.cofres.Llave;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.cofres.ZapatosDeAgua;
import org.junit.jupiter.api.Test;

/**
 * prueba que el catalogo sepa cuales objetos del inventario se pueden usar
 */
class CatalogoObjetosUsablesTest {

    private final Catalogo catalogo = new Catalogo();

    @Test
    void losZapatosYLasBotasSonUsables() {
        assertTrue(catalogo.esUsable(ZapatosDeAgua.NOMBRE_EN_INVENTARIO));
        assertTrue(catalogo.esUsable(BotasDeLava.NOMBRE_EN_INVENTARIO));
    }

    @Test
    void laLlaveNoEsUsable() {
        assertFalse(catalogo.esUsable(Llave.NOMBRE_EN_INVENTARIO));
    }

    @Test
    void sePuedeCrearElObjetoUsableDeLosZapatos() {
        assertNotNull(catalogo.crearObjetoUsable(ZapatosDeAgua.NOMBRE_EN_INVENTARIO));
    }

    @Test
    void crearUnObjetoUsableQueNoExisteLanzaExcepcion() {
        assertThrows(IllegalArgumentException.class,
                () -> catalogo.crearObjetoUsable(Llave.NOMBRE_EN_INVENTARIO));
    }
}