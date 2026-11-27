package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import modelo.Usuario;


public class UsuarioDAO {

    private static UsuarioDAO instancia;

    private UsuarioDAO() {
    }

    public static UsuarioDAO getInstancia() {
        if (instancia == null) {
            instancia = new UsuarioDAO();
        }
        return instancia;
    }

    private Connection conexion() {
        return ConexionBD.getInstancia().getConexion();
    }

    private Usuario crearUsuario(ResultSet rs) throws SQLException {
        return new Usuario(
            rs.getString("UserName"),
            rs.getString("Nombre"),
            rs.getString("Apellido"),
            rs.getString("Telefono"),
            rs.getString("Email"),
            rs.getString("Password")
        );
    }

    public boolean existe(String nombreUsuario) {
        return buscar(nombreUsuario) != null;
    }

    public Usuario buscar(String nombreUsuario) {
        String sql = "SELECT * FROM usuarios WHERE UPPER(UserName) = UPPER(?) AND deleted_at IS NULL";
        try (PreparedStatement ps = conexion().prepareStatement(sql)) {
            ps.setString(1, nombreUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return crearUsuario(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public Usuario validar(String nombreUsuario, String contrasena) {
        Usuario u = buscar(nombreUsuario);
        if (u != null && u.getContrasena().equals(contrasena)) {
            return u;
        }
        return null;
    }

    public void registrar(Usuario usuario) {
        // Si el nombre de usuario estaba eliminado (deleted_at lleno), se reactiva.
        String reactivar = "UPDATE usuarios SET Nombre = ?, Apellido = ?, Telefono = ?, Email = ?, "
                + "Password = ?, updated_at = CURRENT_TIMESTAMP, deleted_at = NULL "
                + "WHERE UPPER(UserName) = UPPER(?) AND deleted_at IS NOT NULL";
        String insertar = "INSERT INTO usuarios (UserName, Nombre, Apellido, Telefono, Email, Password) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try {
            int filas;
            try (PreparedStatement ps = conexion().prepareStatement(reactivar)) {
                ps.setString(1, usuario.getNombre());
                ps.setString(2, usuario.getApellido());
                ps.setString(3, usuario.getTelefono());
                ps.setString(4, usuario.getCorreo());
                ps.setString(5, usuario.getContrasena());
                ps.setString(6, usuario.getNombreUsuario());
                filas = ps.executeUpdate();
            }
            if (filas == 0) {
                try (PreparedStatement ps = conexion().prepareStatement(insertar)) {
                    ps.setString(1, usuario.getNombreUsuario());
                    ps.setString(2, usuario.getNombre());
                    ps.setString(3, usuario.getApellido());
                    ps.setString(4, usuario.getTelefono());
                    ps.setString(5, usuario.getCorreo());
                    ps.setString(6, usuario.getContrasena());
                    ps.executeUpdate();
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void actualizar(Usuario usuario) {
        String sql = "UPDATE usuarios SET Nombre = ?, Apellido = ?, Telefono = ?, Email = ?, "
                + "Password = ?, updated_at = CURRENT_TIMESTAMP "
                + "WHERE UserName = ? AND deleted_at IS NULL";
        try (PreparedStatement ps = conexion().prepareStatement(sql)) {
            ps.setString(1, usuario.getNombre());
            ps.setString(2, usuario.getApellido());
            ps.setString(3, usuario.getTelefono());
            ps.setString(4, usuario.getCorreo());
            ps.setString(5, usuario.getContrasena());
            ps.setString(6, usuario.getNombreUsuario());
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void eliminar(String nombreUsuario) {
        String sql = "UPDATE usuarios SET deleted_at = CURRENT_TIMESTAMP, updated_at = CURRENT_TIMESTAMP "
                + "WHERE UserName = ? AND deleted_at IS NULL";
        try (PreparedStatement ps = conexion().prepareStatement(sql)) {
            ps.setString(1, nombreUsuario);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public ArrayList<Usuario> listar() {
        ArrayList<Usuario> lista = new ArrayList<>();
        String sql = "SELECT * FROM usuarios WHERE deleted_at IS NULL ORDER BY UserName";
        try (PreparedStatement ps = conexion().prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(crearUsuario(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }
}
