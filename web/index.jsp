<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="recursos.Html"%>
<%
    // Si ya inició sesión, no tiene sentido mostrar el login: lo mandamos al menú
    if (session.getAttribute("usuario") != null) {
        response.sendRedirect(request.getContextPath() + "/MenuServlet");
        return;
    }
    // Si el login falló, recuperamos lo que escribió para no hacerlo escribir de nuevo
    String usuarioEscrito = request.getParameter("txtUsuario");

    // Aviso que dejó UsuarioServlet ("Cuenta creada", "Cerraste sesión"). Se muestra una sola vez.
    Object aviso = session.getAttribute("aviso");
    if (aviso != null) {
        session.removeAttribute("aviso");
    }
%>
<!DOCTYPE html>
<html lang="es">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <title>LuamApp</title>
        <link href="https://fonts.googleapis.com/css2?family=Poppins:wght@400;600;800&display=swap" rel="stylesheet">
        <link rel="stylesheet" type="text/css" href="${pageContext.request.contextPath}/css/EstiloIndex.css">
    </head>
    <body>
        <div class="contenedor">
            <h2>LuamApp</h2>
            <p class="subtitulo">Ingreso al sistema</p>

            <% if (aviso != null) { %>
                <p style="color: #2e7d32; font-weight: 600; text-align: center;"><%= Html.esc(aviso) %></p>
            <% } %>

            <form name="frmIngreso" id="frmAcceso" action="${pageContext.request.contextPath}/ValidarAcceso" method="POST">
                <div class="campo">
                    <label for="txtUsuario">Usuario</label>
                    <input type="text" id="txtUsuario" name="txtUsuario"
                           value="<%= Html.esc(usuarioEscrito) %>"
                           placeholder="Escribe tu usuario" autocomplete="username" required>
                </div>
                <div class="campo">
                    <label for="txtPassword">Contraseña</label>
                    <input type="password" id="txtPassword" name="txtPassword"
                           placeholder="Escribe tu contraseña" autocomplete="current-password" required>
                </div>

                <% if (request.getAttribute("error") != null) { %>
                    <p class="error"><%= Html.esc(request.getAttribute("error")) %></p>
                <% } %>

                <input type="submit" id="btnIngresar" name="btnIngresar" value="Ingresar">
            </form>

            <p style="text-align: center; margin-top: 15px;">
                ¿No tienes cuenta? <a href="${pageContext.request.contextPath}/UsuarioServlet">Crea una aquí</a>
            </p>
        </div>
    </body>
</html>
