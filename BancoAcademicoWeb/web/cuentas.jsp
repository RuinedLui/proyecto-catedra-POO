
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.util.List"%>
<%@page import="Beans.Cuenta"%>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Cuentas bancarias</title>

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
    </style>
</head>

<body>

    <h1>Cuentas bancarias registradas</h1>

    <a href="index.html">Volver al inicio</a>

    <br><br>

    <table>
        <tr>
            <th>Número de cuenta</th>
            <th>Código de cliente</th>
            <th>Tipo de cuenta</th>
            <th>Saldo ($)</th>
            <th>Estado</th>
        </tr>

        <%
            List<Cuenta> cuentas =
                (List<Cuenta>) request.getAttribute("cuentas");

            if (cuentas != null && !cuentas.isEmpty()) {
                for (Cuenta c : cuentas) {
        %>

        <tr>
            <td><%= c.getNumeroCuenta() %></td>
            <td><%= c.getCodigoCliente() %></td>
            <td><%= c.getTipoCuenta() %></td>
            <td><%= c.getSaldo() %></td>
            <td><%= c.getEstado() %></td>
        </tr>

        <%
                }
            } else {
        %>

        <tr>
            <td colspan="5">No hay cuentas registradas.</td>
        </tr>

        <% } %>

    </table>

</body>
</html>
