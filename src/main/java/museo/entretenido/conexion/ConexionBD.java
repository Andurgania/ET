package museo.entretenido.conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Reúne los datos de conexión a la base de datos y entrega conexiones.
 * Ninguna otra clase debe contener estos datos.
 */
public class ConexionBD {

    // =====================================================================
    // Cambia estos tres datos según tu instalación de MySQL.
    //   Formato de URL: jdbc:mysql://<servidor>:<puerto>/<base_de_datos>
    // =====================================================================
    private static final String URL = "jdbc:mysql://localhost:3306/museo";
    private static final String USUARIO = "root";
    private static final String CLAVE = "clave2026";

    // Nombre del controlador JDBC de MySQL (Connector/J, declarado en pom.xml).
    private static final String DRIVER = "com.mysql.cj.jdbc.Driver";

    private ConexionBD() {
    }

    /**
     * @return una conexión abierta a la base de datos. Quien la utiliza debe cerrarla.
     * @throws SQLException si no se encuentra el controlador o no es posible conectarse.
     */
    public static Connection getConnection() throws SQLException {
        try {
            // Carga la clase controlador (presentación 3.3.1).
            Class.forName(DRIVER);
        } catch (ClassNotFoundException e) {
            throw new SQLException("No se encontró el controlador JDBC " + DRIVER + ". Revisa la dependencia en pom.xml.", e);
        }
        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }
}
