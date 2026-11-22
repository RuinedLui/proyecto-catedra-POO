/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package bancoacademico_udb;

import Conexion.ConexionDB;
import Vista.FrmMovimientos;
import Vista.FrmPrincipal;
import Vista.FrmReporteClientes;
import Vista.FrmReporteMovimientos;
import Vista.FrmMovimientos;
import Vista.FrmReporteClientes;
import Vista.FrmReporteMovimientos;
import Vista.FrmReporteMovimientosCuenta;
import java.sql.Connection;

/**
 *
 * @author Lenovo
 */
public class BancoAcademico_UDB {
    private static final org.apache.logging.log4j.Logger LOG = org.apache.logging.log4j.LogManager.getLogger();

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        LOG.info("Inicio de Banco Académico UDB");
        // TODO code application logic here
        Connection conexion = ConexionDB.conectar();

        if (conexion != null) {
            System.out.println("La aplicacion esta conectada a la base de datos del Banco Academico");
        } else {
            System.out.println("No se pudo realizar la conexion a la base de datos");
        }
        
        java.awt.EventQueue.invokeLater(() -> {
    
    FrmPrincipal principal = new FrmPrincipal();
    principal.setVisible(true);
});
    }
    
}
