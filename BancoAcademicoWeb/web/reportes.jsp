
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Reportes del administrador</title>

    <style>
        body {
            font-family: Arial;
            background: #f2f5fa;
            padding: 35px;
        }

        h1 {
            color: #19375d;
        }

        .contenedor {
            display: flex;
            gap: 20px;
            flex-wrap: wrap;
            margin-top: 30px;
        }

        .tarjeta {
            background: white;
            border: 1px solid #ddd;
            border-radius: 8px;
            padding: 25px;
            width: 220px;
        }

        .tarjeta h2 {
            color: #19375d;
            font-size: 20px;
        }

        .tarjeta a {
            display: inline-block;
            background: #19375d;
            color: white;
            padding: 10px 15px;
            text-decoration: none;
            border-radius: 5px;
        }
    </style>
</head>

<body>

    <h1>Reportes del administrador</h1>

    <p>Seleccione el reporte que desea consultar.</p>

    <div class="contenedor">

        <div class="tarjeta">
            <h2>Clientes registrados</h2>
            <p>Consultar el listado de clientes del banco.</p>
            <a href="ClientesServlet">Ver clientes</a>
        </div>

        <div class="tarjeta">
            <h2>Cuentas bancarias</h2>
            <p>Consultar las cuentas y sus saldos.</p>
            <a href="CuentaServlet">Ver cuentas</a>
        </div>

        <div class="tarjeta">
            <h2>Montos por operación</h2>
            <p>Consultar los totales de depósitos, retiros y transferencias.</p>
            <a href="ReportesMontosServlet">Ver montos</a>
        </div>

    </div>

    <br>

    <a href="index.html">Volver al inicio</a>

</body>
</html>
