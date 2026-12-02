package Controlador;

import Beans.Cuenta;
import Modelo.CajaDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.UUID;

@WebServlet("/CajeroServlet")
public class CajeroServlet extends HttpServlet {
    private final CajaDAO caja = new CajaDAO();

    private int numero(HttpServletRequest req) {
        try {
            int valor = Integer.parseInt(req.getParameter("cuenta"));
            if (valor > 0) return valor;
        } catch (NumberFormatException ignored) {
            // Mostrar la misma validación para valores vacíos y no numéricos.
        }
        throw new IllegalArgumentException("Ingrese un número de cuenta válido.");
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        res.setHeader("Cache-Control", "no-store");
        if (req.getParameter("cuenta") != null) {
            try {
                Cuenta cuenta = caja.consultar(numero(req));
                req.setAttribute("cuenta", cuenta);
                HttpSession sesion = req.getSession();
                synchronized (sesion) {
                    String clave = "avisoCaja" + cuenta.getNumeroCuenta();
                    req.setAttribute("aviso", sesion.getAttribute(clave));
                    sesion.removeAttribute(clave);
                    if ("Activa".equalsIgnoreCase(cuenta.getEstado())) {
                        String token = UUID.randomUUID().toString();
                        sesion.setAttribute("tokenCaja", token);
                        sesion.setAttribute("cuentaCaja", cuenta.getNumeroCuenta());
                        req.setAttribute("token", token);
                    }
                }
            } catch (IllegalArgumentException e) {
                req.setAttribute("error", e.getMessage());
            } catch (SQLException e) {
                log("Error al consultar la cuenta", e);
                req.setAttribute("error", "No se pudo consultar la cuenta.");
            }
        }
        req.getRequestDispatcher("/WEB-INF/cajero.jsp").forward(req, res);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        int cuenta;
        try {
            cuenta = numero(req);
        } catch (IllegalArgumentException e) {
            res.sendError(400);
            return;
        }
        HttpSession sesion = req.getSession(false);
        if (sesion == null) {
            res.sendError(403);
            return;
        }
        synchronized (sesion) {
            String token = req.getParameter("token");
            if (token == null || !token.equals(sesion.getAttribute("tokenCaja"))
                    || !Integer.valueOf(cuenta).equals(sesion.getAttribute("cuentaCaja"))) {
                res.sendError(409, "Consulte la cuenta nuevamente antes de operar.");
                return;
            }
            sesion.removeAttribute("tokenCaja");
        }
        String aviso;
        try {
            String monto = req.getParameter("monto");
            if (monto == null || !monto.matches("[0-9]{1,10}(\\.[0-9]{1,2})?"))
                throw new IllegalArgumentException("Ingrese un monto válido con hasta dos decimales.");
            String tipo = req.getParameter("tipo");
            BigDecimal importe = new BigDecimal(monto);
            caja.registrar(cuenta, tipo, importe);
            aviso = ("RETIRO".equals(tipo) ? "Retiro" : "Depósito") + " de $" + importe.setScale(2) + " registrado.";
        } catch (IllegalArgumentException e) {
            aviso = e.getMessage();
        } catch (SQLException e) {
            log("Error al registrar el movimiento de caja", e);
            aviso = "No se pudo confirmar la operación. Verifique los movimientos antes de repetirla.";
        }
        sesion.setAttribute("avisoCaja" + cuenta, aviso);
        res.sendRedirect(req.getContextPath() + "/CajeroServlet?cuenta=" + cuenta);
    }
}
