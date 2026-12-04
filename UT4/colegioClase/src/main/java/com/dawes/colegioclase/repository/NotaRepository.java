package com.dawes.colegioclase.repository;

import com.dawes.colegioclase.dto.NotaDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

@Repository
public class NotaRepository {
    private static final Logger logger = LoggerFactory.getLogger(NotaRepository.class);

    private final DataSource dataSource;

    public NotaRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public ArrayList<NotaDTO> filtrarNotas(Integer idAlumno, String nombreAlumno, String asignatura,
                                           Double nota, String fecha, Boolean activo) {
        return consultarNotas(null, idAlumno, nombreAlumno, asignatura, nota, fecha, activo);
    }

    public NotaDTO obtenerNotaPorId(Integer id) {
        ArrayList<NotaDTO> notas = consultarNotas(id, null, null, null, null, null, null);
        return notas.isEmpty() ? null : notas.get(0);
    }

    private ArrayList<NotaDTO> consultarNotas(Integer id, Integer idAlumno, String nombreAlumno,
                                              String asignatura, Double nota, String fecha, Boolean activo) {
        StringBuilder sql = new StringBuilder(
                "SELECT n.id, n.nota, n.id_asignaturas, a.nombre AS nombre_asignatura, "
                        + "n.id_alumnos, al.nombre AS nombre_alumno, n.fecha "
                        + "FROM notas n "
                        + "JOIN asignaturas a ON n.id_asignaturas = a.id "
                        + "JOIN alumnos al ON n.id_alumnos = al.id "
                        + "WHERE 1 = 1");

        ArrayList<Object> parametros = new ArrayList<>();

        if (id != null) {
            sql.append(" AND n.id = ?");
            parametros.add(id);
        }
        if (idAlumno != null) {
            sql.append(" AND n.id_alumnos = ?");
            parametros.add(idAlumno);
        }
        if (nombreAlumno != null && !nombreAlumno.isBlank()) {
            sql.append(" AND al.nombre LIKE ?");
            parametros.add("%" + nombreAlumno + "%");
        }
        if (asignatura != null && !asignatura.isBlank()) {
            sql.append(" AND a.nombre LIKE ?");
            parametros.add("%" + asignatura + "%");
        }
        if (nota != null) {
            sql.append(" AND n.nota = ?");
            parametros.add(nota);
        }
        if (fecha != null && !fecha.isBlank()) {
            sql.append(" AND n.fecha >= ?");
            parametros.add(fecha);
        }
        if (activo != null) {
            sql.append(" AND al.activo = ?");
            parametros.add(activo);
        }

        ArrayList<NotaDTO> listaNotas = new ArrayList<>();
        Connection connection = null;

        try {
            connection = dataSource.getConnection();

            PreparedStatement ps = connection.prepareStatement(sql.toString());

            for (int i = 0; i < parametros.size(); i++) {
                ps.setObject(i + 1, parametros.get(i));
            }

            logger.debug("Query a ejecutar: {}", ps);

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                listaNotas.add(mapearNota(rs));
            }
            connection.close();


        } catch (SQLException e) {
            logger.error("Error al obtener notas por filtros", e);
            cerrarConexion(connection);
            throw new RuntimeException("Error al obtener notas", e);
        }

        return listaNotas;
    }

    public int insertarNota(NotaDTO notaDTO) {
        String sql = "INSERT INTO notas (id_alumnos, id_asignaturas, nota, fecha) VALUES (?, ?, ?, ?)";
        try (Connection connection = dataSource.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, notaDTO.getIdAlumno());
            ps.setInt(2, notaDTO.getIdAsignatura());
            ps.setDouble(3, notaDTO.getNota());
            ps.setString(4, notaDTO.getFecha());

            if (ps.executeUpdate() != 1) {
                throw new IllegalStateException("No se pudo insertar la nota");
            }
            try (ResultSet claves = ps.getGeneratedKeys()) {
                if (!claves.next()) {
                    throw new IllegalStateException("No se pudo obtener el id de la nota insertada");
                }
                return claves.getInt(1);
            }
        } catch (SQLException e) {
            logger.error("Error al insertar la nota", e);
            throw new RuntimeException("Error al insertar la nota", e);
        }
    }

    public int actualizarNota(NotaDTO nota) {
        String sql = "UPDATE notas SET id_alumnos = ?, id_asignaturas = ?, nota = ?, fecha = ? "
                + "WHERE id = ? ";
        PreparedStatement ps = null;
        int resultado = 0;
        Connection connection = null;

        try {
            connection = dataSource.getConnection();
            ps = connection.prepareStatement(sql);
            ps.setInt(1, nota.getIdAlumno());
            ps.setInt(2, nota.getIdAsignatura());
            ps.setDouble(3, nota.getNota());
            ps.setString(4, nota.getFecha());
            ps.setInt(5, nota.getId());
            logger.debug("Query a ejecutar: " + ps);
            resultado = ps.executeUpdate();
            connection.close();
        } catch (SQLException e) {
            logger.error("Error al actualizar la nota {}", nota.getId(), e);
            cerrarConexion(connection);
        }
        return resultado;
    }

    public int borrarNota(Integer id) {
        String sql = "DELETE FROM notas WHERE id = ?";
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
            logger.error("Error al borrar la NOTA {}", id, e);
            throw new RuntimeException("Error al borrar la NOTA");
        }
        return resultado;
    }


    private NotaDTO mapearNota(ResultSet rs) throws SQLException {
        return new NotaDTO(
                rs.getInt(1),
                rs.getDouble(2),
                rs.getInt(3),
                rs.getString(4),
                rs.getInt(5),
                rs.getString(6),
                rs.getString(7)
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