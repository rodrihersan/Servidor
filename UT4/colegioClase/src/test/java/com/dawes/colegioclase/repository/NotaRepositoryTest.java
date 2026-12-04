package com.dawes.colegioclase.repository;

import com.dawes.colegioclase.dto.NotaDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class NotaRepositoryTest {
    private DataSource dataSource;
    private Connection connection;
    private PreparedStatement statement;
    private ResultSet results;
    private NotaRepository repository;

    @BeforeEach
    void preparar() throws SQLException {
        dataSource = mock(DataSource.class);
        connection = mock(Connection.class);
        statement = mock(PreparedStatement.class);
        results = mock(ResultSet.class);
        when(dataSource.getConnection()).thenReturn(connection);
        repository = new NotaRepository(dataSource);
    }

    @Test
    void insertaYObtieneLaClaveGenerada() throws SQLException {
        when(connection.prepareStatement(anyString(), eq(Statement.RETURN_GENERATED_KEYS))).thenReturn(statement);
        when(statement.executeUpdate()).thenReturn(1);
        when(statement.getGeneratedKeys()).thenReturn(results);
        when(results.next()).thenReturn(true);
        when(results.getInt(1)).thenReturn(42);

        assertEquals(42, repository.insertarNota(new NotaDTO(null, 8.0, 2, null, 1, null, "2026-01-10")));
        verify(statement).setInt(1, 1);
        verify(statement).setInt(2, 2);
        verify(statement).setDouble(3, 8.0);
        verify(statement).setString(4, "2026-01-10");
        verify(connection).close();
    }

    @Test
    void noOcultaLaAusenciaDeClaveGenerada() throws SQLException {
        when(connection.prepareStatement(anyString(), eq(Statement.RETURN_GENERATED_KEYS))).thenReturn(statement);
        when(statement.executeUpdate()).thenReturn(1);
        when(statement.getGeneratedKeys()).thenReturn(results);
        assertThrows(IllegalStateException.class,
                () -> repository.insertarNota(new NotaDTO(null, 8.0, 2, null, 1, null, null)));
    }

    @Test
    void consultaPorIdYPropagaErroresDeConsulta() throws SQLException {
        when(connection.prepareStatement(contains("AND n.id = ?"))).thenReturn(statement);
        when(statement.executeQuery()).thenReturn(results);
        assertNull(repository.obtenerNotaPorId(3));
        verify(statement).setObject(1, 3);

        when(dataSource.getConnection()).thenThrow(new SQLException("Sin conexión"));
        assertThrows(RuntimeException.class, () -> repository.obtenerNotaPorId(3));
    }
}
