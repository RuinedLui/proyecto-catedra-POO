
package Modelo;

import Beans.Cuenta;
import Conexion.ConexionDB;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CuentaDAO {

    public List<Cuenta> obtenerCuentas() throws SQLException {

        List<Cuenta> lista = new ArrayList<>();

        String sql = "SELECT numero_cuenta, codigo_cliente, "
                   + "tipo_cuenta, saldo, estado "
                   + "FROM cuenta ORDER BY numero_cuenta";

        try (Connection conn = ConexionDB.conectar();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Cuenta cuenta = new Cuenta();

                cuenta.setNumeroCuenta(
                    rs.getInt("numero_cuenta"));

                cuenta.setCodigoCliente(
                    rs.getInt("codigo_cliente"));

                cuenta.setTipoCuenta(
                    rs.getString("tipo_cuenta"));

                cuenta.setSaldo(
                    rs.getBigDecimal("saldo"));

                cuenta.setEstado(
                    rs.getString("estado"));

                lista.add(cuenta);
            }
        }

        return lista;
    }
}
