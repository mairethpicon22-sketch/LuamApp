package controlador;

import java.io.IOException;
import java.util.List;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import modelo.CategoriaDAO;
import modelo.CategoriaVO;
import modelo.UsuarioVO;

@WebServlet(name = "CategoriaServlet", urlPatterns = {"/CategoriaServlet"})
public class CategoriaServlet extends HttpServlet {

    private final CategoriaDAO dao = new CategoriaDAO();

    // Devuelve el usuario que inició sesión, o null si no hay sesión
    private UsuarioVO usuarioSesion(HttpServletRequest request) {
        HttpSession s = request.getSession(false);
        if (s == null) {
            return null;
        }
        return (UsuarioVO) s.getAttribute("usuario");
    }

    // Muestra la lista de categorías.
    // Si la URL trae ?editar=ID, además carga esa categoría en el formulario.
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        UsuarioVO user = usuarioSesion(request);
        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/index.jsp");
            return;
        }

        // Si el doPost dejó un mensaje guardado, lo pasamos a la página y lo borramos
        HttpSession s = request.getSession();
        Object mensaje = s.getAttribute("mensaje");
        if (mensaje != null) {
            request.setAttribute("mensaje", mensaje);
            s.removeAttribute("mensaje");
        }

        // ¿Se pidió editar una categoría?
        String editar = request.getParameter("editar");
        if (editar != null) {
            try {
                CategoriaVO cat = dao.obtener(Integer.parseInt(editar), user.getIdUsuario());
                if (cat != null) {
                    request.setAttribute("categoriaEditar", cat);
                } else {
                    request.setAttribute("mensaje", "La categoría que intentas editar no existe.");
                }
            } catch (NumberFormatException e) {
                request.setAttribute("mensaje", "Categoría no válida.");
            }
        }

        List<CategoriaVO> lista = dao.listar(user.getIdUsuario());
        request.setAttribute("categorias", lista);

        request.getRequestDispatcher("/categorias/categoria.jsp").forward(request, response);
    }

    // Recibe los formularios de guardar, actualizar y eliminar
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");

        UsuarioVO user = usuarioSesion(request);
        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/index.jsp");
            return;
        }

        String mensaje;
        String destino = "/CategoriaServlet";   // a dónde volvemos al terminar
        String accion = request.getParameter("accion");

        if ("guardar".equals(accion)) {
            String nombre = limpiar(request.getParameter("nombre"));
            String tipo = limpiar(request.getParameter("tipo"));
            String icono = limpiar(request.getParameter("icono"));

            String error = validar(nombre, tipo, icono);
            if (error != null) {
                mensaje = error;
            } else {
                CategoriaVO c = new CategoriaVO();
                c.setNombre(nombre);
                c.setTipo(tipo);
                c.setIcono(icono.isEmpty() ? null : icono);
                c.setIdUsuario(user.getIdUsuario());
                mensaje = dao.insertar(c)
                        ? "Categoría agregada."
                        : "No se pudo guardar la categoría. Revisa el Output de NetBeans.";
            }

        } else if ("actualizar".equals(accion)) {
            try {
                int id = Integer.parseInt(request.getParameter("id"));
                String nombre = limpiar(request.getParameter("nombre"));
                String tipo = limpiar(request.getParameter("tipo"));
                String icono = limpiar(request.getParameter("icono"));

                String error = validar(nombre, tipo, icono);
                if (error != null) {
                    mensaje = error;
                    destino = "/CategoriaServlet?editar=" + id;   // se queda en modo edición
                } else {
                    CategoriaVO c = new CategoriaVO();
                    c.setIdCategorias(id);
                    c.setNombre(nombre);
                    c.setTipo(tipo);
                    c.setIcono(icono.isEmpty() ? null : icono);
                    c.setIdUsuario(user.getIdUsuario());
                    mensaje = dao.actualizar(c)
                            ? "Categoría actualizada."
                            : "No se pudo actualizar la categoría. Revisa el Output de NetBeans.";
                }
            } catch (NumberFormatException e) {
                mensaje = "Categoría no válida.";
            }

        } else if ("eliminar".equals(accion)) {
            try {
                int id = Integer.parseInt(request.getParameter("id"));
                mensaje = dao.eliminar(id, user.getIdUsuario())
                        ? "Categoría eliminada."
                        : "No se pudo eliminar. Si la categoría ya tiene transacciones, primero borra esas transacciones.";
            } catch (NumberFormatException e) {
                mensaje = "Categoría no válida.";
            }

        } else {
            mensaje = "Acción no reconocida.";
        }

        // Guardamos el mensaje en la sesión para mostrarlo después de redirigir
        request.getSession().setAttribute("mensaje", mensaje);
        response.sendRedirect(request.getContextPath() + destino);
    }

    // Revisa los datos del formulario. Devuelve el texto del error, o null si todo está bien.
    private String validar(String nombre, String tipo, String icono) {
        if (nombre.isEmpty() || nombre.length() > 45) {
            return "El nombre es obligatorio y debe tener máximo 45 caracteres.";
        }
        if (!"Ingreso".equals(tipo) && !"Gasto".equals(tipo)) {
            return "El tipo debe ser Ingreso o Gasto.";
        }
        if (icono.length() > 20) {
            return "El icono es demasiado largo (máximo 20 caracteres).";
        }
        return null;
    }

    // Quita espacios al inicio y al final; si viene null, devuelve ""
    private String limpiar(String texto) {
        return texto == null ? "" : texto.trim();
    }
}
