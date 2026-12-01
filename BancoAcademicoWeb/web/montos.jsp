
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@page import="java.math.BigDecimal"%>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Reporte de montos</title>

    <style>
        body {
            font-family: Arial;
            background: #f2f5fa;
            padding: 35px;
        }

        h1 {
            color: #19375d;
        }

        table {
            width: 650px;
            border-collapse: collapse;
            background: white;
        }

        th, td {
            padding: 15px;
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

    <h1>Reporte de montos por operación</h1>

    <table>
        <tr>
            <th>Operación</th>
            <th>Tipo de movimiento</th>
            <th>Monto total ($)</th>
        </tr>

        <tr>
            <td>Total depositado</td>
            <td>DEPOSITO</td>
            <td>$<%= request.getAttribute("depositos") %></td>
        </tr>

        <tr>
            <td>Total retirado</td>
            <td>RETIRO</td>
            <td>$<%= request.getAttribute("retiros") %></td>
        </tr>

        <tr>
            <td>Total transferido</td>
            <td>TRANSFERENCIA</td>
            <td>$<%= request.getAttribute("transferencias") %></td>
        </tr>
    </table>

    <br>

    <a href="ReportesServlet">Volver a reportes</a>

</body>
</html>
