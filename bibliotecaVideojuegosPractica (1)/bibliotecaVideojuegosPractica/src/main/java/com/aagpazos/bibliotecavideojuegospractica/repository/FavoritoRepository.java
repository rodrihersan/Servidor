
package com.aagpazos.bibliotecavideojuegospractica.repository;

import com.aagpazos.bibliotecavideojuegospractica.dto.FavoritoDTO;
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
public class FavoritoRepository {

    private final DataSource dataSource;

    public FavoritoRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    // BUSCAR CON FILTROS
    public ArrayList<FavoritoDTO> buscar(Integer idSocio, Integer idVideojuego) {

        ArrayList<FavoritoDTO> favoritos = new ArrayList<>();
        ArrayList<Object> parametros = new ArrayList<>();

        StringBuilder sql = new StringBuilder();

        sql.append("SELECT f.id, f.id_socio, ");
        sql.append("CONCAT(s.nombre, ' ', s.apellidos) AS nombre_socio, ");
        sql.append("f.id_videojuego, v.titulo, f.fecha ");
        sql.append("FROM favoritos f ");
        sql.append("INNER JOIN socios s ON f.id_socio = s.id ");
        sql.append("INNER JOIN videojuegos v ON f.id_videojuego = v.id ");
        sql.append("WHERE 1=1 ");

        if (idSocio != null) {
            sql.append("AND f.id_socio = ? ");
            parametros.add(idSocio);
        }

        if (idVideojuego != null) {
            sql.append("AND f.id_videojuego = ? ");
            parametros.add(idVideojuego);
        }

        sql.append("ORDER BY f.fecha DESC, f.id DESC");

        try (Connection connection = dataSource.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql.toString())) {

            for (int i = 0; i < parametros.size(); i++) {
                ps.setObject(i + 1, parametros.get(i));
            }

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    favoritos.add(mapearFavorito(rs));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar favoritos", e);
        }

        return favoritos;
    }

    // BUSCAR POR ID
    public FavoritoDTO buscarPorId(int id) {

        String sql = "SELECT f.id, f.id_socio, " +
                "CONCAT(s.nombre, ' ', s.apellidos) AS nombre_socio, " +
                "f.id_videojuego, v.titulo, f.fecha " +
                "FROM favoritos f " +
                "INNER JOIN socios s ON f.id_socio = s.id " +
                "INNER JOIN videojuegos v ON f.id_videojuego = v.id " +
                "WHERE f.id = ?";

        try (Connection connection = dataSource.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return mapearFavorito(rs);
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error al buscar el favorito", e);
        }

        return null;
    }

    // COMPROBAR SI YA EXISTE EL FAVORITO
    public boolean existeFavorito(int idSocio, int idVideojuego, int idExcluir) {

        String sql = "SELECT COUNT(*) FROM favoritos " +
                "WHERE id_socio = ? AND id_videojuego = ? AND id <> ?";

        try (Connection connection = dataSource.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, idSocio);
            ps.setInt(2, idVideojuego);
            ps.setInt(3, idExcluir);

            try (ResultSet rs = ps.executeQuery()) {

                return rs.next() && rs.getInt(1) > 0;
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error al comprobar el favorito", e);
        }
    }

    // CONTAR FAVORITOS DE UN SOCIO
    public int contarPorSocio(int idSocio) {

        String sql = "SELECT COUNT(*) FROM favoritos WHERE id_socio = ?";

        try (Connection connection = dataSource.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, idSocio);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return rs.getInt(1);
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error al contar los favoritos", e);
        }

        return 0;
    }

    // INSERTAR
    public int insertar(FavoritoDTO favorito) {

        String sql = "INSERT INTO favoritos " +
                "(id_socio, id_videojuego, fecha) VALUES (?, ?, ?)";

        try (Connection connection = dataSource.getConnection();
             PreparedStatement ps = connection.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, favorito.getIdSocio());
            ps.setInt(2, favorito.getIdVideojuego());
            ps.setDate(3, Date.valueOf(favorito.getFecha()));

            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {

                if (keys.next()) {
                    return keys.getInt(1);
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error al insertar el favorito", e);
        }

        return 0;
    }

    // ACTUALIZAR
    public int actualizar(FavoritoDTO favorito) {

        String sql = "UPDATE favoritos SET id_socio = ?, id_videojuego = ? " +
                "WHERE id = ?";

        try (Connection connection = dataSource.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, favorito.getIdSocio());
            ps.setInt(2, favorito.getIdVideojuego());
            ps.setInt(3, favorito.getId());

            return ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Error al actualizar el favorito", e);
        }
    }

    // BORRAR
    public int borrar(int id) {

        String sql = "DELETE FROM favoritos WHERE id = ?";

        try (Connection connection = dataSource.getConnection();
             PreparedStatement ps = connection.prepareStatement(sql)) {

            ps.setInt(1, id);

            return ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Error al borrar el favorito", e);
        }
    }

    // MAPEAR RESULTADO
    private FavoritoDTO mapearFavorito(ResultSet rs) throws SQLException {

        FavoritoDTO favorito = new FavoritoDTO();

        favorito.setId(rs.getInt("id"));
        favorito.setIdSocio(rs.getInt("id_socio"));
        favorito.setNombreSocio(rs.getString("nombre_socio"));
        favorito.setIdVideojuego(rs.getInt("id_videojuego"));
        favorito.setTituloVideojuego(rs.getString("titulo"));
        favorito.setFecha(rs.getDate("fecha").toLocalDate());

        return favorito;
    }
}
