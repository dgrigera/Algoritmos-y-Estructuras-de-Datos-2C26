package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.persistencia.estados;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Posicion;

import java.util.List;
import java.util.Objects;

/**
 * Representa el estado persistible de un plano de la mazmorra.
 * <p>
 * Conserva la distribución de los terrenos, las entidades
 * presentes, las conexiones con otros planos y las posiciones
 * visitadas o reveladas durante la partida.
 * <p>
 * Todas sus colecciones se conservan mediante copias inmutables.
 *
 * @param terrenos representación textual de las celdas.
 * @param monstruos monstruos presentes en el plano.
 * @param cofres cofres disponibles en el plano.
 * @param conexiones conexiones con otros planos.
 * @param celdasVisitadas posiciones visitadas o reveladas.
 */
public record EstadoDePlano(
        List<String> terrenos,
        List<EstadoDeMonstruo> monstruos,
        List<EstadoDeCofre> cofres,
        List<EstadoDeConector> conexiones,
        List<Posicion> celdasVisitadas
) {
    /**
     * Construye una representación independiente del plano.
     *
     * @throws NullPointerException si alguna colección
     *         o alguno de sus elementos es nulo.
     */
    public EstadoDePlano {
        terrenos = List.copyOf(
                Objects.requireNonNull(terrenos)
        );

        monstruos = List.copyOf(
                Objects.requireNonNull(monstruos)
        );

        cofres = List.copyOf(
                Objects.requireNonNull(cofres)
        );

        conexiones = List.copyOf(
                Objects.requireNonNull(conexiones)
        );

        celdasVisitadas = List.copyOf(
                Objects.requireNonNull(celdasVisitadas)
        );
    }
}
