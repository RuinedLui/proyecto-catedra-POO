package Controlador;

import Beans.Usuario;
import Modelo.UsuarioDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;

@WebServlet("/LoginServlet")
public class LoginServlet extends HttpServlet {

    private final UsuarioDAO dao = new UsuarioDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        HttpSession sesion = req.getSession(false);
        Usuario actual = sesion == null ? null : (Usuario) sesion.getAttribute("usuario");
        if (actual != null) {
            res.sendRedirect(req.getContextPath() + destino(actual));
            return;
        }
        res.setHeader("Cache-Control", "no-store");
        req.getRequestDispatcher("/login.jsp").forward(req, res);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        res.setHeader("Cache-Control", "no-store");

        String nombre = req.getParameter("usuario");
        String clave = req.getParameter("clave");
        nombre = nombre == null ? "" : nombre.trim();

        if (nombre.isEmpty() || clave == null || clave.isEmpty()
                || nombre.length() > 50 || clave.length() > 100) {
            rechazar(req, res, nombre, "Ingrese su usuario y su contraseña.");
            return;
        }

        Usuario usuario;
        try {
            usuario = dao.autenticar(nombre, clave.toCharArray());
        } catch (SQLException e) {
            log("Error al validar el inicio de sesión", e);
            rechazar(req, res, nombre, "No se pudo iniciar sesión. Intente de nuevo en unos minutos.");
            return;
        }

        if (usuario == null) {
            rechazar(req, res, nombre, "Usuario o contraseña incorrectos.");
            return;
        }
        if ("CLIENTE".equals(usuario.getRol()) && !"Activo".equalsIgnoreCase(usuario.getEstadoCliente())) {
            rechazar(req, res, nombre, "Su acceso no está habilitado. Comuníquese con el banco.");
            return;
        }

        // Nueva sesión para evitar fijación de sesión.
        HttpSession anterior = req.getSession(false);
        if (anterior != null) {
            anterior.invalidate();
        }
        HttpSession sesion = req.getSession(true);
        sesion.setMaxInactiveInterval(15 * 60);
        sesion.setAttribute("usuario", usuario);

        res.sendRedirect(req.getContextPath() + destino(usuario));
    }

    private String destino(Usuario u) {
        if ("ADMINISTRADOR".equals(u.getRol())) {
            return "/index.html";
        }
        if ("CAJERO".equals(u.getRol())) {
            return "/CajeroServlet";
        }
        return "/ClienteServlet";
    }

    private void rechazar(HttpServletRequest req, HttpServletResponse res, String nombre, String mensaje)
            throws ServletException, IOException {
        req.setAttribute("error", mensaje);
        req.setAttribute("usuarioIngresado", nombre);
        req.getRequestDispatcher("/login.jsp").forward(req, res);
    }
}
