
package com.aagpazos.bibliotecavideojuegospractica.repository;

import com.aagpazos.bibliotecavideojuegospractica.dto.IncidenciaDTO;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

@Repository
public class IncidenciaRepository {

    private final DataSource dataSource;

    public IncidenciaRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    // BUSCAR CON FILTROS
    public ArrayList<IncidenciaDTO> buscar(
            Integer idCopia,
            Integer idSocio,
            Integer gravedad,
            String estado,
            Date fechaDesde,
            Date fechaHasta) {

        ArrayList<IncidenciaDTO> incidencias = new ArrayList<>();
        ArrayList<Object> parametros = new ArrayList<>();

        StringBuilder sql = new StringBuilder();

        sql.append("SELECT i.id, i.id_copia, c.codigo_inventario, ");
        sql.append("i.id_socio, s.nombre AS nombre_socio, ");
        sql.append("i.gravedad, i.tipo, i.descripcion, i.fecha, i.estado ");
        sql.append("FROM incidencias i ");
        sql.append("INNER JOIN copias c ON i.id_copia = c.id ");
        sql.append("INNER JOIN socios s ON i.id_socio = s.id ");
        sql.append("WHERE 1=1 ");

        if (idCopia != null) {
            sql.append("AND i.id_copia = ? ");
            parametros.add(idCopia);
        }

        if (idSocio != null) {
            sql.append("AND i.id_socio = ? ");
            parametros.add(idSocio);
        }

        if (gravedad != null) {
            sql.append("AND i.gravedad >= ? ");
            parametros.add(gravedad);
        }

        if (estado != null) {
            sql.append("AND i.estado = ? ");
            parametros.add(estado);
        }

        if (fechaDesde != null) {
            sql.append("AND i.fecha >= ? ");
            parametros.add(fechaDesde);
        }

        if (fechaHasta != null) {
            sql.append("AND i.fecha <= ? ");
            parametros.add(fechaHasta);
        }

        sql.append("ORDER BY i.fecha DESC, i.id DESC");

        try (Connection connection = dataSource.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql.toString())) {

            for (int i = 0; i < parametros.size(); i++) {
                ps.setObject(i + 1, parametros.get(i));
            }

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    incidencias.add(mapearIncidencia(rs));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar incidencias", e);
        }

        return incidencias;
    }

    // BUSCAR POR ID
    public IncidenciaDTO buscarPorId(int id) {

        String sql = "SELECT i.id, i.id_copia, c.codigo_inventario, " +
                "i.id_socio, s.nombre AS nombre_socio, " +
                "i.gravedad, i.tipo, i.descripcion, i.fecha, i.estado " +
                "FROM incidencias i " +
                "INNER JOIN copias c ON i.id_copia = c.id " +
                "INNER JOIN socios s ON i.id_socio = s.id " +
                "WHERE i.id = ?";

        try (Connection connection = dataSource.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return mapearIncidencia(rs);
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar la incidencia", e);
        }

        return null;
    }

    // INSERTAR
    public int insertar(IncidenciaDTO incidencia) {

        String sql = "INSERT INTO incidencias " +
                "(id_copia, id_socio, gravedad, tipo, descripcion, fecha, estado) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection connection = dataSource.getConnection();
             PreparedStatement ps = connection.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, incidencia.getIdCopia());
            ps.setInt(2, incidencia.getIdSocio());
            ps.setInt(3, incidencia.getGravedad());
            ps.setString(4, incidencia.getTipo());
            ps.setString(5, incidencia.getDescripcion());
            ps.setDate(6, Date.valueOf(incidencia.getFecha()));
            ps.setString(7, incidencia.getEstado());

            int filas = ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {

                if (keys.next()) {
                    incidencia.setId(keys.getInt(1));
                }
            }

            return filas;

        } catch (SQLException e) {
            throw new RuntimeException("Error al insertar la incidencia", e);
        }
    }

    // ACTUALIZAR DATOS
    public int actualizar(IncidenciaDTO incidencia) {

        String sql = "UPDATE incidencias SET gravedad = ?, tipo = ?, " +
                "descripcion = ? WHERE id = ?";

        try (Connection connection = dataSource.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, incidencia.getGravedad());
            ps.setString(2, incidencia.getTipo());
            ps.setString(3, incidencia.getDescripcion());
            ps.setInt(4, incidencia.getId());

            return ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Error al actualizar la incidencia", e);
        }
    }

    // ACTUALIZAR ESTADO
    public int actualizarEstado(int id, String estado) {

        String sql = "UPDATE incidencias SET estado = ? WHERE id = ?";

        try (Connection connection = dataSource.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setString(1, estado);
            ps.setInt(2, id);

            return ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Error al actualizar el estado", e);
        }
    }

    // BORRAR
    public int borrar(int id) {

        String sql = "DELETE FROM incidencias WHERE id = ?";

        try (Connection connection = dataSource.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, id);

            return ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Error al borrar la incidencia", e);
        }
    }

    // COMPROBAR INCIDENCIAS ABIERTAS DE UNA COPIA
    public boolean existeIncidenciaAbierta(int idCopia) {

        String sql = "SELECT COUNT(*) FROM incidencias " +
                "WHERE id_copia = ? AND estado IN ('ABIERTA', 'EN_REVISION')";

        try (Connection connection = dataSource.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, idCopia);

            try (ResultSet rs = ps.executeQuery()) {

                return rs.next() && rs.getInt(1) > 0;
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error al comprobar incidencias abiertas", e);
        }
    }

    // CONTAR INCIDENCIAS ABIERTAS DE UN SOCIO
    public int contarIncidenciasAbiertasSocio(int idSocio) {

        String sql = "SELECT COUNT(*) FROM incidencias " +
                "WHERE id_socio = ? AND estado IN ('ABIERTA', 'EN_REVISION')";

        try (Connection connection = dataSource.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, idSocio);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return rs.getInt(1);
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error al contar incidencias del socio", e);
        }

        return 0;
    }

    // MAPEAR RESULTADO
    private IncidenciaDTO mapearIncidencia(ResultSet rs) throws SQLException {

        IncidenciaDTO incidencia = new IncidenciaDTO();

        incidencia.setId(rs.getInt("id"));
        incidencia.setIdCopia(rs.getInt("id_copia"));
        incidencia.setCodigoInventario(rs.getString("codigo_inventario"));
        incidencia.setIdSocio(rs.getInt("id_socio"));
        incidencia.setNombreSocio(rs.getString("nombre_socio"));
        incidencia.setGravedad(rs.getInt("gravedad"));
        incidencia.setTipo(rs.getString("tipo"));
        incidencia.setDescripcion(rs.getString("descripcion"));
        incidencia.setFecha(rs.getDate("fecha").toLocalDate());
        incidencia.setEstado(rs.getString("estado"));

        return incidencia;
    }
}
