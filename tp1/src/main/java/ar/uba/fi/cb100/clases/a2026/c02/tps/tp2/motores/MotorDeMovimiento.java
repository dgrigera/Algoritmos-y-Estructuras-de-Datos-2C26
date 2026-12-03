package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.motores;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.celdas.Celda;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.Heroe;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Plano;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Posicion;

import java.util.Objects;

/**
 * Coordina y valida los movimientos del heroe.
 * No ejecuta interacciones ni avanza los pasos de la partida.
 */
public class MotorDeMovimiento {

    /**
     * Indica si el heroe puede desplazarse a la posicion indicada.
     * Pre: heroe y plano no son null.
     * Post: no modifica el estado del juego.
     */
    public boolean puedeMover(Heroe heroe, Plano plano, Posicion destino) {
        Objects.requireNonNull(heroe);
        Objects.requireNonNull(plano);

        if (destino == null || heroe.localizar() == null) {
            return false;
        }

        Posicion origen = heroe.localizar();

        boolean esVecina =
                destino.equals(origen.desplazar(-1, 0))
                        || destino.equals(origen.desplazar(1, 0))
                        || destino.equals(origen.desplazar(0, -1))
                        || destino.equals(origen.desplazar(0, 1));

        return esVecina
                && plano.dentroDeLimites(destino)
                && plano.obtenerCelda(destino).esTransitable();
    }

    /**
     * Desplaza al heroe y descuenta el costo energetico del terreno.
     *
     * Pre: el movimiento debe ser valido.
     * Post: el heroe queda ubicado en el destino y pierde
     * la energia correspondiente al terreno.
     */
    public void moverHeroe(Heroe heroe, Plano plano, Posicion destino) {
        if (!puedeMover(heroe, plano, destino)) {
            throw new IllegalArgumentException("Movimiento invalido");
        }

        int costo = plano.costoDePisar(destino, heroe);
        Celda celdaDestino = plano.obtenerCelda(destino);

        heroe.disminuirEnergia(costo);
        heroe.caminarA(celdaDestino);
    }
}