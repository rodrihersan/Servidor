package com.aagpazos.bibliotecavideojuegospractica.repository;

import com.aagpazos.bibliotecavideojuegospractica.dto.PagoDTO;
import com.aagpazos.bibliotecavideojuegospractica.dto.PrestamoDTO;
import com.aagpazos.bibliotecavideojuegospractica.exception.AccesoDatosException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Repository
public class PagoRepository {

    private static final Logger logger = LoggerFactory.getLogger(PagoRepository.class);
    private final DataSource dataSource;

    public PagoRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    /* BUSCAR UN PRESTAMO POR EL ID DEL PRESTAMO. PARA COMPROBAR DATOS DE LA MULTA */
    /*Devuelve null si el préstamo no existe. */
    public PrestamoDTO buscarDatosMulta(int idPrestamo) {
        String sql = "SELECT fecha_devolucion, multa FROM prestamos WHERE id = ?";
        try (Connection conexion = dataSource.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, idPrestamo);
            try (ResultSet resultado = sentencia.executeQuery()) {
                if (!resultado.next()) {
                    return null;
                }
                PrestamoDTO prestamo = new PrestamoDTO();
                if(resultado.getDate("fecha_devolucion") == null){
                    prestamo.setFechaDevolucion(null);
                }else{
                    prestamo.setFechaDevolucion(resultado.getDate("fecha_devolucion").toLocalDate());
                }
                prestamo.setMulta(resultado.getDouble("multa"));
                return prestamo;
            }
        } catch (SQLException e) {
            logger.error("Error al comprobar la existencia del prestamo con id {}", idPrestamo, e);
            throw new AccesoDatosException("Error al comprobar la existencia del prestamo ", e);
        }
    }

    /* COMPROBAR SI EXISTE UN PAGO CON ESE id */
    public boolean existePago(int idPrestamo) {
        String sql = "SELECT 1 FROM pagos WHERE id_prestamo = ?";
        try (Connection conexion = dataSource.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, idPrestamo);
            try (ResultSet resultado = sentencia.executeQuery()) {
                return resultado.next();
            }
        } catch (SQLException e) {
            logger.error("Error al comprobar si existe un pago con id {}", idPrestamo, e);
            throw new AccesoDatosException("Error al comprobar si existe el pago", e);
        }
    }

    /* INSERTAR PAGO */
    public int insertar(PagoDTO pago) {
        String sql = "INSERT INTO pagos (id_prestamo, importe, metodo, observaciones, fecha) VALUES (?, ?, ?, ?, ?)";
        try (Connection conexion = dataSource.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            sentencia.setInt(1, pago.getIdPrestamo());
            sentencia.setDouble(2, pago.getImporte());
            sentencia.setString(3, pago.getMetodo());
            sentencia.setString(4, pago.getObservaciones());
            sentencia.setDate(5, Date.valueOf(pago.getFecha()));
            sentencia.executeUpdate();
            try (ResultSet claves = sentencia.getGeneratedKeys()) {
                claves.next();
                return claves.getInt(1);
            }
        } catch (SQLException e) {
            logger.error("Error al insertar el pago ", e);
            throw new AccesoDatosException("Error al insertar el pago", e);
        }
    }

    /* BUSCAR PAGO POR ID */
    public PagoDTO buscarPorId(int id)  {
        String sql = """
                SELECT pa.id, pa.id_prestamo, s.id AS id_socio,
                       CONCAT(s.nombre, ' ', s.apellidos) AS nombre_socio,
                       v.titulo, pa.importe, pa.metodo, pa.observaciones, pa.fecha
                FROM pagos pa
                JOIN prestamos pr ON pr.id = pa.id_prestamo
                JOIN socios s ON s.id = pr.id_socio
                JOIN copias c ON c.id = pr.id_copia
                JOIN videojuegos v ON v.id = c.id_videojuego
                WHERE pa.id = ?
                """;
        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if(rs.next()) {
                    return mapear(rs);
                }else{
                    return null;
                }
            }
        } catch (SQLException e) {
            logger.error("Error al buscar el pago {}", id, e);
            throw new AccesoDatosException("Error al buscar el pago", e);
        }
    }

    /*BUSCAR CON FILTROS*/
    public ArrayList<PagoDTO> buscar(Integer idSocio, String metodo, Double importeMinimo) {
        String sql_base = " SELECT pa.id, pa.id_prestamo, s.id AS id_socio, " +
                " CONCAT(s.nombre, ' ', s.apellidos) AS nombre_socio, " +
                " v.titulo, pa.importe, pa.metodo, pa.observaciones, pa.fecha " +
                " FROM pagos pa " +
                " JOIN prestamos pr ON pr.id = pa.id_prestamo " +
                " JOIN socios s ON s.id = pr.id_socio " +
                " JOIN copias c ON c.id = pr.id_copia " +
                " JOIN videojuegos v ON v.id = c.id_videojuego " +
                " WHERE 1 = 1 ";
        StringBuilder sql = new StringBuilder(sql_base);
        ArrayList<Object> parametros = new ArrayList<>();
        if (idSocio != null) {
            sql.append(" AND s.id = ?");
            parametros.add(idSocio);
        }
        if (metodo != null && !metodo.isBlank()) {
            sql.append(" AND pa.metodo = ?");
            parametros.add(metodo);
        }
        if (importeMinimo != null) {
            sql.append(" AND pa.importe >= ?");
            parametros.add(importeMinimo);
        }
        sql.append(" ORDER BY pa.fecha DESC, pa.id DESC");

        ArrayList<PagoDTO> lista = new ArrayList<>();
        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql.toString())) {
            setParams(ps, parametros);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
        } catch (SQLException e) {
            logger.error("Error al buscar pagos", e);
            throw new AccesoDatosException("Error al buscar pagos", e);
        }
        return lista;
    }


     /* BORRAR - Devuelve el número de filas borradas */
    public int borrar(int id) {
        try (Connection conexion = dataSource.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement("DELETE FROM pagos WHERE id = ?")) {
            sentencia.setInt(1, id);
            return sentencia.executeUpdate();
        } catch (SQLException e) {
            logger.error("Error al borrar el pago con id {}", id,  e);
            throw new AccesoDatosException("Error al borrar el pago con id ", e);
        }
    }

    //TOP SOCIOS CON MULTAS
    public ArrayList<PagoDTO> topSociosConMultas()  {
        String sql = """
                SELECT CONCAT(s.nombre, ' ', s.apellidos) AS nombre_socio,
                       COUNT(*) AS numero_multas, SUM(pr.multa) AS importe_total
                FROM socios s
                JOIN prestamos pr ON pr.id_socio = s.id
                WHERE pr.multa > 0
                GROUP BY s.id, s.nombre, s.apellidos
                ORDER BY importe_total DESC, s.apellidos ASC
                LIMIT 5
                """;
        ArrayList<PagoDTO> socios = new ArrayList<>();
        try (Connection conexion = dataSource.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql);
             ResultSet resultado = sentencia.executeQuery()) {
            while (resultado.next()) {
                PagoDTO socioPago = new PagoDTO();
                socioPago.setNombreSocio(resultado.getString("nombre_socio"));
                socioPago.setNumeroMultas(resultado.getInt("numero_multas"));
                socioPago.setImporte(resultado.getDouble("importe_total"));
                socios.add(socioPago);
            }
        } catch (SQLException e) {
            logger.error("Error al buscar los socios con más multas ",  e);
            throw new AccesoDatosException("Error al buscar los socios con más multas ", e);
        }
        return socios;
    }


    //Metodo auxiliar para mapear
    private PagoDTO mapear(ResultSet rs) throws SQLException {
        PagoDTO pago = new PagoDTO();
        pago.setId(rs.getInt("id"));
        pago.setIdPrestamo(rs.getInt("id_prestamo"));
        pago.setIdSocio(rs.getInt("id_socio"));
        pago.setNombreSocio(rs.getString("nombre_socio"));
        pago.setTituloVideojuego(rs.getString("titulo"));
        pago.setImporte(rs.getDouble("importe"));
        pago.setMetodo(rs.getString("metodo"));
        pago.setObservaciones(rs.getString("observaciones"));
        pago.setFecha(rs.getDate("fecha").toLocalDate());
        return pago;
    }

    // Metodo auxiliar para setar los param
    private void setParams(PreparedStatement ps, List<Object> params) throws SQLException {
        for (int i = 0; i < params.size(); i++) {
            Object p = params.get(i);
            if (p instanceof LocalDate fecha) {
                ps.setDate(i + 1, Date.valueOf(fecha));
            } else {
                ps.setObject(i + 1, p);
            }
        }
    }
}
