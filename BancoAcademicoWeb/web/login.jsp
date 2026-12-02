<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="Seguridad.Html"%>
<%
    response.setHeader("Cache-Control", "no-store");
    String error = (String) request.getAttribute("error");
    String usuarioIngresado = (String) request.getAttribute("usuarioIngresado");
%>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Iniciar sesión - Banco Académico UDB</title>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/css/cliente.css">
</head>
<body>
    <header class="barra">
        <div>
            <h1>BANCO ACADÉMICO UDB</h1>
            <p>Banca en línea</p>
        </div>
    </header>
    <main>
        <section class="panel login-caja">
            <h2>Iniciar sesión</h2>
            <% if (error != null) { %>
                <div class="aviso error" role="alert"><%= Html.esc(error) %></div>
            <% } %>
            <form method="post" action="<%= request.getContextPath() %>/LoginServlet">
                <label for="usuario">Usuario</label>
                <input type="text" id="usuario" name="usuario" maxlength="50"
                       value="<%= Html.esc(usuarioIngresado) %>" autocomplete="username" required autofocus>

                <label for="clave">Contraseña</label>
                <input type="password" id="clave" name="clave" maxlength="100"
                       autocomplete="current-password" required>

                <button type="submit">Iniciar sesión</button>
            </form>
        </section>
    </main>
    <footer>Sistema Bancario Académico UDB - Fase 3</footer>
</body>
</html>
