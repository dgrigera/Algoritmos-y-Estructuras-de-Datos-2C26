package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.motores;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.HeroeFalso;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.agenda.Agenda;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.Catalogo;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.Proteccion;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.cofres.BotasDeLava;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.cofres.Llave;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.cofres.ZapatosDeAgua;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.monstruos.Errante;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Posicion;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MotorDeInteraccionesTest {

    private final MotorDeInteracciones motor = new MotorDeInteracciones(new Catalogo());

    @Test
    void usarLosZapatosProtegeAlHeroeDelAguaYGastaUnaUnidad() {
        HeroeFalso heroe = new HeroeFalso();
        heroe.anadirAlInventario(ZapatosDeAgua.NOMBRE_EN_INVENTARIO, 2);

        motor.usarObjeto(heroe, ZapatosDeAgua.NOMBRE_EN_INVENTARIO, new Agenda());

        assertTrue(heroe.estaProtegidoDe(Proteccion.AGUA));
        assertEquals(1, heroe.cantidadEnInventario(ZapatosDeAgua.NOMBRE_EN_INVENTARIO));
    }

    @Test
    void usarLasBotasProtegeAlHeroeDeLaLavaYGastaUnaUnidad() {
        HeroeFalso heroe = new HeroeFalso();
        heroe.anadirAlInventario(BotasDeLava.NOMBRE_EN_INVENTARIO, 2);

        motor.usarObjeto(heroe, BotasDeLava.NOMBRE_EN_INVENTARIO, new Agenda());

        assertTrue(heroe.estaProtegidoDe(Proteccion.LAVA));
        assertEquals(1, heroe.cantidadEnInventario(BotasDeLava.NOMBRE_EN_INVENTARIO));
    }

    @Test
    void usarUnObjetoQueElHeroeNoTieneLanzaExcepcion() {
        HeroeFalso heroe = new HeroeFalso();

        assertThrows(IllegalArgumentException.class,
                () -> motor.usarObjeto(heroe, ZapatosDeAgua.NOMBRE_EN_INVENTARIO, new Agenda()));
        assertFalse(heroe.estaProtegidoDe(Proteccion.AGUA));
    }

    @Test
    void usarUnaLlaveLanzaExcepcionYNoLaGasta() {
        HeroeFalso heroe = new HeroeFalso();
        heroe.anadirAlInventario(Llave.NOMBRE_EN_INVENTARIO, 1);

        assertThrows(IllegalArgumentException.class,
                () -> motor.usarObjeto(heroe, Llave.NOMBRE_EN_INVENTARIO, new Agenda()));
        assertEquals(1, heroe.cantidadEnInventario(Llave.NOMBRE_EN_INVENTARIO));
    }

    @Test
    void soloSePuedenUsarLosObjetosQueElHeroeTieneYSonUsables() {
        HeroeFalso heroe = new HeroeFalso();
        assertFalse(motor.puedeUsar(heroe, ZapatosDeAgua.NOMBRE_EN_INVENTARIO)); // no lo tiene

        heroe.anadirAlInventario(ZapatosDeAgua.NOMBRE_EN_INVENTARIO, 1);
        heroe.anadirAlInventario(Llave.NOMBRE_EN_INVENTARIO, 1);

        assertTrue(motor.puedeUsar(heroe, ZapatosDeAgua.NOMBRE_EN_INVENTARIO));
        assertFalse(motor.puedeUsar(heroe, Llave.NOMBRE_EN_INVENTARIO)); // lo tiene pero no se usa
    }

    @Test
    void unEncuentroConUnMonstruoDespiertoLeQuitaEnergiaAlHeroe() {
        HeroeFalso heroe = new HeroeFalso();
        Errante monstruo = new Errante(new Posicion(2, 2));

        motor.resolverEncuentro(monstruo, heroe, new Agenda());

        assertEquals(70, heroe.obtenerEnergia());
    }

    @Test
    void unMonstruoDormidoNoAtacaAlHeroe() {
        HeroeFalso heroe = new HeroeFalso();
        Errante monstruo = new Errante(new Posicion(2, 2));
        monstruo.dormir();

        motor.resolverEncuentro(monstruo, heroe, new Agenda());

        assertEquals(100, heroe.obtenerEnergia());
    }
}