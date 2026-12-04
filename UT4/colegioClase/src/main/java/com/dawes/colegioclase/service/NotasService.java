package com.dawes.colegioclase.service;

import com.dawes.colegioclase.dao.interfaz.INotasDAO;
import com.dawes.colegioclase.dto.NotaDTO;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;

@Service
public class NotasService {
    private final INotasDAO notasDAO;

    public NotasService(INotasDAO notasDAO) {
        this.notasDAO = notasDAO;
    }

    public ArrayList<NotaDTO> filtrarNotas(Integer idAlumno, String nombreAlumno, String asignatura,
                                           Double nota, String fecha, Boolean activo) {
        return notasDAO.filtrarNotas(idAlumno, nombreAlumno, asignatura, nota, fecha, activo);
    }

    public NotaDTO buscarNotaPorId(Integer id) {
        NotaDTO nota = notasDAO.obtenerNotaPorId(id);
        if (nota == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe la nota con id " + id);
        }
        return nota;
    }

    public NotaDTO insertarNotaRest(NotaDTO nota) {
        validarNota(nota);
        int id = notasDAO.insertarNota(nota);
        return buscarNotaPorId(id);
    }

    public NotaDTO actualizarNotaRest(Integer id, NotaDTO nota) {
        validarNota(nota);
        buscarNotaPorId(id);
        nota.setId(id);
        if (notasDAO.actualizarNota(nota) != 1) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "No se pudo actualizar la nota");
        }
        return buscarNotaPorId(id);
    }

    public void borrarNotaRest(Integer id) {
        buscarNotaPorId(id);
        if (notasDAO.borrarNota(id) != 1) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "No se pudo borrar la nota");
        }
    }

    private void validarNota(NotaDTO nota) {
        if (nota.getIdAlumno() == null || nota.getIdAsignatura() == null || nota.getNota() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "El id del alumno, el id de la asignatura y la nota son obligatorios");
        }
    }
}
