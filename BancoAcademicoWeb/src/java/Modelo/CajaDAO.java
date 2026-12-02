package Modelo;

import Beans.Cuenta;
import Conexion.ConexionDB;
import java.math.BigDecimal;
import java.sql.*;

public class CajaDAO {
    private static final String CONSULTA = "SELECT numero_cuenta, codigo_cliente, tipo_cuenta, saldo, estado FROM cuenta WHERE numero_cuenta = ?";

    public Cuenta consultar(int numero) throws SQLException {
        try (Connection db = ConexionDB.conectar()) {
            return buscar(db, numero, false);
        }
    }

    private Cuenta buscar(Connection db, int numero, boolean bloquear) throws SQLException {
        try (PreparedStatement stmt = db.prepareStatement(CONSULTA + (bloquear ? " FOR UPDATE" : ""))) {
            stmt.setInt(1, numero);
            try (ResultSet fila = stmt.executeQuery()) {
                if (!fila.next()) throw new IllegalArgumentException("La cuenta no existe.");
                Cuenta cuenta = new Cuenta();
                cuenta.setNumeroCuenta(numero);
                cuenta.setCodigoCliente(fila.getInt("codigo_cliente"));
                cuenta.setTipoCuenta(fila.getString("tipo_cuenta"));
                cuenta.setEstado(fila.getString("estado"));
                cuenta.setSaldo(fila.getBigDecimal("saldo"));
                return cuenta;
            }
        }
    }

    public void registrar(int numero, String tipo, BigDecimal monto) throws SQLException {
        boolean retiro = "RETIRO".equals(tipo);
        if (!retiro && !"DEPOSITO".equals(tipo)) throw new IllegalArgumentException("Operación inválida.");
        if (monto == null || monto.signum() <= 0 || monto.scale() > 2 || monto.precision() - monto.scale() > 10)
            throw new IllegalArgumentException("Ingrese un monto positivo con hasta dos decimales.");

        try (Connection db = ConexionDB.conectar()) {
            db.setAutoCommit(false);
            try {
                Cuenta cuenta = buscar(db, numero, true);
                if (!"Activa".equalsIgnoreCase(cuenta.getEstado()))
                    throw new IllegalArgumentException("Solo puede operar en cuentas activas.");
                BigDecimal saldo = retiro ? cuenta.getSaldo().subtract(monto) : cuenta.getSaldo().add(monto);
                if (saldo.signum() < 0) throw new IllegalArgumentException("Saldo insuficiente para el retiro.");
                if (saldo.compareTo(new BigDecimal("9999999999.99")) > 0)
                    throw new IllegalArgumentException("El depósito supera el saldo máximo de la cuenta.");
                try (PreparedStatement actualizar = db.prepareStatement("UPDATE cuenta SET saldo = ? WHERE numero_cuenta = ?");
                     PreparedStatement movimiento = db.prepareStatement(
                         "INSERT INTO movimiento (numero_cuenta, tipo_movimiento, monto, descripcion) VALUES (?, ?, ?, ?)")) {
                    actualizar.setBigDecimal(1, saldo);
                    actualizar.setInt(2, numero);
                    actualizar.executeUpdate();
                    movimiento.setInt(1, numero);
                    movimiento.setString(2, tipo);
                    movimiento.setBigDecimal(3, monto);
                    movimiento.setString(4, retiro ? "Retiro en caja" : "Depósito en caja");
                    movimiento.executeUpdate();
                }
                db.commit();
            } catch (SQLException | RuntimeException e) {
                db.rollback();
                throw e;
            }
        }
    }
}
