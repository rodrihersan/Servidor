package com.dawes.colegioclase.service;

import com.dawes.colegioclase.dao.interfaz.IAsignaturaDAO;
import com.dawes.colegioclase.dto.AsignaturaDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AsignaturaServiceTest {
    private IAsignaturaDAO dao;
    private AsignaturaService service;
    private AsignaturaDTO asignatura;

    @BeforeEach
    void preparar() {
        dao = mock(IAsignaturaDAO.class);
        service = new AsignaturaService(dao);
        asignatura = new AsignaturaDTO(1, "Matemáticas", 1, 50.0, true);
    }

    @Test
    void filtraConTodosLosParametros() {
        ArrayList<AsignaturaDTO> resultado = new ArrayList<>(List.of(asignatura));
        when(dao.filtrarAsignaturas(1, "Mate", 1, 50.0, true)).thenReturn(resultado);

        assertSame(resultado, service.filtrarAsignaturas(1, "Mate", 1, 50.0, true));
    }

    @Test
    void buscaPorIdYNotificaSiNoExiste() {
        when(dao.filtrarAsignaturas(1, null, null, null, null))
                .thenReturn(new ArrayList<>(List.of(asignatura)));
        assertSame(asignatura, service.buscarAsignaturaPorId(1));
        assertEquals(HttpStatus.NOT_FOUND,
                assertThrows(ResponseStatusException.class, () -> service.buscarAsignaturaPorId(2)).getStatusCode());
    }

    @Test
    void insertaYDevuelveLaAsignatura() {
        when(dao.filtrarAsignaturas(1, null, null, null, null))
                .thenReturn(new ArrayList<>(), new ArrayList<>(List.of(asignatura)));
        when(dao.insertarAsignatura(asignatura)).thenReturn(1);

        assertSame(asignatura, service.insertarAsignaturaRest(asignatura));
    }

    @Test
    void rechazaIdDuplicadoYDatosIncompletos() {
        when(dao.filtrarAsignaturas(1, null, null, null, null))
                .thenReturn(new ArrayList<>(List.of(asignatura)));
        assertEquals(HttpStatus.CONFLICT,
                assertThrows(ResponseStatusException.class, () -> service.insertarAsignaturaRest(asignatura)).getStatusCode());
        asignatura.setCurso(null);
        assertEquals(HttpStatus.BAD_REQUEST,
                assertThrows(ResponseStatusException.class, () -> service.insertarAsignaturaRest(asignatura)).getStatusCode());
        verify(dao, never()).insertarAsignatura(any());
    }

    @Test
    void actualizaUsandoElIdDeLaUrl() {
        AsignaturaDTO entrada = new AsignaturaDTO(99, "Física", 2, 60.0, true);
        when(dao.filtrarAsignaturas(1, null, null, null, null))
                .thenReturn(new ArrayList<>(List.of(asignatura)), new ArrayList<>(List.of(entrada)));
        when(dao.actualizarAsignatura(entrada)).thenReturn(1);

        assertSame(entrada, service.actualizarAsignaturaRest(1, entrada));
        assertEquals(1, entrada.getId());
    }

    @Test
    void borrarCompruebaLaExistenciaYElResultado() {
        when(dao.filtrarAsignaturas(1, null, null, null, null))
                .thenReturn(new ArrayList<>(List.of(asignatura)));
        when(dao.borrarAsignatura(1)).thenReturn(1, 0);

        service.borrarAsignaturaRest(1);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR,
                assertThrows(ResponseStatusException.class, () -> service.borrarAsignaturaRest(1)).getStatusCode());
        assertEquals(HttpStatus.NOT_FOUND,
                assertThrows(ResponseStatusException.class, () -> service.borrarAsignaturaRest(2)).getStatusCode());
        verify(dao, never()).borrarAsignatura(2);
    }

    @Test
    void notificaErroresAlInsertarYActualizar() {
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR,
                assertThrows(ResponseStatusException.class, () -> service.insertarAsignaturaRest(asignatura)).getStatusCode());
        when(dao.filtrarAsignaturas(1, null, null, null, null))
                .thenReturn(new ArrayList<>(List.of(asignatura)));
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR,
                assertThrows(ResponseStatusException.class, () -> service.actualizarAsignaturaRest(1, asignatura)).getStatusCode());
    }
}
