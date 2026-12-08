<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.List, java.math.BigDecimal, java.time.YearMonth, java.time.LocalDate"%>
<%@page import="modelo.TransaccionVO, modelo.CategoriaVO, modelo.UsuarioVO, recursos.Html, recursos.Formato"%>
<%
    String ctx = request.getContextPath();

    // ===== Protección: solo entra quien inició sesión =====
    UsuarioVO user = (UsuarioVO) session.getAttribute("usuario");
    if (user == null) {
        response.sendRedirect(ctx + "/index.jsp");
        return;
    }

    // Esta página siempre debe abrirse a través de TransaccionServlet (que trae los datos)
    List<TransaccionVO> transacciones = (List<TransaccionVO>) request.getAttribute("transacciones");
    if (transacciones == null) {
        response.sendRedirect(ctx + "/TransaccionServlet");
        return;
    }

    List<CategoriaVO> categorias = (List<CategoriaVO>) request.getAttribute("categorias");
    YearMonth mes = (YearMonth) request.getAttribute("mes");
    BigDecimal totalIngresos = (BigDecimal) request.getAttribute("totalIngresos");
    BigDecimal totalGastos = (BigDecimal) request.getAttribute("totalGastos");
    BigDecimal balance = (BigDecimal) request.getAttribute("balance");
    Object mensaje = request.getAttribute("mensaje");

    // ¿Editando? Si sí, el formulario se llena con los datos de esa transacción
    TransaccionVO edit = (TransaccionVO) request.getAttribute("transaccionEditar");
    boolean editando = (edit != null);

    // Si viene del menú con ?tipo=Ingreso o ?tipo=Gasto, solo mostramos esas categorías
    String tipoNuevo = editando ? null : (String) request.getAttribute("tipoNuevo");

    int valorCategoria   = editando ? edit.getIdCategoria() : 0;
    String valorMonto    = editando ? edit.getMonto().stripTrailingZeros().toPlainString() : "";
    String valorFecha    = editando ? edit.getFecha().toString() : LocalDate.now().toString();
    String valorDescrip  = editando ? edit.getDescripcion() : "";

    String tituloForm;
    if (editando) {
        tituloForm = "Editar transacción";
    } else if ("Ingreso".equals(tipoNuevo)) {
        tituloForm = "Nuevo ingreso";
    } else if ("Gasto".equals(tipoNuevo)) {
        tituloForm = "Nuevo gasto";
    } else {
        tituloForm = "Nueva transacción";
    }
%>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>LuamApp - Transacciones</title>
    <link href="https://fonts.googleapis.com/css2?family=Poppins:wght@400;600;800&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/materialize/1.0.0/css/materialize.min.css">
    <link rel="stylesheet" href="<%= ctx %>/css/estilos.css">
</head>
<body>

    <%-- Menú de arriba: es el mismo en todas las páginas (WEB-INF/menu.jspf) --%>
    <%@ include file="/WEB-INF/menu.jspf" %>

    <div class="container">

        <h4>Transacciones</h4>

        <% if (mensaje != null) { %>
            <div class="card-panel" style="background:#fff3b0;"><%= Html.esc(mensaje) %></div>
        <% } %>

        <!-- ===== Selector de mes ===== -->
        <div class="center">
            <a href="<%= ctx %>/TransaccionServlet?mes=<%= mes.minusMonths(1) %>" class="btn-flat">← Anterior</a>
            <b style="font-size: 1.3rem; margin: 0 10px;"><%= Formato.mes(mes) %></b>
            <a href="<%= ctx %>/TransaccionServlet?mes=<%= mes.plusMonths(1) %>" class="btn-flat">Siguiente →</a>
        </div>

        <!-- ===== Totales del mes ===== -->
        <div class="row" style="margin-top: 15px;">
            <div class="col s12 m4">
                <div class="saldo ingresos center">
                    <h5>Ingresos</h5>
                    <p><%= Formato.dinero(totalIngresos) %></p>
                </div>
            </div>
            <div class="col s12 m4">
                <div class="saldo gastos center">
                    <h5>Gastos</h5>
                    <p><%= Formato.dinero(totalGastos) %></p>
                </div>
            </div>
            <div class="col s12 m4">
                <div class="saldo balance center">
                    <h5>Balance</h5>
                    <p><%= Formato.dinero(balance) %></p>
                </div>
            </div>
        </div>

        <!-- ===== Formulario: AGREGAR o EDITAR ===== -->
        <h5><%= tituloForm %></h5>

        <% if (categorias == null || categorias.isEmpty()) { %>

            <div class="card-panel">
                Primero necesitas crear categorías.
                <a href="<%= ctx %>/CategoriaServlet">Ir a Categorías</a>
            </div>

        <% } else { %>

        <form action="<%= ctx %>/TransaccionServlet" method="post">
            <input type="hidden" name="accion" value="<%= editando ? "actualizar" : "guardar" %>">
            <input type="hidden" name="mes" value="<%= mes %>">
            <% if (editando) { %>
                <input type="hidden" name="id" value="<%= edit.getIdTransacciones() %>">
            <% } %>

            <div class="row">
                <div class="col s12 m3">
                    <label for="idCategoria">Categoría</label>
                    <select id="idCategoria" name="idCategoria" class="browser-default" required>
                        <option value="">-- Elige --</option>
                        <%-- Dos grupos: primero Ingresos, después Gastos --%>
                        <% String[] tipos = {"Ingreso", "Gasto"};
                           for (String tipoGrupo : tipos) {
                               if (tipoNuevo != null && !tipoNuevo.equals(tipoGrupo)) {
                                   continue;   // si viene filtrado, saltamos el otro grupo
                               }
                        %>
                            <optgroup label="<%= tipoGrupo.equals("Ingreso") ? "Ingresos" : "Gastos" %>">
                            <% for (CategoriaVO c : categorias) {
                                   if (!tipoGrupo.equals(c.getTipo())) {
                                       continue;
                                   }
                            %>
                                <option value="<%= c.getIdCategorias() %>"
                                        <%= c.getIdCategorias() == valorCategoria ? "selected" : "" %>>
                                    <%= Html.esc(c.getIcono()) %> <%= Html.esc(c.getNombre()) %>
                                </option>
                            <% } %>
                            </optgroup>
                        <% } %>
                    </select>
                </div>
                <div class="col s12 m2">
                    <label for="monto">Monto ($)</label>
                    <input type="number" id="monto" name="monto" min="0.01" step="0.01"
                           value="<%= Html.esc(valorMonto) %>" placeholder="Ej: 30000" required>
                </div>
                <div class="col s12 m2">
                    <label for="fecha">Fecha</label>
                    <input type="date" id="fecha" name="fecha" value="<%= Html.esc(valorFecha) %>" required>
                </div>
                <div class="col s12 m3">
                    <label for="descripcion">Descripción (opcional)</label>
                    <input type="text" id="descripcion" name="descripcion" maxlength="100"
                           value="<%= Html.esc(valorDescrip) %>" placeholder="Ej: Almuerzo con amigos">
                </div>
                <div class="col s12 m2" style="padding-top: 20px;">
                    <button type="submit" class="btn green">
                        <%= editando ? "Guardar cambios" : "Guardar" %>
                    </button>
                    <% if (editando || tipoNuevo != null) { %>
                        <a href="<%= ctx %>/TransaccionServlet?mes=<%= mes %>" class="btn-flat">Cancelar</a>
                    <% } %>
                </div>
            </div>
        </form>

        <% } %>

        <!-- ===== Lista del mes ===== -->
        <table class="striped">
            <thead>
                <tr><th>Fecha</th><th>Categoría</th><th>Descripción</th><th>Monto</th><th>Acciones</th></tr>
            </thead>
            <tbody>
            <% if (transacciones.isEmpty()) { %>
                <tr><td colspan="5">No hay transacciones en <%= Formato.mes(mes) %>.</td></tr>
            <% } %>
            <% for (TransaccionVO t : transacciones) {
                   boolean esIngreso = "Ingreso".equals(t.getTipo());
            %>
                <tr>
                    <td><%= t.getFecha() %></td>
                    <td><%= Html.esc(t.getIconoCategoria()) %> <%= Html.esc(t.getNombreCategoria()) %></td>
                    <td><%= Html.esc(t.getDescripcion()) %></td>
                    <td style="font-weight: 600; color: <%= esIngreso ? "#2e7d32" : "#c62828" %>;">
                        <%= esIngreso ? "+" : "−" %> <%= Formato.dinero(t.getMonto()) %>
                    </td>
                    <td>
                        <a href="<%= ctx %>/TransaccionServlet?mes=<%= mes %>&editar=<%= t.getIdTransacciones() %>"
                           class="btn teal">Editar</a>

                        <form action="<%= ctx %>/TransaccionServlet" method="post"
                              style="display:inline; margin:0"
                              onsubmit="return confirm('¿Eliminar esta transacción?');">
                            <input type="hidden" name="accion" value="eliminar">
                            <input type="hidden" name="id" value="<%= t.getIdTransacciones() %>">
                            <input type="hidden" name="mes" value="<%= mes %>">
                            <button type="submit" class="btn red">Eliminar</button>
                        </form>
                    </td>
                </tr>
            <% } %>
            </tbody>
        </table>

        <br>
        <a href="<%= ctx %>/MenuServlet">← Volver al menú</a>
    </div>

</body>
</html>
