
package Modelo;

import Beans.Cliente;
import Conexion.ConexionDB;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ClienteDAO {

    public List<Cliente> obtenerClientes() throws SQLException {

        List<Cliente> lista = new ArrayList<>();

        String sql = "SELECT codigo_cliente, dui, nombre_completo, "
                   + "telefono, correo_electronico, direccion, estado "
                   + "FROM cliente ORDER BY codigo_cliente";

        try (Connection conn = ConexionDB.conectar();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Cliente cliente = new Cliente();

                cliente.setCodigoCliente(
                    rs.getInt("codigo_cliente"));

                cliente.setDui(rs.getString("dui"));

                cliente.setNombreCompleto(
                    rs.getString("nombre_completo"));

                cliente.setTelefono(
                    rs.getString("telefono"));

                cliente.setCorreoElectronico(
                    rs.getString("correo_electronico"));

                cliente.setDireccion(
                    rs.getString("direccion"));

                cliente.setEstado(
                    rs.getString("estado"));

                lista.add(cliente);
            }
        }

        return lista;
    }
}
