
package Controlador;

import Beans.Cuenta;
import Modelo.CuentaDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

@WebServlet("/CuentaServlet")
public class CuentaServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        try {
            CuentaDAO dao = new CuentaDAO();
            List<Cuenta> cuentas = dao.obtenerCuentas();

            request.setAttribute("cuentas", cuentas);

            request.getRequestDispatcher("/cuentas.jsp")
                   .forward(request, response);

        } catch (SQLException e) {
            throw new ServletException(
                "Error al consultar las cuentas.", e);
        }
    }
}
