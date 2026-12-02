
package Conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionDB {

    private static final String URL =
        "jdbc:mysql://localhost:3306/banco_academico_db?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";

    private static final String USER = System.getenv().getOrDefault("BANCO_DB_USER", "banco_web");

    private static final String PASSWORD = System.getenv().getOrDefault("BANCO_DB_PASSWORD", "!");

    public static Connection conectar() throws SQLException {

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException(
                "No se encontró el controlador de MySQL.", e);
        }

        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
