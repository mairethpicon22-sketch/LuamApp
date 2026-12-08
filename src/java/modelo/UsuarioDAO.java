package modelo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import recursos.Clave;
import recursos.ConexionMySQL;

public class UsuarioDAO {

    // Abre una conexión nueva cada vez. El try-with-resources la cierra sola al terminar.
    private Connection obtenerConexion() throws SQLException {
        Connection con = new ConexionMySQL().getConnection();
        if (con == null) {
            throw new SQLException("No se pudo conectar a MySQL (revisa la clave en ConexionMySQL)");
        }
        return con;
    }

    public boolean validarUsuario(String usuario, String contrasena) {
        return obtenerUsuario(usuario, contrasena) != null;
    }

    // Login: busca al usuario SOLO por nombre y luego compara la contraseña con Clave.verificar().
    // (Ya no se puede poner la contraseña en el WHERE, porque en MySQL está guardado el hash.)
    public UsuarioVO obtenerUsuario(String usuario, String contrasena) {
        String sql = "SELECT id_Usuario, Nom_usuario, correo, `contraseña`, FechaRegistro "
                   + "FROM usuario WHERE Nom_usuario = ?";

        try (Connection c = obtenerConexion();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, usuario);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String guardada = rs.getString("contraseña");
                    if (!Clave.verificar(contrasena, guardada)) {
                        return null;   // contraseña incorrecta
                    }

                    int id = rs.getInt("id_Usuario");

                    // Usuario viejo con contraseña en texto plano: aprovechamos que la
                    // escribió bien para guardarla como hash desde ya.
                    if (!Clave.esHash(guardada)) {
                        actualizarClave(id, Clave.hashear(contrasena));
                    }

                    return new UsuarioVO(
                        id,
                        rs.getString("Nom_usuario"),
                        rs.getString("correo"),
                        null,                       // la contraseña no sale del DAO
                        rs.getDate("FechaRegistro")
                    );
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al obtener el usuario: " + e.getMessage());
        }
        return null;
    }

    // NUEVO: ¿ya hay alguien con ese nombre de usuario?
    public boolean existeNombre(String nombre) {
        return existe("SELECT 1 FROM usuario WHERE Nom_usuario = ?", nombre);
    }

    // NUEVO: ¿ya hay alguien con ese correo?
    public boolean existeCorreo(String correo) {
        return existe("SELECT 1 FROM usuario WHERE correo = ?", correo);
    }

    // NUEVO: crea la cuenta. La contraseña se guarda como hash, nunca en texto plano.
    // CURDATE() es la fecha de hoy según MySQL.
    public boolean registrar(String nombre, String correo, String contrasena) {
        String sql = "INSERT INTO usuario (Nom_usuario, correo, `contraseña`, FechaRegistro) "
                   + "VALUES (?, ?, ?, CURDATE())";
        try (Connection c = obtenerConexion();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, nombre);
            ps.setString(2, correo);
            ps.setString(3, Clave.hashear(contrasena));
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error al registrar el usuario: " + e.getMessage());
            return false;
        }
    }

    // Reemplaza la contraseña guardada (se usa para pasar las viejas a hash)
    private void actualizarClave(int idUsuario, String hash) {
        String sql = "UPDATE usuario SET `contraseña` = ? WHERE id_Usuario = ?";
        try (Connection c = obtenerConexion();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, hash);
            ps.setInt(2, idUsuario);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.out.println("Error al actualizar la contraseña: " + e.getMessage());
        }
    }

    // Ejecuta un SELECT con un parámetro y dice si encontró al menos una fila
    private boolean existe(String sql, String valor) {
        try (Connection c = obtenerConexion();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, valor);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            System.out.println("Error al consultar el usuario: " + e.getMessage());
            return false;
        }
    }
}
