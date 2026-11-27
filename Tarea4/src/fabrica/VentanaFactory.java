package fabrica;

import vista.VentanaBase;
import vista.VentanaLogin;
import vista.VentanaPrincipal;
import vista.VentanaRegistro;

public class VentanaFactory {

    public static VentanaBase crearLogin() {
        return new VentanaLogin();
    }

    public static VentanaBase crearRegistro(Runnable alTerminar) {
        return new VentanaRegistro(alTerminar);
    }

    public static VentanaBase crearPrincipal(String usuarioActual) {
        return new VentanaPrincipal(usuarioActual);
    }
}
