
package Controlador;

import Conexion.ConexionDB;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.math.BigDecimal;

@WebServlet("/ReportesMontosServlet")
public class ReportesMontosServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        String sql = "SELECT tipo_movimiento, "
                + "SUM(monto) AS total "
                + "FROM movimiento "
                + "GROUP BY tipo_movimiento";

        BigDecimal depositos = BigDecimal.ZERO;
        BigDecimal retiros = BigDecimal.ZERO;
        BigDecimal transferencias = BigDecimal.ZERO;

        try (Connection conn = ConexionDB.conectar();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                String tipo = rs.getString("tipo_movimiento");
                BigDecimal total = rs.getBigDecimal("total");

                if ("DEPOSITO".equalsIgnoreCase(tipo)) {
                    depositos = total;
                } else if ("RETIRO".equalsIgnoreCase(tipo)) {
                    retiros = total;
                } else if ("TRANSFERENCIA".equalsIgnoreCase(tipo)) {
                    transferencias = total;
                }
            }

            request.setAttribute("depositos", depositos);
            request.setAttribute("retiros", retiros);
            request.setAttribute("transferencias", transferencias);

            request.getRequestDispatcher("/montos.jsp")
                   .forward(request, response);

        } catch (SQLException e) {
            throw new ServletException(
                    "Error al consultar los montos.", e);
        }
    }
}
