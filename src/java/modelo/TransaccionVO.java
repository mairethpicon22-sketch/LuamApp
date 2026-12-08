package modelo;

import java.math.BigDecimal;
import java.sql.Date;

public class TransaccionVO {

    // Columnas de la tabla transacciones
    private int idTransacciones;
    private String tipo;            // "Ingreso" o "Gasto" (se copia de la categoría)
    private BigDecimal monto;       // BigDecimal: el tipo correcto para dinero
    private String descripcion;
    private Date fecha;
    private int idUsuario;
    private int idCategoria;

    // Datos extra de la categoría, solo para mostrarlos en la tabla
    private String nombreCategoria;
    private String iconoCategoria;

    public int getIdTransacciones() { return idTransacciones; }
    public void setIdTransacciones(int idTransacciones) { this.idTransacciones = idTransacciones; }

    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }

    public BigDecimal getMonto() { return monto; }
    public void setMonto(BigDecimal monto) { this.monto = monto; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public Date getFecha() { return fecha; }
    public void setFecha(Date fecha) { this.fecha = fecha; }

    public int getIdUsuario() { return idUsuario; }
    public void setIdUsuario(int idUsuario) { this.idUsuario = idUsuario; }

    public int getIdCategoria() { return idCategoria; }
    public void setIdCategoria(int idCategoria) { this.idCategoria = idCategoria; }

    public String getNombreCategoria() { return nombreCategoria; }
    public void setNombreCategoria(String nombreCategoria) { this.nombreCategoria = nombreCategoria; }

    public String getIconoCategoria() { return iconoCategoria; }
    public void setIconoCategoria(String iconoCategoria) { this.iconoCategoria = iconoCategoria; }
}

