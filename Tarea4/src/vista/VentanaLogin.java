package vista;

import java.awt.*;
import javax.swing.*;
import dao.UsuarioDAO;
import fabrica.VentanaFactory;
import modelo.Usuario;

public class VentanaLogin extends VentanaBase {

    private JTextField txtUsuario;
    private JPasswordField txtClave;
    private JCheckBox chkMostrar;
    private JButton btnEntrar;
    private JButton btnRegistrar;

    public VentanaLogin() {
        super("Login de Usuarios", 500, 460);
        armar();
    }

    @Override
    protected JPanel crearPanelDerecho() {
        JPanel panel = crearPanelBase();
        Font fuente = new Font("Segoe UI", Font.PLAIN, 16);

        JLabel titulo = crearTitulo("INICIO DE SESIÓN");
        titulo.setBounds(50, 30, 380, 50);
        panel.add(titulo);

        JLabel lblUsuario = crearEtiqueta("Usuario:");
        lblUsuario.setBounds(50, 110, 200, 25);
        panel.add(lblUsuario);

        txtUsuario = new JTextField();
        txtUsuario.setFont(fuente);
        txtUsuario.setBounds(50, 140, 380, 32);
        panel.add(txtUsuario);

        JLabel lblClave = crearEtiqueta("Contraseña:");
        lblClave.setBounds(50, 190, 200, 25);
        panel.add(lblClave);

        txtClave = new JPasswordField();
        txtClave.setFont(fuente);
        txtClave.setBounds(50, 220, 290, 32);
        panel.add(txtClave);

        chkMostrar = new JCheckBox("Mostrar");
        chkMostrar.setFont(fuente);
        chkMostrar.setBackground(FONDO);
        chkMostrar.setBounds(350, 220, 100, 32);
        panel.add(chkMostrar);

        btnEntrar = crearBoton("Iniciar Sesión", AZUL_OSCURO, Color.WHITE);
        btnEntrar.setBounds(50, 285, 380, 45);
        panel.add(btnEntrar);

        btnRegistrar = crearBoton("Registrarse", AZUL_CLARO, AZUL_OSCURO);
        btnRegistrar.setBounds(50, 345, 380, 45);
        panel.add(btnRegistrar);

        chkMostrar.addActionListener(e -> {
            if (chkMostrar.isSelected()) {
                txtClave.setEchoChar((char) 0);
            } else {
                txtClave.setEchoChar('•');
            }
        });
        btnEntrar.addActionListener(e -> iniciarSesion());
        btnRegistrar.addActionListener(e -> abrirRegistro());
        getRootPane().setDefaultButton(btnEntrar);

        return panel;
    }

    private void iniciarSesion() {
        String usuario = txtUsuario.getText().trim();
        String clave = new String(txtClave.getPassword());

        if (usuario.isEmpty() || clave.isEmpty()) {
            mostrarError("Debe ingresar su usuario y contraseña, si no está registrado debe registrarse");
            return;
        }

        Usuario u = UsuarioDAO.getInstancia().validar(usuario, clave);
        if (u == null) {
            mostrarError("Usuario o contraseña incorrectos.");
            return;
        }

        VentanaFactory.crearPrincipal(u.getNombreUsuario()).setVisible(true);
        dispose();
    }

    private void abrirRegistro() {
        setVisible(false);
        VentanaFactory.crearRegistro(() -> {
            txtClave.setText("");
            setVisible(true);
        }).setVisible(true);
    }
}
