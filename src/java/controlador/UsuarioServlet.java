package controlador;

import java.io.IOException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import modelo.UsuarioDAO;

/**
 * Maneja las cuentas de usuario:
 *   GET                    -> muestra el formulario de registro (usuario/registro.jsp)
 *   POST accion=registrar  -> crea la cuenta nueva
 *   POST accion=salir      -> cierra la sesión
 */
@WebServlet(name = "UsuarioServlet", urlPatterns = {"/UsuarioServlet"})
public class UsuarioServlet extends HttpServlet {

    private final UsuarioDAO dao = new UsuarioDAO();

    // ===================== MOSTRAR EL REGISTRO =====================
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // Si ya inició sesión, no tiene sentido registrarse: va al menú
        HttpSession s = request.getSession(false);
        if (s != null && s.getAttribute("usuario") != null) {
            response.sendRedirect(request.getContextPath() + "/MenuServlet");
            return;
        }
        request.getRequestDispatcher("/usuario/registro.jsp").forward(request, response);
    }

    // ===================== REGISTRAR / CERRAR SESIÓN =====================
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String accion = request.getParameter("accion");

        if ("salir".equals(accion)) {
            cerrarSesion(request, response);
        } else if ("registrar".equals(accion)) {
            registrar(request, response);
        } else {
            response.sendRedirect(request.getContextPath() + "/index.jsp");
        }
    }

    private void cerrarSesion(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        // invalidate() borra la sesión completa: el usuario y cualquier otro dato
        HttpSession s = request.getSession(false);
        if (s != null) {
            s.invalidate();
        }
        // Sesión nueva y vacía, solo para llevar el aviso hasta el login
        request.getSession(true).setAttribute("aviso", "Cerraste sesión. ¡Hasta pronto!");
        response.sendRedirect(request.getContextPath() + "/index.jsp");
    }

    private void registrar(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String nombre    = limpiar(request.getParameter("txtUsuario"));
        String correo    = limpiar(request.getParameter("txtCorreo")).toLowerCase();
        String clave     = valor(request.getParameter("txtPassword"));     // la clave NO se recorta
        String confirmar = valor(request.getParameter("txtConfirmar"));

        String error = validar(nombre, correo, clave, confirmar);

        if (error == null && dao.existeNombre(nombre)) {
            error = "Ese nombre de usuario ya está en uso. Elige otro.";
        }
        if (error == null && dao.existeCorreo(correo)) {
            error = "Ya hay una cuenta registrada con ese correo.";
        }
        if (error == null && !dao.registrar(nombre, correo, clave)) {
            error = "No se pudo crear la cuenta. Revisa el Output de NetBeans.";
        }

        if (error != null) {
            // Vuelve al formulario con el mensaje. El JSP rellena usuario y correo
            // con lo que la persona escribió (las contraseñas no se devuelven).
            request.setAttribute("error", error);
            request.getRequestDispatcher("/usuario/registro.jsp").forward(request, response);
            return;
        }

        // Todo bien: al login con un aviso (redirect para que F5 no registre dos veces)
        request.getSession(true).setAttribute("aviso", "Cuenta creada. Ya puedes iniciar sesión.");
        response.sendRedirect(request.getContextPath() + "/index.jsp?txtUsuario="
                + java.net.URLEncoder.encode(nombre, "UTF-8"));
    }

    // Revisa los datos del formulario. Devuelve el texto del error, o null si todo está bien.
    // Los tamaños máximos son los de las columnas de la tabla usuario.
    private String validar(String nombre, String correo, String clave, String confirmar) {
        if (nombre.length() < 3 || nombre.length() > 35) {
            return "El nombre de usuario debe tener entre 3 y 35 caracteres.";
        }
        if (correo.length() > 45 || !correo.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
            return "Escribe un correo válido (máximo 45 caracteres).";
        }
        if (clave.length() < 8 || clave.length() > 100) {
            return "La contraseña debe tener entre 8 y 100 caracteres.";
        }
        if (!clave.equals(confirmar)) {
            return "Las dos contraseñas no coinciden.";
        }
        return null;
    }

    // Quita espacios al inicio y al final; si viene null, devuelve ""
    private String limpiar(String texto) {
        return texto == null ? "" : texto.trim();
    }

    // Igual que limpiar, pero sin quitar espacios (para contraseñas)
    private String valor(String texto) {
        return texto == null ? "" : texto;
    }
}