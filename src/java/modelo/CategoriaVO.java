package modelo;

public class CategoriaVO {
    private int idCategorias;
    private String nombre;
    private String tipo;
    private String icono;
    private int idUsuario;

    public int getIdCategorias() { return idCategorias; }
    public void setIdCategorias(int idCategorias) { this.idCategorias = idCategorias; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }

    public String getIcono() { return icono; }
    public void setIcono(String icono) { this.icono = icono; }

    public int getIdUsuario() { return idUsuario; }
    public void setIdUsuario(int idUsuario) { this.idUsuario = idUsuario; }
}
