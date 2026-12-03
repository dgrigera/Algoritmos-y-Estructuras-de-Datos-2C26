package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.cofres.*;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.monstruos.*;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Posicion;
import org.junit.jupiter.api.Test;

public class CatalogoTest {

    @Test
    public void crearMonstruoErranteLoDejaEnLaPosicionPedida() {
        Catalogo catalogo = new Catalogo();

        Monstruo monstruo = catalogo.crearMonstruo("ERRANTE", new Posicion(2, 3));

        assertInstanceOf(Errante.class, monstruo);
        assertEquals(new Posicion(2, 3), monstruo.localizar());
    }

    @Test
    public void crearCofreDePuntosDevuelveUnCofreDePuntos() {
        Catalogo catalogo = new Catalogo();

        Cofre cofre = catalogo.crearCofre("COFRE_DE_PUNTOS");

        assertInstanceOf(CofreDePuntos.class, cofre);
    }

    @Test
    public void pedirUnNombreInexistenteLanzaExcepcion() {
        Catalogo catalogo = new Catalogo();

        assertThrows(IllegalArgumentException.class,
                () -> catalogo.crearMonstruo("DRAGON", new Posicion(1, 1)));
        assertThrows(IllegalArgumentException.class,
                () -> catalogo.crearCofre("TESORO_INEXISTENTE"));
    }

    @Test
    public void cadaNombreDeCofreCreaSuClase() {
        Catalogo catalogo = new Catalogo();

        assertInstanceOf(ZapatosDeAgua.class, catalogo.crearCofre("ZAPATOS_DE_AGUA"));
        assertInstanceOf(BotasDeLava.class, catalogo.crearCofre("BOTAS_DE_LAVA"));
        assertInstanceOf(TrampaDePinchos.class, catalogo.crearCofre("TRAMPA_DE_PINCHOS"));
        assertInstanceOf(PocionDeEnergia.class, catalogo.crearCofre("POCION_DE_ENERGIA"));
        assertInstanceOf(Brujula.class, catalogo.crearCofre("BRUJULA"));
        assertInstanceOf(Llave.class, catalogo.crearCofre("LLAVE"));
        assertInstanceOf(CampanaDurmiente.class, catalogo.crearCofre("CAMPANA_DURMIENTE"));
        assertInstanceOf(Mapa.class, catalogo.crearCofre("MAPA"));
        assertInstanceOf(Teletransportador.class, catalogo.crearCofre("TELETRANSPORTADOR"));
    }

    @Test
    public void cadaNombreDeMonstruoCreaSuClase() {
        Catalogo catalogo = new Catalogo();
        Posicion posicion = new Posicion(2, 3);

        assertInstanceOf(Cazador.class, catalogo.crearMonstruo("CAZADOR", posicion));
        assertInstanceOf(Guardian.class, catalogo.crearMonstruo("GUARDIAN", posicion));
        assertInstanceOf(Cobarde.class, catalogo.crearMonstruo("COBARDE", posicion));
        assertInstanceOf(Ladron.class, catalogo.crearMonstruo("LADRON", posicion));
    }

    @Test
    public void elCatalogoTieneLosCincoMonstruos() {
        Catalogo catalogo = new Catalogo();

        assertEquals(5, catalogo.nombresDeMonstruos().size());
    }

    @Test
    public void elCatalogoTieneLosDiezCofres() {
        Catalogo catalogo = new Catalogo();

        assertEquals(10, catalogo.nombresDeCofres().size());
    }

    @Test
    public void cadaMonstruoCreadoDevuelveComoTipoSuPropioNombre() {
        Catalogo catalogo = new Catalogo();

        for (String nombre : catalogo.nombresDeMonstruos()) {
            Monstruo monstruo = catalogo.crearMonstruo(nombre, new Posicion(1, 1));
            assertEquals(nombre, monstruo.tipo());
        }
    }

    @Test
    public void cadaCofreCreadoDevuelveComoTipoSuPropioNombre() {
        Catalogo catalogo = new Catalogo();

        for (String nombre : catalogo.nombresDeCofres()) {
            Cofre cofre = catalogo.crearCofre(nombre);
            assertEquals(nombre, cofre.tipo());
        }
    }
}