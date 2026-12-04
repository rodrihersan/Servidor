package com.dawes.colegioclase.service;

import com.dawes.colegioclase.dao.interfaz.INotasDAO;
import com.dawes.colegioclase.dto.NotaDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class NotasServiceTest {
    private INotasDAO dao;
    private NotasService service;
    private NotaDTO nota;

    @BeforeEach
    void preparar() {
        dao = mock(INotasDAO.class);
        service = new NotasService(dao);
        nota = new NotaDTO(3, 8.0, 2, "Matemáticas", 1, "Ana", "2026-01-10");
    }

    @Test
    void filtraYBuscaPorId() {
        ArrayList<NotaDTO> lista = new ArrayList<>(List.of(nota));
        when(dao.filtrarNotas(1, "Ana", "Mate", 8.0, "2026-01-01", true)).thenReturn(lista);
        when(dao.obtenerNotaPorId(3)).thenReturn(nota);
        assertSame(lista, service.filtrarNotas(1, "Ana", "Mate", 8.0, "2026-01-01", true));
        assertSame(nota, service.buscarNotaPorId(3));
        assertEquals(HttpStatus.NOT_FOUND,
                assertThrows(ResponseStatusException.class, () -> service.buscarNotaPorId(4)).getStatusCode());
    }

    @Test
    void insertaYRecuperaElIdGenerado() {
        when(dao.insertarNota(nota)).thenReturn(3);
        when(dao.obtenerNotaPorId(3)).thenReturn(nota);
        assertSame(nota, service.insertarNotaRest(nota));
    }

    @Test
    void rechazaLosCamposObligatoriosAusentes() {
        nota.setIdAlumno(null);
        assertEquals(HttpStatus.BAD_REQUEST,
                assertThrows(ResponseStatusException.class, () -> service.insertarNotaRest(nota)).getStatusCode());
        nota.setIdAlumno(1);
        nota.setIdAsignatura(null);
        assertEquals(HttpStatus.BAD_REQUEST,
                assertThrows(ResponseStatusException.class, () -> service.insertarNotaRest(nota)).getStatusCode());
        nota.setIdAsignatura(2);
        nota.setNota(null);
        assertEquals(HttpStatus.BAD_REQUEST,
                assertThrows(ResponseStatusException.class, () -> service.actualizarNotaRest(3, nota)).getStatusCode());
        verify(dao, never()).insertarNota(any());
        verify(dao, never()).actualizarNota(any());
    }

    @Test
    void actualizaConElIdDeLaUrlYDetectaErrores() {
        NotaDTO entrada = new NotaDTO(99, 7.0, 2, null, 1, null, null);
        when(dao.obtenerNotaPorId(3)).thenReturn(nota, entrada);
        when(dao.actualizarNota(entrada)).thenReturn(1);
        assertSame(entrada, service.actualizarNotaRest(3, entrada));
        assertEquals(3, entrada.getId());

        assertEquals(HttpStatus.NOT_FOUND,
                assertThrows(ResponseStatusException.class, () -> service.actualizarNotaRest(4, entrada)).getStatusCode());
        when(dao.actualizarNota(entrada)).thenReturn(0);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR,
                assertThrows(ResponseStatusException.class, () -> service.actualizarNotaRest(3, entrada)).getStatusCode());
    }

    @Test
    void borraYDetectaAusenciaOError() {
        when(dao.obtenerNotaPorId(3)).thenReturn(nota);
        when(dao.borrarNota(3)).thenReturn(1, 0);
        service.borrarNotaRest(3);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR,
                assertThrows(ResponseStatusException.class, () -> service.borrarNotaRest(3)).getStatusCode());
        assertEquals(HttpStatus.NOT_FOUND,
                assertThrows(ResponseStatusException.class, () -> service.borrarNotaRest(4)).getStatusCode());
        verify(dao, never()).borrarNota(4);
    }
}
