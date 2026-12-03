package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.cofres.*;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.monstruos.*;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.objetos.ObjetoDeProteccion;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.objetos.ObjetoUsable;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Posicion;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * catalogo con los cinco tipos de monstruo, los diez tipos de cofre y los
 * objetos usables del juego
 * guarda el nombre de cada tipo y como crearlo, asi la mazmorra y el plano
 * piden uno por nombre sin tener que saber que clase es
 * tambien se usa al cargar una partida guardada: del archivo sale el nombre del tipo
 * y el catalogo lo convierte de nuevo en un objeto
 */
public class Catalogo {

    private static final int RADIO_DEL_GUARDIAN = 3;

    // relaciona un nombre, como ERRANTE, con una funcion que recibe una Posicion y devuelve un Monstruo
    private final Map<String, Function<Posicion, Monstruo>> monstruos = new HashMap<>();

    // relaciona un nombre con un supplier que no recibe nada y devuelve un Cofre porque un cofre se crea sin datos
    private final Map<String, Supplier<Cofre>> cofres = new HashMap<>();

    // supplier es un tipo de Java que representa una funcion que no recibe nada y devuelve un resultado
    private final Map<String, Supplier<ObjetoUsable>> objetosUsables = new HashMap<>();

    /**
     * {@code BiFunction} es un tipo de Java que recibe dos argumentos de tipo genérico para devolver un resultado.
     * En este caso, es utilizado para generar monstruos con atributos particulares.
     * Convenientemente, durante la restauración de la partida.
     */
    private final Map<
            String,
            BiFunction<Posicion, Map<String, String>, Monstruo>
            > monstruosParametrizados = new HashMap<>();

    /**
     * crea el catalogo y registra los cinco monstruos, los diez cofres y los objetos usables
     * cada uno se guarda con su nombre y la forma de crearlo
     */
    public Catalogo() {

        // el Guardian y el Ladron no usan ::new porque su constructor necesita un dato mas ademas de la posicion: el radio o el objeto que roba
        // posicion -> new Guardian(posicion, RADIO_DEL_GUARDIAN) significa que dada una posicion, crear un Guardian con esa posicion y ese radio
        monstruos.put(Errante.NOMBRE_EN_CATALOGO, Errante::new);
        monstruos.put(Cazador.NOMBRE_EN_CATALOGO, Cazador::new);
        monstruos.put(Guardian.NOMBRE_EN_CATALOGO, posicion -> new Guardian(posicion, RADIO_DEL_GUARDIAN));
        monstruos.put(Cobarde.NOMBRE_EN_CATALOGO, Cobarde::new);
        monstruos.put(Ladron.NOMBRE_EN_CATALOGO, posicion -> new Ladron(posicion, Llave.NOMBRE_EN_INVENTARIO));

        // === Capacidad de generar monstruos con atributos particulares. =====

        // Atributo particular: Radio de Guardián.
        monstruosParametrizados.put(
                Guardian.NOMBRE_EN_CATALOGO,
                (posicion, atributos) -> new Guardian(
                        posicion,
                        Integer.parseInt(
                                exigirAtributo(atributos, "radio")
                        )
                )
        );

        // Atributo particular: Objeto que roba el Ladrón.
        monstruosParametrizados.put(
                Ladron.NOMBRE_EN_CATALOGO,
                (posicion, atributos) -> new Ladron(
                        posicion,
                        exigirAtributo(
                                atributos,
                                "objetoQueRoba"
                        )
                )
        );

        // todos usan ::new porque ninguno necesita datos para crearse
        // los cuatro que ya tenian NOMBRE_EN_INVENTARIO usan esa constante como nombre
        cofres.put(CofreDePuntos.NOMBRE_EN_CATALOGO, CofreDePuntos::new);
        cofres.put(ZapatosDeAgua.NOMBRE_EN_INVENTARIO, ZapatosDeAgua::new);
        cofres.put(BotasDeLava.NOMBRE_EN_INVENTARIO, BotasDeLava::new);
        cofres.put(TrampaDePinchos.NOMBRE_EN_CATALOGO, TrampaDePinchos::new);
        cofres.put(PocionDeEnergia.NOMBRE_EN_CATALOGO, PocionDeEnergia::new);
        cofres.put(Brujula.NOMBRE_EN_INVENTARIO, Brujula::new);
        cofres.put(Llave.NOMBRE_EN_INVENTARIO, Llave::new);
        cofres.put(CampanaDurmiente.NOMBRE_EN_CATALOGO, CampanaDurmiente::new);
        cofres.put(Mapa.NOMBRE_EN_CATALOGO, Mapa::new);
        cofres.put(Teletransportador.NOMBRE_EN_CATALOGO, Teletransportador::new);

        // los objetos que se pueden usar desde el inventario: los zapatos y las botas son el mismo objeto con distinto terreno
        objetosUsables.put(ZapatosDeAgua.NOMBRE_EN_INVENTARIO, () -> new ObjetoDeProteccion(Proteccion.AGUA));
        objetosUsables.put(BotasDeLava.NOMBRE_EN_INVENTARIO, () -> new ObjetoDeProteccion(Proteccion.LAVA));
    }

    /**
     * crea un monstruo del tipo pedido en la posicion indicada
     *
     * @param nombre nombre del tipo de monstruo
     * @param posicion posicion inicial del monstruo
     * @return el monstruo creado
     * @throws IllegalArgumentException si el nombre no esta en el catalogo
     */
    public Monstruo crearMonstruo(String nombre, Posicion posicion) {
        Function<Posicion, Monstruo> fabrica = monstruos.get(nombre); // busca el nombre en el diccionario y lo que devuelve es la funcion que fabrica ese tipo. si el nombre no esta get devuelve null
        if (fabrica == null) { // si no se encontro
            throw new IllegalArgumentException("No existe el monstruo: " + nombre);
        }
        return fabrica.apply(posicion); // si se encontro apply ejecuta la funcion con la posicion y devuelve el monstruo creado
        // la Mazmorra recibe un Monstruo sin saber de que clase es
    }

    /**
     * Crea un monstruo a partir de su tipo,
     * posición inicial y atributos particulares.
     * <p>
     * Utiliza una fábrica parametrizada cuando el tipo
     * admite atributos específicos. En caso contrario,
     * utiliza su fábrica ordinaria.
     *
     * @param nombre identificador del tipo de monstruo.
     * @param posicion posición inicial.
     * @param atributos atributos particulares del monstruo.
     * @return monstruo construido.
     * @throws IllegalArgumentException si el tipo
     *         o sus atributos son inválidos.
     */
    public Monstruo crearMonstruo(
            String nombre,
            Posicion posicion,
            Map<String, String> atributos
    ) {
        Objects.requireNonNull(nombre);
        Objects.requireNonNull(posicion);
        Objects.requireNonNull(atributos);

        BiFunction<
                Posicion,
                Map<String, String>,
                Monstruo
                > fabrica = monstruosParametrizados.get(nombre);

        if (fabrica != null) {
            return fabrica.apply(posicion, atributos);
        }

        if (!atributos.isEmpty()) {
            throw new IllegalArgumentException(
                    "El monstruo no admite atributos particulares: "
                            + nombre
            );
        }

        return crearMonstruo(nombre, posicion);
    }

    /**
     * crea un cofre del tipo pedido
     *
     * @param nombre nombre del tipo de cofre
     * @return el cofre creado
     * @throws IllegalArgumentException si el nombre no esta en el catalogo
     */
    public Cofre crearCofre(String nombre) {
        Supplier<Cofre> fabrica = cofres.get(nombre);
        if (fabrica == null) {
            throw new IllegalArgumentException("No existe el cofre: " + nombre);
        }
        return fabrica.get();

        // igual que crearMonstruo salvo que el valor es un supplier que se ejecuta con get() en vez de apply y no recibe ningun parametro
    }

    /**
     * indica si el objeto del inventario con ese nombre se puede usar
     *
     * @param nombre nombre del objeto en el inventario
     * @return true si es de los que se usan (las llaves, por ejemplo, no)
     */
    public boolean esUsable(String nombre) {
        return objetosUsables.containsKey(nombre);
    }

    /**
     * crea el objeto usable que corresponde al nombre
     *
     * @param nombre nombre del objeto en el inventario
     * @return el objeto usable creado
     * @throws IllegalArgumentException si el nombre no es de un objeto usable
     */
    public ObjetoUsable crearObjetoUsable(String nombre) {
        Supplier<ObjetoUsable> fabrica = objetosUsables.get(nombre);
        if (fabrica == null) {
            throw new IllegalArgumentException("No existe el objeto usable: " + nombre);
        }
        return fabrica.get();
    }

    /**
     * devuelve los nombres de los monstruos que se pueden crear
     *
     * @return conjunto con los nombres de los monstruos
     */
    public Set<String> nombresDeMonstruos() {
        return monstruos.keySet();
    }

    /**
     * devuelve los nombres de los cofres que se pueden crear
     *
     * @return conjunto con los nombres de los cofres
     */
    public Set<String> nombresDeCofres() {
        return cofres.keySet();
    }

    /**
     * Obtiene un atributo obligatorio para la creación
     * de una entidad parametrizada.
     *
     * @param atributos atributos disponibles.
     * @param nombre identificador del atributo.
     * @return valor textual del atributo.
     * @throws IllegalArgumentException si el atributo
     *         no existe o su valor está vacío.
     */
    private static String exigirAtributo(
            Map<String, String> atributos,
            String nombre
    ) {
        String valor = atributos.get(nombre);

        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException(
                    "Falta el atributo obligatorio: " + nombre
            );
        }

        return valor;
    }
}