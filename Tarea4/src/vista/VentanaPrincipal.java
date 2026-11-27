package vista;

import java.awt.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import dao.UsuarioDAO;
import fabrica.VentanaFactory;
import modelo.Usuario;

public class VentanaPrincipal extends VentanaBase {

    private JTable tabla;
    private DefaultTableModel modelo;
    private String usuarioActual;

    public VentanaPrincipal(String usuarioActual) {
        super("Usuarios Registrados", 780, 540);
        this.usuarioActual = usuarioActual;
        armar();
    }

    @Override
    protected JPanel crearPanelDerecho() {
        JPanel panel = crearPanelBase();

        String[] columnas = {"Nombre de Usuario", "Nombre", "Apellido", "Teléfono", "Correo Electrónico"};
        modelo = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };

        tabla = new JTable(modelo);
        tabla.setRowHeight(28);
        tabla.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.getTableHeader().setBackground(AZUL_OSCURO);
        tabla.getTableHeader().setForeground(Color.WHITE);
        tabla.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 15));

        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBounds(20, 20, 720, 370);
        panel.add(scroll);

        JButton btnNuevo = crearBoton("Nuevo", AZUL_OSCURO, Color.WHITE);
        btnNuevo.setBounds(20, 410, 150, 45);
        panel.add(btnNuevo);

        JButton btnActualizar = crearBoton("Actualizar", AZUL_OSCURO, Color.WHITE);
        btnActualizar.setBounds(185, 410, 170, 45);
        panel.add(btnActualizar);

        JButton btnEliminar = crearBoton("Eliminar", AZUL_OSCURO, Color.WHITE);
        btnEliminar.setBounds(370, 410, 150, 45);
        panel.add(btnEliminar);

        JButton btnCerrar = crearBoton("Cerrar Sesión", ROJO, Color.WHITE);
        btnCerrar.setBounds(560, 410, 180, 45);
        panel.add(btnCerrar);

        btnNuevo.addActionListener(e -> nuevo());
        btnActualizar.addActionListener(e -> actualizar());
        btnEliminar.addActionListener(e -> eliminar());
        btnCerrar.addActionListener(e -> cerrarSesion());

        cargarTabla();
        return panel;
    }

    public void cargarTabla() {
        modelo.setRowCount(0);
        for (Usuario u : UsuarioDAO.getInstancia().listar()) {
            modelo.addRow(new Object[]{
                u.getNombreUsuario(), u.getNombre(), u.getApellido(), u.getTelefono(), u.getCorreo()
            });
        }
    }

    private Usuario obtenerSeleccionado() {
        int fila = tabla.getSelectedRow();
        if (fila == -1) {
            mostrarError("Seleccione un usuario de la tabla.");
            return null;
        }
        String nombreUsuario = (String) modelo.getValueAt(fila, 0);
        return UsuarioDAO.getInstancia().buscar(nombreUsuario);
    }

    private void nuevo() {
        setVisible(false);
        VentanaFactory.crearRegistro(() -> {
            cargarTabla();
            setVisible(true);
        }).setVisible(true);
    }

    private void actualizar() {
        Usuario u = obtenerSeleccionado();
        if (u == null) {
            return;
        }

        JTextField fijo = new JTextField(u.getNombreUsuario());
        fijo.setEditable(false);
        JTextField txtNombre = new JTextField(u.getNombre());
        JTextField txtApellido = new JTextField(u.getApellido());
        JTextField txtTelefono = new JTextField(u.getTelefono());
        JTextField txtCorreo = new JTextField(u.getCorreo());
        JPasswordField txtClave = new JPasswordField();

        JPanel form = new JPanel(new GridLayout(0, 2, 5, 8));
        form.add(new JLabel("Nombre de Usuario:"));
        form.add(fijo);
        form.add(new JLabel("Nombre:"));
        form.add(txtNombre);
        form.add(new JLabel("Apellido:"));
        form.add(txtApellido);
        form.add(new JLabel("Teléfono:"));
        form.add(txtTelefono);
        form.add(new JLabel("Correo:"));
        form.add(txtCorreo);
        form.add(new JLabel("Nueva contraseña:"));
        form.add(txtClave);
        form.add(new JLabel("(vacía = no cambia)"));

        int opcion = JOptionPane.showConfirmDialog(this, form, "Actualizar usuario",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (opcion != JOptionPane.OK_OPTION) {
            return;
        }

        if (txtNombre.getText().trim().isEmpty() || txtApellido.getText().trim().isEmpty()
                || txtTelefono.getText().trim().isEmpty() || txtCorreo.getText().trim().isEmpty()) {
            mostrarError("Todos los campos son obligatorios.");
            return;
        }
        if (!txtCorreo.getText().contains("@")) {
            mostrarError("El correo electrónico no es válido.");
            return;
        }

        u.setNombre(txtNombre.getText().trim());
        u.setApellido(txtApellido.getText().trim());
        u.setTelefono(txtTelefono.getText().trim());
        u.setCorreo(txtCorreo.getText().trim());
        String nuevaClave = new String(txtClave.getPassword());
        if (!nuevaClave.isEmpty()) {
            u.setContrasena(nuevaClave);
        }

        UsuarioDAO.getInstancia().actualizar(u);
        cargarTabla();
        mostrarInfo("Usuario actualizado correctamente.");
    }

    private void eliminar() {
        Usuario u = obtenerSeleccionado();
        if (u == null) {
            return;
        }
        if (u.getNombreUsuario().equals(usuarioActual)) {
            mostrarError("No puede eliminar el usuario con el que inició sesión.");
            return;
        }

        int opcion = JOptionPane.showConfirmDialog(this,
                "¿Seguro que desea eliminar a " + u.getNombreCompleto() + "?",
                "Eliminar usuario", JOptionPane.YES_NO_OPTION);
        if (opcion == JOptionPane.YES_OPTION) {
            UsuarioDAO.getInstancia().eliminar(u.getNombreUsuario());
            cargarTabla();
        }
    }

    private void cerrarSesion() {
        VentanaFactory.crearLogin().setVisible(true);
        dispose();
    }
}
