<%--
    Document   : MenuPrincipal
    Created on : 7/12/2026, 10:27:33 a. m.
    Author     : LenovoV14G4-AMN
--%>
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.List, java.math.BigDecimal, java.time.YearMonth"%>
<%@page import="modelo.UsuarioVO, modelo.TransaccionVO, recursos.Html, recursos.Formato"%>
<%
    String ctx = request.getContextPath();

    // ===== Protección: solo entra quien inició sesión =====
    UsuarioVO user = (UsuarioVO) session.getAttribute("usuario");
    if (user == null) {
        response.sendRedirect(ctx + "/index.jsp");
        return;
    }

    // Los datos del resumen los prepara MenuServlet.
    // Si se abrió MenuPrincipal.jsp directamente, pasamos primero por el servlet.
    List<TransaccionVO> recientes = (List<TransaccionVO>) request.getAttribute("recientes");
    if (recientes == null) {
        response.sendRedirect(ctx + "/MenuServlet");
        return;
    }

    YearMonth mes = (YearMonth) request.getAttribute("mes");
    BigDecimal totalIngresos = (BigDecimal) request.getAttribute("totalIngresos");
    BigDecimal totalGastos = (BigDecimal) request.getAttribute("totalGastos");
    BigDecimal balance = (BigDecimal) request.getAttribute("balance");
    boolean balanceNegativo = balance.compareTo(BigDecimal.ZERO) < 0;
%>
<!DOCTYPE html>
<html lang="es">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1.0">
  <title>LuamApp - Menú principal</title>

  <link href="https://fonts.googleapis.com/css2?family=Poppins:wght@400;600;800&display=swap" rel="stylesheet">
  <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/materialize/1.0.0/css/materialize.min.css">
  <link rel="stylesheet" href="<%= ctx %>/css/estilos.css">
</head>

<body>

  <%-- Menú de arriba: es el mismo en todas las páginas (WEB-INF/menu.jspf) --%>
  <%@ include file="/WEB-INF/menu.jspf" %>

  <div class="container">

    <h4 class="center">Resumen mensual</h4>
    <p class="center" style="margin-top: -10px;"><%= Formato.mes(mes) %></p>

    <div class="row">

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
          <p style="<%= balanceNegativo ? "color: #c62828;" : "" %>"><%= Formato.dinero(balance) %></p>
        </div>
      </div>

    </div>

    <div class="center">
      <a class="btn-large ingreso-btn" href="<%= ctx %>/TransaccionServlet?tipo=Ingreso">Agregar ingreso</a>
      <a class="btn-large gasto-btn" href="<%= ctx %>/TransaccionServlet?tipo=Gasto">Agregar gasto</a>
      <a class="btn-large ingreso-btn" href="<%= ctx %>/CategoriaServlet">Ver categorías</a>
      <a class="btn-large ingreso-btn" href="<%= ctx %>/GraficoServlet">Ver gráficos</a>
    </div>

    <br>

    <h5>Movimientos recientes</h5>

    <ul class="collection">
      <% if (recientes.isEmpty()) { %>
        <li class="collection-item">
          Aún no tienes movimientos. Usa "Agregar ingreso" o "Agregar gasto".
        </li>
      <% } %>
      <% for (TransaccionVO t : recientes) {
             boolean esIngreso = "Ingreso".equals(t.getTipo());
      %>
        <li class="collection-item">
          <%= Html.esc(t.getIconoCategoria()) %>
          <b><%= Html.esc(t.getNombreCategoria()) %></b>
          <% if (t.getDescripcion() != null) { %>
            — <%= Html.esc(t.getDescripcion()) %>
          <% } %>
          <span class="secondary-content"
                style="font-weight: 600; color: <%= esIngreso ? "#2e7d32" : "#c62828" %>;">
            <%= esIngreso ? "+" : "−" %> <%= Formato.dinero(t.getMonto()) %>
            <span style="color: #777; font-weight: 400; margin-left: 10px;"><%= t.getFecha() %></span>
          </span>
        </li>
      <% } %>
    </ul>

    <% if (!recientes.isEmpty()) { %>
      <a href="<%= ctx %>/TransaccionServlet">Ver todas las transacciones →</a>
    <% } %>

  </div>

  <script src="https://cdnjs.cloudflare.com/ajax/libs/materialize/1.0.0/js/materialize.min.js"></script>

</body>
</html>
