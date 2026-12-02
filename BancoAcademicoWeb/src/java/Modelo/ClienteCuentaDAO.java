package Modelo;

import Beans.Cuenta;
import Beans.Movimiento;
import Conexion.ConexionDB;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Consultas del módulo Cliente. Todas reciben el código del cliente que viene
 * de la sesión, nunca de un parámetro del navegador.
 */
public class ClienteCuentaDAO {

    public List<Cuenta> listarCuentas(int codigoCliente) throws SQLException {
        try (Connection db = ConexionDB.conectar()) {
            return listarCuentas(db, codigoCliente);
        }
    }

    private List<Cuenta> listarCuentas(Connection db, int codigoCliente) throws SQLException {
        String sql = "SELECT numero_cuenta, codigo_cliente, tipo_cuenta, saldo, estado "
                + "FROM cuenta WHERE codigo_cliente = ? ORDER BY numero_cuenta";
        List<Cuenta> lista = new ArrayList<>();
        try (PreparedStatement ps = db.prepareStatement(sql)) {
            ps.setInt(1, codigoCliente);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Cuenta c = new Cuenta();
                    c.setNumeroCuenta(rs.getInt("numero_cuenta"));
                    c.setCodigoCliente(rs.getInt("codigo_cliente"));
                    c.setTipoCuenta(rs.getString("tipo_cuenta"));
                    c.setSaldo(rs.getBigDecimal("saldo"));
                    c.setEstado(rs.getString("estado"));
                    lista.add(c);
                }
            }
        }
        return lista;
    }

    /**
     * Movimientos de las cuentas del cliente (los más recientes primero).
     * Incluye las transferencias que recibió en alguna de sus cuentas.
     *
     * @param numeroCuenta si no es null, filtra por esa cuenta; debe pertenecer al cliente.
     * @throws IllegalArgumentException si la cuenta pedida no es del cliente.
     */
    public List<Movimiento> listarMovimientos(int codigoCliente, Integer numeroCuenta, int limite)
            throws SQLException {
        try (Connection db = ConexionDB.conectar()) {
            Set<Integer> propias = new LinkedHashSet<>();
            for (Cuenta c : listarCuentas(db, codigoCliente)) {
                propias.add(c.getNumeroCuenta());
            }
            List<Movimiento> resultado = new ArrayList<>();
            if (propias.isEmpty()) {
                return resultado;
            }

            Set<Integer> consultadas;
            if (numeroCuenta != null) {
                if (!propias.contains(numeroCuenta)) {
                    throw new IllegalArgumentException("La cuenta seleccionada no es válida.");
                }
                consultadas = new LinkedHashSet<>();
                consultadas.add(numeroCuenta);
            } else {
                consultadas = propias;
            }

            String marcas = String.join(",", java.util.Collections.nCopies(consultadas.size(), "?"));
            String sql = "SELECT id_movimiento, numero_cuenta, numero_cuenta_destino, tipo_movimiento, "
                    + "monto, fecha_movimiento, descripcion FROM movimiento "
                    + "WHERE numero_cuenta IN (" + marcas + ") OR numero_cuenta_destino IN (" + marcas + ") "
                    + "ORDER BY fecha_movimiento DESC, id_movimiento DESC LIMIT ?";

            try (PreparedStatement ps = db.prepareStatement(sql)) {
                int i = 1;
                for (int n : consultadas) {
                    ps.setInt(i++, n);
                }
                for (int n : consultadas) {
                    ps.setInt(i++, n);
                }
                ps.setInt(i, limite);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        Movimiento m = new Movimiento();
                        m.setIdMovimiento(rs.getInt("id_movimiento"));
                        m.setNumeroCuenta(rs.getInt("numero_cuenta"));
                        int destino = rs.getInt("numero_cuenta_destino");
                        m.setNumeroCuentaDestino(rs.wasNull() ? null : destino);
                        m.setTipoMovimiento(rs.getString("tipo_movimiento"));
                        m.setMonto(rs.getBigDecimal("monto"));
                        m.setFecha(rs.getTimestamp("fecha_movimiento"));
                        m.setDescripcion(rs.getString("descripcion"));
                        interpretar(m, propias, numeroCuenta);
                        resultado.add(m);
                    }
                }
            }
            return resultado;
        }
    }

    /** Calcula el concepto y el efecto sobre el saldo desde el punto de vista del cliente. */
    private void interpretar(Movimiento m, Set<Integer> propias, Integer cuentaVista) {
        BigDecimal monto = m.getMonto();
        switch (m.getTipoMovimiento()) {
            case "DEPOSITO":
                m.setConcepto("Depósito");
                m.setEfecto(monto);
                break;
            case "RETIRO":
                m.setConcepto("Retiro");
                m.setEfecto(monto.negate());
                break;
            case "TRANSFERENCIA":
                Integer destino = m.getNumeroCuentaDestino();
                boolean origenPropio = propias.contains(m.getNumeroCuenta());
                boolean destinoPropio = destino != null && propias.contains(destino);
                boolean sale;
                boolean entra;
                if (cuentaVista != null) {
                    sale = m.getNumeroCuenta() == cuentaVista;
                    entra = destino != null && destino.equals(cuentaVista);
                } else {
                    sale = origenPropio && !destinoPropio;
                    entra = destinoPropio && !origenPropio;
                }
                if (sale) {
                    m.setConcepto("Transferencia enviada");
                    m.setEfecto(monto.negate());
                } else if (entra) {
                    m.setConcepto("Transferencia recibida");
                    m.setEfecto(monto);
                } else {
                    m.setConcepto("Transferencia entre mis cuentas");
                    m.setEfecto(BigDecimal.ZERO);
                }
                break;
            default:
                m.setConcepto(m.getTipoMovimiento());
                m.setEfecto(BigDecimal.ZERO);
        }
    }
}
