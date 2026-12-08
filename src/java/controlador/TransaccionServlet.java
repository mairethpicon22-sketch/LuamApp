package controlador;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.Date;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.List;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import modelo.CategoriaDAO;
import modelo.CategoriaVO;
import modelo.TransaccionDAO;
import modelo.TransaccionVO;
import modelo.UsuarioVO;

@WebServlet(name = "TransaccionServlet", urlPatterns = {"/TransaccionServlet"})
public class TransaccionServlet extends HttpServlet {

    private final TransaccionDAO dao = new TransaccionDAO();
    private final CategoriaDAO categoriaDao = new CategoriaDAO();

    // Monto máximo que cabe en la columna Monto (DECIMAL de 10 dígitos)
    private static final BigDecimal MONTO_MAXIMO = new BigDecimal("9999999999");

    // Devuelve el usuario que inició sesión, o null si no hay sesión
    private UsuarioVO usuarioSesion(HttpServletRequest request) {
        HttpSession s = request.getSession(false);
        if (s == null) {
            return null;
        }
        return (UsuarioVO) s.getAttribute("usuario");
    }

    // Lee el mes de la URL (formato 2026-12). Si no viene o está mal, usa el mes actual.
    private YearMonth leerMes(String texto) {
        if (texto == null || texto.isEmpty()) {
            return YearMonth.now();
        }
        try {
            return YearMonth.parse(texto);
        } catch (DateTimeParseException e) {
            return YearMonth.now();
        }
    }

    // ===================== MOSTRAR LA PÁGINA =====================
    // Parámetros opcionales en la URL:
    //   ?mes=2026-12       -> qué mes mostrar
    //   ?editar=ID         -> carga esa transacción en el formulario
    //   ?tipo=Ingreso|Gasto -> el formulario muestra solo categorías de ese tipo
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        UsuarioVO user = usuarioSesion(request);
        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/index.jsp");
            return;
        }
        int idUsuario = user.getIdUsuario();

        // Mensaje que dejó el doPost (si hay)
        HttpSession s = request.getSession();
        Object mensaje = s.getAttribute("mensaje");
        if (mensaje != null) {
            request.setAttribute("mensaje", mensaje);
            s.removeAttribute("mensaje");
        }

        // ¿Se pidió editar una transacción?
        String editar = request.getParameter("editar");
        if (editar != null) {
            try {
                TransaccionVO t = dao.obtener(Integer.parseInt(editar), idUsuario);
                if (t != null) {
                    request.setAttribute("transaccionEditar", t);
                } else {
                    request.setAttribute("mensaje", "La transacción que intentas editar no existe.");
                }
            } catch (NumberFormatException e) {
                request.setAttribute("mensaje", "Transacción no válida.");
            }
        }

        // ¿Viene desde el botón "Agregar ingreso" o "Agregar gasto" del menú?
        String tipo = request.getParameter("tipo");
        if ("Ingreso".equals(tipo) || "Gasto".equals(tipo)) {
            request.setAttribute("tipoNuevo", tipo);
        }

        // Mes a mostrar y sus transacciones
        YearMonth mes = leerMes(request.getParameter("mes"));
        List<TransaccionVO> lista = dao.listarPorMes(idUsuario, mes.getYear(), mes.getMonthValue());

        // Totales del mes: se suman recorriendo la lista
        BigDecimal totalIngresos = BigDecimal.ZERO;
        BigDecimal totalGastos = BigDecimal.ZERO;
        for (TransaccionVO t : lista) {
            if ("Ingreso".equals(t.getTipo())) {
                totalIngresos = totalIngresos.add(t.getMonto());
            } else {
                totalGastos = totalGastos.add(t.getMonto());
            }
        }

        request.setAttribute("transacciones", lista);
        request.setAttribute("categorias", categoriaDao.listar(idUsuario));
        request.setAttribute("mes", mes);
        request.setAttribute("totalIngresos", totalIngresos);
        request.setAttribute("totalGastos", totalGastos);
        request.setAttribute("balance", totalIngresos.subtract(totalGastos));

        request.getRequestDispatcher("/transacciones/transaccion.jsp").forward(request, response);
    }

    // ===================== GUARDAR / ACTUALIZAR / ELIMINAR =====================
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");

        UsuarioVO user = usuarioSesion(request);
        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/index.jsp");
            return;
        }
        int idUsuario = user.getIdUsuario();

        String accion = request.getParameter("accion");
        // Mes que estaba viendo (se valida para no meter texto raro en la URL)
        String mesVolver = leerMes(request.getParameter("mes")).toString();
        String mensaje;
        String destino = "/TransaccionServlet?mes=" + mesVolver;

        if ("guardar".equals(accion) || "actualizar".equals(accion)) {
            boolean esNueva = "guardar".equals(accion);
            TransaccionVO t = new TransaccionVO();
            String error = llenarDesdeFormulario(request, t, idUsuario);

            if (error != null) {
                mensaje = error;
                if (!esNueva) {
                    destino = "/TransaccionServlet?mes=" + mesVolver
                            + "&editar=" + request.getParameter("id");
                }
            } else if (esNueva) {
                mensaje = dao.insertar(t)
                        ? "Transacción guardada."
                        : "No se pudo guardar la transacción. Revisa el Output de NetBeans.";
                // Volvemos al mes de la transacción, para que el usuario la vea en la lista
                destino = "/TransaccionServlet?mes=" + YearMonth.from(t.getFecha().toLocalDate());
            } else {
                mensaje = dao.actualizar(t)
                        ? "Transacción actualizada."
                        : "No se pudo actualizar la transacción. Revisa el Output de NetBeans.";
                destino = "/TransaccionServlet?mes=" + YearMonth.from(t.getFecha().toLocalDate());
            }

        } else if ("eliminar".equals(accion)) {
            try {
                int id = Integer.parseInt(request.getParameter("id"));
                mensaje = dao.eliminar(id, idUsuario)
                        ? "Transacción eliminada."
                        : "No se pudo eliminar la transacción.";
            } catch (NumberFormatException e) {
                mensaje = "Transacción no válida.";
            }

        } else {
            mensaje = "Acción no reconocida.";
        }

        request.getSession().setAttribute("mensaje", mensaje);
        response.sendRedirect(request.getContextPath() + destino);
    }

    // Lee y valida los campos del formulario y llena el objeto t.
    // Devuelve el texto del error, o null si todo está bien.
    private String llenarDesdeFormulario(HttpServletRequest request, TransaccionVO t, int idUsuario) {

        // 1. Id (solo cuando se actualiza)
        String textoId = request.getParameter("id");
        if (textoId != null) {
            try {
                t.setIdTransacciones(Integer.parseInt(textoId));
            } catch (NumberFormatException e) {
                return "Transacción no válida.";
            }
        }

        // 2. Categoría: debe existir y ser de este usuario. De ella sale el Tipo.
        CategoriaVO categoria;
        try {
            int idCategoria = Integer.parseInt(request.getParameter("idCategoria"));
            categoria = categoriaDao.obtener(idCategoria, idUsuario);
        } catch (NumberFormatException e) {
            categoria = null;
        }
        if (categoria == null) {
            return "Elige una categoría válida.";
        }
        if (!"Ingreso".equals(categoria.getTipo()) && !"Gasto".equals(categoria.getTipo())) {
            return "La categoría elegida no es Ingreso ni Gasto. Edítala primero en Categorías.";
        }

        // 3. Monto: número mayor que cero
        BigDecimal monto;
        try {
            monto = new BigDecimal(limpiar(request.getParameter("monto")));
        } catch (NumberFormatException e) {
            return "Escribe un monto válido (solo números).";
        }
        if (monto.compareTo(BigDecimal.ZERO) <= 0) {
            return "El monto debe ser mayor que cero.";
        }
        if (monto.compareTo(MONTO_MAXIMO) > 0) {
            return "El monto es demasiado grande.";
        }

        // 4. Fecha (formato 2026-12-07, el que envía el campo de fecha del navegador)
        Date fecha;
        try {
            fecha = Date.valueOf(limpiar(request.getParameter("fecha")));
        } catch (IllegalArgumentException e) {
            return "Elige una fecha válida.";
        }

        // 5. Descripción (opcional)
        String descripcion = limpiar(request.getParameter("descripcion"));
        if (descripcion.length() > 100) {
            return "La descripción debe tener máximo 100 caracteres.";
        }

        t.setIdCategoria(categoria.getIdCategorias());
        t.setTipo(categoria.getTipo());          // el tipo se copia de la categoría
        t.setMonto(monto);
        t.setFecha(fecha);
        t.setDescripcion(descripcion.isEmpty() ? null : descripcion);
        t.setIdUsuario(idUsuario);
        return null;
    }

    // Quita espacios al inicio y al final; si viene null, devuelve ""
    private String limpiar(String texto) {
        return texto == null ? "" : texto.trim();
    }
}
