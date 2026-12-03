package ar.uba.fi.cb100.clases.a2026.c02.tps.tp2.interfaz.vista.paneles;

import java.awt.*;
import javax.swing.*;

/**
 * Panel gráfico que representa el estado actual de la partida.
 * <p>
 * Presenta la ubicación del héroe, el número de pasos
 * y su energía mediante una barra de progreso.
 * <p>
 * No consulta ni modifica el modelo del juego.
 * Recibe la información que debe representar.
 * <p>
 * Su construcción y actualización deben realizarse
 * en el hilo de eventos de Swing.
 */
public final class PanelDeEstado extends JPanel {

    private static final Color FONDO = new Color(23, 31, 43);
    private static final Color TEXTO = new Color(235, 240, 245);
    private static final Color SECUNDARIO = new Color(170, 185, 205);

    private final JLabel ubicacion = new JLabel("Sin ubicación");
    private final JLabel paso = new JLabel("Paso 0");
    private final JLabel energiaTexto = new JLabel("Energía —");
    private final JProgressBar energia = new JProgressBar(0, 100);

    public PanelDeEstado() {
        setLayout(new BorderLayout(0, 8));
        setBackground(FONDO);
        setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));

        JPanel cabecera = new JPanel(new BorderLayout());
        cabecera.setOpaque(false);

        configurarEtiqueta(ubicacion, TEXTO);
        configurarEtiqueta(paso, SECUNDARIO);
        configurarEtiqueta(energiaTexto, TEXTO);

        cabecera.add(ubicacion, BorderLayout.WEST);
        cabecera.add(paso, BorderLayout.EAST);

        energia.setValue(0);
        energia.setStringPainted(false);
        energia.setBorderPainted(false);
        energia.setForeground(new Color(66, 190, 135));
        energia.setBackground(new Color(53, 67, 85));
        energia.setPreferredSize(new Dimension(200, 10));

        JPanel zonaEnergia = new JPanel(new BorderLayout(0, 5));
        zonaEnergia.setOpaque(false);

        zonaEnergia.add(energiaTexto, BorderLayout.NORTH);
        zonaEnergia.add(energia, BorderLayout.CENTER);

        add(cabecera, BorderLayout.NORTH);
        add(zonaEnergia, BorderLayout.CENTER);
    }

    private void configurarEtiqueta(JLabel etiqueta, Color color) {
        etiqueta.setForeground(color);
        etiqueta.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
    }

    /**
     * Actualiza la información de ubicación y progreso.
     *
     * @param tablero número visible del tablero.
     * @param piso número visible del piso.
     * @param fila número visible de la fila.
     * @param columna número visible de la columna.
     * @param paso número de paso de la partida.
     */
    public void actualizarUbicacion(
            int tablero, int piso, int fila, int columna, int paso
    ) {
        ubicacion.setText(String.format(
                "Tablero %d · Piso %d · (%d, %d)",
                tablero, piso, fila, columna
        ));

        this.paso.setText("Paso " + paso);
    }

    /**
     * Actualiza el indicador gráfico de energía.
     * <p>
     * Modifica el color de la barra según la proporción
     * de energía restante.
     *
     * @param actual energía actual del héroe.
     * @param maxima energía máxima del héroe.
     * @throws IllegalArgumentException si la energía máxima
     *         no es positiva.
     */
    public void actualizarEnergia(int actual, int maxima) {
        if (maxima <= 0) {
            throw new IllegalArgumentException(
                    "La energía máxima debe ser positiva."
            );
        }

        int valor = Math.clamp(actual, 0, maxima);
        double proporcion = (double) valor / maxima;

        energia.setMaximum(maxima);
        energia.setValue(valor);

        energiaTexto.setText(
                "Energía  " + actual + " / " + maxima
        );

        if (proporcion <= 0.25) {
            energia.setForeground(new Color(220, 75, 75));
        } else if (proporcion <= 0.50) {
            energia.setForeground(new Color(235, 180, 65));
        } else {
            energia.setForeground(new Color(66, 190, 135));
        }
    }
}
