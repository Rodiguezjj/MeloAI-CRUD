package com.meloai.conexion;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Entrega las conexiones JDBC a la base de datos de MeloAI.
 * Los datos de conexión se leen de bd.properties; si existen las variables
 * de entorno MELOAI_BD_URL, MELOAI_BD_USUARIO o MELOAI_BD_CLAVE, estas tienen prioridad
 * (así la contraseña real no se sube al repositorio).
 */
public final class ConexionBD {

    private static final String ARCHIVO_CONFIGURACION = "bd.properties";
    private static final Properties CONFIGURACION = cargarConfiguracion();

    private ConexionBD() {
    }

    private static Properties cargarConfiguracion() {
        Properties propiedades = new Properties();
        try (InputStream entrada = ConexionBD.class.getClassLoader().getResourceAsStream(ARCHIVO_CONFIGURACION)) {
            if (entrada != null) {
                propiedades.load(new InputStreamReader(entrada, StandardCharsets.UTF_8));
            }
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo leer el archivo " + ARCHIVO_CONFIGURACION, e);
        }
        return propiedades;
    }

    private static String obtenerValor(String clave, String variableEntorno, String valorPorDefecto) {
        String desdeEntorno = System.getenv(variableEntorno);
        if (desdeEntorno != null && !desdeEntorno.isBlank()) {
            return desdeEntorno;
        }
        return CONFIGURACION.getProperty(clave, valorPorDefecto);
    }

    public static Connection obtenerConexion() throws SQLException {
        String driver = obtenerValor("driver", "MELOAI_BD_DRIVER", "com.mysql.cj.jdbc.Driver");
        String url = obtenerValor("url", "MELOAI_BD_URL", "jdbc:mysql://localhost:3306/meloai");
        String usuario = obtenerValor("usuario", "MELOAI_BD_USUARIO", "root");
        String clave = obtenerValor("clave", "MELOAI_BD_CLAVE", "");

        try {
            Class.forName(driver);
        } catch (ClassNotFoundException e) {
            throw new SQLException("No se encontró el driver JDBC " + driver
                    + ". Revise que el conector esté agregado al proyecto.", e);
        }
        return DriverManager.getConnection(url, usuario, clave);
    }
}
