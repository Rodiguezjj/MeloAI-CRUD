package com.meloai.dao;

import com.meloai.conexion.ConexionBD;
import com.meloai.modelo.Proyecto;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 * Acceso a datos de la tabla proyectos (inserción, consulta, actualización y eliminación).
 * Todas las consultas usan PreparedStatement.
 */
public class ProyectoDAO {

    private static final String COLUMNAS = "id, nombre, bpm, compases, estado, usuario_email, fecha_creacion";

    private static final String SQL_INSERTAR =
            "INSERT INTO proyectos (nombre, bpm, compases, estado, usuario_email) VALUES (?, ?, ?, ?, ?)";
    private static final String SQL_LISTAR =
            "SELECT " + COLUMNAS + " FROM proyectos ORDER BY id";
    private static final String SQL_BUSCAR_POR_ID =
            "SELECT " + COLUMNAS + " FROM proyectos WHERE id = ?";
    private static final String SQL_BUSCAR_POR_NOMBRE =
            "SELECT " + COLUMNAS + " FROM proyectos WHERE nombre LIKE ? ORDER BY nombre";
    private static final String SQL_ACTUALIZAR =
            "UPDATE proyectos SET nombre = ?, bpm = ?, compases = ?, estado = ?, usuario_email = ? WHERE id = ?";
    private static final String SQL_ELIMINAR =
            "DELETE FROM proyectos WHERE id = ?";

    /** Inserta el proyecto y devuelve el id que le asignó la base de datos. */
    public int insertar(Proyecto proyecto) throws SQLException {
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_INSERTAR, Statement.RETURN_GENERATED_KEYS)) {
            sentencia.setString(1, proyecto.getNombre());
            sentencia.setInt(2, proyecto.getBpm());
            sentencia.setInt(3, proyecto.getCompases());
            sentencia.setString(4, proyecto.getEstado());
            sentencia.setString(5, proyecto.getUsuarioEmail());
            sentencia.executeUpdate();

            try (ResultSet claves = sentencia.getGeneratedKeys()) {
                if (claves.next()) {
                    proyecto.setId(claves.getInt(1));
                }
            }
        }
        return proyecto.getId();
    }

    public List<Proyecto> listarTodos() throws SQLException {
        List<Proyecto> proyectos = new ArrayList<>();
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_LISTAR);
             ResultSet resultado = sentencia.executeQuery()) {
            while (resultado.next()) {
                proyectos.add(convertirFila(resultado));
            }
        }
        return proyectos;
    }

    /** Devuelve el proyecto con ese id, o null si no existe. */
    public Proyecto buscarPorId(int id) throws SQLException {
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_BUSCAR_POR_ID)) {
            sentencia.setInt(1, id);
            try (ResultSet resultado = sentencia.executeQuery()) {
                if (resultado.next()) {
                    return convertirFila(resultado);
                }
            }
        }
        return null;
    }

    public List<Proyecto> buscarPorNombre(String texto) throws SQLException {
        List<Proyecto> proyectos = new ArrayList<>();
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_BUSCAR_POR_NOMBRE)) {
            sentencia.setString(1, "%" + escaparComodines(texto) + "%");
            try (ResultSet resultado = sentencia.executeQuery()) {
                while (resultado.next()) {
                    proyectos.add(convertirFila(resultado));
                }
            }
        }
        return proyectos;
    }

    /** Actualiza el proyecto; devuelve false si no existe ninguno con ese id. */
    public boolean actualizar(Proyecto proyecto) throws SQLException {
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_ACTUALIZAR)) {
            sentencia.setString(1, proyecto.getNombre());
            sentencia.setInt(2, proyecto.getBpm());
            sentencia.setInt(3, proyecto.getCompases());
            sentencia.setString(4, proyecto.getEstado());
            sentencia.setString(5, proyecto.getUsuarioEmail());
            sentencia.setInt(6, proyecto.getId());
            return sentencia.executeUpdate() > 0;
        }
    }

    /** Elimina el proyecto; devuelve false si no existe ninguno con ese id. */
    public boolean eliminar(int id) throws SQLException {
        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_ELIMINAR)) {
            sentencia.setInt(1, id);
            return sentencia.executeUpdate() > 0;
        }
    }

    private Proyecto convertirFila(ResultSet fila) throws SQLException {
        Proyecto proyecto = new Proyecto();
        proyecto.setId(fila.getInt("id"));
        proyecto.setNombre(fila.getString("nombre"));
        proyecto.setBpm(fila.getInt("bpm"));
        proyecto.setCompases(fila.getInt("compases"));
        proyecto.setEstado(fila.getString("estado"));
        proyecto.setUsuarioEmail(fila.getString("usuario_email"));
        Timestamp fecha = fila.getTimestamp("fecha_creacion");
        if (fecha != null) {
            proyecto.setFechaCreacion(fecha.toLocalDateTime());
        }
        return proyecto;
    }

    // Para que % y _ escritos por el usuario se busquen como texto normal y no como comodines.
    private String escaparComodines(String texto) {
        return texto.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }
}
