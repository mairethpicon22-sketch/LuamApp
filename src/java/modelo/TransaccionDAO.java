package modelo;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import recursos.ConexionMySQL;

public class TransaccionDAO {

    // Parte del SELECT que se repite: une cada transacción con su categoría
    // para traer también el nombre y el icono. "AS descripcion" evita la tilde en Java.
    private static final String SELECT_BASE =
          "SELECT t.idTransacciones, t.Tipo, t.Monto, t.`Descripción` AS descripcion, t.Fecha, "
        + "       t.Usuario_id_Usuario, t.Categorias_idCategorias, "
        + "       c.nombre AS nombreCategoria, c.Icono AS iconoCategoria "
        + "FROM transacciones t "
        + "JOIN categorias c ON c.idCategorias = t.Categorias_idCategorias ";

    // Abre una conexión nueva cada vez. El try-with-resources la cierra sola al terminar.
    private Connection obtenerConexion() throws SQLException {
        Connection con = new ConexionMySQL().getConnection();
        if (con == null) {
            throw new SQLException("No se pudo conectar a MySQL (revisa la clave en ConexionMySQL)");
        }
        return con;
    }

    // Convierte la fila actual del ResultSet en un objeto TransaccionVO
    private TransaccionVO leerFila(ResultSet rs) throws SQLException {
        TransaccionVO t = new TransaccionVO();
        t.setIdTransacciones(rs.getInt("idTransacciones"));
        t.setTipo(rs.getString("Tipo"));
        t.setMonto(rs.getBigDecimal("Monto"));
        t.setDescripcion(rs.getString("descripcion"));
        t.setFecha(rs.getDate("Fecha"));
        t.setIdUsuario(rs.getInt("Usuario_id_Usuario"));
        t.setIdCategoria(rs.getInt("Categorias_idCategorias"));
        t.setNombreCategoria(rs.getString("nombreCategoria"));
        t.setIconoCategoria(rs.getString("iconoCategoria"));
        return t;
    }

    // Transacciones de un usuario en un mes, de la más reciente a la más antigua
    public List<TransaccionVO> listarPorMes(int idUsuario, int anio, int mes) {
        List<TransaccionVO> lista = new ArrayList<>();
        String sql = SELECT_BASE
                   + "WHERE t.Usuario_id_Usuario = ? AND YEAR(t.Fecha) = ? AND MONTH(t.Fecha) = ? "
                   + "ORDER BY t.Fecha DESC, t.idTransacciones DESC";
        try (Connection con = obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            ps.setInt(2, anio);
            ps.setInt(3, mes);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(leerFila(rs));
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al listar transacciones: " + e.getMessage());
        }
        return lista;
    }

    // Las últimas "limite" transacciones del usuario (para el menú principal)
    public List<TransaccionVO> listarRecientes(int idUsuario, int limite) {
        List<TransaccionVO> lista = new ArrayList<>();
        String sql = SELECT_BASE
                   + "WHERE t.Usuario_id_Usuario = ? "
                   + "ORDER BY t.Fecha DESC, t.idTransacciones DESC "
                   + "LIMIT ?";
        try (Connection con = obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            ps.setInt(2, limite);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(leerFila(rs));
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al listar transacciones recientes: " + e.getMessage());
        }
        return lista;
    }

    // Suma de los montos de un tipo ("Ingreso" o "Gasto") en un mes.
    // SUM() lo calcula MySQL; COALESCE(..., 0) devuelve 0 si no hay registros.
    public BigDecimal totalDelMes(int idUsuario, int anio, int mes, String tipo) {
        String sql = "SELECT COALESCE(SUM(Monto), 0) AS total FROM transacciones "
                   + "WHERE Usuario_id_Usuario = ? AND YEAR(Fecha) = ? AND MONTH(Fecha) = ? AND Tipo = ?";
        try (Connection con = obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            ps.setInt(2, anio);
            ps.setInt(3, mes);
            ps.setString(4, tipo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getBigDecimal("total");
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al calcular total del mes: " + e.getMessage());
        }
        return BigDecimal.ZERO;
    }

    // NUEVO (gráficos): cuánto se gastó en cada categoría durante un mes.
    // Devuelve un mapa  "icono nombre" -> total, ordenado de mayor a menor gasto.
    // GROUP BY junta todas las transacciones de la misma categoría en una sola fila.
    public Map<String, BigDecimal> gastosPorCategoria(int idUsuario, int anio, int mes) {
        Map<String, BigDecimal> resultado = new LinkedHashMap<>();   // conserva el orden
        String sql = "SELECT c.nombre, c.Icono, SUM(t.Monto) AS total "
                   + "FROM transacciones t "
                   + "JOIN categorias c ON c.idCategorias = t.Categorias_idCategorias "
                   + "WHERE t.Usuario_id_Usuario = ? AND t.Tipo = 'Gasto' "
                   + "  AND YEAR(t.Fecha) = ? AND MONTH(t.Fecha) = ? "
                   + "GROUP BY c.idCategorias, c.nombre, c.Icono "
                   + "ORDER BY total DESC";
        try (Connection con = obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            ps.setInt(2, anio);
            ps.setInt(3, mes);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String icono = rs.getString("Icono");
                    String nombre = rs.getString("nombre");
                    String etiqueta = (icono == null || icono.isBlank()) ? nombre : icono + " " + nombre;
                    resultado.put(etiqueta, rs.getBigDecimal("total"));
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al calcular gastos por categoría: " + e.getMessage());
        }
        return resultado;
    }

    // NUEVO (gráficos): total de un tipo ("Ingreso" o "Gasto") en cada mes, desde "desde" hasta "hasta".
    // Los meses sin movimientos también aparecen, con 0, para que el gráfico no tenga huecos.
    public Map<YearMonth, BigDecimal> totalesPorMes(int idUsuario, YearMonth desde, YearMonth hasta, String tipo) {
        // 1) Primero se llenan todos los meses con 0
        Map<YearMonth, BigDecimal> resultado = new LinkedHashMap<>();
        for (YearMonth m = desde; !m.isAfter(hasta); m = m.plusMonths(1)) {
            resultado.put(m, BigDecimal.ZERO);
        }

        // 2) Luego MySQL suma por año y mes, y se reemplazan los ceros que tengan datos
        String sql = "SELECT YEAR(Fecha) AS anio, MONTH(Fecha) AS mes, SUM(Monto) AS total "
                   + "FROM transacciones "
                   + "WHERE Usuario_id_Usuario = ? AND Tipo = ? AND Fecha >= ? AND Fecha <= ? "
                   + "GROUP BY YEAR(Fecha), MONTH(Fecha)";
        try (Connection con = obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            ps.setString(2, tipo);
            ps.setDate(3, Date.valueOf(desde.atDay(1)));        // primer día del primer mes
            ps.setDate(4, Date.valueOf(hasta.atEndOfMonth()));  // último día del último mes
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    YearMonth m = YearMonth.of(rs.getInt("anio"), rs.getInt("mes"));
                    resultado.put(m, rs.getBigDecimal("total"));
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al calcular totales por mes: " + e.getMessage());
        }
        return resultado;
    }

    // UNA transacción (solo si pertenece al usuario). Devuelve null si no existe.
    public TransaccionVO obtener(int idTransaccion, int idUsuario) {
        String sql = SELECT_BASE + "WHERE t.idTransacciones = ? AND t.Usuario_id_Usuario = ?";
        try (Connection con = obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idTransaccion);
            ps.setInt(2, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return leerFila(rs);
                }
            }
        } catch (SQLException e) {
            System.out.println("Error al obtener transacción: " + e.getMessage());
        }
        return null;
    }

    public boolean insertar(TransaccionVO t) {
        String sql = "INSERT INTO transacciones "
                   + "(Tipo, Monto, `Descripción`, Fecha, Usuario_id_Usuario, Categorias_idCategorias) "
                   + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection con = obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, t.getTipo());
            ps.setBigDecimal(2, t.getMonto());
            ps.setString(3, t.getDescripcion());
            ps.setDate(4, t.getFecha());
            ps.setInt(5, t.getIdUsuario());
            ps.setInt(6, t.getIdCategoria());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error al insertar transacción: " + e.getMessage());
            return false;
        }
    }

    public boolean actualizar(TransaccionVO t) {
        String sql = "UPDATE transacciones SET Tipo = ?, Monto = ?, `Descripción` = ?, Fecha = ?, "
                   + "Categorias_idCategorias = ? "
                   + "WHERE idTransacciones = ? AND Usuario_id_Usuario = ?";
        try (Connection con = obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, t.getTipo());
            ps.setBigDecimal(2, t.getMonto());
            ps.setString(3, t.getDescripcion());
            ps.setDate(4, t.getFecha());
            ps.setInt(5, t.getIdCategoria());
            ps.setInt(6, t.getIdTransacciones());
            ps.setInt(7, t.getIdUsuario());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error al actualizar transacción: " + e.getMessage());
            return false;
        }
    }

    public boolean eliminar(int idTransaccion, int idUsuario) {
        String sql = "DELETE FROM transacciones WHERE idTransacciones = ? AND Usuario_id_Usuario = ?";
        try (Connection con = obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idTransaccion);
            ps.setInt(2, idUsuario);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println("Error al eliminar transacción: " + e.getMessage());
            return false;
        }
    }
}
