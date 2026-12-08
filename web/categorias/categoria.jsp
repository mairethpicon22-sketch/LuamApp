<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.List, modelo.CategoriaVO, modelo.UsuarioVO, recursos.Html"%>
<%
    String ctx = request.getContextPath();

    // ===== Protección: solo entra quien inició sesión =====
    UsuarioVO user = (UsuarioVO) session.getAttribute("usuario");
    if (user == null) {
        response.sendRedirect(ctx + "/index.jsp");
        return;
    }

    // Esta página siempre debe abrirse a través de CategoriaServlet (que trae la lista).
    // Si alguien la abre directo por la URL, lo mandamos al servlet.
    List<CategoriaVO> categorias = (List<CategoriaVO>) request.getAttribute("categorias");
    if (categorias == null) {
        response.sendRedirect(ctx + "/CategoriaServlet");
        return;
    }

    Object mensaje = request.getAttribute("mensaje");

    // Si el servlet mandó una categoría para editar, el formulario se llena con sus datos
    CategoriaVO edit = (CategoriaVO) request.getAttribute("categoriaEditar");
    boolean editando = (edit != null);

    String valorNombre = editando ? edit.getNombre() : "";
    String valorTipo   = editando ? edit.getTipo()   : "";
    String valorIcono  = editando ? edit.getIcono()  : "";
%>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>LuamApp - Categorías</title>
    <link href="https://fonts.googleapis.com/css2?family=Poppins:wght@400;600;800&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/materialize/1.0.0/css/materialize.min.css">
    <link rel="stylesheet" href="<%= ctx %>/css/estilos.css">
</head>
<body>

    <%-- Menú de arriba: es el mismo en todas las páginas (WEB-INF/menu.jspf) --%>
    <%@ include file="/WEB-INF/menu.jspf" %>

    <div class="container">

        <h4>Categorías</h4>

        <% if (mensaje != null) { %>
            <div class="card-panel" style="background:#fff3b0;"><%= Html.esc(mensaje) %></div>
        <% } %>

        <!-- Formulario: sirve para AGREGAR o para EDITAR -->
        <h5><%= editando ? "Editar categoría" : "Nueva categoría" %></h5>

        <form action="<%= ctx %>/CategoriaServlet" method="post">
            <input type="hidden" name="accion" value="<%= editando ? "actualizar" : "guardar" %>">
            <% if (editando) { %>
                <input type="hidden" name="id" value="<%= edit.getIdCategorias() %>">
            <% } %>

            <div class="row">
                <div class="col s12 m4">
                    <label for="nombre">Nombre</label>
                    <input type="text" id="nombre" name="nombre" maxlength="45"
                           value="<%= Html.esc(valorNombre) %>"
                           placeholder="Ej: Alimentación" required>
                </div>
                <div class="col s12 m3">
                    <label for="tipo">Tipo</label>
                    <%-- browser-default: sin esto Materialize oculta el select --%>
                    <select id="tipo" name="tipo" class="browser-default" required>
                        <option value="Ingreso" <%= "Ingreso".equals(valorTipo) ? "selected" : "" %>>Ingreso</option>
                        <option value="Gasto"   <%= "Gasto".equals(valorTipo)   ? "selected" : "" %>>Gasto</option>
                    </select>
                </div>
                <div class="col s12 m2">
                    <label for="icono">Icono</label>
                    <%-- list="listaIconos": al hacer clic muestra la lista de emojis de abajo --%>
                    <input type="text" id="icono" name="icono" maxlength="20" list="listaIconos"
                           value="<%= Html.esc(valorIcono) %>" placeholder="Elige uno">
                    <datalist id="listaIconos">
                        <option value="💰">Sueldo</option>
                        <option value="💼">Negocio</option>
                        <option value="💵">Efectivo</option>
                        <option value="🐷">Ahorro</option>
                        <option value="📈">Inversiones</option>
                        <option value="🍔">Comida</option>
                        <option value="🛒">Mercado</option>
                        <option value="🚌">Transporte</option>
                        <option value="⛽">Gasolina</option>
                        <option value="🏠">Arriendo / Hogar</option>
                        <option value="💡">Servicios públicos</option>
                        <option value="📱">Celular / Internet</option>
                        <option value="👕">Ropa</option>
                        <option value="💊">Salud</option>
                        <option value="🎓">Educación</option>
                        <option value="🎬">Entretenimiento</option>
                        <option value="🎁">Regalos</option>
                        <option value="🐶">Mascotas</option>
                        <option value="💳">Tarjeta / Deudas</option>
                    </datalist>
                </div>
                <div class="col s12 m3" style="padding-top: 20px;">
                    <button type="submit" class="btn green">
                        <%= editando ? "Guardar cambios" : "Agregar" %>
                    </button>
                    <% if (editando) { %>
                        <a href="<%= ctx %>/CategoriaServlet" class="btn-flat">Cancelar</a>
                    <% } %>
                </div>
            </div>
        </form>

        <!-- Lista de categorías -->
        <table class="striped">
            <thead>
                <tr><th>Icono</th><th>Nombre</th><th>Tipo</th><th>Acciones</th></tr>
            </thead>
            <tbody>
            <% if (categorias.isEmpty()) { %>
                <tr><td colspan="4">Todavía no tienes categorías. Agrega la primera arriba.</td></tr>
            <% } %>
            <% for (CategoriaVO c : categorias) { %>
                <tr>
                    <td style="font-size: 1.5rem;"><%= Html.esc(c.getIcono()) %></td>
                    <td><%= Html.esc(c.getNombre()) %></td>
                    <td><%= Html.esc(c.getTipo()) %></td>
                    <td>
                        <a href="<%= ctx %>/CategoriaServlet?editar=<%= c.getIdCategorias() %>"
                           class="btn teal">Editar</a>

                        <form action="<%= ctx %>/CategoriaServlet" method="post"
                              style="display:inline; margin:0"
                              onsubmit="return confirm('¿Eliminar esta categoría?');">
                            <input type="hidden" name="accion" value="eliminar">
                            <input type="hidden" name="id" value="<%= c.getIdCategorias() %>">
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
