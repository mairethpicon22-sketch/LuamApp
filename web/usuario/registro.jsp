<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="recursos.Html"%>
<%
    String ctx = request.getContextPath();

    // Si el registro falló, recuperamos lo que escribió para no hacerlo escribir de nuevo
    String usuarioEscrito = request.getParameter("txtUsuario");
    String correoEscrito  = request.getParameter("txtCorreo");
    Object error = request.getAttribute("error");
%>
<!DOCTYPE html>
<html lang="es">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <title>LuamApp - Crear cuenta</title>
        <link href="https://fonts.googleapis.com/css2?family=Poppins:wght@400;600;800&display=swap" rel="stylesheet">
        <%-- Usa el mismo estilo del login para que se vean iguales --%>
        <link rel="stylesheet" type="text/css" href="<%= ctx %>/css/EstiloIndex.css">
    </head>
    <body>
        <div class="contenedor">
            <h2>LuamApp</h2>
            <p class="subtitulo">Crear cuenta</p>

            <form id="frmRegistro" action="<%= ctx %>/UsuarioServlet" method="POST">
                <input type="hidden" name="accion" value="registrar">

                <div class="campo">
                    <label for="txtUsuario">Usuario</label>
                    <input type="text" id="txtUsuario" name="txtUsuario"
                           value="<%= Html.esc(usuarioEscrito) %>"
                           minlength="3" maxlength="35" autocomplete="username"
                           placeholder="Con este nombre iniciarás sesión" required>
                </div>
                <div class="campo">
                    <label for="txtCorreo">Correo</label>
                    <input type="email" id="txtCorreo" name="txtCorreo"
                           value="<%= Html.esc(correoEscrito) %>"
                           maxlength="45" autocomplete="email"
                           placeholder="tucorreo@ejemplo.com" required>
                </div>
                <div class="campo">
                    <label for="txtPassword">Contraseña</label>
                    <input type="password" id="txtPassword" name="txtPassword"
                           minlength="8" maxlength="100" autocomplete="new-password"
                           placeholder="Mínimo 8 caracteres" required>
                </div>
                <div class="campo">
                    <label for="txtConfirmar">Repite la contraseña</label>
                    <input type="password" id="txtConfirmar" name="txtConfirmar"
                           minlength="8" maxlength="100" autocomplete="new-password"
                           placeholder="Escríbela otra vez" required>
                </div>

                <% if (error != null) { %>
                    <p class="error"><%= Html.esc(error) %></p>
                <% } %>

                <%-- id="btnIngresar" para que tome el mismo estilo del botón del login --%>
                <input type="submit" id="btnIngresar" value="Crear cuenta">
            </form>

            <p style="text-align: center; margin-top: 15px;">
                ¿Ya tienes cuenta? <a href="<%= ctx %>/index.jsp">Inicia sesión</a>
            </p>
        </div>
    </body>
</html>
