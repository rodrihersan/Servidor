package com.dawes.colegioclase.repository;

import com.dawes.colegioclase.dto.AsignaturaDTO;
import com.dawes.colegioclase.dto.DesplegableDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

@Repository
public class AsignaturaRepository {
    private static final Logger logger = LoggerFactory.getLogger(AlumnoRepository.class);
    private final DataSource dataSource;

    public AsignaturaRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public ArrayList<AsignaturaDTO> filtrarAsignaturas(Integer id, String nombre, Integer curso,
                                                       Double tasa, Boolean activo) {
        StringBuilder sql = new StringBuilder(
                "SELECT id, nombre, curso, tasa, activo "
                        + "FROM asignaturas "
                        + "WHERE 1 = 1");
        ArrayList<Object> parametros = new ArrayList<>();

        if (id != null) {
            sql.append(" AND id = ?");
            parametros.add(id);
        }
        if (nombre != null && !nombre.isBlank()) {
            sql.append(" AND nombre LIKE ?");
            parametros.add("%" + nombre + "%");
        }
        if (curso != null) {
            sql.append(" AND curso = ?");
            parametros.add(curso);
        }
        if (tasa != null) {
            sql.append(" AND tasa >= ?");
            parametros.add(tasa);
        }
        if (activo != null) {
            sql.append(" AND activo = ?");
            parametros.add(activo);
        }

        ArrayList<AsignaturaDTO> listaAsignaturas = new ArrayList<>();
        Connection connection = null;

        try {
            connection = dataSource.getConnection();
            PreparedStatement ps = connection.prepareStatement(sql.toString());

            for (int i = 0; i < parametros.size(); i++) {
                ps.setObject(i + 1, parametros.get(i));
            }

            logger.debug("Query a ejecutar: " + ps);

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                listaAsignaturas.add(mapearAsignatura(rs));
            }
            connection.close();

        } catch (SQLException e) {
            logger.error("Error al filtrar asignaturas", e);
            cerrarConexion(connection);
            throw new RuntimeException("Error al filtrar asignaturas", e);
        }

        return listaAsignaturas;
    }


    public int insertarAsignatura(AsignaturaDTO asignatura) {
        String sql = "INSERT INTO asignaturas (id, nombre, curso, tasa, activo) VALUES (?, ?, ?, ?, ?)";
        PreparedStatement ps = null;
        int resultado = 0;

        Connection connection = null;
        try {
            connection = dataSource.getConnection();
            ps = connection.prepareStatement(sql);

            ps.setInt(1, asignatura.getId());
            ps.setString(2, asignatura.getNombre());
            ps.setInt(3, asignatura.getCurso());
            ps.setDouble(4, asignatura.getTasa());
            ps.setBoolean(5, asignatura.getActivo());

            resultado = ps.executeUpdate();
            connection.close();
        } catch (SQLException e) {
            logger.error("Error al insertar la asignatura {}", asignatura.getId(), e);
            cerrarConexion(connection);
        }

        return resultado;
    }

    public int actualizarAsignatura(AsignaturaDTO asignatura) {
        String sql = "UPDATE asignaturas SET nombre = ?, curso = ?, tasa = ?, activo = ? "
                + "WHERE id = ? ";
        PreparedStatement ps = null;
        Connection connection = null;
        int resultado = 0;

        try {
            connection = dataSource.getConnection();
            ps = connection.prepareStatement(sql);
            ps.setString(1, asignatura.getNombre());
            ps.setInt(2, asignatura.getCurso());
            ps.setDouble(3, asignatura.getTasa());
            ps.setBoolean(4, asignatura.getActivo());
            ps.setInt(5, asignatura.getId());
            logger.debug("Query a ejecutar: " + ps);
            resultado = ps.executeUpdate();
            connection.close();
        } catch (SQLException e) {
            logger.error("Error al actualizar la asignatura {}", asignatura.getId(), e);
            cerrarConexion(connection);
        }
        return resultado;
    }

    public int borrarAsignatura(Integer id) {
        String sql = "UPDATE asignaturas SET activo = 0 "
                + "WHERE id = ? ";
        Connection connection = null;
        PreparedStatement ps;
        Integer resultado = 0;
        try {
            connection = dataSource.getConnection();
            ps = connection.prepareStatement(sql);
            ps.setInt(1, id);

            logger.debug("Query a ejecutar: " + ps);

            resultado = ps.executeUpdate();
            connection.close();
        } catch (SQLException e) {
            logger.error("Error al borrar la asignatura {}", id, e);
            throw new RuntimeException("Error al borrar la asignatura");
        }
        return resultado;
    }


    public double obtenerTasaAsignatura(Integer idAsignatura) {
        String sql = "SELECT tasa FROM asignaturas WHERE id = ?";
        double tasa = 0.0;
        Connection connection = null;
        try {
            connection = dataSource.getConnection();
            PreparedStatement ps = connection.prepareStatement(sql);
            ps.setInt(1, idAsignatura);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                tasa = rs.getDouble("tasa");
            }
            connection.close();
        } catch (SQLException e) {
            logger.error("Error al obtener la tasa de la asignatura {}", idAsignatura, e);
            cerrarConexion(connection);
        }
        return tasa;
    }

    public ArrayList<DesplegableDTO> listarAsignaturasParaDesplegable() {
        String sql = "SELECT id, nombre FROM asignaturas ORDER BY nombre";
        ArrayList<DesplegableDTO> listaAsignaturas = new ArrayList<>();
        Connection connection = null;

        try {
            connection = dataSource.getConnection();
            PreparedStatement ps = connection.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                listaAsignaturas.add(new
                        DesplegableDTO(rs.getInt("id"), rs.getString("nombre")));
            }
            connection.close();
        } catch (SQLException e) {
            logger.error("Error al recuperar el desplegable de asignaturas", e);
                    cerrarConexion(connection);
        }
        return listaAsignaturas;
    }


    private AsignaturaDTO mapearAsignatura(ResultSet rs) throws SQLException {
        return new AsignaturaDTO(
                rs.getInt(1),
                rs.getString(2),
                rs.getInt(3),
                rs.getDouble(4),
                rs.getBoolean(5)
        );
    }

    private void cerrarConexion(Connection connection) {
        if (connection != null) {
            try {
                connection.close();
            } catch (SQLException ex) {
                throw new RuntimeException(ex);
            }
        }
    }

}
