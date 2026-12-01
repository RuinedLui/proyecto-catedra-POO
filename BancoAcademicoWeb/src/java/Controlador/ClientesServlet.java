
package Controlador;

import Modelo.ClienteDAO;
import Beans.Cliente;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

@WebServlet("/ClientesServlet")
public class ClientesServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        try {
            ClienteDAO dao = new ClienteDAO();

            List<Cliente> clientes = dao.obtenerClientes();

            request.setAttribute("clientes", clientes);

            request.getRequestDispatcher("/clientes.jsp")
                   .forward(request, response);

        } catch (SQLException e) {
            throw new ServletException(
                "Error al consultar los clientes.", e);
        }
    }
}
