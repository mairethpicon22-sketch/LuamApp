package modelo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import recursos.ConexionMySQL;

public class CategoriaDAO {

    // Abre una conexión nueva cada vez. El try-with-resources la cierra sola al terminar.
    private Connection obtenerConexion() throws SQLException {
        Connection con = new ConexionMySQL().getConnection();
        if (con == null) {
            throw new SQLException("No se pudo conectar a MySQL (revisa la clave en ConexionMySQL)");
        }
        return con;
    }

    public List<CategoriaVO> listar(int idUsuario) {
        List<CategoriaVO> lista = new ArrayList<>();
        String sql = "SELECT idCategorias, nombre, Tipo, Icono FROM categorias "
                   + "WHERE Usuario_id_Usuario = ? ORDER BY Tipo, nombre";
        try (Connection con = obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    CategoriaVO c = new CategoriaVO();
                    c.setIdCategorias(rs.getInt("idCategorias"));
                    c.setNombre(rs.getString("nombre"));
                    c.setTipo(rs.getString("Tipo"));
                    c.setIcono(rs.getString("Icono"));
                    c.setIdUsuario(idUsuario);
                    lista.add(c);
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al listar categorías: " + e.getMessage());
        }
        return lista;
    }

    // NUEVO: trae UNA categoría (solo si pertenece al usuario). Devuelve null si no existe.
    public CategoriaVO obtener(int idCategoria, int idUsuario) {
        String sql = "SELECT idCategorias, nombre, Tipo, Icono FROM categorias "
                   + "WHERE idCategorias = ? AND Usuario_id_Usuario = ?";
        try (Connection con = obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idCategoria);
            ps.setInt(2, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    CategoriaVO c = new CategoriaVO();
                    c.setIdCategorias(rs.getInt("idCategorias"));
                    c.setNombre(rs.getString("nombre"));
                    c.setTipo(rs.getString("Tipo"));
                    c.setIcono(rs.getString("Icono"));
                    c.setIdUsuario(idUsuario);
                    return c;
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al obtener categoría: " + e.getMessage());
        }
        return null;
    }

    public boolean insertar(CategoriaVO c) {
        String sql = "INSERT INTO categorias (nombre, Tipo, Icono, Usuario_id_Usuario) VALUES (?, ?, ?, ?)";
        try (Connection con = obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, c.getNombre());
            ps.setString(2, c.getTipo());
            ps.setString(3, c.getIcono());
            ps.setInt(4, c.getIdUsuario());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error al insertar categoría: " + e.getMessage());
            return false;
        }
    }

    // NUEVO: actualiza nombre, tipo e icono. El "AND Usuario_id_Usuario"
    // impide que un usuario modifique categorías de otro.
    public boolean actualizar(CategoriaVO c) {
        String sql = "UPDATE categorias SET nombre = ?, Tipo = ?, Icono = ? "
                   + "WHERE idCategorias = ? AND Usuario_id_Usuario = ?";
        try (Connection con = obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, c.getNombre());
            ps.setString(2, c.getTipo());
            ps.setString(3, c.getIcono());
            ps.setInt(4, c.getIdCategorias());
            ps.setInt(5, c.getIdUsuario());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error al actualizar categoría: " + e.getMessage());
            return false;
        }
    }

    // Devuelve false si no se pudo borrar. El caso más común: la categoría
    // ya tiene transacciones y MySQL no deja borrarla (llave foránea).
    public boolean eliminar(int idCategoria, int idUsuario) {
        String sql = "DELETE FROM categorias WHERE idCategorias = ? AND Usuario_id_Usuario = ?";
        try (Connection con = obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idCategoria);
            ps.setInt(2, idUsuario);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error al eliminar categoría: " + e.getMessage());
            return false;
        }
    }
}
