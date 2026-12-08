package modelo;

import java.sql.Date;

public class UsuarioVO {

    private int idUsuario;
    private String nomUsuario;
    private String correo;
    private String contrasena;
    private Date fechaRegistro;

    public UsuarioVO(int idUsuario, String nomUsuario, String correo, String contrasena, Date fechaRegistro) {
        this.idUsuario = idUsuario;
        this.nomUsuario = nomUsuario;
        this.correo = correo;
        this.contrasena = contrasena;
        this.fechaRegistro = fechaRegistro;
    }

    public UsuarioVO() {
        this.idUsuario = 0;
        this.nomUsuario = "";
        this.correo = "";
        this.contrasena = "";
        this.fechaRegistro = null;
    }

    public int getIdUsuario() { return idUsuario; }
    public void setIdUsuario(int idUsuario) { this.idUsuario = idUsuario; }

    public String getNomUsuario() { return nomUsuario; }
    public void setNomUsuario(String nomUsuario) { this.nomUsuario = nomUsuario; }

    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }

    public String getContrasena() { return contrasena; }
    public void setContrasena(String contrasena) { this.contrasena = contrasena; }

    public Date getFechaRegistro() { return fechaRegistro; }
    public void setFechaRegistro(Date fechaRegistro) { this.fechaRegistro = fechaRegistro; }
}
