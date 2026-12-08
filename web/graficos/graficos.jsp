<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.math.BigDecimal, java.time.YearMonth"%>
<%@page import="modelo.UsuarioVO, recursos.Html, recursos.Formato"%>
<%
    String ctx = request.getContextPath();

    // ===== Protección: solo entra quien inició sesión =====
    UsuarioVO user = (UsuarioVO) session.getAttribute("usuario");
    if (user == null) {
        response.sendRedirect(ctx + "/index.jsp");
        return;
    }

    // Esta página siempre debe abrirse a través de GraficoServlet (que trae los datos)
    YearMonth mes = (YearMonth) request.getAttribute("mes");
    if (mes == null) {
        response.sendRedirect(ctx + "/GraficoServlet");
        return;
    }

    boolean hayGastos = (Boolean) request.getAttribute("hayGastos");
    BigDecimal totalGastosMes = (BigDecimal) request.getAttribute("totalGastosMes");

    // Arreglos ya convertidos a JavaScript por la clase Json (ej: ["Comida","Arriendo"] y [250000, 900000])
    String tortaEtiquetas  = (String) request.getAttribute("tortaEtiquetas");
    String tortaValores    = (String) request.getAttribute("tortaValores");
    String barrasEtiquetas = (String) request.getAttribute("barrasEtiquetas");
    String barrasIngresos  = (String) request.getAttribute("barrasIngresos");
    String barrasGastos    = (String) request.getAttribute("barrasGastos");
%>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>LuamApp - Gráficos</title>
    <link href="https://fonts.googleapis.com/css2?family=Poppins:wght@400;600;800&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/materialize/1.0.0/css/materialize.min.css">
    <link rel="stylesheet" href="<%= ctx %>/css/estilos.css">
    <style>
        /* Caja blanca de cada gráfico; la altura fija evita que el gráfico crezca sin control */
        .caja-grafico { background: #fff; border-radius: 12px; padding: 15px 20px 25px;
                        box-shadow: 0 2px 8px rgba(0,0,0,0.12); margin-bottom: 25px; }
        .lienzo { position: relative; height: 320px; }
    </style>
</head>
<body>

    <%-- Menú de arriba: es el mismo en todas las páginas (WEB-INF/menu.jspf) --%>
    <%@ include file="/WEB-INF/menu.jspf" %>

    <div class="container">

        <h4>Gráficos</h4>

        <!-- ===== Selector de mes (igual que en Transacciones) ===== -->
        <div class="center">
            <a href="<%= ctx %>/GraficoServlet?mes=<%= mes.minusMonths(1) %>" class="btn-flat">← Anterior</a>
            <b style="font-size: 1.3rem; margin: 0 10px;"><%= Formato.mes(mes) %></b>
            <a href="<%= ctx %>/GraficoServlet?mes=<%= mes.plusMonths(1) %>" class="btn-flat">Siguiente →</a>
        </div>
        <br>

        <div class="row">

            <!-- ===== Gráfico 1: torta de gastos por categoría ===== -->
            <div class="col s12 l6">
                <div class="caja-grafico">
                    <h5>Gastos por categoría</h5>
                    <p style="color: #777; margin-top: -5px;">
                        Total del mes: <b style="color: #c62828;"><%= Formato.dinero(totalGastosMes) %></b>
                    </p>
                    <% if (hayGastos) { %>
                        <div class="lienzo"><canvas id="graficoTorta"></canvas></div>
                    <% } else { %>
                        <p class="center" style="padding: 60px 0; color: #777;">
                            No hay gastos registrados en <%= Formato.mes(mes) %>.
                        </p>
                    <% } %>
                </div>
            </div>

            <!-- ===== Gráfico 2: barras de ingresos contra gastos ===== -->
            <div class="col s12 l6">
                <div class="caja-grafico">
                    <h5>Ingresos vs. gastos</h5>
                    <p style="color: #777; margin-top: -5px;">Últimos 6 meses</p>
                    <div class="lienzo"><canvas id="graficoBarras"></canvas></div>
                </div>
            </div>

        </div>

        <a href="<%= ctx %>/MenuServlet">← Volver al menú</a>
        <br><br>
    </div>

    <!-- Chart.js: la librería que dibuja los gráficos (se carga desde internet, como Materialize) -->
    <script src="https://cdnjs.cloudflare.com/ajax/libs/Chart.js/4.4.1/chart.umd.js"></script>

    <script>
        // ===== Datos que envió GraficoServlet =====
        const tortaEtiquetas  = <%= tortaEtiquetas %>;
        const tortaValores    = <%= tortaValores %>;
        const barrasEtiquetas = <%= barrasEtiquetas %>;
        const barrasIngresos  = <%= barrasIngresos %>;
        const barrasGastos    = <%= barrasGastos %>;

        // Muestra los números como dinero colombiano: 250000 -> $ 250.000
        const pesos = new Intl.NumberFormat('es-CO', {
            style: 'currency', currency: 'COP', maximumFractionDigits: 0
        });

        // Letra Poppins en todos los gráficos, igual que el resto de la app
        Chart.defaults.font.family = 'Poppins, sans-serif';

        // Colores para las porciones de la torta (se repiten si hay más de 10 categorías)
        const colores = ['#7e57c2', '#ef5350', '#26a69a', '#ffa726', '#42a5f5',
                         '#ec407a', '#9ccc65', '#8d6e63', '#5c6bc0', '#78909c'];

        // ===== Gráfico 1: torta (tipo "doughnut", una torta con hueco) =====
        const lienzoTorta = document.getElementById('graficoTorta');
        if (lienzoTorta) {   // solo existe si hay gastos en el mes
            new Chart(lienzoTorta, {
                type: 'doughnut',
                data: {
                    labels: tortaEtiquetas,
                    datasets: [{
                        data: tortaValores,
                        backgroundColor: tortaEtiquetas.map((_, i) => colores[i % colores.length]),
                        borderColor: '#fff',
                        borderWidth: 2
                    }]
                },
                options: {
                    maintainAspectRatio: false,
                    plugins: {
                        legend: { position: 'right' },
                        tooltip: {
                            callbacks: {
                                // Al pasar el mouse: "Comida: $ 250.000 (35%)"
                                label: function (ctx) {
                                    const total = ctx.dataset.data.reduce((a, b) => a + b, 0);
                                    const porcentaje = Math.round(ctx.parsed * 100 / total);
                                    return ' ' + ctx.label + ': ' + pesos.format(ctx.parsed) + ' (' + porcentaje + '%)';
                                }
                            }
                        }
                    }
                }
            });
        }

        // ===== Gráfico 2: barras =====
        new Chart(document.getElementById('graficoBarras'), {
            type: 'bar',
            data: {
                labels: barrasEtiquetas,
                datasets: [
                    { label: 'Ingresos', data: barrasIngresos, backgroundColor: '#2e7d32', borderRadius: 4 },
                    { label: 'Gastos',   data: barrasGastos,   backgroundColor: '#c62828', borderRadius: 4 }
                ]
            },
            options: {
                maintainAspectRatio: false,
                scales: {
                    y: {
                        beginAtZero: true,
                        ticks: { callback: valor => pesos.format(valor) }   // eje en pesos
                    }
                },
                plugins: {
                    legend: { position: 'bottom' },
                    tooltip: {
                        callbacks: {
                            label: ctx => ' ' + ctx.dataset.label + ': ' + pesos.format(ctx.parsed.y)
                        }
                    }
                }
            }
        });
    </script>

</body>
</html>
