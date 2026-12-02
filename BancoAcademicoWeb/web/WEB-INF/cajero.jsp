<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" import="Beans.Cuenta" %>
<%! private String escapar(String valor) {
    return valor.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
} %>
<!doctype html>
<html lang="es">
<head>
<meta charset="utf-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>Caja | Banco Académico UDB</title>
<style>
* {box-sizing:border-box} body {margin:0;background:#f2f5fa;color:#20344c;font:1rem/1.5 Arial,sans-serif}
header {background:#19375d;color:white;padding:1rem max(5%, calc((100% - 48rem)/2))}
main {max-width:50rem;margin:2rem auto;padding:0 1rem}
section {background:white;border:1px solid #d4deea;border-radius:.65rem;padding:1.25rem;margin:1rem 0}
h1,h2 {margin:0 0 .7rem} h2 {font-size:1.2rem} label {display:block;margin-bottom:.3rem}
input,button,select {font:inherit;padding:.55rem;border:1px solid #8190a1;border-radius:.35rem;max-width:100%}
button {background:#19375d;color:white;cursor:pointer} form div {display:flex;flex-wrap:wrap;align-items:end;gap:.8rem}
dl {display:grid;grid-template-columns:auto 1fr;gap:.4rem 1rem} dd {margin:0;font-weight:bold}
[role=status],[role=alert] {padding:.8rem;background:#e5eff9;border-left:4px solid #315b85}
</style>
</head>
<body><header>Banco Académico UDB</header><main>
<h1>Módulo del cajero</h1>
<section><h2>Consultar cuenta</h2>
<form method="get" action="CajeroServlet"><label for="cuenta">Número de cuenta</label>
<div><input id="cuenta" name="cuenta" type="number" min="1" max="2147483647" required>
<button>Consultar</button></div></form></section>
<% if (request.getAttribute("error") != null) { %><p role="alert">${error}</p><% } %>
<% if (request.getAttribute("aviso") != null) { %><p role="status">${aviso}</p><% } %>
<% Cuenta cuenta = (Cuenta) request.getAttribute("cuenta");
if (cuenta != null) { %>
<section><h2>Cuenta n.º ${cuenta.numeroCuenta}</h2>
<dl><dt>Cliente</dt><dd>${cuenta.codigoCliente}</dd>
<dt>Tipo de cuenta</dt><dd><%= escapar(cuenta.getTipoCuenta()) %></dd>
<dt>Estado</dt><dd><%= escapar(cuenta.getEstado()) %></dd>
<dt>Saldo disponible</dt><dd>$${cuenta.saldo}</dd></dl></section>
<% if (request.getAttribute("token") != null) { %>
<section><h2>Registrar movimiento</h2>
<form method="post" action="CajeroServlet">
<input type="hidden" name="cuenta" value="${cuenta.numeroCuenta}">
<input type="hidden" name="token" value="${token}">
<div><span><label for="tipo">Operación</label>
<select id="tipo" name="tipo"><option value="DEPOSITO">Depósito</option><option value="RETIRO">Retiro</option></select></span>
<span><label for="monto">Monto en dólares</label>
<input id="monto" name="monto" type="number" min="0.01" max="9999999999.99" step="0.01" required></span>
<button>Registrar movimiento</button></div></form></section>
<% } else { %><p>Solo se permiten movimientos en cuentas activas.</p><% } } %>
</main></body></html>
