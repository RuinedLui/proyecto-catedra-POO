package Seguridad;

import Beans.Usuario;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.Locale;
import java.util.Map;

/**
 * Control de acceso por ROL para todo el sitio.
 *
 * - Sin sesión: redirige al login.
 * - Con sesión pero con otro rol: responde 403 y muestra "Acceso restringido".
 * - Rutas públicas (login, logout, css): pasan sin validar.
 */
@WebFilter("/*")
public class AutorizacionFilter implements Filter {

    // Rutas en minúsculas (así "/INDEX.HTML" tampoco se salta la validación en Windows).
    private static final Map<String, String> ROL_POR_RUTA = Map.ofEntries(
            // Administrador
            Map.entry("/", "ADMINISTRADOR"),
            Map.entry("/index.html", "ADMINISTRADOR"),
            Map.entry("/clientesservlet", "ADMINISTRADOR"),
            Map.entry("/cuentaservlet", "ADMINISTRADOR"),
            Map.entry("/reportesservlet", "ADMINISTRADOR"),
            Map.entry("/reportesmontosservlet", "ADMINISTRADOR"),
            Map.entry("/clientes.jsp", "ADMINISTRADOR"),
            Map.entry("/cuentas.jsp", "ADMINISTRADOR"),
            Map.entry("/reportes.jsp", "ADMINISTRADOR"),
            Map.entry("/montos.jsp", "ADMINISTRADOR"),
            // Cajero
            Map.entry("/cajeroservlet", "CAJERO"),
            // Cliente
            Map.entry("/clienteservlet", "CLIENTE"),
            Map.entry("/movimientosclienteservlet", "CLIENTE")
    );

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse res = (HttpServletResponse) response;

        String ruta = req.getServletPath().toLowerCase(Locale.ROOT);

        if (esPublica(ruta)) {
            chain.doFilter(request, response);
            return;
        }

        // Que el navegador no guarde páginas protegidas (botón "atrás" tras cerrar sesión).
        res.setHeader("Cache-Control", "no-store");

        HttpSession sesion = req.getSession(false);
        Usuario usuario = sesion == null ? null : (Usuario) sesion.getAttribute("usuario");

        if (usuario == null) {
            res.sendRedirect(req.getContextPath() + "/login.jsp");
            return;
        }

        String rolRequerido = ROL_POR_RUTA.get(ruta);
        if (rolRequerido != null && !rolRequerido.equals(usuario.getRol())) {
            req.setAttribute("inicio", req.getContextPath() + inicioDe(usuario));
            res.setStatus(HttpServletResponse.SC_FORBIDDEN);
            req.getRequestDispatcher("/WEB-INF/acceso-denegado.jsp").forward(req, res);
            return;
        }

        chain.doFilter(request, response);
    }

    private boolean esPublica(String ruta) {
        return ruta.equals("/login.jsp")
                || ruta.equals("/loginservlet")
                || ruta.equals("/logoutservlet")
                || ruta.startsWith("/css/");
    }

    /** Página de inicio de cada rol (igual que en LoginServlet). */
    private String inicioDe(Usuario u) {
        if ("ADMINISTRADOR".equals(u.getRol())) {
            return "/index.html";
        }
        if ("CAJERO".equals(u.getRol())) {
            return "/CajeroServlet";
        }
        return "/ClienteServlet";
    }
}
