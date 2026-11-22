
package Conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionDB {
    private static final org.apache.logging.log4j.Logger LOG = org.apache.logging.log4j.LogManager.getLogger();

    private static final String URL =
            "jdbc:mysql://localhost:3306/banco_academico_db?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";

    private static final String USER = "root";
    private static final String PASSWORD = "BancoUDB2026!";

    public static Connection conectar() {

        Connection conexion = null;

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");

            conexion = DriverManager.getConnection(
                    URL,
                    USER,
                    PASSWORD
            );

            System.out.println("Conexion exitosa a la base de datos.");

        } catch (ClassNotFoundException e) {

            LOG.error("No se encontro el Driver JDBC de MySQL.", e);

        } catch (SQLException e) {

            LOG.error("Error de conexion a la base de datos.", e);
        }

        return conexion;
    }
}
