package vista;

import java.awt.*;
import javax.swing.*;

public abstract class VentanaBase extends JFrame {

    public static final Color AZUL_OSCURO = new Color(0, 45, 114);
    public static final Color AZUL_CLARO = new Color(170, 205, 250);
    public static final Color FONDO = new Color(245, 248, 255);
    public static final Color ROJO = new Color(180, 20, 20);

    public VentanaBase(String titulo, int ancho, int alto) {
        super(titulo);
        setSize(ancho, alto);
        setLocationRelativeTo(null);
        setResizable(false);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
    }

    protected abstract JPanel crearPanelDerecho();

    protected void armar() {
        add(crearPanelDerecho(), BorderLayout.CENTER);
    }

    protected JPanel crearPanelBase() {
        JPanel panel = new JPanel(null);
        panel.setBackground(FONDO);
        return panel;
    }

    protected JLabel crearTitulo(String texto) {
        JLabel titulo = new JLabel(texto, SwingConstants.CENTER);
        titulo.setOpaque(true);
        titulo.setBackground(AZUL_OSCURO);
        titulo.setForeground(Color.WHITE);
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 22));
        return titulo;
    }

    protected JLabel crearEtiqueta(String texto) {
        JLabel etiqueta = new JLabel(texto);
        etiqueta.setFont(new Font("Segoe UI", Font.BOLD, 15));
        etiqueta.setForeground(AZUL_OSCURO);
        return etiqueta;
    }

    protected JButton crearBoton(String texto, Color fondo, Color letra) {
        JButton boton = new JButton(texto);
        boton.setBackground(fondo);
        boton.setForeground(letra);
        boton.setFont(new Font("Segoe UI", Font.BOLD, 16));
        boton.setFocusPainted(false);
        boton.setOpaque(true);
        boton.setBorderPainted(false);
        boton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return boton;
    }

    protected void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Error", JOptionPane.ERROR_MESSAGE);
    }

    protected void mostrarInfo(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Información", JOptionPane.INFORMATION_MESSAGE);
    }
}
