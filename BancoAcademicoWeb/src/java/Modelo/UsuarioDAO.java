package Modelo;

import Beans.Usuario;
import Conexion.ConexionDB;
import Seguridad.PasswordUtil;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UsuarioDAO {

    // Se usa cuando el usuario no existe, para que el login tarde lo mismo
    // y no revele qué nombres de usuario están registrados.
    private static final String HASH_FALSO = PasswordUtil.hash("no-existe".toCharArray());

    private static final String SQL
            = "SELECT u.id_usuario, u.nombre_usuario, u.password_hash, u.rol, u.codigo_cliente, "
            + "c.nombre_completo, c.estado AS estado_cliente "
            + "FROM usuario u "
            + "LEFT JOIN cliente c ON c.codigo_cliente = u.codigo_cliente "
            + "WHERE u.nombre_usuario = ? AND u.activo = 1";

    /**
     * Devuelve el usuario si las credenciales son correctas, o null si no lo son.
     */
    public Usuario autenticar(String nombreUsuario, char[] clave) throws SQLException {
        try (Connection db = ConexionDB.conectar();
             PreparedStatement ps = db.prepareStatement(SQL)) {
            ps.setString(1, nombreUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    PasswordUtil.verificar(clave, HASH_FALSO);
                    return null;
                }
                if (!PasswordUtil.verificar(clave, rs.getString("password_hash"))) {
                    return null;
                }
                Usuario u = new Usuario();
                u.setIdUsuario(rs.getInt("id_usuario"));
                u.setNombreUsuario(rs.getString("nombre_usuario"));
                u.setRol(rs.getString("rol"));
                int codigo = rs.getInt("codigo_cliente");
                u.setCodigoCliente(rs.wasNull() ? null : codigo);
                u.setNombreCompleto(rs.getString("nombre_completo"));
                u.setEstadoCliente(rs.getString("estado_cliente"));
                return u;
            }
        }
    }
}
