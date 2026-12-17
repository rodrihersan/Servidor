
package com.aagpazos.bibliotecavideojuegospractica.repository;

import com.aagpazos.bibliotecavideojuegospractica.dto.ReservaDTO;
import com.aagpazos.bibliotecavideojuegospractica.exception.AccesoDatosException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;

@Repository
public class ReservasRepository {

    private static final Logger logger = LoggerFactory.getLogger(ReservasRepository.class);

    private static final String SQL_BASE =
            "SELECT r.id, r.id_socio, CONCAT(s.nombre, ' ', s.apellidos) AS nombre_socio, " +
                    "r.id_videojuego, vj.titulo, r.dias_espera, r.fecha_reserva, " +
                    "r.fecha_caducidad, r.estado " +
                    "FROM reservas r " +
                    "JOIN socios s ON r.id_socio = s.id " +
                    "JOIN videojuegos vj ON r.id_videojuego = vj.id";

    private final DataSource dataSource;

    public ReservasRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    // GET: BUSCAR CON FILTROS
    public ArrayList<ReservaDTO> buscar(Integer idSocio, Integer idVideojuego,
                                        String estado, LocalDate fechaDesde,
                                        LocalDate fechaHasta) {

        StringBuilder sql = new StringBuilder(SQL_BASE).append(" WHERE 1 = 1");
        ArrayList<Object> params = new ArrayList<>();

        if (idSocio != null) {
            sql.append(" AND r.id_socio = ?");
            params.add(idSocio);
        }

        if (idVideojuego != null) {
            sql.append(" AND r.id_videojuego = ?");
            params.add(idVideojuego);
        }

        if (estado != null) {
            sql.append(" AND r.estado = ?");
            params.add(estado);
        }

        if (fechaDesde != null) {
            sql.append(" AND r.fecha_reserva >= ?");
            params.add(fechaDesde);
        }

        if (fechaHasta != null) {
            sql.append(" AND r.fecha_reserva <= ?");
            params.add(fechaHasta);
        }

        sql.append(" ORDER BY r.fecha_reserva DESC, r.id DESC");

        ArrayList<ReservaDTO> lista = new ArrayList<>();

        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql.toString())) {

            setParams(ps, params);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }

        } catch (SQLException e) {
            logger.error("Error al buscar reservas", e);
            throw new AccesoDatosException("Error al buscar reservas", e);
        }

        return lista;
    }

    // GET: BUSCAR POR ID
    public ReservaDTO buscarPorId(int id) {

        String sql = SQL_BASE + " WHERE r.id = ?";

        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapear(rs);
                }
                return null;
            }

        } catch (SQLException e) {
            logger.error("Error al buscar reserva {}", id, e);
            throw new AccesoDatosException("Error al buscar reserva", e);
        }
    }

    // RN: RESERVA PENDIENTE DUPLICADA
    public boolean existeReservaPendiente(int idSocio, int idVideojuego) {

        String sql = "SELECT COUNT(*) FROM reservas " +
                "WHERE id_socio = ? AND id_videojuego = ? AND estado = 'PENDIENTE'";

        return contar(sql, idSocio, idVideojuego) > 0;
    }

    // RN: MÁXIMO DE RESERVAS PENDIENTES POR SOCIO
    public int contarPendientesDelSocio(int idSocio) {

        String sql = "SELECT COUNT(*) FROM reservas " +
                "WHERE id_socio = ? AND estado = 'PENDIENTE'";

        return contar(sql, idSocio);
    }

    // RN: MÁXIMO POR DESARROLLADORA
    public int contarPendientesPorDesarrolladora(int idSocio, int idDesarrolladora) {

        String sql = "SELECT COUNT(*) FROM reservas r " +
                "JOIN videojuegos v ON r.id_videojuego = v.id " +
                "WHERE r.id_socio = ? AND r.estado = 'PENDIENTE' " +
                "AND v.id_desarrolladora = ?";

        return contar(sql, idSocio, idDesarrolladora);
    }

    // RN: MÁXIMO DE RESERVAS PENDIENTES POR VIDEOJUEGO
    public int contarPendientesPorVideojuego(int idVideojuego) {

        String sql = "SELECT COUNT(*) FROM reservas " +
                "WHERE id_videojuego = ? AND estado = 'PENDIENTE'";

        return contar(sql, idVideojuego);
    }

    // RN: RESERVAS CREADAS POR SOCIO EN UN INTERVALO
    public int contarPorSocioEntreFechas(int idSocio, LocalDate desde, LocalDate hasta) {

        String sql = "SELECT COUNT(*) FROM reservas " +
                "WHERE id_socio = ? AND fecha_reserva >= ? AND fecha_reserva <= ?";

        return contar(sql, idSocio, desde, hasta);
    }

    // PARA EVITAR BORRAR SOCIOS CON RESERVAS
    public int contarPorSocio(int idSocio) {

        return contar("SELECT COUNT(*) FROM reservas WHERE id_socio = ?", idSocio);
    }

    // PARA EVITAR BORRAR VIDEOJUEGOS CON RESERVAS
    public int contarPorVideojuego(int idVideojuego) {

        return contar("SELECT COUNT(*) FROM reservas WHERE id_videojuego = ?", idVideojuego);
    }

    // INSERTAR
    public int insertar(ReservaDTO reserva) {

        String sql = "INSERT INTO reservas " +
                "(id_socio, id_videojuego, dias_espera, fecha_reserva, fecha_caducidad, estado) " +
                "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, reserva.getIdSocio());
            ps.setInt(2, reserva.getIdVideojuego());
            ps.setInt(3, reserva.getDiasEspera());
            ps.setDate(4, Date.valueOf(reserva.getFechaReserva()));
            ps.setDate(5, Date.valueOf(reserva.getFechaCaducidad()));
            ps.setString(6, reserva.getEstado());

            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
                return 0;
            }

        } catch (SQLException e) {
            logger.error("Error al insertar reserva", e);
            throw new AccesoDatosException("Error al insertar reserva", e);
        }
    }

    // MODIFICAR PLAZO: SOLO SI SIGUE PENDIENTE
    public boolean actualizarDias(int id, int diasEspera, LocalDate fechaCaducidad) {

        String sql = "UPDATE reservas SET dias_espera = ?, fecha_caducidad = ?, " +
                "modificaciones = modificaciones + 1, fecha_modificacion = ? " +
                "WHERE id = ? AND estado = 'PENDIENTE'";

        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, diasEspera);
            ps.setDate(2, Date.valueOf(fechaCaducidad));
            ps.setDate(3, Date.valueOf(LocalDate.now()));
            ps.setInt(4, id);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            logger.error("Error al actualizar reserva {}", id, e);
            throw new AccesoDatosException("Error al actualizar reserva", e);
        }
    }

    // CONSULTAR CUÁNTAS VECES SE HA MODIFICADO
    public int contarModificaciones(int id) {

        String sql = "SELECT modificaciones FROM reservas WHERE id = ?";

        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("modificaciones");
                }
                return -1;
            }

        } catch (SQLException e) {
            logger.error("Error al consultar modificaciones de reserva {}", id, e);
            throw new AccesoDatosException("Error al consultar modificaciones", e);
        }
    }

    // CAMBIAR ESTADO COMPROBANDO EL ESTADO ANTERIOR
    public boolean actualizarEstado(int id, String estadoNuevo, String estadoActual) {

        String sql = "UPDATE reservas SET estado = ? " +
                "WHERE id = ? AND estado = ?";

        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, estadoNuevo);
            ps.setInt(2, id);
            ps.setString(3, estadoActual);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            logger.error("Error al cambiar estado de reserva {}", id, e);
            throw new AccesoDatosException("Error al cambiar estado", e);
        }
    }

    // CADUCAR AUTOMÁTICAMENTE
    public int caducarReservas(LocalDate hoy) {

        String sql = "UPDATE reservas SET estado = 'EXPIRADA' " +
                "WHERE estado = 'PENDIENTE' AND fecha_caducidad < ?";

        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setDate(1, Date.valueOf(hoy));
            return ps.executeUpdate();

        } catch (SQLException e) {
            logger.error("Error al caducar reservas", e);
            throw new AccesoDatosException("Error al caducar reservas", e);
        }
    }

    // BORRADO FÍSICO PARA ADMINISTRACIÓN
    public void borrar(int id) {

        String sql = "DELETE FROM reservas WHERE id = ?";

        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, id);
            ps.executeUpdate();

        } catch (SQLException e) {
            logger.error("Error al borrar reserva {}", id, e);
            throw new AccesoDatosException("Error al borrar reserva", e);
        }
    }

    // MÉTODO AUXILIAR COUNT
    private int contar(String sql, Object... params) {

        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
                return 0;
            }

        } catch (SQLException e) {
            logger.error("Error al contar reservas", e);
            throw new AccesoDatosException("Error al contar reservas", e);
        }
    }

    private ReservaDTO mapear(ResultSet rs) throws SQLException {

        return new ReservaDTO(
                rs.getInt("id"),
                rs.getInt("id_socio"),
                rs.getString("nombre_socio"),
                rs.getInt("id_videojuego"),
                rs.getString("titulo"),
                rs.getInt("dias_espera"),
                rs.getDate("fecha_reserva").toLocalDate(),
                rs.getDate("fecha_caducidad").toLocalDate(),
                rs.getString("estado")
        );
    }

    private void setParams(PreparedStatement ps, ArrayList<Object> params) throws SQLException {

        for (int i = 0; i < params.size(); i++) {
            ps.setObject(i + 1, params.get(i));
        }
    }
}
