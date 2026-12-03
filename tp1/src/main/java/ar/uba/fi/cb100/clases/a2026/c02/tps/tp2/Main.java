package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2;

import ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.aplicacion.Aplicacion;

/// Punto de entrada de la aplicación.
public final class Main {

    private Main() {}

    /**
     * Inicia la ejecución de La fuga de la mazmorra.
     * <p>
     * Constituye el punto de entrada de la aplicación
     * desde el entorno de ejecución de Java, delegando
     * la construcción, inicialización y vinculación de
     * sus componentes en la infraestructura de aplicación.
     * <p>
     * La ejecución comprende las siguientes etapas:
     * <ol>
     *     <li>Interpretación de los argumentos de ejecución
     *         y selección de la modalidad de interfaz.</li>
     *     <li>Lectura de la configuración e inicialización
     *         de las dependencias de la aplicación.</li>
     *     <li>Ensamblado de los componentes de interacción,
     *         generación, persistencia y ranking.</li>
     *     <li>Ejecución del ciclo de vida de la aplicación
     *         y de las sesiones solicitadas por el usuario.</li>
     *     <li>Liberación de los recursos asociados
     *         al finalizar la ejecución.</li>
     * </ol>
     * <p>
     * Admite las siguientes modalidades de ejecución:
     * <ul>
     *     <li>{@code --grafica}: interacción mediante
     *         una interfaz gráfica.</li>
     *     <li>{@code --consola}: interacción mediante
     *         la terminal.</li>
     * </ul>
     * En ausencia de argumentos, se utiliza la modalidad
     * gráfica de forma predeterminada.
     * <p>
     * La aplicación se administra mediante un bloque
     * {@code try-with-resources}, garantizando la invocación
     * de su operación de cierre una vez construida,
     * tanto ante una finalización normal como excepcional.
     * <p>
     * Este método no contiene reglas del juego ni interviene
     * directamente en la administración de las partidas.
     * Su responsabilidad se limita a iniciar la aplicación
     * y delimitar su ciclo de vida.
     *
     * @param args argumentos de ejecución de la aplicación.
     * @see Aplicacion
     */
    public static void main(String[] args) {
        try (Aplicacion aplicacion = Aplicacion.crear(args)) {
            aplicacion.ejecutar();
        }
    }
}
