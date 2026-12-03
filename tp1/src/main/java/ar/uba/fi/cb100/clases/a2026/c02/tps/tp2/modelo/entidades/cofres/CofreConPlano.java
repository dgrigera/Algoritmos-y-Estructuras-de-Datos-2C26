package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.cofres;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Plano;

public abstract class CofreConPlano extends Cofre {

    private Plano plano;

    public CofreConPlano() {
        this.plano = null;
    }

    /**
     * deja guardado el plano donde esta el cofre, asi los cofres que lo
     * necesitan al abrirse pueden consultarlo
     *
     * @param plano plano donde esta ubicado el cofre
     */
    public void ubicarseEnPlano(Plano plano) {
        this.plano = plano;
    }

    /**
     * @return el plano donde esta el cofre (null si todavia no se le asigno)
     */
    protected Plano obtenerPlano() {
        return plano;
    }

}
