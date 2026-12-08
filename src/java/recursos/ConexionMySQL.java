package recursos;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionMySQL {

    private static final String IP_DEFECTO      = "localhost";
    private static final String BD_DEFECTO      = "adso_aplicación";
    private static final String USUARIO_DEFECTO = "root";
    private static final String CLAVE_DEFECTO   = "Mai12345l.";   

    private String ip;
    private String bd;
    private String usuario;
    private String clave;
    private String url;
    private Connection con;

    // Constructor sin parámetros: usa los datos de arriba (lo usan los DAO)
    public ConexionMySQL() {
        this(IP_DEFECTO, BD_DEFECTO, USUARIO_DEFECTO, CLAVE_DEFECTO);
    }

    // Constructor original (se conserva igual)
    public ConexionMySQL(String ip, String bd, String usuario, String clave) {
        this.ip = ip;
        this.bd = bd;
        this.usuario = usuario;
        this.clave = clave;
        this.url = "jdbc:mysql://" + ip + ":3306/" + bd;

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.out.println("Error al registrar el driver JDBC: " + e.getMessage());
        }

        try {
            con = DriverManager.getConnection(url, usuario, clave);
        } catch (SQLException e) {
            System.out.println("Error al conectar con la base de datos: " + e.getMessage());
        }
    }

    public Connection getConnection() {
        return con;
    }

    public Connection desconexion() {
        try {
            if (con != null) {          // evita NullPointerException si nunca conectó
                con.close();
            }
        } catch (SQLException e) {
            System.out.println("Error al cerrar la conexión: " + e.getMessage());
        }
        con = null;
        return con;
    }

    // Prueba rápida: clic derecho sobre este archivo > Run File
    public static void main(String[] args) {
        ConexionMySQL c = new ConexionMySQL();
        if (c.getConnection() != null) {
            System.out.println("Conexión exitosa");
        } else {
            System.out.println("No se pudo conectar");
        }
        c.desconexion();
    }
}
