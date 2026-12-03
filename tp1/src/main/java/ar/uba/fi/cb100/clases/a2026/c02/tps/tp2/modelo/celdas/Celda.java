package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.celdas;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.agenda.Agenda;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.Entidad;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.Heroe;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Plano;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Posicion;

import java.util.ArrayList;
import java.util.List;

/*
 * celda es piso, pared, agua, lava, escalera, pasillo, entrada o salida.
 * cada celda sabe su posicion en el plano y tiene encima una lista de
 * entidades (monstruos, cofres, heroe) que se detectan por colision.
 */
public abstract class Celda {

    protected static final int COSTO_PISO = 1;

    private final char simbolo;
    private final Posicion posicion;
    private final List<Entidad> entidades = new ArrayList<>();
    private Plano plano; // el plano al que pertenece: lo asigna el plano al crearla o reemplazarla

    /* crea la celda con su simbolo y su posicion
     * Pre: posicion != null
     * Post: la celda queda construida y sin entidades encima
     */
    protected Celda(char simbolo, Posicion posicion) {
        this.simbolo = simbolo;
        this.posicion = posicion;
    }

    /* devuelve el simbolo del terreno
     * Pre: nada
     * Post: no modifica la celda
     */
    public char simbolo() {
        return simbolo;
    }

    /* devuelve la posicion de la celda en el plano
     * Pre: nada
     * Post: no modifica la celda
     */
    public Posicion posicion() {
        return posicion;
    }

    /* asigna el plano al que pertenece la celda: lo llama el plano cuando
     * la crea o cuando la reemplaza en su grilla, asi la celda sabe a que
     * plano pertenece y la partida no tiene que buscarla recorriendo el
     * mundo
     * Pre: plano != null
     * Post: la celda conoce su plano
     */
    public void asignarPlano(Plano plano) {
        this.plano = plano;
    }

    /* @return el plano al que pertenece la celda (null si es una celda
     * suelta, creada fuera de un plano: pasa en los tests)
     * Pre: nada
     * Post: no modifica la celda
     */
    public Plano plano() {
        return plano;
    }

    /* devuelve las entidades paradas encima de la celda
     * Pre: nada
     * Post: devuelve una lista nueva; modificarla no altera la celda, para
     * agregar o quitar entidades se usan entrar y salir
     */
    public List<Entidad> entidades() {
        return new ArrayList<>(entidades);
    }

    /* agrega una entidad a la lista de entidades de la celda
     * Pre: entidad != null
     * Post: la entidad queda parada en la celda
     */
    public void entrar(Entidad entidad) {
        entidades.add(entidad);
    }

    /* quita una entidad de la lista de entidades de la celda
     * Pre: la entidad estaba en la celda
     * Post: la entidad ya no esta en la celda
     */
    public void salir(Entidad entidad) {
        entidades.remove(entidad);
    }

    /* costo base de pisar la celda, sin tener en cuenta a ningun heroe: piso 1.
     * los terrenos con otro costo lo redefinen
     * Pre: nada
     * Post: no modifica la celda
     */
    public int costoDePisar() {
        return COSTO_PISO;
    }

    /* costo de pisar la celda para un heroe en particular. por defecto es el
     * costo base; los terrenos de los que un heroe se puede proteger lo redefinen
     * Pre: heroe != null
     * Post: no modifica la celda
     */
    public int costoDePisar(Heroe heroe) {
        return costoDePisar();
    }

    /* indica si la celda se puede pisar: transitable es toda celda que no
     * es pared, sin importar sus entidades. las subclases que no se pueden
     * pisar lo redefinen
     * Pre: nada
     * Post: no modifica la celda
     */
    public boolean esTransitable() {
        return true;
    }

    /* respuestas polimorficas de la celda: cada subclase dice lo que es, asi
     * el resto del codigo no pregunta instanceof. por defecto todas son
     * falsas y las subclases correspondientes las redefinen */

    /* indica si la celda es pared: una pared no se puede pisar
     * Pre: nada
     * Post: no modifica la celda
     */
    public boolean esPared() {
        return false;
    }

    /* indica si la celda es un piso simple
     * Pre: nada
     * Post: no modifica la celda
     */
    public boolean esPiso() {
        return false;
    }

    /* indica si la celda es la entrada del plano
     * Pre: nada
     * Post: no modifica la celda
     */
    public boolean esEntrada() {
        return false;
    }

    /* indica si la celda es la salida del plano
     * Pre: nada
     * Post: no modifica la celda
     */
    public boolean esSalida() {
        return false;
    }

    /* indica si la celda es una conexion entre ubicaciones del mundo
     * (escalera o pasillo)
     * Pre: nada
     * Post: no modifica la celda
     */
    public boolean esConexion() {
        return false;
    }

    /* aplica los efectos de tener al heroe parado en la celda: abre los
     * cofres que haya encima y hace que los monstruos que alcance apliquen
     * su efecto
     * Pre: heroe != null
     * Post: los cofres quedaron abiertos y desaparecieron de la celda y los
     * monstruos aplicaron su efecto
     */
    public void pisar(Heroe heroe, Agenda agenda) {
        // se copia la lista porque abrir puede llegar a quitar entidades
        List<Entidad> presentes = new ArrayList<>(entidades);
        for (Entidad entidad : presentes) {
            entidad.alSerPisadaPor(heroe, agenda);
        }
    }
}
