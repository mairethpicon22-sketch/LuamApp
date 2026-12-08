package controlador;

import java.io.IOException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import modelo.UsuarioDAO;
import modelo.UsuarioVO;

@WebServlet(name = "ValidarAcceso", urlPatterns = {"/ValidarAcceso"})
public class ValidarAcceso extends HttpServlet {

    // Se ejecuta cuando el formulario envía los datos
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String usuario = request.getParameter("txtUsuario");
        String clave = request.getParameter("txtPassword");

        UsuarioVO user = null;
        if (usuario != null && clave != null && !usuario.trim().isEmpty()) {
            UsuarioDAO dao = new UsuarioDAO();
            user = dao.obtenerUsuario(usuario.trim(), clave);
        }

        if (user != null) {
            // 1. Si había una sesión vieja, se descarta y se crea una nueva (más seguro)
            HttpSession vieja = request.getSession(false);
            if (vieja != null) {
                vieja.invalidate();
            }
            HttpSession sesion = request.getSession(true);

            // 2. No guardamos la contraseña en la sesión: no se necesita
            user.setContrasena(null);
            sesion.setAttribute("usuario", user);

            response.sendRedirect(request.getContextPath() + "/MenuPrincipal.jsp");
        } else {
            // No existe: vuelve al login con un mensaje
            request.setAttribute("error", "Usuario o contraseña incorrectos");
            request.getRequestDispatcher("/index.jsp").forward(request, response);
        }
    }

    // Si alguien entra a /ValidarAcceso escribiendo la dirección, lo mandamos al login
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.sendRedirect(request.getContextPath() + "/index.jsp");
    }
}
