package vista;

import java.awt.*;
import javax.swing.*;
import dao.UsuarioDAO;
import modelo.Usuario;

public class VentanaRegistro extends VentanaBase {

    private JTextField txtUsuario, txtNombre, txtApellido, txtTelefono, txtCorreo;
    private JPasswordField txtClave, txtConfirmar;
    private Runnable alTerminar;

    public VentanaRegistro(Runnable alTerminar) {
        super("Registro de Usuarios", 570, 590);
        this.alTerminar = alTerminar;
        armar();
    }

    @Override
    protected JPanel crearPanelDerecho() {
        JPanel panel = crearPanelBase();

        JLabel titulo = crearTitulo("REGISTRO DE USUARIOS");
        titulo.setBounds(40, 15, 470, 45);
        panel.add(titulo);

        txtUsuario = new JTextField();
        txtNombre = new JTextField();
        txtApellido = new JTextField();
        txtTelefono = new JTextField();
        txtCorreo = new JTextField();
        txtClave = new JPasswordField();
        txtConfirmar = new JPasswordField();

        agregarCampo(panel, "Nombre de Usuario:", txtUsuario, 0);
        agregarCampo(panel, "Nombre:", txtNombre, 1);
        agregarCampo(panel, "Apellido:", txtApellido, 2);
        agregarCampo(panel, "Número de Teléfono:", txtTelefono, 3);
        agregarCampo(panel, "Correo Electrónico:", txtCorreo, 4);
        agregarCampo(panel, "Contraseña:", txtClave, 5);
        agregarCampo(panel, "Confirmar Contraseña:", txtConfirmar, 6);

        JButton btnRegistrar = crearBoton("Registrar", AZUL_OSCURO, Color.WHITE);
        btnRegistrar.setBounds(40, 470, 225, 42);
        panel.add(btnRegistrar);

        JButton btnVolver = crearBoton("Volver", AZUL_CLARO, AZUL_OSCURO);
        btnVolver.setBounds(285, 470, 225, 42);
        panel.add(btnVolver);

        btnRegistrar.addActionListener(e -> registrar());
        btnVolver.addActionListener(e -> volver());

        return panel;
    }

    private void agregarCampo(JPanel panel, String texto, JTextField campo, int fila) {
        int y = 75 + fila * 55;

        JLabel etiqueta = crearEtiqueta(texto);
        etiqueta.setBounds(40, y, 470, 20);
        panel.add(etiqueta);

        campo.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        campo.setBounds(40, y + 22, 470, 28);
        panel.add(campo);
    }

    private String leer(JTextField campo) {
        if (campo instanceof JPasswordField) {
            return new String(((JPasswordField) campo).getPassword());
        }
        return campo.getText().trim();
    }

    private void registrar() {
        JTextField[] campos = {txtUsuario, txtNombre, txtApellido, txtTelefono, txtCorreo, txtClave, txtConfirmar};
        String[] nombres = {"Nombre de Usuario", "Nombre", "Apellido", "Número de Teléfono",
                            "Correo Electrónico", "Contraseña", "Confirmar Contraseña"};

        String faltantes = "";
        JTextField primero = null;
        for (int i = 0; i < campos.length; i++) {
            if (leer(campos[i]).isEmpty()) {
                faltantes += "- " + nombres[i] + "\n";
                if (primero == null) {
                    primero = campos[i];
                }
            }
        }
        if (!faltantes.isEmpty()) {
            mostrarError("Debe llenar los siguientes campos:\n" + faltantes);
            primero.requestFocus();
            return;
        }

        if (!leer(txtClave).equals(leer(txtConfirmar))) {
            mostrarError("La contraseña y la confirmación no coinciden.");
            txtConfirmar.requestFocus();
            return;
        }

        if (!leer(txtCorreo).contains("@")) {
            mostrarError("El correo electrónico no es válido.");
            txtCorreo.requestFocus();
            return;
        }

        UsuarioDAO dao = UsuarioDAO.getInstancia();
        if (dao.existe(leer(txtUsuario))) {
            mostrarError("Ese nombre de usuario ya existe, elija otro.");
            txtUsuario.requestFocus();
            return;
        }

        Usuario nuevo = new Usuario(leer(txtUsuario), leer(txtNombre), leer(txtApellido),
                                    leer(txtTelefono), leer(txtCorreo), leer(txtClave));
        dao.registrar(nuevo);
        mostrarInfo("Usuario registrado correctamente.");
        volver();
    }

    private void volver() {
        alTerminar.run();
        dispose();
    }
}
