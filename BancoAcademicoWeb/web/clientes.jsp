
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.List"%>
<%@page import="Beans.Cliente"%>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Clientes - Banco Académico UDB</title>
    <style>
        body {
            font-family: Arial;
            background: #f2f5fa;
            padding: 30px;
        }

        h1 {
            color: #19375d;
        }

        table {
            width: 100%;
            border-collapse: collapse;
            background: white;
        }

        th, td {
            padding: 12px;
            border: 1px solid #ddd;
            text-align: left;
        }

        th {
            background: #19375d;
            color: white;
        }

        a {
            color: #19375d;
        }
    </style>
</head>
<body>

    <h1>Clientes registrados</h1>

    <a href="index.html">Volver al inicio</a>

    <br><br>

    <table>
        <tr>
            <th>Código</th>
            <th>DUI</th>
            <th>Nombre</th>
            <th>Teléfono</th>
            <th>Correo</th>
            <th>Estado</th>
        </tr>

        <%
            List<Cliente> clientes =
                (List<Cliente>) request.getAttribute("clientes");

            if (clientes != null && !clientes.isEmpty()) {
                for (Cliente c : clientes) {
        %>
        <tr>
            <td><%= c.getCodigoCliente() %></td>
            <td><%= c.getDui() %></td>
            <td><%= c.getNombreCompleto() %></td>
            <td><%= c.getTelefono() %></td>
            <td><%= c.getCorreoElectronico() %></td>
            <td><%= c.getEstado() %></td>
        </tr>
        <%
                }
            } else {
        %>
        <tr>
            <td colspan="6">No hay clientes registrados.</td>
        </tr>
        <% } %>

    </table>

</body>
</html>
