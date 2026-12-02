<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.List, java.util.Locale"%>
<%@page import="Beans.Cuenta, Beans.Usuario"%>
<%@page import="Seguridad.Html"%>
<%
    Usuario usuario = (Usuario) session.getAttribute("usuario");
    List<Cuenta> cuentas = (List<Cuenta>) request.getAttribute("cuentas");
    String error = (String) request.getAttribute("error");
    String ctx = request.getContextPath();
%>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Mis cuentas - Banco Académico UDB</title>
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
        <a class="activo" href="<%= ctx %>/ClienteServlet">Mis cuentas</a>
        <a href="<%= ctx %>/MovimientosClienteServlet">Movimientos</a>
    </nav>
    <main>
        <h2>Mis cuentas y saldos</h2>
        <% if (error != null) { %>
            <div class="aviso error" role="alert"><%= Html.esc(error) %></div>
        <% } else if (cuentas == null || cuentas.isEmpty()) { %>
            <p class="vacio">Todavía no tiene cuentas registradas. Visite una agencia para abrir una.</p>
        <% } else { %>
            <section class="cuentas">
                <% for (Cuenta c : cuentas) {
                       boolean activa = "Activa".equalsIgnoreCase(c.getEstado()); %>
                    <article class="cuenta<%= activa ? "" : " inactiva" %>">
                        <p class="tipo"><%= Html.esc(c.getTipoCuenta()) %></p>
                        <p class="numero">Cuenta <%= c.getNumeroCuenta() %></p>
                        <p class="saldo">$<%= String.format(Locale.US, "%,.2f", c.getSaldo()) %></p>
                        <p class="estado">Estado: <%= Html.esc(c.getEstado()) %></p>
                    </article>
                <% } %>
            </section>
            <p><a class="boton" href="<%= ctx %>/MovimientosClienteServlet">Ver movimientos</a></p>
        <% } %>
    </main>
    <footer>Sistema Bancario Académico UDB - Fase 3</footer>
</body>
</html>
