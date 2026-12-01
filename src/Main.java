import connection.Conexion;
import java.sql.Connection;

public class Main {
    public static void main(String[] args) {
        System.out.println("==================================================");
        System.out.println(" SISTEMA DE GESTION MANOTAS REPARATIONS (WEB)     ");
        System.out.println("==================================================");

        Conexion conexion = new Conexion();
        Connection con = conexion.getConexion();

        if (con != null) {
            System.out.println(" Estado de la Base de Datos: CONECTADO EXITOSAMENTE");
        } else {
            System.out.println(" Estado de la Base de Datos: ERROR DE CONEXION");
        }

        System.out.println(" Aplicacion Web desplegada en Apache Tomcat 10.");
        System.out.println(" Acceso: http://localhost:8082/manotas_reparations/ClienteServlet?accion=listar");
        System.out.println("==================================================");
    }
}