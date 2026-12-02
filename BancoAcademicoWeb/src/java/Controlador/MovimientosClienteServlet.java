package Controlador;

import Beans.Cuenta;
import Beans.Movimiento;
import Beans.Usuario;
import Modelo.ClienteCuentaDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Historial de movimientos del cliente, con filtro opcional por cuenta. */
@WebServlet("/MovimientosClienteServlet")
public class MovimientosClienteServlet extends HttpServlet {

    private static final int LIMITE = 200;
    private final ClienteCuentaDAO dao = new ClienteCuentaDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        Usuario usuario = (Usuario) req.getSession().getAttribute("usuario");
        int codigo = usuario.getCodigoCliente();

        List<Cuenta> cuentas = new ArrayList<>();
        List<Movimiento> movimientos = new ArrayList<>();
        try {
            cuentas = dao.listarCuentas(codigo);

            Integer filtro = null;
            String texto = req.getParameter("cuenta");
            if (texto != null && !texto.isEmpty()) {
                try {
                    filtro = Integer.valueOf(texto);
                } catch (NumberFormatException e) {
                    throw new IllegalArgumentException("La cuenta seleccionada no es válida.");
                }
            }
            movimientos = dao.listarMovimientos(codigo, filtro, LIMITE);
            req.setAttribute("cuentaFiltro", filtro);
        } catch (IllegalArgumentException e) {
            req.setAttribute("error", e.getMessage());
        } catch (SQLException e) {
            log("Error al consultar los movimientos del cliente", e);
            req.setAttribute("error", "No se pudieron consultar sus movimientos. Intente de nuevo.");
        }
        req.setAttribute("cuentas", cuentas);
        req.setAttribute("movimientos", movimientos);
        req.setAttribute("limite", LIMITE);
        req.getRequestDispatcher("/WEB-INF/cliente/movimientos.jsp").forward(req, res);
    }
}
