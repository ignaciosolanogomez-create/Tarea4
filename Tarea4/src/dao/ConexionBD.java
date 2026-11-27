package dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;


public class ConexionBD {


    private static final String HOST = "db.freesql.com";
    private static final String PUERTO = "1521";
    private static final String SERVICIO = "19c_fy05s";
    private static final String USUARIO = "IGNACIOSOLANOGOME_SCHEMA_BQG8D";
    private static final String CLAVE = "9NEVP12X3j0C7B93X1P6QBS$ZU7WNV";

    private static final String URL = "jdbc:oracle:thin:@//" + HOST + ":" + PUERTO + "/" + SERVICIO;

    private static ConexionBD instancia;
    private Connection conexion;
    private String ultimoError = "";

    private ConexionBD() {
        conectar();
    }

    public static synchronized ConexionBD getInstancia() {
        if (instancia == null) {
            instancia = new ConexionBD();
        }
        return instancia;
    }

    private void conectar() {
        try {
            conexion = DriverManager.getConnection(URL, USUARIO, CLAVE);
            ultimoError = "";
        } catch (SQLException e) {
            conexion = null;
            ultimoError = e.getMessage();
            e.printStackTrace();
        }
    }


    public synchronized Connection getConexion() {
        try {
            if (conexion == null || conexion.isClosed() || !conexion.isValid(3)) {
                conectar();
            }
        } catch (SQLException e) {
            conectar();
        }
        return conexion;
    }

    public String getUltimoError() {
        return ultimoError;
    }
}
