<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.List, java.util.Locale, java.text.SimpleDateFormat, java.math.BigDecimal"%>
<%@page import="Beans.Cuenta, Beans.Movimiento, Beans.Usuario"%>
<%@page import="Seguridad.Html"%>
<%
    Usuario usuario = (Usuario) session.getAttribute("usuario");
    List<Cuenta> cuentas = (List<Cuenta>) request.getAttribute("cuentas");
    List<Movimiento> movimientos = (List<Movimiento>) request.getAttribute("movimientos");
    Integer cuentaFiltro = (Integer) request.getAttribute("cuentaFiltro");
    Integer limite = (Integer) request.getAttribute("limite");
    String error = (String) request.getAttribute("error");
    String ctx = request.getContextPath();
    SimpleDateFormat formato = new SimpleDateFormat("dd/MM/yyyy HH:mm");
%>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Movimientos - Banco Académico UDB</title>
    <link rel="stylesheet" href="<%= ctx %>/css/cliente.css">
</head>
<body>
    <header class="barra">
        <div>
            <h1>BANCO ACADÉMICO UDB</h1>
            <p>Bienvenido, <%= Html.esc(usuario.getNombreCompleto()) %></p>
        </div>
        <form method="post" action="<%= ctx %>/LogoutServlet">
            <button type="submit" class="claro">Cerrar sesión</button>
        </form>
    </header>
    <nav class="menu">
        <a href="<%= ctx %>/ClienteServlet">Mis cuentas</a>
        <a class="activo" href="<%= ctx %>/MovimientosClienteServlet">Movimientos</a>
    </nav>
    <main>
        <h2>Mis movimientos</h2>

        <% if (cuentas != null && !cuentas.isEmpty()) { %>
            <form class="panel filtro" method="get" action="<%= ctx %>/MovimientosClienteServlet">
                <div>
                    <label for="cuenta">Cuenta</label>
                    <select id="cuenta" name="cuenta">
                        <option value="">Todas mis cuentas</option>
                        <% for (Cuenta c : cuentas) { %>
                            <option value="<%= c.getNumeroCuenta() %>"
                                <%= cuentaFiltro != null && cuentaFiltro == c.getNumeroCuenta() ? "selected" : "" %>>
                                <%= c.getNumeroCuenta() %> - <%= Html.esc(c.getTipoCuenta()) %>
                            </option>
                        <% } %>
                    </select>
                </div>
                <button type="submit">Filtrar</button>
            </form>
        <% } %>

        <% if (error != null) { %>
            <div class="aviso error" role="alert"><%= Html.esc(error) %></div>
        <% } else if (movimientos == null || movimientos.isEmpty()) { %>
            <p class="vacio">No hay movimientos para mostrar.</p>
        <% } else { %>
            <div class="tabla-scroll">
                <table>
                    <tr>
                        <th>Fecha</th>
                        <th>Cuenta</th>
                        <th>Concepto</th>
                        <th>Descripción</th>
                        <th class="monto">Monto</th>
                    </tr>
                    <% for (Movimiento m : movimientos) {
                           BigDecimal efecto = m.getEfecto();
                           String clase = efecto.signum() > 0 ? "entra" : (efecto.signum() < 0 ? "sale" : "neutro");
                           String signo = efecto.signum() > 0 ? "+" : (efecto.signum() < 0 ? "-" : ""); %>
                        <tr>
                            <td><%= formato.format(m.getFecha()) %></td>
                            <td>
                                <%= m.getNumeroCuenta() %>
                                <% if (m.getNumeroCuentaDestino() != null) { %>
                                    &rarr; <%= m.getNumeroCuentaDestino() %>
                                <% } %>
                            </td>
                            <td><%= Html.esc(m.getConcepto()) %></td>
                            <td><%= Html.esc(m.getDescripcion()) %></td>
                            <td class="monto <%= clase %>"><%= signo %>$<%= String.format(Locale.US, "%,.2f", m.getMonto()) %></td>
                        </tr>
                    <% } %>
                </table>
            </div>
            <% if (movimientos.size() >= limite) { %>
                <p class="vacio">Se muestran los <%= limite %> movimientos más recientes.</p>
            <% } %>
        <% } %>
    </main>
    <footer>Sistema Bancario Académico UDB - Fase 3</footer>
</body>
</html>
