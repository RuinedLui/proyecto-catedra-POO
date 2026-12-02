package Controlador;

import Beans.Cuenta;
import Beans.Usuario;
import Modelo.ClienteCuentaDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

/** Inicio del cliente: sus cuentas y saldos. El filtro AuthClienteFilter ya validó la sesión. */
@WebServlet("/ClienteServlet")
public class ClienteServlet extends HttpServlet {

    private final ClienteCuentaDAO dao = new ClienteCuentaDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        Usuario usuario = (Usuario) req.getSession().getAttribute("usuario");
        try {
            List<Cuenta> cuentas = dao.listarCuentas(usuario.getCodigoCliente());
            req.setAttribute("cuentas", cuentas);
        } catch (SQLException e) {
            log("Error al consultar las cuentas del cliente", e);
            req.setAttribute("error", "No se pudieron consultar sus cuentas. Intente de nuevo.");
        }
        req.getRequestDispatcher("/WEB-INF/cliente/saldo.jsp").forward(req, res);
    }
}
