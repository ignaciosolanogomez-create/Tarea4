package app;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import dao.ConexionBD;
import fabrica.VentanaFactory;

public class Main {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        if (ConexionBD.getInstancia().getConexion() == null) {
            JOptionPane.showMessageDialog(null,
                "No se pudo conectar a la base de datos. Revise que el servidor esté encendido\n"
                + "y los datos en ConexionBD.java.\n\nDetalle: " + ConexionBD.getInstancia().getUltimoError(),
                "Error de conexión", JOptionPane.ERROR_MESSAGE);
            return;
        }

        SwingUtilities.invokeLater(() -> VentanaFactory.crearLogin().setVisible(true));
    }
}
