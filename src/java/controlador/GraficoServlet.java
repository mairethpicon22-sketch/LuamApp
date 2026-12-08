package controlador;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import modelo.TransaccionDAO;
import modelo.UsuarioVO;
import recursos.Json;

/**
 * Prepara los datos de los dos gráficos y se los entrega a graficos/graficos.jsp:
 *   1) Torta: gastos por categoría del mes elegido.
 *   2) Barras: ingresos contra gastos de los últimos 6 meses (terminando en el mes elegido).
 * Parámetro opcional en la URL:  ?mes=2026-12
 */
@WebServlet(name = "GraficoServlet", urlPatterns = {"/GraficoServlet"})
public class GraficoServlet extends HttpServlet {

    private static final int MESES_BARRAS = 6;
    private static final DateTimeFormatter MES_CORTO =
            DateTimeFormatter.ofPattern("MMM yyyy", Locale.forLanguageTag("es-CO"));   // "dic 2026"

    private final TransaccionDAO dao = new TransaccionDAO();

    // Lee "?mes=2026-12". Si no viene o está mal escrito, usa el mes actual.
    private YearMonth leerMes(String texto) {
        if (texto == null || texto.isBlank()) {
            return YearMonth.now();
        }
        try {
            return YearMonth.parse(texto);
        } catch (DateTimeParseException e) {
            return YearMonth.now();
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Solo entra quien inició sesión
        HttpSession s = request.getSession(false);
        UsuarioVO user = (s == null) ? null : (UsuarioVO) s.getAttribute("usuario");
        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/index.jsp");
            return;
        }
        int idUsuario = user.getIdUsuario();
        YearMonth mes = leerMes(request.getParameter("mes"));

        // ===== Gráfico 1: torta de gastos por categoría =====
        Map<String, BigDecimal> porCategoria =
                dao.gastosPorCategoria(idUsuario, mes.getYear(), mes.getMonthValue());

        BigDecimal totalGastosMes = BigDecimal.ZERO;
        for (BigDecimal valor : porCategoria.values()) {
            totalGastosMes = totalGastosMes.add(valor);
        }

        // ===== Gráfico 2: barras de ingresos contra gastos =====
        YearMonth desde = mes.minusMonths(MESES_BARRAS - 1);   // 6 meses contando el elegido
        Map<YearMonth, BigDecimal> ingresos = dao.totalesPorMes(idUsuario, desde, mes, "Ingreso");
        Map<YearMonth, BigDecimal> gastos   = dao.totalesPorMes(idUsuario, desde, mes, "Gasto");

        List<String> etiquetasMeses = new ArrayList<>();
        for (YearMonth m : ingresos.keySet()) {
            etiquetasMeses.add(m.format(MES_CORTO));
        }

        // ===== Se envía todo al JSP =====
        // Los arreglos ya van convertidos a formato JavaScript con la clase Json.
        request.setAttribute("mes", mes);
        request.setAttribute("hayGastos", !porCategoria.isEmpty());
        request.setAttribute("totalGastosMes", totalGastosMes);
        request.setAttribute("tortaEtiquetas", Json.textos(porCategoria.keySet()));
        request.setAttribute("tortaValores", Json.numeros(porCategoria.values()));
        request.setAttribute("barrasEtiquetas", Json.textos(etiquetasMeses));
        request.setAttribute("barrasIngresos", Json.numeros(ingresos.values()));
        request.setAttribute("barrasGastos", Json.numeros(gastos.values()));

        request.getRequestDispatcher("/graficos/graficos.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doGet(request, response);
    }
}
