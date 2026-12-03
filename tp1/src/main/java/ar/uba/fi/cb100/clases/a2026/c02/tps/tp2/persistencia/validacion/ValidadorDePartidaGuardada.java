package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.persistencia.validacion;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.configuracion.validacion.ValidadorDeConfiguracion;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.agenda.Eventos;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.Catalogo;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.Proteccion;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.monstruos.Guardian;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.entidades.monstruos.Ladron;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Posicion;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.modelo.mundo.Ubicacion;
import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.persistencia.estados.*;

import java.util.*;

/**
 * Valida la coherencia de una partida guardada
 * antes de su reconstrucción.
 * <p>
 * Comprueba la configuración, el héroe, la estructura
 * de la mazmorra, las entidades, las conexiones,
 * las estadísticas y los eventos pendientes.
 * <p>
 * Verifica también la correspondencia entre los efectos
 * activos de las entidades y sus eventos de vencimiento.
 * <p>
 * No modifica los estados recibidos ni reconstruye
 * componentes del modelo.
 */
public final class ValidadorDePartidaGuardada {

    private static final String SIMBOLOS_DE_TERRENO = "#.~^ES";

    private static final String TIPO_ESCALERA = "ESCALERA";
    private static final String TIPO_PASILLO = "PASILLO";

    private final Catalogo catalogo;

    private final ValidadorDeConfiguracion validador =
            new ValidadorDeConfiguracion();

    /**
     * Construye un validador de partidas guardadas.
     *
     * @param catalogo catálogo de entidades admitidas.
     * @throws NullPointerException si el catálogo es nulo.
     */
    public ValidadorDePartidaGuardada(Catalogo catalogo) {
        this.catalogo = Objects.requireNonNull(catalogo);
    }

    /**
     * Valida la coherencia de un estado completo de partida.
     * <p>
     * Comprueba primero la configuración y la estructura
     * del mundo, y posteriormente las entidades y eventos
     * que hacen referencia a sus ubicaciones.
     *
     * @param estado estado completo que se validará.
     * @throws IllegalStateException si existe alguna
     *         inconsistencia estructural, semántica o temporal.
     */
    public void validar(EstadoDePartida estado) {
        exigir(estado != null, "Falta la partida.");

        validarConfiguracion(estado.configuracion());

        Set<Ubicacion> origenes =
                validarMazmorra(estado.mazmorra());

        validarConexiones(estado.mazmorra());

        validarHeroe(estado.heroe(), estado.mazmorra());

        validarEstadisticas(estado.estadisticas());

        validarAgenda(estado.agenda(), origenes);

        validarCorrespondenciaTemporal(estado);
    }

    /**
     * Valida la configuración almacenada en la partida.
     * <p>
     * Delega sus restricciones semánticas al validador
     * de configuración y conserva la causa original
     * de cualquier excepción producida.
     *
     * @param estado configuración persistida.
     * @throws IllegalStateException si la configuración
     *         contiene valores inválidos.
     */
    private void validarConfiguracion(
            EstadoDeConfiguracion estado
    ) {
        try {
            validador.validarSemantica(
                    estado.configuracion()
            );
        } catch (RuntimeException e) {
            throw new IllegalStateException(
                    "La configuración guardada es inválida.", e
            );
        }
    }

    /**
     * Valida la energía y la ubicación actual del héroe.
     * <p>
     * Una partida en curso debe contener un héroe vivo
     * ubicado en una celda transitable.
     *
     * @param heroe estado persistible del héroe.
     * @param mazmorra estado persistible de la mazmorra.
     * @throws IllegalStateException si el héroe tiene
     *         energía o ubicación incompatibles con una
     *         partida en curso.
     */
    private void validarHeroe(
            EstadoDeHeroe heroe,
            EstadoDeMazmorra mazmorra
    ) {
        exigir(heroe.energiaActual() > 0,
                "La partida en curso debe tener un héroe vivo.");

        exigir(transitable(mazmorra, heroe.ubicacionActual()),
                "El héroe ocupa una ubicación inválida.");

        exigir(simbolo(mazmorra, heroe.ubicacionActual()) != 'S',
                "El héroe ya se encuentra en la salida.");
    }

    /**
     * Valida la estructura y las entidades de la mazmorra.
     * <p>
     * Exige al menos un tablero y un plano por tablero.
     * Reúne las ubicaciones iniciales de los monstruos
     * y comprueba que no existan orígenes duplicados.
     *
     * @param mazmorra estado persistible de la mazmorra.
     * @return conjunto de ubicaciones iniciales
     *         de los monstruos registrados.
     * @throws IllegalStateException si la mazmorra está
     *         vacía o contiene planos o entidades inválidos.
     */
    private Set<Ubicacion> validarMazmorra(
            EstadoDeMazmorra mazmorra
    ) {
        exigir(!mazmorra.tableros().isEmpty(),
                "La mazmorra no contiene tableros.");

        Set<Ubicacion> origenes = new HashSet<>();

        for (int t = 0; t < mazmorra.tableros().size(); t++) {
            EstadoDeTablero tablero =
                    mazmorra.tableros().get(t);

            exigir(!tablero.planos().isEmpty(),
                    "Tablero sin planos: " + t);

            for (int p = 0; p < tablero.planos().size(); p++) {
                EstadoDePlano plano = tablero.planos().get(p);

                validarPlano(plano, mazmorra, t, p, origenes);
            }
        }

        return origenes;
    }

    /**
     * Valida los terrenos, las entidades y las posiciones
     * visitadas de un plano.
     *
     * @param plano estado del plano que se validará.
     * @param mazmorra mazmorra utilizada para consultar ubicaciones.
     * @param tablero índice del tablero correspondiente.
     * @param piso índice del plano dentro del tablero.
     * @param origenes conjunto de orígenes de monstruos registrados.
     * @throws IllegalStateException si el plano contiene
     *         terrenos, entidades o posiciones inválidas.
     */
    private void validarPlano(
            EstadoDePlano plano,
            EstadoDeMazmorra mazmorra,
            int tablero,
            int piso,
            Set<Ubicacion> origenes
    ) {
        List<String> filas = plano.terrenos();

        exigir(filas.size() >= 5,
                "El plano tiene menos de cinco filas.");

        exigir(filas.getFirst().length() >= 5,
                "El plano tiene columnas insuficientes.");

        int columnas = filas.getFirst().length();

        for (String fila : filas) {
            exigir(fila.length() == columnas,
                    "El plano tiene filas irregulares.");

            for (int i = 0; i < fila.length(); i++) {
                exigir(
                        SIMBOLOS_DE_TERRENO.indexOf(
                                fila.charAt(i)
                        ) >= 0,
                        "El plano contiene símbolos desconocidos."
                );
            }
        }

        Set<Posicion> posicionesDeCofres = new HashSet<>();

        for (EstadoDeCofre cofre : plano.cofres()) {
            exigir(
                    catalogo.nombresDeCofres().contains(cofre.tipo()),
                    "Tipo de cofre inválido: " + cofre.tipo()
            );

            exigir(transitable(mazmorra, new Ubicacion(
                            tablero, piso, cofre.posicion())),
                    "Un cofre ocupa una celda inválida.");

            exigir(posicionesDeCofres.add(cofre.posicion()),
                    "Dos cofres comparten una posición.");
        }

        for (EstadoDeMonstruo monstruo : plano.monstruos()) {
            exigir(
                    catalogo.nombresDeMonstruos()
                            .contains(monstruo.tipo()),
                    "Tipo de monstruo inválido: " + monstruo.tipo()
            );

            Ubicacion actual = new Ubicacion(
                    tablero, piso, monstruo.posicionActual()
            );

            Ubicacion inicial = new Ubicacion(
                    tablero, piso, monstruo.posicionInicial()
            );

            exigir(transitable(mazmorra, actual)
                            && transitable(mazmorra, inicial),
                    "El monstruo tiene posiciones inválidas.");

            exigir(origenes.add(inicial),
                    "Dos monstruos comparten ubicación inicial.");

            validarAtributos(monstruo);
        }

        validarCeldasVisitadas(plano);
    }

    /**
     * Valida los atributos particulares de un monstruo.
     * <p>
     * Los guardianes conservan su radio territorial
     * y los ladrones el identificador del objeto que roban.
     * Los demás tipos actuales no requieren atributos.
     *
     * @param monstruo estado del monstruo que se comprobará.
     * @throws IllegalStateException si los atributos
     *         no corresponden al tipo de monstruo.
     */
    private void validarAtributos(EstadoDeMonstruo monstruo) {
        Map<String, String> atributos = monstruo.atributos();

        switch (monstruo.tipo()) {
            case Guardian.NOMBRE_EN_CATALOGO -> {
                exigir(atributos.keySet().equals(Set.of("radio")),
                        "Atributos inválidos del guardián.");

                int radio = entero(atributos, "radio");

                exigir(radio >= 0,
                        "El radio del guardián no debe ser negativo.");
            }

            case Ladron.NOMBRE_EN_CATALOGO -> {
                exigir(
                        atributos.keySet().equals(
                                Set.of("objetoQueRoba")
                        ),
                        "Atributos inválidos del ladrón."
                );

                String objeto = atributos.get("objetoQueRoba");

                exigir(objeto != null && !objeto.isBlank(),
                        "El ladrón no tiene objeto objetivo.");
            }

            default -> exigir(atributos.isEmpty(),
                    "Un monstruo común tiene atributos desconocidos.");
        }
    }

    /**
     * Valida las posiciones visitadas o reveladas de un plano.
     * <p>
     * Exige que las posiciones pertenezcan a la grilla
     * y que no se encuentren duplicadas.
     * Las paredes también pueden estar reveladas.
     *
     * @param plano estado del plano que se comprobará.
     * @throws IllegalStateException si existen posiciones
     *         fuera de los límites o repetidas.
     */
    private void validarCeldasVisitadas(EstadoDePlano plano) {
        Set<Posicion> visitadas = new HashSet<>();

        for (Posicion posicion : plano.celdasVisitadas()) {
            exigir(dentroDeLimites(plano, posicion),
                    "Hay una celda visitada fuera del plano.");

            exigir(visitadas.add(posicion),
                    "Hay posiciones visitadas duplicadas.");
        }
    }

    /**
     * Valida las conexiones entre ubicaciones de la mazmorra.
     * <p>
     * Comprueba sus extremos, su tipo y su reciprocidad.
     * Cada origen debe pertenecer al plano que declara
     * la conexión y no puede identificar varios conectores.
     *
     * @param mazmorra mazmorra cuyas conexiones se validarán.
     * @throws IllegalStateException si alguna conexión
     *         es inválida, está duplicada o carece de inversa.
     */
    private void validarConexiones(
            EstadoDeMazmorra mazmorra
    ) {
        Map<Ubicacion, EstadoDeConector> conexiones =
                new HashMap<>();

        for (int t = 0; t < mazmorra.tableros().size(); t++) {
            EstadoDeTablero tablero =
                    mazmorra.tableros().get(t);

            for (int p = 0; p < tablero.planos().size(); p++) {
                EstadoDePlano plano = tablero.planos().get(p);

                for (EstadoDeConector conector : plano.conexiones()) {
                    exigir(
                            Set.of(TIPO_ESCALERA, TIPO_PASILLO)
                                    .contains(conector.tipo()),
                            "Tipo de conector desconocido."
                    );

                    Ubicacion origen = conector.origen();
                    Ubicacion destino = conector.destino();

                    exigir(origen.tablero() == t
                                    && origen.piso() == p,
                            "Conector guardado en otro plano.");

                    exigir(transitable(mazmorra, origen)
                                    && transitable(mazmorra, destino),
                            "Extremos inválidos del conector.");

                    exigir(simbolo(mazmorra, origen) == '.',
                            "El origen del conector no es piso.");

                    exigir(conexiones.putIfAbsent(
                                    origen, conector) == null,
                            "Hay conectores duplicados.");
                }
            }
        }

        for (EstadoDeConector conector : conexiones.values()) {
            EstadoDeConector inverso =
                    conexiones.get(conector.destino());

            exigir(inverso != null
                            && inverso.tipo().equals(conector.tipo())
                            && inverso.destino().equals(conector.origen()),
                    "Falta una conexión recíproca.");

            validarExtremosDelConector(conector);
        }
    }

    /**
     * Comprueba la compatibilidad espacial entre los extremos
     * de una conexión según su tipo.
     * <p>
     * Las escaleras unen pisos consecutivos del mismo tablero.
     * Los pasillos unen pisos del mismo nivel en tableros distintos.
     *
     * @param conector estado del conector que se comprobará.
     * @throws IllegalStateException si sus extremos
     *         son incompatibles con el tipo de conexión.
     */
    private void validarExtremosDelConector(
            EstadoDeConector conector
    ) {
        Ubicacion origen = conector.origen();
        Ubicacion destino = conector.destino();

        if (TIPO_ESCALERA.equals(conector.tipo())) {
            exigir(origen.tablero() == destino.tablero()
                            && Math.abs(
                            origen.piso() - destino.piso()
                    ) == 1,
                    "Una escalera conecta pisos inválidos.");
        } else {
            exigir(origen.tablero() != destino.tablero()
                            && origen.piso() == destino.piso(),
                    "Un pasillo conecta ubicaciones incompatibles.");
        }
    }

    /**
     * Valida las estadísticas acumuladas de la partida.
     *
     * @param estadisticas estadísticas que se comprobarán.
     * @throws IllegalStateException si la cantidad
     *         de cofres abiertos es negativa.
     */
    private void validarEstadisticas(
            EstadoDeEstadisticas estadisticas
    ) {
        exigir(estadisticas.cofresAbiertos() >= 0,
                "Cantidad negativa de cofres abiertos.");
    }

    /**
     * Valida los eventos pendientes de la agenda.
     * <p>
     * Reconoce los tipos de eventos admitidos por el motor
     * de efectos y comprueba la validez de sus parámetros.
     * <p>
     * Admite varios vencimientos para el mismo efecto,
     * de acuerdo con el comportamiento actual del juego.
     *
     * @param agenda estado persistible de la agenda.
     * @param origenes ubicaciones iniciales de los monstruos.
     * @throws IllegalStateException si algún evento contiene
     *         tipos, pasos o referencias inválidos.
     */
    private void validarAgenda(
            EstadoDeAgenda agenda,
            Set<Ubicacion> origenes
    ) {
        for (EstadoDeEvento evento : agenda.eventosPendientes()) {
            exigir(evento.pasoEjecucion() >= agenda.pasoActual(),
                    "Hay un evento programado en el pasado.");

            switch (evento.tipo()) {
                case Eventos.VENCER_PROTECCION -> {
                    exigir(
                            evento.parametros().keySet()
                                    .equals(Set.of("tipo")),
                            "Parámetros de protección inválidos."
                    );

                    leerProteccion(evento.parametros());
                }

                case Eventos.DESPERTAR_MONSTRUO -> {
                    exigir(
                            evento.parametros().keySet().equals(
                                    Set.of("tablero", "piso",
                                            "fila", "columna")
                            ),
                            "Parámetros de despertar inválidos."
                    );

                    Ubicacion origen =
                            leerUbicacion(evento.parametros());

                    exigir(origenes.contains(origen),
                            "Evento asociado a monstruo inexistente.");
                }

                default -> throw new IllegalStateException(
                        "Evento desconocido: " + evento.tipo()
                );
            }
        }
    }

    /**
     * Comprueba la correspondencia entre los efectos activos
     * de las entidades y los eventos pendientes de la agenda.
     * <p>
     * Cada protección activa debe tener un vencimiento
     * y cada monstruo dormido un evento de despertar.
     * <p>
     * No exige la relación inversa, ya que el comportamiento
     * actual permite eventos de vencimiento pendientes
     * para efectos previamente desactivados.
     *
     * @param estado estado completo de la partida.
     * @throws IllegalStateException si algún efecto activo
     *         carece de su correspondiente evento.
     */
    private void validarCorrespondenciaTemporal(
            EstadoDePartida estado
    ) {
        Set<Proteccion> vencimientos = new HashSet<>();
        Set<Ubicacion> despertares = new HashSet<>();

        for (EstadoDeEvento evento :
                estado.agenda().eventosPendientes()) {

            switch (evento.tipo()) {
                case Eventos.VENCER_PROTECCION ->
                        vencimientos.add(
                                leerProteccion(evento.parametros())
                        );

                case Eventos.DESPERTAR_MONSTRUO ->
                        despertares.add(
                                leerUbicacion(evento.parametros())
                        );
            }
        }

        for (Proteccion proteccion : estado.heroe().protecciones()) {
            exigir(vencimientos.contains(proteccion),
                    "Hay una protección sin evento de vencimiento.");
        }

        List<EstadoDeTablero> tableros =
                estado.mazmorra().tableros();

        for (int t = 0; t < tableros.size(); t++) {
            List<EstadoDePlano> planos = tableros.get(t).planos();

            for (int p = 0; p < planos.size(); p++) {
                for (EstadoDeMonstruo monstruo :
                        planos.get(p).monstruos()) {

                    if (!monstruo.dormido()) {
                        continue;
                    }

                    Ubicacion origen = new Ubicacion(
                            t, p, monstruo.posicionInicial()
                    );

                    exigir(despertares.contains(origen),
                            "Hay un monstruo dormido sin evento de despertar.");
                }
            }
        }
    }

    /**
     * Interpreta el tipo de protección almacenado
     * en los parámetros de un evento.
     *
     * @param parametros parámetros textuales del evento.
     * @return protección correspondiente.
     * @throws IllegalStateException si el tipo es desconocido
     *         o se encuentra ausente.
     */
    private Proteccion leerProteccion(
            Map<String, String> parametros
    ) {
        String tipo = parametros.get("tipo");

        exigir(tipo != null, "Falta el tipo de protección.");

        try {
            return Proteccion.valueOf(tipo);
        } catch (IllegalArgumentException e) {
            throw new IllegalStateException(
                    "Protección desconocida: " + tipo, e
            );
        }
    }

    /**
     * Reconstruye una ubicación a partir de los parámetros
     * textuales almacenados en un evento.
     *
     * @param parametros parámetros que identifican la ubicación.
     * @return ubicación representada por los parámetros.
     */
    private Ubicacion leerUbicacion(
            Map<String, String> parametros
    ) {
        return new Ubicacion(
                entero(parametros, "tablero"),
                entero(parametros, "piso"),
                new Posicion(
                        entero(parametros, "fila"),
                        entero(parametros, "columna")
                )
        );
    }

    /**
     * Comprueba si una ubicación corresponde a una celda
     * existente y transitable de la mazmorra.
     *
     * @param mazmorra estado persistible de la mazmorra.
     * @param ubicacion ubicación que se comprobará.
     * @return true si la ubicación existe y no es una pared.
     */
    private boolean transitable(
            EstadoDeMazmorra mazmorra,
            Ubicacion ubicacion
    ) {
        if (ubicacion == null
                || !existePlano(
                mazmorra,
                ubicacion.tablero(),
                ubicacion.piso()
        )) {
            return false;
        }

        EstadoDePlano plano = mazmorra.tableros()
                .get(ubicacion.tablero())
                .planos()
                .get(ubicacion.piso());

        return dentroDeLimites(plano, ubicacion.posicion())
                && simbolo(mazmorra, ubicacion) != '#';
    }

    /**
     * Comprueba si una posición pertenece a los límites
     * de la representación textual de un plano.
     *
     * @param plano estado del plano que se consultará.
     * @param posicion posición que se comprobará.
     * @return true si la posición pertenece al plano.
     */
    private boolean dentroDeLimites(
            EstadoDePlano plano,
            Posicion posicion
    ) {
        if (posicion == null) {
            return false;
        }

        List<String> filas = plano.terrenos();

        int f = posicion.fila();
        int c = posicion.columna();

        return f >= 0 && f < filas.size()
                && c >= 0 && c < filas.get(f).length();
    }

    /**
     * Comprueba la existencia de un tablero y un piso
     * dentro del estado persistible de la mazmorra.
     *
     * @param mazmorra estado persistible de la mazmorra.
     * @param tablero índice del tablero solicitado.
     * @param piso índice del piso solicitado.
     * @return true si ambos índices identifican un plano.
     */
    private boolean existePlano(
            EstadoDeMazmorra mazmorra,
            int tablero,
            int piso
    ) {
        return tablero >= 0
                && tablero < mazmorra.tableros().size()
                && piso >= 0
                && piso < mazmorra.tableros()
                .get(tablero).planos().size();
    }

    /**
     * Obtiene el símbolo de terreno de una ubicación
     * previamente validada.
     *
     * @param mazmorra estado persistible de la mazmorra.
     * @param ubicacion ubicación cuyo terreno se consultará.
     * @return símbolo del terreno correspondiente.
     */
    private char simbolo(
            EstadoDeMazmorra mazmorra,
            Ubicacion ubicacion
    ) {
        return mazmorra.tableros()
                .get(ubicacion.tablero())
                .planos()
                .get(ubicacion.piso())
                .terrenos()
                .get(ubicacion.posicion().fila())
                .charAt(ubicacion.posicion().columna());
    }

    /**
     * Obtiene un parámetro entero de un mapa de cadenas.
     *
     * @param datos mapa que contiene los parámetros.
     * @param clave identificador del parámetro solicitado.
     * @return valor entero obtenido.
     * @throws IllegalStateException si el parámetro
     *         está ausente o no representa un entero válido.
     */
    private int entero(
            Map<String, String> datos,
            String clave
    ) {
        try {
            return Integer.parseInt(datos.get(clave));
        } catch (NumberFormatException e) {
            throw new IllegalStateException(
                    "Parámetro numérico inválido: " + clave, e
            );
        }
    }

    /**
     * Exige el cumplimiento de una condición de validación.
     *
     * @param condicion condición que debe cumplirse.
     * @param mensaje descripción de la inconsistencia.
     * @throws IllegalStateException si la condición es falsa.
     */
    private void exigir(boolean condicion, String mensaje) {
        if (!condicion) {
            throw new IllegalStateException(
                    "Partida guardada inválida: " + mensaje
            );
        }
    }
}
