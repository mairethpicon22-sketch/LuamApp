package controlador;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import modelo.TransaccionDAO;
import modelo.TransaccionVO;
import modelo.UsuarioVO;

/**
 * Prepara los datos del menú principal (resumen del mes actual y
 * movimientos recientes) y se los entrega a MenuPrincipal.jsp.
 */
@WebServlet(name = "MenuServlet", urlPatterns = {"/MenuServlet"})
public class MenuServlet extends HttpServlet {

    private final TransaccionDAO dao = new TransaccionDAO();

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

        // Totales del mes actual (los calcula MySQL con SUM)
        YearMonth mes = YearMonth.now();
        BigDecimal ingresos = dao.totalDelMes(idUsuario, mes.getYear(), mes.getMonthValue(), "Ingreso");
        BigDecimal gastos   = dao.totalDelMes(idUsuario, mes.getYear(), mes.getMonthValue(), "Gasto");

        // Últimos 5 movimientos (de cualquier mes)
        List<TransaccionVO> recientes = dao.listarRecientes(idUsuario, 5);

        request.setAttribute("mes", mes);
        request.setAttribute("totalIngresos", ingresos);
        request.setAttribute("totalGastos", gastos);
        request.setAttribute("balance", ingresos.subtract(gastos));
        request.setAttribute("recientes", recientes);

        request.getRequestDispatcher("/MenuPrincipal.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doGet(request, response);
    }
}

