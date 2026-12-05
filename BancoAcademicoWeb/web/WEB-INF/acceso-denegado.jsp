<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="Beans.Usuario, Seguridad.Html"%>
<%
    Usuario usuario = (Usuario) session.getAttribute("usuario");
    String inicio = (String) request.getAttribute("inicio");
    String ctx = request.getContextPath();
%>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Acceso restringido - Banco Académico UDB</title>
    <link rel="stylesheet" href="<%= ctx %>/css/cliente.css">
</head>
<body>
    <header class="barra">
        <div>
            <h1>BANCO ACADÉMICO UDB</h1>
            <p>Acceso restringido</p>
        </div>
        <form method="post" action="<%= ctx %>/LogoutServlet">
            <button type="submit" class="claro">Cerrar sesión</button>
        </form>
    </header>
    <main>
        <section class="panel">
            <h2>Acceso restringido</h2>
            <div class="aviso error" role="alert">
                No tiene permiso para ver esta página
                <% if (usuario != null) { %>(su rol es <strong><%= Html.esc(usuario.getRol()) %></strong>)<% } %>.
            </div>
            <p><a class="boton" href="<%= Html.esc(inicio) %>">Volver a mi página de inicio</a></p>
        </section>
    </main>
    <footer>Sistema Bancario Académico UDB - Fase 3</footer>
</body>
</html>
